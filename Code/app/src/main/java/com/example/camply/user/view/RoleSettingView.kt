package com.example.camply.user.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.camply.shared.view.CamplySelectionButton
import com.example.camply.shared.view.CardLabel
import com.example.camply.shared.view.ErrorMessage
import com.example.camply.shared.view.OrangeCard
import com.example.camply.user.controller.UserController
import com.example.camply.user.model.AdminUser
import com.example.camply.user.model.User

// RoleSettingsView.kt - Roles card on the profile screen (US 03.11.01). Outstanding issues: none.

/**
 * Lets an admin profile also act as an entrant and/or campsite owner, and switch between its roles.
 *
 * Only admin profiles see this card. It stays on the Profile screen, which every role's navigation
 * bar contains, so an admin can always switch back to the admin role.
 */
class RoleSettingsView {

    /**
     * Displays the role switcher and the switches that grant or remove additional roles.
     *
     * @param user The signed-in user.
     * @param userController The controller handling role changes.
     */
    @Composable
    fun Display(user: User, userController: UserController) {
        if (user !is AdminUser) return

        val availableRoles = userController.getAvailableRoles()
        val activeRole = userController.getActiveRole()
        val isSaving = userController.isSavingRoles()
        val error = userController.getRoleError()

        OrangeCard {
            CardLabel("Roles")
            Spacer(Modifier.height(6.dp))

            if (availableRoles.size > 1) {
                Text(
                    "Use Camply as",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableRoles.forEach { role ->
                        CamplySelectionButton(
                            text = roleLabel(role),
                            selected = role == activeRole,
                            onClick = { userController.switchRole(role) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            Text(
                "Also use Camply as",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            AdminUser.GRANTABLE_ROLES.forEach { role ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        roleLabel(role),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = role in availableRoles,
                        onCheckedChange = { userController.setAdditionalRole(role, it) },
                        enabled = !isSaving
                    )
                }
            }

            error?.let {
                Spacer(Modifier.height(8.dp))
                ErrorMessage(it)
            }
        }
    }

    private fun roleLabel(role: String): String =
        if (role == "owner") "Campsite owner" else role.replaceFirstChar { it.uppercase() }
}