package com.example.camply.notification.controller

import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.notification.repository.NotificationPreferenceRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Loads and changes the user's device notification preference (US 01.10.01).
 *
 * The preference is saved first and the model only changes once the save succeeds, so the screen
 * and the stored value never disagree.
 *
 * @param model The model storing the preference.
 * @param repository The repository the preference is stored in.
 */
class NotificationPreferenceController(
    private val model: NotificationPreferenceModel,
    private val repository: NotificationPreferenceRepository
) {

    /**
     * Loads the saved preference, for example when the app opens.
     *
     * @param userId The user's Firebase user ID.
     */
    suspend fun loadPreference(userId: String) {
        try {
            model.showPreference(repository.isDeviceNotificationsEnabled(userId))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showError(e.message ?: "Could not load your notification setting.")
        }
    }

    /**
     * Saves the entrant's choice to show or hide device notifications.
     *
     * @param userId The user's Firebase user ID.
     * @param enabled True to show device notifications, false to opt out.
     */
    suspend fun onDeviceNotificationsToggled(userId: String, enabled: Boolean) {
        if (model.isSaving) return
        model.showSaving()
        try {
            repository.setDeviceNotificationsEnabled(userId, enabled)
            model.showPreference(enabled)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showError("Could not save your notification setting. Please try again.")
        }
    }
}