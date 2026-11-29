package com.example.camply.user.view

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.ui.theme.CamplyTheme
import com.example.camply.user.model.RoleViewSelection
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Intent tests for US 03.11.01. An admin who is also an entrant and/or owner switches the Inbox and
 * Notifications screens between their roles with tabs; single-role users see no tabs.
 */
@RunWith(AndroidJUnit4::class)
class RoleTabsViewTest {

    @get:Rule
    val composeRule = createComposeRule()

    /** Shows the tabs over a stand-in screen that names the role it is showing. */
    private fun showTabs(roles: List<String>, default: String) {
        composeRule.setContent {
            var picked by remember { mutableStateOf<String?>(null) }
            val shown = RoleViewSelection.resolve(picked, roles, default)
            CamplyTheme {
                RoleTabsView().Display(roles, shown, { picked = it }) {
                    Text("Showing $shown")
                }
            }
        }
    }

    @Test
    fun singleRoleUser_seesNoTabs() {
        showTabs(listOf("entrant"), "entrant")
        composeRule.onNodeWithText("Showing entrant").assertIsDisplayed()
        composeRule.onNodeWithText("Entrant").assertDoesNotExist()
    }

    @Test
    fun adminWithBothRoles_seesATabPerRole() {
        showTabs(listOf("admin", "entrant", "owner"), "admin")
        composeRule.onNodeWithText("Admin").assertIsDisplayed()
        composeRule.onNodeWithText("Entrant").assertIsDisplayed()
        composeRule.onNodeWithText("Campsite owner").assertIsDisplayed()
        composeRule.onNodeWithText("Showing admin").assertIsDisplayed()
    }

    @Test
    fun tappingATab_showsThatRolesScreen() {
        showTabs(listOf("admin", "entrant", "owner"), "admin")
        composeRule.onNodeWithText("Entrant").performClick()
        composeRule.onNodeWithText("Showing entrant").assertIsDisplayed()
        composeRule.onNodeWithText("Campsite owner").performClick()
        composeRule.onNodeWithText("Showing owner").assertIsDisplayed()
        composeRule.onNodeWithText("Admin").performClick()
        composeRule.onNodeWithText("Showing admin").assertIsDisplayed()
    }

    @Test
    fun adminOwner_seesOnlyTheirTwoTabs() {
        showTabs(listOf("admin", "owner"), "admin")
        composeRule.onNodeWithText("Campsite owner").assertIsDisplayed()
        composeRule.onNodeWithText("Entrant").assertDoesNotExist()
    }
}
