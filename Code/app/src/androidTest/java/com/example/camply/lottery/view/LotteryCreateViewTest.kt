package com.example.camply.lottery.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.LotteryCreateController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryCreateModel
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.lottery.repository.LotteryRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

/**
 * Compose UI tests for lottery creation, editing and review.
 *
 * Uses the real view, model and controller with fake repositories
 * so no Firebase connection is required.
 */
class LotteryCreateViewTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var model: LotteryCreateModel
    private lateinit var controller: LotteryCreateController
    private lateinit var repository: TestLotteryRepository

    private val today = LocalDate.of(2026, 11, 29)

    private val campsite = Campsite(
        id = "site-1",
        name = "Banff Pines",
        ownerId = "owner-1"
    )

    private val partnerCampsite = Campsite(
        id = "site-2",
        name = "Lakeview",
        ownerId = "owner-2"
    )

    private val lottery = Lottery(
        id = "lottery-1",
        ownerId = "owner-1",
        campsiteIds = listOf(campsite.id),
        registrationStart = "2027-06-01",
        registrationEnd = "2027-06-10",
        bookingStart = "2027-06-11",
        bookingEnd = "2027-06-20",
        lotteryStart = "2027-07-01",
        lotteryEnd = "2027-07-15",
        numberOfWinners = 5,
        waitlistCapacity = 25L,
        participantOwnerIds = listOf("owner-1"),
        status = LotteryStatus.OPEN
    )

    /**
     * Initializes the model, controller and fake repositories.
     */
    @Before
    fun setUp() {
        repository = TestLotteryRepository()
        model = LotteryCreateModel()
        controller = LotteryCreateController(
            model,
            repository,
            TestCampsiteRepository(listOf(campsite, partnerCampsite))
        ) { today }
    }

    /**
     * Checks that an incomplete lottery cannot proceed to review.
     */
    @Test
    fun review_invalidForm_displaysErrors() {
        controller.startCreation()
        show()

        openReview()

        compose.onNodeWithText("Select at least one campsite.")
            .performScrollTo()
            .assertIsDisplayed()

        compose.onNodeWithTag("lottery_save_button").assertDoesNotExist()

        compose.runOnIdle {
            assertTrue(repository.created.isEmpty())
        }
    }

    /**
     * Checks that a valid lottery displays its proposed settings
     * without saving it before confirmation.
     */
    @Test
    fun review_validForm_displaysSummaryWithoutSaving() {
        fillValidForm()
        show()

        openReview()

        compose.onNodeWithText("Review lottery").assertIsDisplayed()
        compose.onNodeWithText(campsite.name).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("25 entrants").performScrollTo().assertIsDisplayed()

        compose.runOnIdle {
            assertTrue(repository.created.isEmpty())
            assertTrue(repository.updated.isEmpty())
        }
    }

    /**
     * Checks that returning from the review preserves the form values.
     */
    @Test
    fun review_backToForm_preservesSettings() {
        fillValidForm()
        show()

        openReview()

        compose.onNodeWithText("Back to form").performClick()

        compose.onNodeWithTag("lottery_winner_count")
            .performScrollTo()
            .assertIsDisplayed()

        compose.runOnIdle {
            assertEquals("5", model.winnerCount)
            assertEquals("25", model.waitlistCapacity)
            assertEquals(listOf(campsite.id), model.selectedCampsiteIds.toList())
            assertEquals(lottery.registrationStart, model.registrationStart)
            assertTrue(repository.created.isEmpty())
        }
    }

    /**
     * Checks that confirming a reviewed lottery creates it
     * with the selected settings.
     */
    @Test
    fun confirmReview_createsLottery() {
        fillValidForm()
        show()

        openReview()

        compose.onNodeWithTag("lottery_save_button").performClick()
        compose.onNodeWithText("Lottery created.").assertIsDisplayed()

        compose.runOnIdle {
            val created = repository.created.single()

            assertEquals(listOf(campsite.id), created.campsiteIds)
            assertEquals(5, created.numberOfWinners)
            assertEquals(25L, created.waitlistCapacity)
            assertEquals(lottery.lotteryStart, created.lotteryStart)
            assertEquals(lottery.lotteryEnd, created.lotteryEnd)
            assertTrue(repository.updated.isEmpty())
        }
    }

    /**
     * Checks that editing an existing lottery updates its settings
     * instead of creating another lottery.
     */
    @Test
    fun confirmReview_editing_updatesLottery() {
        repository.existing.add(lottery)
        controller.startEditing(lottery)
        show()

        winnerCountField().performScrollTo().performTextReplacement("8")

        openReview()

        compose.onNodeWithText("Review changes").assertIsDisplayed()
        compose.onNodeWithTag("lottery_save_button").performClick()
        compose.onNodeWithText("Lottery updated.").assertIsDisplayed()

        compose.runOnIdle {
            val updated = repository.updated.single()

            assertEquals(lottery.id, updated.id)
            assertEquals(8, updated.numberOfWinners)
            assertEquals(lottery.waitlistCapacity, updated.waitlistCapacity)
            assertTrue(repository.created.isEmpty())
        }
    }

    /**
     * Checks that contributed campsites appear in the review
     * when editing a shared lottery.
     */
    @Test
    fun review_sharedLottery_displaysContributedCampsites() {
        val sharedLottery = lottery.copy(
            shared = true,
            campsiteIds = listOf(campsite.id, partnerCampsite.id),
            participantOwnerIds = listOf("owner-1", "owner-2")
        )

        repository.existing.add(sharedLottery)
        controller.startEditing(sharedLottery)
        show()

        openReview()

        compose.onNodeWithText("Contributed campsites").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(partnerCampsite.name).performScrollTo().assertIsDisplayed()

        compose.runOnIdle {
            assertTrue(repository.updated.isEmpty())
        }
    }

    /**
     * Checks that a contributed campsite marked for removal
     * appears in the review before saving.
     */
    @Test
    fun review_removedContributedCampsite_displaysRemoval() {
        val sharedLottery = lottery.copy(
            shared = true,
            campsiteIds = listOf(campsite.id, partnerCampsite.id),
            participantOwnerIds = listOf("owner-1", "owner-2")
        )

        repository.existing.add(sharedLottery)
        controller.startEditing(sharedLottery)
        show()

        compose.onNodeWithTag("lottery_contributed_campsite_site-2")
            .performScrollTo()
            .performClick()

        openReview()

        compose.onNodeWithText("Campsites being removed").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(partnerCampsite.name).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Removed when changes are saved").performScrollTo().assertIsDisplayed()

        compose.runOnIdle {
            assertEquals(listOf(campsite.id), model.selectedCampsiteIds.toList())
            assertTrue(repository.updated.isEmpty())
        }
    }

    /**
     * Checks that lottery settings cannot be edited once registration has started.
     */
    @Test
    fun edit_registrationStarted_disablesReview() {
        val activeLottery = lottery.copy(
            registrationStart = "2026-11-01",
            registrationEnd = "2026-11-30"
        )

        repository.existing.add(activeLottery)
        controller.startEditing(activeLottery)
        show()

        compose.onNodeWithTag("lottery_review_button").assertIsNotEnabled()

        compose.onNode(
            hasText("5") and hasAnyAncestor(hasTestTag("lottery_winner_count")),
            useUnmergedTree = true
        ).performScrollTo().assertIsNotEnabled()
    }

    /**
     * Displays the reusable lottery form with the initialized model.
     */
    private fun show() {
        val view = LotteryCreateView(model, controller)

        compose.setContent {
            view.Display(
                ownerId = "owner-1",
                onDone = {},
                partnerCampsites = listOf(partnerCampsite)
            )
        }
    }

    /**
     * Opens the lottery review.
     */
    private fun openReview() {
        compose.onNodeWithTag("lottery_review_button").performClick()
    }

    /**
     * Retrieves the text input within the tagged winner count section.
     *
     * @return The winner count text field's semantics node interaction.
     */
    private fun winnerCountField() = compose.onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("lottery_winner_count")),
        useUnmergedTree = true
    )

    /**
     * Initializes a valid creation form with future dates
     * and a limited waitlist capacity.
     */
    private fun fillValidForm() {
        controller.startCreation(listOf(campsite.id))
        controller.onRegistrationStart(lottery.registrationStart)
        controller.onRegistrationEnd(lottery.registrationEnd)
        controller.onBookingStart(lottery.bookingStart)
        controller.onBookingEnd(lottery.bookingEnd)
        controller.onStayFrom(lottery.lotteryStart)
        controller.onStayTo(lottery.lotteryEnd)
        controller.onWinnerCount("5")
        controller.onHasWaitlistCapacityChanged(true)
        controller.onWaitlistCapacityChanged("25")
    }

    /**
     * Provides lottery information without accessing Firestore.
     */
    private class TestLotteryRepository : LotteryRepository {
        val existing = mutableListOf<Lottery>()
        val created = mutableListOf<Lottery>()
        val updated = mutableListOf<Lottery>()

        override suspend fun getLotteries(): List<Lottery> = existing + created

        override suspend fun getLottery(id: String): Lottery? =
            (existing + created).find { it.id == id }

        override suspend fun create(lottery: Lottery): String {
            created.add(lottery)
            return "new-id"
        }

        override suspend fun getJoinedLotteries(entrantId: String): List<Lottery> =
            emptyList()

        override suspend fun updateLottery(
            lottery: Lottery,
            originalCampsiteIds: List<String>
        ) {
            val index = existing.indexOfFirst { it.id == lottery.id }
            require(index >= 0) { "Lottery not found." }

            existing[index] = lottery
            updated.add(lottery)
        }
    }

    /**
     * Provides campsite information without accessing Firestore.
     *
     * @param campsites The campsite records available to the tests.
     */
    private class TestCampsiteRepository(
        private val campsites: List<Campsite>
    ) : CampsiteRepository {

        override suspend fun getCampsites(): List<Campsite> = campsites

        override suspend fun getCampsite(id: String): Campsite? =
            campsites.find { it.id == id }

        override suspend fun getCampsitesByOwner(ownerId: String): List<Campsite> =
            campsites.filter { it.ownerId == ownerId }

        override suspend fun saveCampsite(
            campsite: Campsite,
            photosToSave: Map<String, PreparedCampsiteImages>,
            photosToRemove: List<String>
        ): String = error("not used")

        override suspend fun getCampsitePreview(
            campsiteId: String,
            photoId: String
        ): ByteArray? = null

        override suspend fun getCampsitePhoto(
            campsiteId: String,
            photoId: String
        ): ByteArray? = null

        override suspend fun deleteCampsite(id: String) = error("not used")
    }
}
