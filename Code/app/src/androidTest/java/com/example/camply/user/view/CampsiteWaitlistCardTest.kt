package com.example.camply.user.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.ui.theme.CamplyTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Intent tests for US 03.11.01. An admin who is also a campsite owner has no Waitlist tab, so the
 * Campsites screen shows a Waitlists card next to Reservations and Lotteries. Regular owners keep
 * their Waitlist tab and see no extra card.
 */
@RunWith(AndroidJUnit4::class)
class CampsiteListWaitlistCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun showCampsites(viewWaitlist: (() -> Unit)?) {
        composeRule.setContent {
            CamplyTheme {
                CampsiteListView().Display(
                    ownerName = "Ada",
                    campsites = emptyList(),
                    addCampsite = {}, editCampsite = {}, viewCampsite = {}, lotteryRegistration = {},
                    reservationList = {}, viewOrCreateLottery = {},
                    loadPhotoPreview = { _, _ -> null },
                    viewWaitlist = viewWaitlist
                )
            }
        }
    }

    @Test
    fun regularOwner_hasNoWaitlistCard() {
        showCampsites(viewWaitlist = null)
        composeRule.onNodeWithText("Reservations").assertIsDisplayed()
        composeRule.onNodeWithText("Waitlists").assertDoesNotExist()
    }

    @Test
    fun adminOwner_waitlistCardOpensWaitlists() {
        var opened = false
        showCampsites(viewWaitlist = { opened = true })

        composeRule.onNodeWithText("Waitlists").assertIsDisplayed()
        composeRule.onNodeWithText("Waitlists").performClick()
        composeRule.runOnIdle { assertTrue(opened) }
    }
}
