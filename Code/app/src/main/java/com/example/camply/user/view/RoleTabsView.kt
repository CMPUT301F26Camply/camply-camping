package com.example.camply.user.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.camply.shared.view.CamplySelectionButton
import com.example.camply.user.view.RoleSettingsView.Companion.roleLabel

// RoleTabsView.kt - Role tabs above a shared screen for a user holding several roles (US 03.11.01).
// Lets an admin who is also an entrant and/or owner open the Inbox or Notifications of each role.
// Outstanding issues: none.

/**
 * Shows one tab per role above a shared screen, such as Inbox or Notifications.
 *
 * A user with a single role sees the screen with no tabs.
 */
class RoleTabsView {

    /**
     * Displays the role tabs and, below them, the content for the selected role.
     *
     * @param roles Every role the user holds, starting with the account's own role.
     * @param selectedRole The role whose content is shown.
     * @param onSelectRole Called with the role whose tab was tapped.
     * @param content The screen for [selectedRole].
     */
    @Composable
    fun Display(
        roles: List<String>,
        selectedRole: String,
        onSelectRole: (String) -> Unit,
        content: @Composable () -> Unit
    ) {
        if (roles.size <= 1) {
            content()
            return
        }

        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roles.forEach { role ->
                    CamplySelectionButton(
                        text = roleLabel(role),
                        selected = role == selectedRole,
                        onClick = { onSelectRole(role) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Box(Modifier.weight(1f)) { content() }
        }
    }
}
