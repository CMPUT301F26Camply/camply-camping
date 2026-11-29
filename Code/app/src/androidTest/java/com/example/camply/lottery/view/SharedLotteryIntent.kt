package com.example.camply.lottery

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.SharedLotteryController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.lottery.model.SharedLotteryModel
import com.example.camply.lottery.repository.LotteryRepository
import com.example.camply.lottery.view.SharedLotteryView
import com.example.camply.ui.theme.CamplyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Intent tests for US 02.04.08: owners add their own campsites to a shared lottery. */
@RunWith(AndroidJUnit4::class)
class SharedLotteryIntentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeLotteries(val shared: List<Lottery>) : LotteryRepository {
        val added = mutableListOf<Triple<String, String, String>>()
        override suspend fun getLotteries() = shared
        override suspend fun getLottery(id: String): Lottery? = shared.firstOrNull { it.id == id }
        override suspend fun create(lottery: Lottery) = "new"
        override suspend fun getJoinedLotteries(entrantId: String) = emptyList<Lottery>()
        override suspend fun getSharedLotteries() = shared
        override suspend fun addCampsite(lotteryId: String, ownerId: String, campsiteId: String) {
            added += Triple(lotteryId, ownerId, campsiteId)
        }
    }

    private class FakeCampsites(val campsites: List<Campsite>) : CampsiteRepository {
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

    private val campsites = listOf(
        Campsite(id = "c1", name = "Pine Ridge", ownerId = "o1"),
        Campsite(id = "c2", name = "Lakeview", ownerId = "o2")
    )
    private val lottery = Lottery(
        id = "l1", ownerId = "o1", campsiteIds = listOf("c1"), participantOwnerIds = listOf("o1"),
        registrationStart = "2027-04-01", registrationEnd = "2027-04-08",
        lotteryStart = "2027-05-01", lotteryEnd = "2027-05-03",
        status = LotteryStatus.OPEN, shared = true
    )

    private fun show(lotteries: FakeLotteries, ownerId: String) {
        val model = SharedLotteryModel()
        val view = SharedLotteryView(model, SharedLotteryController(model, lotteries, FakeCampsites(campsites)))
        composeRule.setContent { CamplyTheme { view.Display(ownerId, onBack = {}) } }
    }

    private fun waitForText(text: String) = composeRule.waitUntil(5_000) {
        composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun ownerSeesTheSharedLotteryAndCanAddTheirCampsite() {
        val lotteries = FakeLotteries(listOf(lottery))
        show(lotteries, "o2")
        waitForText("Pine Ridge")

        composeRule.onNodeWithText("Stay: 2027-05-01 to 2027-05-03").assertIsDisplayed()
        composeRule.onNodeWithText("Add Lakeview").performClick()
        waitForText("was added to the shared lottery")

        assertEquals(listOf(Triple("l1", "o2", "c2")), lotteries.added)
    }

    @Test
    fun ownerCannotAddAnotherOwnersCampsite() {
        show(FakeLotteries(listOf(lottery)), "o2")
        waitForText("Pine Ridge")
        composeRule.onAllNodesWithText("Add Pine Ridge").assertCountEquals(0)
    }

    @Test
    fun emptyStateIsShownWhenNoLotteryIsShared() {
        show(FakeLotteries(emptyList()), "o2")
        waitForText("No shared lotteries are open")
    }
}