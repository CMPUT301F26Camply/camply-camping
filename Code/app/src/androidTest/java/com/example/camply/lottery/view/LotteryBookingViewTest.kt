package com.example.camply.lottery.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.LotteryBookingController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryBookingModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Tests the campsite choice screen shown to the winner of a multiple campsite
 * lottery (US 01.04.02)
 */
class LotteryBookingViewTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val pine = Campsite(id = "c1", name = "Pine Ridge", ownerId = "o1")
    private val lake = Campsite(id = "c2", name = "Lakeview", ownerId = "o2")

    private val lottery = Lottery(
        id = "l1",
        campsiteIds = listOf("c1", "c2"),
        lotteryStart = "2027-07-01",
        lotteryEnd = "2027-07-10",
        bookingStart = "2000-01-01",
        bookingEnd = "2999-12-31"
    )

    private lateinit var model: LotteryBookingModel
    private lateinit var controller: LotteryBookingController
    private var backPressed = false

    @Before
    fun setUp() {
        model = LotteryBookingModel()
        controller = LotteryBookingController(model, FakeCampsites(listOf(pine, lake)))
        backPressed = false

        runBlocking { controller.loadBooking(lottery) }

        composeRule.setContent {
            LotteryCampsiteChoiceView(model, controller).Display(
                loadPhotoPreview = { _, _ -> null },
                onBack = { backPressed = true }
            )
        }
    }

    /** Checks that every campsite of the lottery is shown as a choice. */
    @Test
    fun showsEveryCampsiteOfTheLottery() {
        composeRule.onNodeWithText("Pine Ridge").assertIsDisplayed()
        composeRule.onNodeWithText("Lakeview").assertIsDisplayed()
    }

    /** Checks that tapping a campsite records it as the winner's choice. */
    @Test
    fun tappingCampsite_recordsChoice() {
        composeRule.onNodeWithText("Lakeview").performClick()

        assertFalse(model.isChoosingCampsite)
    }

    /** Checks that tapping a campsite carries that campsite and lottery into booking. */
    @Test
    fun tappingCampsite_carriesItIntoBooking() {
        composeRule.onNodeWithText("Lakeview").performClick()

        assertFalse(model.isChoosingCampsite)
        assertEquals("c2", model.campsite?.id)
        assertEquals("l1", model.lotteryId)
    }

    /** Checks that the tapped card is the one recorded, not just the first in the list. */
    @Test
    fun tappingOtherCampsite_carriesThatOne() {
        composeRule.onNodeWithText("Pine Ridge").performClick()

        assertEquals("c1", model.campsite?.id)
    }

    /** Checks that Back leaves the screen without choosing a campsite. */
    @Test
    fun back_leavesWithoutChoosing() {
        composeRule.onNodeWithText("Back").performClick()

        assertTrue(backPressed)
        assertTrue(model.isChoosingCampsite)
        assertNull(model.campsite)
    }
}

private class FakeCampsites(private val campsites: List<Campsite>) : CampsiteRepository {
    override suspend fun getCampsites() = campsites
    override suspend fun getCampsite(id: String) = campsites.firstOrNull { it.id == id }
    override suspend fun getCampsitesByOwner(ownerId: String) = campsites.filter { it.ownerId == ownerId }
    override suspend fun saveCampsite(
        campsite: Campsite,
        photosToSave: Map<String, PreparedCampsiteImages>,
        photosToRemove: List<String>
    ) = campsite.id
    override suspend fun getCampsitePreview(campsiteId: String, photoId: String): ByteArray? = null
    override suspend fun getCampsitePhoto(campsiteId: String, photoId: String): ByteArray? = null
    override suspend fun deleteCampsite(id: String) {}
}