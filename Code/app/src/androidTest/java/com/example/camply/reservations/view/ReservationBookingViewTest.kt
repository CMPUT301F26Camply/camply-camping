package com.example.camply.reservations.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.DateRange
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryEntry
import com.example.camply.lottery.repository.DeclineResult
import com.example.camply.lottery.repository.LotteryEntryRepository
import com.example.camply.lottery.repository.LotteryRepository
import com.example.camply.notification.model.NewNotification
import com.example.camply.notification.model.Notification
import com.example.camply.notification.model.SendResult
import com.example.camply.notification.repository.NotificationRepository
import com.example.camply.notification.service.NotificationService
import com.example.camply.reservations.controller.ReservationBookingController
import com.example.camply.reservations.model.Reservation
import com.example.camply.reservations.model.ReservationBookingModel
import com.example.camply.reservations.model.ReservationStatus
import com.example.camply.reservations.repository.ReservationCancellationResult
import com.example.camply.reservations.repository.ReservationRepository
import com.example.camply.reservations.service.BookingService
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Compose UI tests for the rules acknowledgement on the booking screen (US 02.11.01).
 *
 * Uses the real view, model, controller and service with a fake repository, so no Firebase is needed.
 */
class ReservationBookingViewTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var repository: TestReservationRepository

    private val campsite = Campsite(
        id = "1",
        name = "Banff Pines",
        availability = listOf(DateRange("2027-06-01", "2027-06-10")),
        rules = "Quiet hours are from 10 PM to 7 AM.",
        cancellationPolicy = "Cancel at least 7 days before arrival."
    )

    /**
     * Displays the booking screen before each test.
     */
    @Before
    fun setUp() {
        repository = TestReservationRepository()
        val model = ReservationBookingModel()
        val controller = ReservationBookingController(
            bookingService = BookingService(),
            repository = repository,
            notificationService = NotificationService(TestNotificationRepository()),
            lotteryRepository = TestLotteryRepository(),
            lotteryEntryRepository = TestLotteryEntryRepository(),
            model = model
        )
        val view = ReservationBookingView(model, controller)

        compose.setContent {
            view.Display(
                campsite = campsite,
                entrantId = "entrant1",
                lotteryId = "lottery1",
                lotteryStayDates = DateRange("2027-06-01", "2027-06-10"),
                onBack = {}
            )
        }
    }

    /**
     * Checks that the campsite's rules and policies are shown with the acknowledgement.
     */
    @Test
    fun display_showsRulesAndCancellationPolicy() {
        compose.onNodeWithText("Campsite Rules & Policies").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(campsite.rules).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(campsite.cancellationPolicy).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("I have read and agree to the campsite rules and policies.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    /**
     * Checks that the confirm button starts disabled.
     */
    @Test
    fun confirmButton_initially_isDisabled() {
        confirmButton().assertIsNotEnabled()
    }

    /**
     * Checks that valid dates alone do not enable the confirm button.
     */
    @Test
    fun confirmButton_rulesNotAcknowledged_isDisabled() {
        enterAndCheckValidDates()

        confirmButton().assertIsNotEnabled()
    }

    /**
     * Checks that acknowledging the rules alone does not enable the confirm button.
     */
    @Test
    fun confirmButton_datesNotChecked_isDisabled() {
        clickRulesCheckbox()

        confirmButton().assertIsNotEnabled()
    }

    /**
     * Checks that valid dates and an acknowledgement enable the confirm button.
     */
    @Test
    fun confirmButton_validDatesAndRulesAcknowledged_isEnabled() {
        enterAndCheckValidDates()
        clickRulesCheckbox()

        confirmButton().assertIsEnabled()
    }

    /**
     * Checks that removing the acknowledgement disables the confirm button again.
     */
    @Test
    fun confirmButton_rulesUnticked_isDisabled() {
        enterAndCheckValidDates()
        clickRulesCheckbox()
        clickRulesCheckbox()

        confirmButton().assertIsNotEnabled()
    }

    /**
     * Checks that changing the selected reservation dates automatically
     * validates the new range without requiring a separate check action.
     */
    @Test
    fun confirmButton_datesChangedAndValidated_isEnabled() {
        enterAndCheckValidDates()
        clickRulesCheckbox()

        openCalendar()
        selectCalendarDates("2027-06-07", "2027-06-08")

        compose.onNodeWithText(
            "Selected dates are available. Reservation is not yet confirmed."
        ).performScrollTo().assertIsDisplayed()

        confirmButton().assertIsEnabled()
    }

    /**
     * Checks that the booking screen displays the lottery's permitted
     * stay period using readable dates (US 01.04.01).
     */
    @Test
    fun display_showsLotteryStayDates() {
        val formatter = DateTimeFormatter.ofPattern(
            "MMM d, yyyy",
            Locale.CANADA
        )

        val from = LocalDate.parse("2027-06-01").format(formatter)
        val to = LocalDate.parse("2027-06-10").format(formatter)

        compose.onNodeWithTag("booking_allowed_dates")
            .performScrollTo()
            .assertTextEquals("$from – $to")
    }

    /**
     * Checks that confirmed reservations cannot be selected in the calendar.
     */
    @Test
    fun calendar_confirmedReservation_disablesBookedDates() {
        compose.runOnIdle {
            repository.reservations.add(
                Reservation(
                    campsiteId = campsite.id,
                    dates = DateRange("2027-06-04", "2027-06-06"),
                    status = ReservationStatus.CONFIRMED
                )
            )
        }

        openCalendar()

        compose.onNodeWithContentDescription("2027-06-04, blocked").assertIsNotEnabled()
        compose.onNodeWithContentDescription("2027-06-05, blocked").assertIsNotEnabled()
        compose.onNodeWithContentDescription("2027-06-06, blocked").assertIsNotEnabled()
        compose.onNodeWithContentDescription("2027-06-07, available").assertIsEnabled()
    }

    /**
     * Checks that dates outside the lottery's permitted stay dates cannot be selected.
     */
    @Test
    fun calendar_outsideLotteryPeriod_disablesDates() {
        openCalendar()

        compose.onNodeWithContentDescription("2027-06-10, available").assertIsEnabled()
        compose.onNodeWithContentDescription("2027-06-11, unavailable").assertIsNotEnabled()
    }

    /**
     * Checks that cancelling the calendar preserves the previously selected dates.
     */
    @Test
    fun calendar_cancel_preservesPreviousSelection() {
        enterAndCheckValidDates()
        clickRulesCheckbox()

        openCalendar()

        compose.onNodeWithContentDescription("2027-06-07, available").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performScrollTo().performClick()

        confirmButton().assertIsEnabled()

        openCalendar()

        compose.onNodeWithContentDescription("2027-06-03, selected").assertExists()
        compose.onNodeWithContentDescription("2027-06-05, selected").assertExists()
    }

    /**
     * Checks that a failed availability load prevents selection and allows a retry.
     */
    @Test
    fun calendar_availabilityLoadFails_allowsRetry() {
        compose.runOnIdle {
            repository.failLoads = true
        }

        openCalendar()

        compose.onNodeWithText("Could not load campsite availability. Please try again.")
            .assertIsDisplayed()

        compose.onNodeWithText("Confirm dates").assertDoesNotExist()

        compose.runOnIdle {
            repository.failLoads = false
        }

        compose.onNodeWithText("Retry").performClick()

        compose.onNodeWithContentDescription("2027-06-03, available").assertIsEnabled()
    }

    /**
     * Checks that a reservation made after opening the calendar is detected
     * when the selected dates are validated.
     */
    @Test
    fun calendar_newReservationDuringSelection_rejectsDates() {
        enterAndCheckValidDates()
        clickRulesCheckbox()

        openCalendar()

        // Ensure availability has loaded before adding another reservation.
        compose.onNodeWithContentDescription("2027-06-07, available").assertIsEnabled()

        compose.runOnIdle {
            repository.reservations.add(
                Reservation(
                    campsiteId = campsite.id,
                    dates = DateRange("2027-06-07", "2027-06-08"),
                    status = ReservationStatus.CONFIRMED
                )
            )
        }

        selectCalendarDates("2027-06-07", "2027-06-08")

        compose.onNodeWithText("Selected dates overlap an existing reservation.")
            .performScrollTo()
            .assertIsDisplayed()

        confirmButton().assertIsNotEnabled()
    }

    /**
     * Checks that confirming a reservation saves the selected dates and displays confirmation.
     */
    @Test
    fun confirmReservation_validSelection_displaysSuccess() {
        enterAndCheckValidDates()
        clickRulesCheckbox()

        confirmButton().assertIsEnabled().performClick()

        compose.onNodeWithText("Reservation confirmed! You can view it in My Reservations.")
            .assertIsDisplayed()

        compose.runOnIdle {
            val reservation = repository.reservations.single()

            assertEquals(campsite.id, reservation.campsiteId)
            assertEquals("entrant1", reservation.entrantId)
            assertEquals("lottery1", reservation.lotteryId)
            assertEquals(DateRange("2027-06-03", "2027-06-05"), reservation.dates)
            assertEquals(ReservationStatus.CONFIRMED, reservation.status)
            assertEquals(true, reservation.rulesAcknowledged)
        }
    }

    /**
     * Retrieves the reservation confirmation button.
     *
     * @return The confirmation button's semantics node interaction.
     */
    private fun confirmButton() = compose.onNodeWithTag("booking_confirm_button")

    /**
     * Toggles acknowledgement of the campsite's rules and policies.
     */
    private fun clickRulesCheckbox() {
        compose.onNodeWithTag("booking_rules_checkbox")
            .performScrollTo()
            .performClick()
    }

    /**
     * Opens the reservation calendar.
     */
    private fun openCalendar() {
        compose.onNodeWithTag("booking_select_dates")
            .performScrollTo()
            .performClick()
    }

    /**
     * Selects and confirms a date range using the open calendar.
     *
     * @param from The start date to select in YYYY-MM-DD format.
     * @param to The end date to select in YYYY-MM-DD format.
     */
    private fun selectCalendarDates(from: String, to: String) {
        compose.onNodeWithText("Clear")
            .performScrollTo()
            .performClick()

        compose.onNodeWithContentDescription("$from, available")
            .performScrollTo()
            .performClick()

        compose.onNodeWithContentDescription("$to, available")
            .performScrollTo()
            .performClick()

        compose.onNodeWithText("Confirm dates")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
    }

    /**
     * Selects a valid reservation period and verifies that availability
     * is automatically checked.
     */
    private fun enterAndCheckValidDates() {
        openCalendar()
        selectCalendarDates("2027-06-03", "2027-06-05")

        compose.onNodeWithText(
            "Selected dates are available. Reservation is not yet confirmed."
        ).performScrollTo().assertIsDisplayed()
    }

    /**
     * Provides reservation information without accessing Firestore.
     */
    private class TestReservationRepository : ReservationRepository {
        val reservations = mutableListOf<Reservation>()
        var failLoads = false

        override suspend fun rejectReservation(
            reservationId: String, ownerId: String, today: String
        ): Reservation = error("Rejection is not used by this test.")


        override suspend fun getReservationsForEntrant(entrantId: String): List<Reservation> =
            reservations.filter { it.entrantId == entrantId }

        override suspend fun getReservationsForCampsite(campsiteId: String): List<Reservation> {
            if (failLoads) {
                error("Could not load reservations.")
            }

            return reservations.filter { it.campsiteId == campsiteId }
        }

        override suspend fun createReservation(reservation: Reservation): String {
            reservations.add(reservation)
            return "testReservationId"
        }

        override suspend fun cancelReservation(
            reservationId: String,
            entrantId: String,
            today: String
        ): ReservationCancellationResult = ReservationCancellationResult.NOT_ELIGIBLE
    }

    /**
     * Accepts notifications without accessing Firestore.
     */
    private class TestNotificationRepository : NotificationRepository {
        override suspend fun createIfAbsent(id: String, notification: NewNotification): SendResult =
            SendResult.CREATED

        override fun observeReceived(
            recipientId: String,
            onUpdate: (List<Notification>) -> Unit,
            onError: (Exception) -> Unit
        ): () -> Unit = error("Not used by view tests")

        override fun observeSent(
            senderId: String,
            onUpdate: (List<Notification>) -> Unit,
            onError: (Exception) -> Unit
        ): () -> Unit = error("Not used by view tests")

        override suspend fun markAsRead(notificationId: String, recipientId: String) =
            error("Not used by view tests")
    }

    /**
     * Provides lottery information without accessing Firestore.
     */
    private class TestLotteryRepository : LotteryRepository {

        override suspend fun getLotteries(): List<Lottery> = emptyList()

        override suspend fun getLottery(id: String): Lottery? =
            if (id == "lottery1") {
                Lottery(
                    id = "lottery1",
                    campsiteIds = listOf("1"),
                    lotteryStart = "2027-06-01",
                    lotteryEnd = "2027-06-10",
                    bookingStart = "2020-01-01",
                    bookingEnd = "2099-12-31"
                )
            } else {
                null
            }

        override suspend fun create(lottery: Lottery): String = lottery.id

        override suspend fun getJoinedLotteries(entrantId: String): List<Lottery> =
            emptyList()
    }

    /**
     * Provides lottery entry information without accessing Firestore.
     */
    private class TestLotteryEntryRepository : LotteryEntryRepository {

        override suspend fun getEntry(
            lotteryId: String,
            entrantId: String
        ): LotteryEntry = LotteryEntry(
            lotteryId = lotteryId,
            entrantId = entrantId,
            status = LotteryEntry.STATUS_WON
        )
        override suspend fun declineOpportunity(
            lotteryId: String,
            entrantId: String
        ): DeclineResult = DeclineResult.NOT_ELIGIBLE
    }
}