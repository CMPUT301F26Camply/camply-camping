package com.example.camply.notification

import com.example.camply.notification.controller.NotificationsController
import com.example.camply.notification.model.NewNotification
import com.example.camply.notification.model.Notification
import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.notification.model.NotificationsModel
import com.example.camply.notification.model.SendResult
import com.example.camply.notification.repository.NotificationRepository
import com.example.camply.notification.repository.RecipientNameRepository
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests that device pop-ups wait for the saved preference and respect an opt-out (US 01.10.01). */
class DeviceNotificationGateTest {

    private class FakeNotifications : NotificationRepository {
        var push: (List<Notification>) -> Unit = {}
        override suspend fun createIfAbsent(id: String, notification: NewNotification) = SendResult.CREATED
        override fun observeReceived(
            recipientId: String,
            onUpdate: (List<Notification>) -> Unit,
            onError: (Exception) -> Unit
        ): () -> Unit {
            push = onUpdate
            return {}
        }
        override fun observeSent(
            senderId: String,
            onUpdate: (List<Notification>) -> Unit,
            onError: (Exception) -> Unit
        ): () -> Unit = {}
        override suspend fun markAsRead(notificationId: String, recipientId: String) {}
    }

    private val names = object : RecipientNameRepository {
        override suspend fun getRecipientName(userId: String): String? = null
    }

    private fun record(id: String) =
        Notification(id = id, recipientId = "u1", title = "title$id", content = "body", createdAt = Timestamp.now())

    @Test
    fun popUpWaitsForThePreference_andStopsWhenOptedOut() {
        val repository = FakeNotifications()
        val preferences = NotificationPreferenceModel()
        val shown = mutableListOf<String>()
        val controller = NotificationsController(
            NotificationsModel(), repository, names, null, preferences
        )

        controller.startDeviceNotifications("u1") { title, _ -> shown += title }
        repository.push(emptyList())

        // The preference has not loaded yet, so a new notification is not shown.
        repository.push(listOf(record("1")))
        assertEquals(emptyList<String>(), shown)

        // Once it has loaded (enabled), later notifications are shown. Old ones are not repeated.
        preferences.showPreference(true)
        repository.push(listOf(record("1"), record("2")))
        assertEquals(listOf("title2"), shown)

        // After opting out, new notifications are no longer shown.
        preferences.showPreference(false)
        repository.push(listOf(record("1"), record("2"), record("3")))
        assertEquals(listOf("title2"), shown)
    }
}