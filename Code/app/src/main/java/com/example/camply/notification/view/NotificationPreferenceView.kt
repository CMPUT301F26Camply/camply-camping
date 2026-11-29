package com.example.camply.notification.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.camply.notification.controller.NotificationPreferenceController
import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.shared.view.CardLabel
import com.example.camply.shared.view.ErrorMessage
import com.example.camply.shared.view.OrangeCard
import kotlinx.coroutines.launch

// NotificationPreferenceView.kt - Settings card with the device notification switch (US 01.10.01).
// Plugs into SettingsView through its extraContent slot. Outstanding issues: none.

/**
 * Shows the switch that lets an entrant opt out of device notifications.
 *
 * @param model The model containing the preference.
 * @param controller The controller that saves the preference.
 */
class NotificationPreferenceView(
    private val model: NotificationPreferenceModel,
    private val controller: NotificationPreferenceController
) {

    /**
     * Displays the notification preference card.
     *
     * @param userId The user's Firebase user ID.
     */
    @Composable
    fun Display(userId: String) {
        val scope = rememberCoroutineScope()

        OrangeCard {
            CardLabel("Notifications")
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Device notifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (model.deviceNotificationsEnabled) {
                            "Camply shows a device notification when you receive a new notification."
                        } else {
                            "Camply will not show device notifications. Your notifications are still " +
                                    "saved and can be read on the Notifications screen."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = model.deviceNotificationsEnabled,
                    onCheckedChange = { scope.launch { controller.onDeviceNotificationsToggled(userId, it) } },
                    enabled = !model.isSaving
                )
            }
            model.errorMessage?.let {
                Spacer(Modifier.height(8.dp))
                ErrorMessage(it)
            }
        }
    }
}