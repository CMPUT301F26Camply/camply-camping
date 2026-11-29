package com.example.camply.notification.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// NotificationPreferenceRepository.kt - Where the device notification preference is stored (US 01.10.01).
// Controllers depend on the interface, not on Firebase, so tests can use a fake.
// Outstanding issues: none.

/**
 * Defines storage for a user's device notification preference.
 */
interface NotificationPreferenceRepository {
    /**
     * Reads whether device notifications are enabled.
     *
     * @param userId The user's Firebase user ID.
     * @return False if the user opted out, otherwise true (the default).
     */
    suspend fun isDeviceNotificationsEnabled(userId: String): Boolean

    /**
     * Saves whether device notifications are enabled, so the choice persists after reopening the app.
     *
     * @param userId The user's Firebase user ID.
     * @param enabled True to show device notifications, false to opt out.
     */
    suspend fun setDeviceNotificationsEnabled(userId: String, enabled: Boolean)
}

/**
 * Stores the preference in the "deviceNotificationsEnabled" field of the user's Firestore document.
 *
 * @param db The Firestore instance to use.
 */
class FirestoreNotificationPreferenceRepository(
    db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : NotificationPreferenceRepository {
    private val users = db.collection("users")

    override suspend fun isDeviceNotificationsEnabled(userId: String): Boolean {
        requireDocumentId(userId)
        return users.document(userId).get().await().getBoolean(FIELD) ?: true
    }

    override suspend fun setDeviceNotificationsEnabled(userId: String, enabled: Boolean) {
        requireDocumentId(userId)
        users.document(userId).update(FIELD, enabled).await()
    }

    private fun requireDocumentId(id: String) =
        require(id.isNotBlank() && '/' !in id) { "Invalid user ID." }

    private companion object {
        const val FIELD = "deviceNotificationsEnabled"
    }
}