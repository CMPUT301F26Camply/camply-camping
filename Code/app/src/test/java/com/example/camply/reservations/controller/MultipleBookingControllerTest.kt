package com.example.camply.reservations.controller

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.model.DateRange
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.LotteryBookingController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryBookingModel
import com.example.camply.lottery.model.LotteryEntry
import com.example.camply.lottery.repository.DeclineResult
import com.example.camply.lottery.repository.LotteryEntryRepository
import com.example.camply.lottery.repository.LotteryRepository
import com.example.camply.notification.model.NewNotification
import com.example.camply.notification.model.Notification
import com.example.camply.notification.model.SendResult
import com.example.camply.notification.repository.NotificationRepository
import com.example.camply.notification.service.NotificationService
import com.example.camply.reservations.model.Reservation
import com.example.camply.reservations.model.ReservationBookingModel
import com.example.camply.reservations.model.ReservationStatus
import com.example.camply.reservations.repository.ReservationCancellationResult
import com.example.camply.reservations.repository.ReservationRepository
import com.example.camply.reservations.service.BookingService
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests choosing a campsite and dates in a multiple campsite lottery, the availability
 * check, and the confirmation (US 01.04.01, US 01.04.02).
 */
class MultipleBookingControllerTest {

    private val pine = Campsite(id = "c1", name = "Pine Ridge", ownerId = "o1")
    private val lake = Campsite(id = "c2", name = "Lakeview", ownerId = "o2")

    // Stays run December 1-10, 2026. The booking period is set around the day the
    // tests run, because the controller checks that "today" falls inside it.
    private val today = LocalDate.now()
    private val lottery = Lottery(
        id = "l1",
        campsiteIds = listOf("c1", "c2"),
        lotteryStart = "2026-12-01",
        lotteryEnd = "2026-12-10",
        bookingStart = today.minusMonths(1).toString(),
        bookingEnd = today.plusMonths(1).toString()
    )

    private lateinit var lotteryModel: LotteryBookingModel
    private lateinit var bookingModel: ReservationBookingModel
    private lateinit var reservations: MockReservations
    private lateinit var entries: MockEntries
    private lateinit var lotteryController: LotteryBookingController
    private lateinit var bookingController: ReservationBookingController

    @Before
    fun setUp() {
        lotteryModel = LotteryBookingModel()
        bookingModel = ReservationBookingModel()
        reservations = MockReservations()
        entries = MockEntries()
        lotteryController = LotteryBookingController(
            lotteryModel,
            MockCampsites(listOf(pine, lake))
        )
        bookingController = ReservationBookingController(
            bookingService = BookingService(),
            repository = reservations,
            notificationService = NotificationService(MockNotificationRepository()),
            model = bookingModel,
            lotteryRepository = MockLotteries(lottery),
            lotteryEntryRepository = entries
        )
    }

    /** Checks that the winner is offered every campsite of the lottery. */
    @Test
    fun multiCampsiteLottery_offersAllCampsites() = runBlocking {
        lotteryController.loadBooking(lottery)

        assertTrue(lotteryModel.isChoosingCampsite)
        assertEquals(listOf("c1", "c2"), lotteryModel.campsiteChoices.map { it.id })
    }

    /** Checks that choosing a campsite and valid dates passes the availability check. */
    @Test
    fun chosenCampsite_freeDates_passAvailabilityCheck() = runBlocking {
        lotteryController.loadBooking(lottery)
        lotteryController.onCampsiteChosen(lake)

        bookingController.checkDates(lake, DateRange("2026-12-02", "2026-12-04"), "l1")

        assertTrue(bookingModel.datesValid)
        assertNull(bookingModel.errorMessage)
    }

    /** Checks that confirming saves one reservation for the campsite the winner chose. */
    @Test
    fun confirm_savesReservationForChosenCampsite() = runBlocking {
        lotteryController.loadBooking(lottery)
        lotteryController.onCampsiteChosen(lake)

        val id = bookingController.confirmReservation(lake, reservation("c2", "2026-12-02", "2026-12-04"))

        assertNotNull(id)
        assertTrue(bookingModel.reservationConfirmed)
        assertEquals(1, reservations.saved.size)
        assertEquals("c2", reservations.saved.single().campsiteId)
        assertEquals(DateRange("2026-12-02", "2026-12-04"), reservations.saved.single().dates)
        assertEquals(ReservationStatus.CONFIRMED, reservations.saved.single().status)
    }

    /** Checks that dates already booked at the chosen campsite are rejected. */
    @Test
    fun overlappingDatesAtChosenCampsite_areRejected() = runBlocking {
        reservations.saved += existing("c2", "2026-12-03", "2026-12-05")

        bookingController.checkDates(lake, DateRange("2026-12-04", "2026-12-06"), "l1")

        assertFalse(bookingModel.datesValid)
        assertEquals("Selected dates overlap an existing reservation.", bookingModel.errorMessage)
    }

    /** Checks that a stay starting on the day another one ends still clashes. */
    @Test
    fun sharedBoundaryDay_isRejected() = runBlocking {
        reservations.saved += existing("c2", "2026-12-03", "2026-12-05")

        bookingController.checkDates(lake, DateRange("2026-12-05", "2026-12-07"), "l1")

        assertFalse(bookingModel.datesValid)
    }

    /** Checks that the same dates are free at a different campsite of the lottery. */
    @Test
    fun sameDatesAtOtherCampsite_areAvailable() = runBlocking {
        reservations.saved += existing("c1", "2026-12-03", "2026-12-05")

        bookingController.checkDates(lake, DateRange("2026-12-03", "2026-12-05"), "l1")

        assertTrue(bookingModel.datesValid)
    }

    /** Checks that a canceled reservation frees its dates. */
    @Test
    fun cancelledReservation_doesNotBlockDates() = runBlocking {
        reservations.saved += existing("c2", "2026-12-03", "2026-12-05", ReservationStatus.CANCELLED)

        bookingController.checkDates(lake, DateRange("2026-12-03", "2026-12-05"), "l1")

        assertTrue(bookingModel.datesValid)
    }

    /** Checks that dates outside the lottery stay window are rejected. */
    @Test
    fun datesOutsideLotteryWindow_areRejected() = runBlocking {
        bookingController.checkDates(lake, DateRange("2026-12-09", "2026-12-12"), "l1")

        assertFalse(bookingModel.datesValid)
        assertEquals("Selected dates are outside the lottery stay period.", bookingModel.errorMessage)
    }

    /** Checks that a campsite outside the lottery cannot be booked with it. */
    @Test
    fun campsiteNotInLottery_isRejected() = runBlocking {
        val other = Campsite(id = "zzz", name = "Elsewhere")

        bookingController.checkDates(other, DateRange("2026-12-02", "2026-12-03"), "l1")

        assertEquals("This campsite is not part of the lottery.", bookingModel.errorMessage)
    }

    /** Checks that confirming overlapping dates saves nothing. */
    @Test
    fun confirm_overlappingDates_savesNothing() = runBlocking {
        reservations.saved += existing("c2", "2026-12-03", "2026-12-05")

        val id = bookingController.confirmReservation(lake, reservation("c2", "2026-12-04", "2026-12-06"))

        assertNull(id)
        assertFalse(bookingModel.reservationConfirmed)
        assertEquals(1, reservations.saved.size)
    }

    /** Checks that the rules must be acknowledged before confirming. */
    @Test
    fun confirm_withoutAcknowledgingRules_savesNothing() = runBlocking {
        val id = bookingController.confirmReservation(
            lake,
            reservation("c2", "2026-12-02", "2026-12-04", rules = false)
        )

        assertNull(id)
        assertTrue(reservations.saved.isEmpty())
    }

    /** Checks that one winning opportunity cannot confirm a second reservation. */
    @Test
    fun secondConfirmWithSameWin_isRejected() = runBlocking {
        bookingController.confirmReservation(lake, reservation("c2", "2026-12-02", "2026-12-03"))

        val second = bookingController.confirmReservation(pine, reservation("c1", "2026-12-06", "2026-12-07"))

        assertNull(second)
        assertEquals(
            "You have already used your winning opportunity for this lottery.",
            bookingModel.errorMessage
        )
        assertEquals(1, reservations.saved.size)
    }

    /** Checks that an entrant without a winning opportunity cannot confirm. */
    @Test
    fun confirm_withoutWinningOpportunity_isRejected() = runBlocking {
        entries.entry = null

        val id = bookingController.confirmReservation(lake, reservation("c2", "2026-12-02", "2026-12-04"))

        assertNull(id)
        assertEquals("You do not have an available winning opportunity.", bookingModel.errorMessage)
        assertTrue(reservations.saved.isEmpty())
    }

    /** Checks that only confirmed stays at the campsite are shown as booked. */
    @Test
    fun loadBookedRanges_showsConfirmedStaysOnly() = runBlocking {
        reservations.saved += existing("c2", "2026-12-03", "2026-12-05")
        reservations.saved += existing("c2", "2026-12-07", "2026-12-08", ReservationStatus.CANCELLED)

        bookingController.loadBookedRanges("c2")

        assertEquals(listOf(DateRange("2026-12-03", "2026-12-05")), bookingModel.bookedRanges)
        assertFalse(bookingModel.bookedRangesFailed)
    }

    /** Checks that a failed load is reported instead of showing no booked dates. */
    @Test
    fun loadBookedRanges_failure_isReported() = runBlocking {
        reservations.failLoads = true

        bookingController.loadBookedRanges("c2")

        assertTrue(bookingModel.bookedRangesFailed)
        assertNull(bookingModel.bookedRanges)
    }

    private fun reservation(
        campsiteId: String,
        from: String,
        to: String,
        rules: Boolean = true
    ) = Reservation(
        entrantId = "winner",
        campsiteId = campsiteId,
        lotteryId = "l1",
        dates = DateRange(from, to),
        rulesAcknowledged = rules
    )

    private fun existing(
        campsiteId: String,
        from: String,
        to: String,
        status: ReservationStatus = ReservationStatus.CONFIRMED
    ) = Reservation(
        id = "other-$campsiteId-$from",
        entrantId = "someoneElse",
        campsiteId = campsiteId,
        lotteryId = "l1",
        dates = DateRange(from, to),
        status = status
    )
}

private class MockReservations : ReservationRepository {
    val saved = mutableListOf<Reservation>()

    /** When true, loading a campsite's reservations fails like an unreachable Firestore. */
    var failLoads = false

    override suspend fun getReservationsForEntrant(entrantId: String) =
        saved.filter { it.entrantId == entrantId }

    override suspend fun getReservationsForCampsite(campsiteId: String): List<Reservation> {
        if (failLoads) throw IllegalStateException("Firestore unavailable")
        return saved.filter { it.campsiteId == campsiteId }
    }

    override suspend fun createReservation(reservation: Reservation): String {
        saved += reservation
        return "res-${saved.size}"
    }

    override suspend fun cancelReservation(reservationId: String, entrantId: String, today: String) =
        ReservationCancellationResult.NOT_ELIGIBLE

    override suspend fun rejectReservation(reservationId: String, ownerId: String, today: String): Reservation =
        throw UnsupportedOperationException()
}

private class MockEntries : LotteryEntryRepository {
    var entry: LotteryEntry? = LotteryEntry(
        entrantId = "winner",
        lotteryId = "l1",
        status = LotteryEntry.STATUS_WON,
        opportunityStatus = null
    )

    override suspend fun getEntry(lotteryId: String, entrantId: String): LotteryEntry? = entry

    override suspend fun declineOpportunity(lotteryId: String, entrantId: String): DeclineResult =
        throw UnsupportedOperationException()
}

private class MockLotteries(private val lottery: Lottery) : LotteryRepository {
    override suspend fun getLotteries() = listOf(lottery)
    override suspend fun getLottery(id: String): Lottery? = lottery.takeIf { it.id == id }
    override suspend fun create(lottery: Lottery) = "new-id"
    override suspend fun getJoinedLotteries(entrantId: String) = emptyList<Lottery>()
}

private class MockCampsites(private val campsites: List<Campsite>) : CampsiteRepository {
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

private class MockNotificationRepository : NotificationRepository {
    override suspend fun createIfAbsent(id: String, notification: NewNotification): SendResult =
        throw UnsupportedOperationException()

    override fun observeReceived(
        recipientId: String,
        onUpdate: (List<Notification>) -> Unit,
        onError: (Exception) -> Unit
    ): () -> Unit = {}

    override fun observeSent(
        senderId: String,
        onUpdate: (List<Notification>) -> Unit,
        onError: (Exception) -> Unit
    ): () -> Unit = {}

    override suspend fun markAsRead(notificationId: String, recipientId: String) {}
}