package com.example.camply.lottery.model

import com.google.firebase.firestore.DocumentId
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Locale
import java.util.TimeZone


/**
 * Represents the current stage of a lottery.
 */
enum class LotteryStatus {
    OPEN,
    DRAWN,
    BOOKING,
    CLOSED,
    UNINITIALIZED
}

/**
 * Represents a lottery created by a campsite owner.
 *
 * Stores the selected campsites, stay period, registration period,
 * booking period, winner count, optional waitlist capacity and status.
 *
 * Shared lotteries allow other owners to contribute their own campsites.
 * Provides rules for lottery validation, editing eligibility, registration and duplicate detection.
 *
 * US 02.04.01 through US 02.04.08.
 */
data class Lottery(
    @DocumentId val id: String = "",
    /** Firebase uid of the owner who created this lottery. */
    val ownerId: String = "",
    val campsiteIds: List<String> = emptyList(),
    val registrationStart: String = "",
    val registrationEnd: String = "",
    val bookingStart: String = "",
    val bookingEnd: String = "",
    val lotteryStart: String = "",
    val lotteryEnd: String = "",
    val numberOfWinners: Int = 0,
    val status: LotteryStatus = LotteryStatus.UNINITIALIZED,
    val waitlistCount: Long = 0,
    val waitlistCapacity: Long? = null,
    /** Firebase uids of every owner with a campsite in this lottery, starting with [ownerId]. US 02.04.08. */
    val participantOwnerIds: List<String> = emptyList(),
    /** True when other owners may add their own campsites to this lottery. US 02.04.08. */
    val shared: Boolean = false
) {
    /**
     * Checks whether [other] is an open lottery that lists one of this lottery's campsites for
     * exactly the same stay dates. This is the duplicate rule of US 02.04.01, US 02.04.06 and
     * US 02.04.08. Callers exclude the lottery itself by comparing ids.
     *
     * @param other the lottery to compare with
     * @return true when the two listings would duplicate each other
     */
    fun clashesWith(other: Lottery): Boolean =
        other.status == LotteryStatus.OPEN &&
                lotteryStart == other.lotteryStart &&
                lotteryEnd == other.lotteryEnd &&
                campsiteIds.any { it in other.campsiteIds }

    /** ISO calendar dates, inclusive at both ends. Callers use the Alberta calendar date. */
    fun isRegistrationOpen(onDate: String): Boolean {
        if (status != LotteryStatus.OPEN) return false
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        for (date in listOf(registrationStart, registrationEnd, onDate)) {
            require(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(date)) {
                "Registration dates must use YYYY-MM-DD."
            }
            // Strict parsing rejects impossible calendar dates.
            val parsed = format.parse(date)
            require(parsed != null && format.format(parsed) == date) { "Invalid registration date." }
        }
        // Valid, fixed-width ISO dates sort in calendar order.
        require(registrationStart <= registrationEnd) { "Invalid registration period." }
        return onDate in registrationStart..registrationEnd
    }

    /**
     * Parses and validates a calendar date in YYYY-MM-DD format.
     *
     * @param text The date to parse.
     * @return The parsed date, or null if the date is invalid.
     */
    private fun parseDate(text: String): LocalDate? {
        return try {
            val date = LocalDate.parse(text)
            if (date.toString() == text && text.length == 10 && date.year > 0) date else null
        } catch (e: DateTimeParseException) {
            null
        }
    }

    /**
     * Checks whether registration has not yet started for an open lottery.
     *
     * @param onDate The current calendar date.
     * @return True if the lottery is open and registration is upcoming.
     */
    fun isUpcoming(onDate: LocalDate): Boolean {
        val start = parseDate(registrationStart) ?: return false
        val end = parseDate(registrationEnd) ?: return false

        return status == LotteryStatus.OPEN && start <= end && onDate < start
    }

    /**
     * Checks whether owners other than the host participate in the lottery.
     *
     * @return True if the lottery has at least one contributing owner.
     */
    fun hasContributingOwners(): Boolean = participantOwnerIds.any { it != ownerId }

    /**
     * Checks whether an owner can edit the lottery settings.
     *
     * Only the host may edit the lottery before registration begins.
     * Lotteries with contributing owners require at least two calendar days of notice before registration starts.
     *
     * @param editorId Firebase UID of the owner attempting to edit.
     * @param onDate The current calendar date.
     * @return True if the owner is permitted to edit the lottery.
     */
    fun canEdit(editorId: String, onDate: LocalDate): Boolean {
        if (editorId.isBlank() || editorId != ownerId || !isUpcoming(onDate)) return false

        val start = parseDate(registrationStart) ?: return false

        return !hasContributingOwners() || start >= onDate.plusDays(2)
    }

    /**
     * Checks whether the lottery can accept campsite contributions from other owners (US 02.04.08).
     *
     * @param onDate The current calendar date.
     * @return True if the lottery is shared and registration has not started.
     */
    fun canAcceptContributions(onDate: LocalDate): Boolean = shared && isUpcoming(onDate)

    /**
     * Validates the lottery settings before creation or editing.
     *
     * Checks campsite selection, date ranges, chronological ordering,
     * winner count, optional waitlist capacity and the notice period
     * required for lotteries with contributing owners.
     *
     * @param onDate The current calendar date used to validate registration.
     * @return A list of validation errors. Empty if the settings are valid.
     */
    fun validationCheck(onDate: LocalDate): List<String> {
        val errors = mutableListOf<String>()

        val regStart = parseDate(registrationStart)
        val regEnd = parseDate(registrationEnd)
        val bookStart = parseDate(bookingStart)
        val bookEnd = parseDate(bookingEnd)
        val stayStart = parseDate(lotteryStart)
        val stayEnd = parseDate(lotteryEnd)

        if (campsiteIds.isEmpty()) {
            errors.add("Select at least one campsite.")
        }

        if (regStart == null || regEnd == null) {
            errors.add("Enter a valid registration period.")
        } else {
            if (regEnd < regStart) {
                errors.add("Registration end must be on or after registration start.")
            }
            if (regStart < onDate) {
                errors.add("Registration can not start in the past.")
            }
            if (hasContributingOwners() && regStart < onDate.plusDays(2)) {
                errors.add("Shared lotteries with contributing owners require at least two days of notice.")
            }
        }

        if (bookStart == null || bookEnd == null) {
            errors.add("Enter a valid booking period.")
        } else if (bookEnd < bookStart) {
            errors.add("Booking end must be on or after booking start.")
        }

        if (stayStart == null || stayEnd == null) {
            errors.add("Enter a valid stay period.")
        } else if (stayEnd < stayStart) {
            errors.add("Stay end must be on or after stay start.")
        }

        if (regEnd != null && bookStart != null && bookStart <= regEnd) {
            errors.add("Booking must begin after registration ends.")
        }

        if (bookEnd != null && stayStart != null && stayStart <= bookEnd) {
            errors.add("The stay period must begin after booking ends.")
        }

        if (numberOfWinners < 1) {
            errors.add("Winner count must be at least 1.")
        }

        if (waitlistCapacity != null) {
            if (waitlistCapacity < 1) {
                errors.add("Waitlist capacity must be at least 1.")
            } else if (waitlistCapacity < waitlistCount) {
                errors.add("Waitlist capacity cannot be below the current entrant count.")
            }
        }

        if (!shared && hasContributingOwners()) {
            errors.add("Cannot disable sharing while other owners are participating.")
        }

        return errors
    }
}