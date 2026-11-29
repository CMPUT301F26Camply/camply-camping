package com.example.camply.user.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.camply.shared.view.CardLabel
import com.example.camply.shared.view.ErrorMessage
import com.example.camply.shared.view.OrangeCard
import com.example.camply.user.controller.UserController
import com.example.camply.user.model.AdminUser
import com.example.camply.user.model.User

// RoleSettingView.kt - Roles card on the profile screen (US 03.11.01). An admin ticks the extra
// roles they hold; every ticked role adds its screen to the navbar (entrant -> Browse,
// owner -> Campsites), so several roles are used at once with no switching. Outstanding issues: none.

/**
 * Lets an admin profile also be an entrant and/or campsite owner at the same time.
 *
 * Only admin profiles see this card. The admin role itself is always held and cannot be unticked.
 */
class RoleSettingsView {

    /**
     * Displays a checkbox for each role an admin can hold in addition to the admin role.
     *
     * @param user The signed-in user.
     * @param userController The controller handling role changes.
     */
    @Composable
    fun Display(user: User, userController: UserController) {
        if (user !is AdminUser) return

        Content(
            heldRoles = userController.getAvailableRoles(),
            isSaving = userController.isSavingRoles(),
            error = userController.getRoleError(),
            onRoleChecked = userController::setAdditionalRole
        )
    }

    /**
     * Displays the role checkboxes from plain state, so the card can be shown without Firebase.
     *
     * @param heldRoles Every role the admin holds.
     * @param isSaving Whether a role change is being saved; the checkboxes are disabled meanwhile.
     * @param error The error from the last role change, or null.
     * @param onRoleChecked Called with a role and whether it was ticked or unticked.
     */
    @Composable
    fun Content(
        heldRoles: List<String>,
        isSaving: Boolean,
        error: String?,
        onRoleChecked: (role: String, checked: Boolean) -> Unit
    ) {
        OrangeCard {
            CardLabel("Roles")
            Spacer(Modifier.height(6.dp))
            Text(
                "Also use Camply as",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "Each role you tick adds its screen to your navigation bar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AdminUser.GRANTABLE_ROLES.forEach { role ->
                val checked = role in heldRoles
                // The whole row toggles the role, so the label is part of the touch target.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = checked,
                            enabled = !isSaving,
                            role = Role.Checkbox,
                            onValueChange = { onRoleChecked(role, it) }
                        )
                        .padding(vertical = 4.dp)
                        .testTag(roleCheckboxTag(role)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = checked, onCheckedChange = null, enabled = !isSaving)
                    Text(
                        roleLabel(role),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            error?.let {
                Spacer(Modifier.height(8.dp))
                ErrorMessage(it)
            }
        }
    }

    companion object {
        /**
         * Returns the display name of [role], shared by the Roles card and the role tabs.
         *
         * @param role a role such as "admin", "entrant" or "owner"
         * @return the name shown to the user, such as "Campsite owner"
         */
        fun roleLabel(role: String): String =
            if (role == "owner") "Campsite owner" else role.replaceFirstChar { it.uppercase() }

        /**
         * Returns the test tag of the checkbox row for [role].
         *
         * @param role the entrant or owner role
         * @return the tag used by UI tests to find that row
         */
        fun roleCheckboxTag(role: String): String = "roleCheckbox_$role"
    }
}
