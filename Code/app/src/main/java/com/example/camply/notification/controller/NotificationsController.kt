package com.example.camply.notification.controller

import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.notification.model.NotificationsModel
import com.example.camply.notification.model.Notification
import com.example.camply.notification.model.SentNotification
import com.example.camply.notification.model.groupNotificationLog
import com.example.camply.notification.model.groupSentNotifications
import com.example.camply.notification.repository.NotificationLogRepository
import com.example.camply.notification.repository.NotificationRepository
import com.example.camply.notification.repository.RecipientNameRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Keeps the shared notification screen up to date (US 02.10.02, US 03.08.01).
 *
 * @param model The model storing the screen state.
 * @param repository The repository used to observe notifications.
 * @param recipientNameRepository The repository used to retrieve recipient names.
 * @param logRepository The repository used to observe the admin's notification log, or null.
 * @param preferences The entrant's notification preference. It decides whether device notifications
 * are shown (US 01.10.01); it never affects what is stored or listed.
 */
class NotificationsController(
    private val model: NotificationsModel,
    private val repository: NotificationRepository,
    private val recipientNameRepository: RecipientNameRepository,
    private val logRepository: NotificationLogRepository? = null,
    private val preferences: NotificationPreferenceModel = NotificationPreferenceModel()
) {
    private var stopListening: (() -> Unit)? = null
    private var stopPopupListening: (() -> Unit)? = null
    private var observationVersion = 0
    private var observedUserId: String? = null
    private var observedRole: String? = null

    /**
     * Starts showing a user's notifications, replacing any earlier listener.
     *
     * Owners see sent history, entrants see their received inbox, and admins see every
     * notification in the app.
     *
     * @param userId The user's Firebase user ID.
     * @param role The user's role.
     */
    fun startObserving(userId: String, role: String) {
        stopObserving()
        val version = observationVersion
        observedUserId = userId
        observedRole = role
        model.reset()

        val log = logRepository
        if (role == "admin" && log != null) {
            model.showLoading()
            stopListening = log.observeAll(
                onUpdate = { records ->
                    if (version == observationVersion) model.showSentNotifications(groupNotificationLog(records))
                },
                onError = {
                    if (version == observationVersion) model.showError("Could not load the notification log.")
                }
            )
            return
        }

        if (role != "owner" && role != "entrant") {
            model.showSentNotifications(emptyList())
            return
        }

        model.showLoading()
        stopListening = if (role == "entrant") repository.observeReceived(
            recipientId = userId,
            onUpdate = { records ->
                if (version == observationVersion) model.showReceivedNotifications(records)
            },
            onError = { error ->
                if (version == observationVersion) model.showError(error.message ?: "Could not load notifications.")
            }
        ) else repository.observeSent(
            senderId = userId,
            onUpdate = { records ->
                if (version == observationVersion) model.showSentNotifications(groupSentNotifications(records))
            },
            onError = { error ->
                if (version == observationVersion) model.showError(error.message ?: "Could not load notifications.")
            }
        )
    }

    /**
     * Stops listening for notification updates, such as when the screen closes.
     */
    fun stopObserving() {
        observationVersion++
        observedUserId = null
        observedRole = null
        stopListening?.invoke()
        stopListening = null
        model.reset()
    }

    /**
     * This function enables device notification whenever a new notification arrives for the specified user.
     *
     * Separate from [startObserving], so it works for every role and keeps running while the
     * notifications screen is closed.
     *
     * When the user has opted out of device notifications (US 01.10.01) nothing is shown, but the
     * notification records are still stored and listed on the notifications screen. Nothing is shown
     * either until the saved preference has loaded, so an opt-out is never missed during startup.
     *
     * @param userId The user's Firebase user ID.
     * @param show Shows a device notification with the given title and text.
     */
    fun startDeviceNotifications(userId: String, show: (title: String, body: String) -> Unit) {
        stopDeviceNotifications()
        val startedAt = System.currentTimeMillis()
        var seenIds: Set<String>? = null

        stopPopupListening = repository.observeReceived(
            recipientId = userId,
            onUpdate = { records ->
                val seen = seenIds
                // The first update is the existing inbox, so it never pops up.
                // Opting out only hides the device pop-up. seenIds below is still updated, so turning
                // notifications back on never shows old records.
                if (seen != null && preferences.canShowDeviceNotifications) {
                    records
                        .filter { it.id !in seen && !it.isRead }
                        // Ignores anything older than this session.
                        // the following .filter implementation is designed with the help of Anthropic, Claude: "How to I stop past notifications from popping up in Kotlin?", 2026-11-18
                        // 60_000 = 60 seconds
                        .filter { (it.createdAt?.toDate()?.time ?: 0L) >= startedAt - 60_000 }
                        .forEach { show(it.title, it.content) }
                }
                seenIds = records.map { it.id }.toSet()
            },
            onError = { }
        )
    }

    // stops device notification
    fun stopDeviceNotifications() {
        stopPopupListening?.invoke()
        stopPopupListening = null
    }

    /** Opens only a received record belonging to the active entrant. */
    suspend fun onReceivedNotificationSelected(notification: Notification) {
        if (observedRole != "entrant" || notification.recipientId != observedUserId) return
        val record = model.receivedNotifications.firstOrNull { it.id == notification.id } ?: return
        model.selectReceivedNotification(record)
        markSelectedAsRead()
    }

    suspend fun markSelectedAsRead() {
        val notification = model.selectedReceivedNotification ?: return
        val userId = observedUserId ?: return
        if (observedRole != "entrant" || notification.recipientId != userId ||
            notification.isRead || model.isMarkingRead) return
        val version = observationVersion
        model.showMarkingRead()
        try {
            repository.markAsRead(notification.id, userId)
            if (version == observationVersion) model.finishMarkingRead(notification.id)
        } catch (error: CancellationException) {
            if (version == observationVersion) model.finishMarkingRead(notification.id, "Read status was not confirmed. Please retry.")
            throw error
        } catch (error: Exception) {
            if (version == observationVersion) model.finishMarkingRead(notification.id, "Could not mark this notification as read.")
        }
    }

    /**
     * Opens a sent notification's details and loads its recipient names.
     *
     * @param notification The notification selected by the owner.
     */
    suspend fun onNotificationSelected(notification: SentNotification) {
        model.selectNotification(notification)

        try {
            val names = notification.recipientIds.map { id ->
                recipientNameRepository.getRecipientName(id) ?: "Unknown recipient"
            }

            // The owner may have gone back while the names were loading.
            if (model.selectedNotification == notification) {
                model.showRecipientNames(names)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (model.selectedNotification == notification) {
                model.showRecipientsError(e.message ?: "Could not load recipients.")
            }
        }
    }

    /**
     * Returns from a notification's details to the list.
     */
    fun onBackToList() = model.clearSelection()
}