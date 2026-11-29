package com.example.camply.lottery.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.LotteryBookingController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryBookingModel
import com.example.camply.lottery.view.LotteryCampsiteChoiceView
import com.example.camply.ui.theme.CamplyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Intent test for US 01.04.02: a winner chooses which campsite of the lottery to book. */
@RunWith(AndroidJUnit4::class)
class LotteryCampsiteChoiceIntentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class NoCampsites : CampsiteRepository {
        override suspend fun getCampsites() = emptyList<Campsite>()
        override suspend fun getCampsite(id: String): Campsite? = null
        override suspend fun getCampsitesByOwner(ownerId: String) = emptyList<Campsite>()
        override suspend fun saveCampsite(
            campsite: Campsite,
            photosToSave: Map<String, PreparedCampsiteImages>,
            photosToRemove: List<String>
        ) = campsite.id
        override suspend fun getCampsitePreview(campsiteId: String, photoId: String): ByteArray? = null
        override suspend fun getCampsitePhoto(campsiteId: String, photoId: String): ByteArray? = null
        override suspend fun deleteCampsite(id: String) {}
    }

    @Test
    fun winnerSeesEveryCampsiteAndChoosesOne() {
        val model = LotteryBookingModel()
        model.showCampsiteChoices(
            Lottery(id = "l1", campsiteIds = listOf("c1", "c2")),
            listOf(Campsite(id = "c1", name = "Pine Ridge"), Campsite(id = "c2", name = "Lakeview"))
        )
        val view = LotteryCampsiteChoiceView(model, LotteryBookingController(model, NoCampsites()))

        composeRule.setContent { CamplyTheme { view.Display(loadPhotoPreview = { _, _ -> null }, onBack = {}) } }

        composeRule.onNodeWithText("Pine Ridge").assertIsDisplayed()
        composeRule.onNodeWithText("Lakeview").performClick()

        assertEquals("c2", model.campsite?.id)
    }
}