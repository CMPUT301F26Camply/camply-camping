package com.example.camply.lottery.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.UpdateLotteryController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.lottery.model.UpdateLotteryModel
import com.example.camply.lottery.repository.LotteryRepository
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class UpdateLotteryViewTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var lotteryRepo: MockLotteryRepository
    private lateinit var model: UpdateLotteryModel
    private lateinit var controller: UpdateLotteryController

    private val lottery = Lottery(
        id = "lot1",
        ownerId = "owner1",
        campsiteIds = listOf("camp1"),
        registrationStart = "2099-06-01",
        registrationEnd = "2099-06-10",
        bookingStart = "2099-06-11",
        bookingEnd = "2099-06-20",
        lotteryStart = "2099-07-01",
        lotteryEnd = "2099-07-15",
        numberOfWinners = 3,
        status = LotteryStatus.OPEN,
        waitlistCapacity = 50L,
        participantOwnerIds = listOf("owner1")
    )

    @Before
    fun setUp() {
        lotteryRepo = MockLotteryRepository()
        model = UpdateLotteryModel()
        controller = UpdateLotteryController(model, lotteryRepo, MockCampsiteRepository())
    }

    /**
     * Displays the owner's lottery list with navigation callbacks.
     *
     * @param onAdd Opens lottery creation.
     * @param onBack Returns to the previous screen.
     * @param onEdit Opens the selected lottery for editing.
     */
    private fun show(
        onAdd: () -> Unit = {},
        onBack: () -> Unit = {},
        onEdit: (Lottery) -> Unit = {}
    ) {
        val view = UpdateLotteryView(model, controller)
        composeRule.setContent {
            view.Display(
                ownerId = "owner1",
                onAddLottery = onAdd,
                onBack = onBack,
                onEditLottery = onEdit
            )
        }
        composeRule.waitForIdle()
    }

    // Checks the list screen shows its title and subtitle.
    @Test
    fun listScreen_showsHeader() {
        show()
        composeRule.onNodeWithText("My Lotteries").assertIsDisplayed()
        composeRule.onNodeWithText("View and manage your open lotteries").assertIsDisplayed()
    }

    // Checks the empty message appears when the owner has no lotteries.
    @Test
    fun listScreen_showsEmptyMessage() {
        show()
        composeRule
            .onNodeWithText("No open lotteries. Press the '+' button to create one.")
            .assertIsDisplayed()
    }

    // Checks a loaded lottery card shows its dates, winners and waitlist.
    @Test
    fun listScreen_showsLotteryCardDetails() {
        lotteryRepo.lotteries = listOf(lottery)
        show()

        composeRule.onNodeWithText("Registration: 2099-06-01 to 2099-06-10").assertIsDisplayed()
        composeRule.onNodeWithText("Booking: 2099-06-11 to 2099-06-20").assertIsDisplayed()
        composeRule.onNodeWithText("Stay: 2099-07-01 to 2099-07-15").assertIsDisplayed()
        composeRule.onNodeWithText("Winners: 3").assertIsDisplayed()
        composeRule.onNodeWithText("Waitlist: 0 / 50").assertIsDisplayed()
    }

    // Checks the "+" and Back buttons run their callbacks.
    @Test
    fun listScreen_addAndBackButtonsTriggerCallbacks() {
        var added = false
        var back = false
        show(onAdd = { added = true }, onBack = { back = true })

        composeRule.onNodeWithContentDescription("Create lottery").performClick()
        composeRule.onNodeWithText("Back").performClick()

        assertTrue(added)
        assertTrue(back)
    }
    // Checks the edit button passes the selected lottery to the callback.
    @Test
    fun listScreen_editButtonTriggersCallback() {
        lotteryRepo.lotteries = listOf(lottery)

        var selectedLottery: Lottery? = null

        show(onEdit = { selectedLottery = it })

        composeRule.onNodeWithContentDescription(
            "Edit lottery for 1 campsite(s)"
        ).performClick()

        composeRule.runOnIdle {
            assertEquals(lottery, selectedLottery)
        }
    }

    // Checks lotteries cannot be edited after registration begins.
    @Test
    fun listScreen_registrationStarted_hidesEditButton() {
        lotteryRepo.lotteries = listOf(
            lottery.copy(
                registrationStart = "2020-06-01",
                registrationEnd = "2020-06-10",
                bookingStart = "2020-06-11",
                bookingEnd = "2020-06-20",
                lotteryStart = "2020-07-01",
                lotteryEnd = "2020-07-15"
            )
        )

        show()

        composeRule.onNodeWithContentDescription(
            "Edit lottery for 1 campsite(s)"
        ).assertDoesNotExist()

        composeRule.onNodeWithText("Lottery settings locked").assertIsDisplayed()
    }
}

/** In-memory lottery repository: no Firebase, no network. */
/**
 * Supplies lotteries without accessing Firebase.
 */
private class MockLotteryRepository : LotteryRepository {
    var lotteries: List<Lottery> = emptyList()
    var error: Exception? = null
    var hang = false

    override suspend fun getLotteries(): List<Lottery> = lotteries

    override suspend fun getLottery(id: String): Lottery? =
        lotteries.find { it.id == id }

    override suspend fun create(lottery: Lottery): String {
        val id = "lot${lotteries.size + 1}"
        lotteries = lotteries + lottery.copy(id = id)
        return id
    }

    override suspend fun getJoinedLotteries(entrantId: String): List<Lottery> = emptyList()

    override suspend fun getLotteriesByOwner(ownerId: String): List<Lottery> {
        if (hang) awaitCancellation()
        error?.let { throw it }
        return lotteries
    }
}

/**
 * Supplies the owner's campsites without accessing Firebase.
 */
private class MockCampsiteRepository : CampsiteRepository {
    val owned = mutableListOf<Campsite>()

    override suspend fun getCampsites(): List<Campsite> = owned

    override suspend fun getCampsite(id: String): Campsite? = owned.find { it.id == id }

    override suspend fun getCampsitesByOwner(ownerId: String): List<Campsite> =
        owned.filter { it.ownerId == ownerId }

    override suspend fun saveCampsite(
        campsite: Campsite,
        photosToSave: Map<String, PreparedCampsiteImages>,
        photosToRemove: List<String>
    ): String = campsite.id

    override suspend fun deleteCampsite(id: String) {}

    override suspend fun getCampsitePreview(campsiteId: String, photoId: String): ByteArray? = null

    override suspend fun getCampsitePhoto(campsiteId: String, photoId: String): ByteArray? = null
}