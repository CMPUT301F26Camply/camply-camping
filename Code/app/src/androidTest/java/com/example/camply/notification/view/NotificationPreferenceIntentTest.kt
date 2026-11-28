package com.example.camply.notification.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.notification.controller.NotificationPreferenceController
import com.example.camply.notification.model.NotificationPreferenceModel
import com.example.camply.notification.repository.NotificationPreferenceRepository
import com.example.camply.notification.view.NotificationPreferenceView
import com.example.camply.settings.controller.SettingsController
import com.example.camply.settings.model.SettingsModel
import com.example.camply.settings.view.SettingsView
import com.example.camply.ui.theme.CamplyTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Intent tests for US 01.10.01: an entrant can opt out of device notifications in Settings. */
@RunWith(AndroidJUnit4::class)
class NotificationPreferenceIntentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeRepository : NotificationPreferenceRepository {
        var stored = true
        override suspend fun isDeviceNotificationsEnabled(userId: String) = stored
        override suspend fun setDeviceNotificationsEnabled(userId: String, enabled: Boolean) {
            stored = enabled
        }
    }

    private val model = NotificationPreferenceModel()
    private val repository = FakeRepository()
    private val view = NotificationPreferenceView(model, NotificationPreferenceController(model, repository))

    @Test
    fun deviceNotificationsAreOnByDefault() {
        composeRule.setContent { CamplyTheme { view.Display("u1") } }
        composeRule.onNode(isToggleable()).assertIsOn()
    }

    @Test
    fun turningTheSwitchOff_savesTheChoiceAndExplainsNotificationsAreKept() {
        composeRule.setContent { CamplyTheme { view.Display("u1") } }

        composeRule.onNode(isToggleable()).performClick()
        composeRule.waitUntil(5_000) { !model.deviceNotificationsEnabled }

        assertFalse(repository.stored)
        composeRule.onNode(isToggleable()).assertIsOff()
        composeRule.onNodeWithText("still saved", substring = true).assertIsDisplayed()
    }

    @Test
    fun settingsScreenShowsTheNotificationCard() {
        val settingsModel = SettingsModel()
        composeRule.setContent {
            CamplyTheme {
                SettingsView(settingsModel, SettingsController(settingsModel))
                    .Display(onBack = {}, extraContent = { view.Display("u1") })
            }
        }
        composeRule.onNodeWithText("Device notifications").assertIsDisplayed()
        composeRule.onNodeWithText("View policy and guidelines").assertIsDisplayed()
    }
}