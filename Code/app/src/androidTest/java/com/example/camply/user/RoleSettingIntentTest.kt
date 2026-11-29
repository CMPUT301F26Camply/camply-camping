package com.example.camply.user

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.ui.theme.CamplyTheme
import com.example.camply.user.controller.UserController
import com.example.camply.user.model.EntrantUser
import com.example.camply.user.model.Profile
import com.example.camply.user.model.UserModel
import com.example.camply.user.view.RoleSettingsView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Intent test for US 03.11.01. Only admin profiles can choose extra roles, so other users must
 * not see the Roles card. The admin flow itself needs a signed-in Firebase admin; it is covered
 * at model level by AdminUserRolesTest and checked manually in the demo.
 */
@RunWith(AndroidJUnit4::class)
class RoleSettingsIntentTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun entrantDoesNotSeeTheRolesCard() {
        val entrant = EntrantUser("e1", Profile("Ed", "ed@example.com", "7805550100"))
        composeRule.setContent {
            CamplyTheme { RoleSettingsView().Display(entrant, UserController(UserModel())) }
        }
        composeRule.onNodeWithText("Also use Camply as").assertDoesNotExist()
    }
}