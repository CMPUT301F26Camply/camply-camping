package com.example.camply.lottery.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LotteryRegistrationTest {
    private val lottery = Lottery(
        registrationStart = "2026-11-04",
        registrationEnd = "2026-11-06",
        status = LotteryStatus.OPEN
    )

    private val today = LocalDate.of(2027, 5, 30)

    private val upcomingLottery = Lottery(
        ownerId = "owner-1",
        campsiteIds = listOf("site-1"),
        registrationStart = "2027-06-01",
        registrationEnd = "2027-06-10",
        bookingStart = "2027-06-11",
        bookingEnd = "2027-06-20",
        lotteryStart = "2027-07-01",
        lotteryEnd = "2027-07-15",
        numberOfWinners = 5,
        participantOwnerIds = listOf("owner-1"),
        status = LotteryStatus.OPEN
    )

    @Test
    fun startAndEndDatesAreIncluded() {
        assertTrue(lottery.isRegistrationOpen("2026-11-04"))
        assertTrue(lottery.isRegistrationOpen("2026-11-06"))
        assertFalse(lottery.isRegistrationOpen("2026-11-03"))
        assertFalse(lottery.isRegistrationOpen("2026-11-07"))
    }

    @Test
    fun oneDayRegistrationIsAllowed() {
        assertTrue(lottery.copy(registrationEnd = "2026-11-04")
            .isRegistrationOpen("2026-11-04"))
    }

    @Test
    fun drawnBookingAndClosedLotteriesRejectEntries() {
        for (status in listOf(LotteryStatus.DRAWN, LotteryStatus.BOOKING, LotteryStatus.CLOSED, LotteryStatus.UNINITIALIZED)) {
            assertFalse(lottery.copy(status = status).isRegistrationOpen("2026-11-05"))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun reversedDatesAreRejected() {
        lottery.copy(registrationStart = "2026-11-07").isRegistrationOpen("2026-11-05")
    }

    @Test(expected = java.text.ParseException::class)
    fun invalidDateIsRejected() {
        lottery.copy(registrationStart = "2026-02-30").isRegistrationOpen("2026-11-05")
    }

    /**
     * Registration includes February 29 when the year is a leap year.
     */
    @Test
    fun leapYear_allowsFebruary29() {
        val leapLottery = lottery.copy(
            registrationStart = "2028-02-28",
            registrationEnd = "2028-03-01"
        )

        assertTrue(leapLottery.isRegistrationOpen("2028-02-29"))
        assertFalse(leapLottery.isRegistrationOpen("2028-03-02"))
    }

    /**
     * Registration checks reject dates that do not use YYYY-MM-DD.
     */
    @Test(expected = IllegalArgumentException::class)
    fun incorrectlyFormattedDate_isRejected() {
        lottery.isRegistrationOpen("2026/11/05")
    }

    /**
     * Registration checks reject impossible calendar dates.
     */
    @Test(expected = java.text.ParseException::class)
    fun impossibleCurrentDate_isRejected() {
        lottery.isRegistrationOpen("2026-11-31")
    }

    /**
     * Checks that only the host can edit an upcoming lottery.
     */
    @Test
    fun canEdit_onlyHostCanEdit() {
        assertTrue(upcomingLottery.canEdit("owner-1", today))
        assertFalse(upcomingLottery.canEdit("owner-2", today))
        assertFalse(upcomingLottery.canEdit("", today))
    }

    /**
     * Checks that editing is no longer allowed once registration begins.
     */
    @Test
    fun canEdit_registrationStarted_isFalse() {
        assertTrue(upcomingLottery.canEdit("owner-1", LocalDate.of(2027, 5, 31)))
        assertFalse(upcomingLottery.canEdit("owner-1", LocalDate.of(2027, 6, 1)))
        assertFalse(upcomingLottery.canEdit("owner-1", LocalDate.of(2027, 6, 2)))
    }

    /**
     * Checks that lotteries which are no longer open cannot be edited.
     */
    @Test
    fun canEdit_nonOpenLottery_isFalse() {
        for (status in listOf(LotteryStatus.DRAWN, LotteryStatus.BOOKING, LotteryStatus.CLOSED, LotteryStatus.UNINITIALIZED)) {
            assertFalse(upcomingLottery.copy(status = status).canEdit("owner-1", today))
        }
    }

    /**
     * Checks that a shared lottery without contributing owners
     * can still be edited the day before registration.
     */
    @Test
    fun canEdit_sharedWithoutContributors_isAllowed() {
        val sharedLottery = upcomingLottery.copy(shared = true)

        assertTrue(sharedLottery.canEdit("owner-1", LocalDate.of(2027, 5, 31)))
    }

    /**
     * Checks that a lottery with contributing owners requires
     * at least two calendar days of notice before editing.
     */
    @Test
    fun canEdit_sharedWithContributors_requiresNotice() {
        val sharedLottery = upcomingLottery.copy(
            shared = true,
            participantOwnerIds = listOf("owner-1", "owner-2")
        )

        assertTrue(sharedLottery.canEdit("owner-1", LocalDate.of(2027, 5, 29)))
        assertTrue(sharedLottery.canEdit("owner-1", LocalDate.of(2027, 5, 30)))
        assertFalse(sharedLottery.canEdit("owner-1", LocalDate.of(2027, 5, 31)))
        assertFalse(sharedLottery.canEdit("owner-2", today))
    }

    /**
     * Checks that a lottery must enable sharing to accept contributions.
     */
    @Test
    fun canAcceptContributions_requiresSharing() {
        assertFalse(upcomingLottery.canAcceptContributions(today))
        assertTrue(upcomingLottery.copy(shared = true).canAcceptContributions(today))
    }

    /**
     * Checks that campsite contributions are only accepted before registration.
     */
    @Test
    fun canAcceptContributions_registrationStarted_isFalse() {
        val sharedLottery = upcomingLottery.copy(shared = true)

        assertTrue(sharedLottery.canAcceptContributions(LocalDate.of(2027, 5, 31)))
        assertFalse(sharedLottery.canAcceptContributions(LocalDate.of(2027, 6, 1)))
        assertFalse(sharedLottery.canAcceptContributions(LocalDate.of(2027, 6, 2)))
    }

    /**
     * Checks whether owners other than the host participate in a lottery.
     */
    @Test
    fun hasContributingOwners_identifiesOtherOwners() {
        assertFalse(upcomingLottery.hasContributingOwners())
        assertFalse(upcomingLottery.copy(shared = true).hasContributingOwners())

        assertTrue(upcomingLottery.copy(
            shared = true,
            participantOwnerIds = listOf("owner-1", "owner-2")
        ).hasContributingOwners())
    }

    /**
     * Checks that registration may start on the current calendar date.
     */
    @Test
    fun validationCheck_registrationStartsToday_isValid() {
        val lottery = upcomingLottery.copy(registrationStart = "2027-05-30")

        assertTrue(lottery.validationCheck(today).isEmpty())
    }

    /**
     * Checks that registration cannot start in the past.
     */
    @Test
    fun validationCheck_registrationStartsInPast_isInvalid() {
        val lottery = upcomingLottery.copy(registrationStart = "2027-05-29")

        assertEquals(
            listOf("Registration can not start in the past."),
            lottery.validationCheck(today)
        )
    }

    /**
     * Checks that registration and booking periods cannot overlap.
     */
    @Test
    fun validationCheck_overlappingRegistrationAndBooking_isInvalid() {
        val lottery = upcomingLottery.copy(bookingStart = "2027-06-10")

        assertEquals(
            listOf("Booking must begin after registration ends."),
            lottery.validationCheck(today)
        )
    }

    /**
     * Checks that booking and stay periods cannot overlap.
     */
    @Test
    fun validationCheck_overlappingBookingAndStay_isInvalid() {
        val lottery = upcomingLottery.copy(lotteryStart = "2027-06-20")

        assertEquals(
            listOf("The stay period must begin after booking ends."),
            lottery.validationCheck(today)
        )
    }

    /**
     * Checks that a lottery can have an unlimited waitlist.
     */
    @Test
    fun validationCheck_unlimitedCapacity_isValid() {
        val lottery = upcomingLottery.copy(waitlistCapacity = null)

        assertTrue(lottery.validationCheck(today).isEmpty())
    }

    /**
     * Checks that the waitlist capacity cannot be below the existing entrant count.
     */
    @Test
    fun validationCheck_capacityBelowEntrantCount_isInvalid() {
        val lottery = upcomingLottery.copy(
            waitlistCount = 10L,
            waitlistCapacity = 5L
        )

        assertEquals(
            listOf("Waitlist capacity cannot be below the current entrant count."),
            lottery.validationCheck(today)
        )
    }

    /**
     * Checks that shared lotteries with contributors cannot move their
     * registration start into the required notice period.
     */
    @Test
    fun validationCheck_insufficientNotice_isInvalid() {
        val lottery = upcomingLottery.copy(
            shared = true,
            registrationStart = "2027-05-31",
            participantOwnerIds = listOf("owner-1", "owner-2")
        )

        assertEquals(
            listOf("Shared lotteries with contributing owners require at least two days of notice."),
            lottery.validationCheck(today)
        )
    }

    /**
     * Checks that sharing cannot be disabled while other owners participate.
     */
    @Test
    fun validationCheck_disablingSharingWithContributors_isInvalid() {
        val lottery = upcomingLottery.copy(
            shared = false,
            participantOwnerIds = listOf("owner-1", "owner-2")
        )

        assertEquals(
            listOf("Cannot disable sharing while other owners are participating."),
            lottery.validationCheck(today)
        )
    }

    /**
     * Checks that open lotteries sharing a campsite and identical
     * stay dates are considered duplicates.
     */
    @Test
    fun clashesWith_sameCampsiteAndStayDates_isTrue() {
        val other = upcomingLottery.copy(
            campsiteIds = listOf("site-1", "site-2")
        )

        assertTrue(upcomingLottery.clashesWith(other))
    }

    /**
     * Checks that partially overlapping stay periods are permitted.
     */
    @Test
    fun clashesWith_partiallyOverlappingStayDates_isFalse() {
        val other = upcomingLottery.copy(
            lotteryStart = "2027-07-10",
            lotteryEnd = "2027-07-20"
        )

        assertFalse(upcomingLottery.clashesWith(other))
    }

    /**
     * Checks that identical stay periods at different campsites are permitted.
     */
    @Test
    fun clashesWith_differentCampsites_isFalse() {
        val other = upcomingLottery.copy(
            campsiteIds = listOf("site-2")
        )

        assertFalse(upcomingLottery.clashesWith(other))
    }

    /**
     * Checks that a closed lottery does not prevent another listing
     * from using the same campsite and stay dates.
     */
    @Test
    fun clashesWith_closedLottery_isFalse() {
        val other = upcomingLottery.copy(status = LotteryStatus.CLOSED)

        assertFalse(upcomingLottery.clashesWith(other))
    }
}
