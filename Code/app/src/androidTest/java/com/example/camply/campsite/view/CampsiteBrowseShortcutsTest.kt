package com.example.camply.campsite.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.campsite.controller.CampsiteBrowseController
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteBrowseModel
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.shared.navigation.controller.NavigationController
import com.example.camply.shared.navigation.model.NavigationModel
import com.example.camply.shared.navigation.model.Screen
import com.example.camply.ui.theme.CamplyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Intent tests for US 03.11.01. An admin who ticks Entrant has no Lotteries or Reservations tab,
 * so the Browse screen shows shortcut cards that open those entrant screens. A regular entrant's
 * Browse screen is unchanged.
 */
@RunWith(AndroidJUnit4::class)
class CampsiteBrowseShortcutsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun browseView(): CampsiteBrowseView {
        val model = CampsiteBrowseModel()
        return CampsiteBrowseView(model, CampsiteBrowseController(model, EmptyCampsiteRepository()))
    }

    @Test
    fun regularEntrantBrowse_hasNoShortcutCards() {
        val view = browseView()
        composeRule.setContent { CamplyTheme { view.Display(onCampsiteClick = {}) } }

        composeRule.onNodeWithText("Explore campsites").assertIsDisplayed()
        composeRule.onNodeWithText("View your lotteries").assertDoesNotExist()
        composeRule.onNodeWithText("View your reservations").assertDoesNotExist()
    }

    @Test
    fun adminEntrantBrowse_showsLotteriesAndReservationsCards() {
        val view = browseView()
        composeRule.setContent {
            CamplyTheme {
                view.Display(onCampsiteClick = {}, onOpenLotteries = {}, onOpenReservations = {})
            }
        }

        composeRule.onNodeWithText("Lotteries").assertIsDisplayed()
        composeRule.onNodeWithText("View your lotteries").assertIsDisplayed()
        composeRule.onNodeWithText("Reservations").assertIsDisplayed()
        composeRule.onNodeWithText("View your reservations").assertIsDisplayed()
        composeRule.onNodeWithText("Explore campsites").assertIsDisplayed()
    }

    @Test
    fun lotteriesCard_opensTheEntrantLotteriesScreen() {
        val navigation = NavigationModel()
        val navigationController = NavigationController(navigation)
        val view = browseView()
        composeRule.setContent {
            CamplyTheme {
                view.Display(
                    onCampsiteClick = {},
                    onOpenLotteries = { navigationController.navigateTo(Screen.LOTTERIES) },
                    onOpenReservations = { navigationController.navigateTo(Screen.RESERVATIONS) }
                )
            }
        }

        composeRule.onNodeWithText("Lotteries").performClick()
        composeRule.runOnIdle { assertEquals(Screen.LOTTERIES, navigation.getCurrentScreen()) }
    }

    @Test
    fun reservationsCard_opensTheEntrantReservationsScreen() {
        val navigation = NavigationModel()
        val navigationController = NavigationController(navigation)
        val view = browseView()
        composeRule.setContent {
            CamplyTheme {
                view.Display(
                    onCampsiteClick = {},
                    onOpenLotteries = { navigationController.navigateTo(Screen.LOTTERIES) },
                    onOpenReservations = { navigationController.navigateTo(Screen.RESERVATIONS) }
                )
            }
        }

        composeRule.onNodeWithText("Reservations").performClick()
        composeRule.runOnIdle { assertEquals(Screen.RESERVATIONS, navigation.getCurrentScreen()) }
    }

    @Test
    fun shortcutCardWithoutCallback_isHidden() {
        val view = browseView()
        composeRule.setContent {
            CamplyTheme { view.EntrantShortcuts(onOpenLotteries = {}, onOpenReservations = null) }
        }

        composeRule.onNodeWithText("Lotteries").assertIsDisplayed()
        composeRule.onNodeWithText("Reservations").assertDoesNotExist()
    }

    /** Returns no campsites, so the screen loads without Firebase. */
    private class EmptyCampsiteRepository : CampsiteRepository {
        override suspend fun getCampsites(): List<Campsite> = emptyList()
        override suspend fun getCampsite(id: String): Campsite? = null
        override suspend fun getCampsitesByOwner(ownerId: String): List<Campsite> = emptyList()
        override suspend fun saveCampsite(
            campsite: Campsite,
            photosToSave: Map<String, PreparedCampsiteImages>,
            photosToRemove: List<String>
        ): String = campsite.id
        override suspend fun getCampsitePreview(campsiteId: String, photoId: String): ByteArray? = null
        override suspend fun getCampsitePhoto(campsiteId: String, photoId: String): ByteArray? = null
        override suspend fun deleteCampsite(id: String) = Unit
    }
}
