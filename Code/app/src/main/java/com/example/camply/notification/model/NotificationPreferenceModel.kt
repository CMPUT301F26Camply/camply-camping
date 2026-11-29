package com.example.camply.notification.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// NotificationPreferenceModel.kt - The user's choice to show or hide device notifications (US 01.10.01).
// Lives in the notification package so NotificationsController can read it without depending on settings.
// Outstanding issues: none.

/**
 * Stores whether Camply may show device notifications, and the state of saving that choice.
 *
 * Opting out only hides the device pop-up. Notification records are still saved and listed on the
 * notifications screen, and lottery results and reservation eligibility are never affected.
 * The setting defaults to enabled, which is how Camply behaved before the setting existed.
 *
 * Until the saved choice is known ([isLoaded]) device notifications are held back, so an entrant who
 * opted out never sees a pop-up while the app is starting. If loading fails they stay held back until
 * the entrant saves a choice in Settings.
 */
class NotificationPreferenceModel {

    var deviceNotificationsEnabled: Boolean by mutableStateOf(true)
        private set

    /** True once the saved preference has been loaded or the user has saved a new one. */
    var isLoaded: Boolean by mutableStateOf(false)
        private set

    var isSaving: Boolean by mutableStateOf(false)
        private set

    var errorMessage: String? by mutableStateOf(null)
        private set

    /** Whether a device notification may be shown right now: the choice is known and not opted out. */
    val canShowDeviceNotifications: Boolean
        get() = isLoaded && deviceNotificationsEnabled

    /**
     * Stores the saved or loaded preference.
     *
     * @param enabled whether device notifications are shown
     */
    fun showPreference(enabled: Boolean) {
        deviceNotificationsEnabled = enabled
        isLoaded = true
        isSaving = false
        errorMessage = null
    }

    /** Marks a change as being saved and clears the old error. */
    fun showSaving() {
        isSaving = true
        errorMessage = null
    }

    /**
     * Keeps the last confirmed preference and shows why it could not be loaded or saved.
     *
     * @param message the error to display
     */
    fun showError(message: String) {
        isSaving = false
        errorMessage = message
    }
}