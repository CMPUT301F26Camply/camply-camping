package com.example.camply.user

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.shared.navigation.controller.NavigationController
import com.example.camply.shared.navigation.model.NavigationModel
import com.example.camply.shared.navigation.model.Screen
import com.example.camply.shared.navigation.view.CamplyBottomNavBar
import com.example.camply.ui.theme.CamplyTheme
import com.example.camply.user.controller.UserController
import com.example.camply.user.model.EntrantUser
import com.example.camply.user.model.Profile
import com.example.camply.user.model.UserModel
import com.example.camply.user.view.RoleSettingsView
import com.example.camply.user.view.RoleSettingsView.Companion.roleCheckboxTag
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Intent tests for US 03.11.01. An admin ticks the entrant and/or owner role on the Roles card,
 * and each ticked role adds its screen to the navbar (entrant -> Browse, owner -> Campsites).
 *
 * The card is driven through RoleSettingsView.Content with in-memory roles, so no signed-in
 * Firebase admin is needed. Saving the roles to Firestore is covered by UserModel and checked
 * manually in the demo.
 */
@RunWith(AndroidJUnit4::class)
class RoleSettingsIntentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val view = RoleSettingsView()

    /**
     * Shows the Roles card and the navbar for an admin whose roles change as boxes are ticked.
     */
    private fun showAdminWithNavBar(initialRoles: List<String> = listOf("admin")): NavigationModel {
        val navigation = NavigationModel()
        val bar = CamplyBottomNavBar(navigation, NavigationController(navigation))
        composeRule.setContent {
            var roles by remember { mutableStateOf(initialRoles) }
            CamplyTheme {
                Column {
                    view.Content(
                        heldRoles = roles,
                        isSaving = false,
                        error = null,
                        onRoleChecked = { role, checked ->
                            roles = if (checked) roles + role else roles - role
                        }
                    )
                    bar.Display(roles)
                }
            }
        }
        return navigation
    }

    @Test
    fun entrantDoesNotSeeTheRolesCard() {
        val entrant = EntrantUser("e1", Profile("Ed", "ed@example.com", "7805550100"))
        composeRule.setContent {
            CamplyTheme { view.Display(entrant, UserController(UserModel())) }
        }
        composeRule.onNodeWithText("Also use Camply as").assertDoesNotExist()
    }

    @Test
    fun adminSeesUncheckedRoleCheckboxesAndNoRoleSwitcher() {
        showAdminWithNavBar()
        composeRule.onNodeWithText("Also use Camply as").assertIsDisplayed()
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).assertIsOff()
        composeRule.onNodeWithTag(roleCheckboxTag("owner")).assertIsOff()
        composeRule.onNodeWithText("Use Camply as").assertDoesNotExist()
        composeRule.onNodeWithText("Browse").assertDoesNotExist()
        composeRule.onNodeWithText("Campsites").assertDoesNotExist()
    }

    @Test
    fun tickingEntrantAddsBrowseToTheNavBar() {
        showAdminWithNavBar()
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).performClick()
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).assertIsOn()
        composeRule.onNodeWithText("Browse").assertIsDisplayed()
        composeRule.onNodeWithText("Campsites").assertDoesNotExist()
        composeRule.onNodeWithText("Panel").assertIsDisplayed()
    }

    @Test
    fun tickingOwnerAddsCampsitesToTheNavBar() {
        showAdminWithNavBar()
        composeRule.onNodeWithText("Campsite owner").performClick()
        composeRule.onNodeWithTag(roleCheckboxTag("owner")).assertIsOn()
        composeRule.onNodeWithText("Campsites").assertIsDisplayed()
        composeRule.onNodeWithText("Browse").assertDoesNotExist()
    }

    @Test
    fun tickingBothRolesShowsBrowseAndCampsitesTogether() {
        val navigation = showAdminWithNavBar()
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).performClick()
        composeRule.onNodeWithTag(roleCheckboxTag("owner")).performClick()
        composeRule.onNodeWithText("Browse").assertIsDisplayed()
        composeRule.onNodeWithText("Campsites").assertIsDisplayed()
        composeRule.onNodeWithText("Panel").assertIsDisplayed()

        composeRule.onNodeWithText("Browse").performClick()
        composeRule.runOnIdle { assertEquals(Screen.BROWSE, navigation.getCurrentScreen()) }
        composeRule.onNodeWithText("Campsites").performClick()
        composeRule.runOnIdle { assertEquals(Screen.CAMPSITE_LIST, navigation.getCurrentScreen()) }
    }

    @Test
    fun untickingARoleRemovesOnlyItsScreen() {
        showAdminWithNavBar(listOf("admin", "entrant", "owner"))
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).assertIsOn()
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).performClick()
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).assertIsOff()
        composeRule.onNodeWithText("Browse").assertDoesNotExist()
        composeRule.onNodeWithText("Campsites").assertIsDisplayed()
    }

    @Test
    fun checkboxesAreDisabledWhileSavingAndErrorsAreShown() {
        composeRule.setContent {
            CamplyTheme {
                view.Content(
                    heldRoles = listOf("admin"),
                    isSaving = true,
                    error = "Could not update your roles. Please try again.",
                    onRoleChecked = { _, _ -> }
                )
            }
        }
        composeRule.onNodeWithTag(roleCheckboxTag("entrant")).assertIsNotEnabled()
        composeRule.onNodeWithTag(roleCheckboxTag("owner")).assertIsNotEnabled()
        composeRule.onNodeWithText("Could not update your roles. Please try again.").assertIsDisplayed()
    }
}
