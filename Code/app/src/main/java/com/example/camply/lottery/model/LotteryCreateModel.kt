package com.example.camply.lottery.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.camply.campsite.model.Campsite
import java.time.LocalDate

/**
 * Holds the observable form state used for creating and editing lotteries.
 *
 * Stores the selected campsites, date ranges, winner count, optional
 * waitlist capacity, shared lottery settings and submission feedback.
 *
 * Constructs lottery records and validates form input using the rules defined in [Lottery].
 *
 * The view observes the form state, while the controller handles user actions and
 * coordinates repository operations.
 */
class LotteryCreateModel {

    /** Campsites owned by the signed-in user. Empty until they are loaded. */
    var ownedCampsites: List<Campsite> by mutableStateOf(emptyList())
        private set

    /**
     * Firestore document IDs of the campsites selected for the lottery.
     * Supports single and multiple campsite selection (US 02.04.01, US 02.04.02).
     */
    val selectedCampsiteIds = mutableStateListOf<String>()

    /** Registration period, typed as YYYY-MM-DD. US 02.04.03. */
    var registrationStart: String by mutableStateOf("")
        private set
    var registrationEnd: String by mutableStateOf("")
        private set

    /** Booking period, typed as YYYY-MM-DD. US 02.04.04. */
    var bookingStart: String by mutableStateOf("")
        private set
    var bookingEnd: String by mutableStateOf("")
        private set

    /** Stay dates winners will be allowed to reserve. US 02.04.01. */
    var stayFrom: String by mutableStateOf("")
        private set
    var stayTo: String by mutableStateOf("")
        private set

    /** How many winners to draw. US 02.04.05. */
    var winnerCount: String by mutableStateOf("1")
        private set

    /** Whether other owners may add their own campsites to this lottery. US 02.04.08. */
    var shared: Boolean by mutableStateOf(false)
        private set

    /** Message shown when the form is incomplete or the save fails. */
    var errorMessage: String? by mutableStateOf(null)
        private set

    /** ID returned after a successful save. Null until then. */
    var savedId: String? by mutableStateOf(null)
        private set


    //The original lottery being edited, or null when creating a new lottery
    var editingLottery: Lottery? by mutableStateOf(null)
        private set

    // Whether the form is currently editing an existing lottery
    val isEditing: Boolean
        get() = editingLottery != null

    /**
     * Whether a maximum waitlist capacity is enabled (US 02.04.07).
     * When false, the waitlist is unlimited.
     */
    var hasWaitlistCapacity: Boolean by mutableStateOf(false)
        private set

    /**
     * Maximum number of entrants permitted to join the waitlist.
     * Ignored when [hasWaitlistCapacity] is false.
     */
    var waitlistCapacity: String by mutableStateOf("")
        private set

    /**
     * Updates the campsites available for selection in the form.
     *
     * @param list Campsites belonging to the current owner.
     */
    fun showOwnedCampsites(list: List<Campsite>) { ownedCampsites = list }

    /**
     * Toggles a campsite's selection in the lottery form and clears the existing form error.
     *
     * @param id Firestore document ID of the campsite to add or remove.
     */
    fun selectMultipleCampsites(id: String) {
        // ability to remove a campsite from the listing: relates to US 02.04.06
        if(id in selectedCampsiteIds) {
            selectedCampsiteIds.remove(id)
        } else {
            selectedCampsiteIds.add(id)
        }
        errorMessage = null
    }

    /**
     * Updates the first date entrants can register for the lottery.
     *
     * @param text Registration start date in YYYY-MM-DD format.
     */
    fun updateRegistrationStart(text: String) { registrationStart = text }

    /**
     * Updates the last date entrants can register for the lottery.
     *
     * @param text Registration end date in YYYY-MM-DD format.
     */
    fun updateRegistrationEnd(text: String) { registrationEnd = text }

    /**
     * Updates the first date winners can book a reservation.
     *
     * @param text Booking start date in YYYY-MM-DD format.
     */
    fun updateBookingStart(text: String) { bookingStart = text }

    /**
     * Updates the last date winners can book a reservation.
     *
     * @param text Booking end date in YYYY-MM-DD format.
     */
    fun updateBookingEnd(text: String) { bookingEnd = text }

    /**
     * Updates the first stay date winners are permitted to reserve.
     *
     * @param text First stay date in YYYY-MM-DD format.
     */
    fun updateStayFrom(text: String) { stayFrom = text }

    /**
     * Updates the last stay date winners are permitted to reserve.
     *
     * @param text Last stay date in YYYY-MM-DD format.
     */
    fun updateStayTo(text: String) { stayTo = text }

    /**
     * Updates the number of winners entered by the owner.
     *
     * @param text The winner count entered by the owner.
     */
    fun updateWinnerCount(text: String) { winnerCount = text }

    /** @param value whether other owners may add their campsites to the lottery */
    fun updateShared(value: Boolean) { shared = value }

    /** @param message the reason the form cannot be saved */
    fun showError(message: String) { errorMessage = message }

    /** @param id the Firestore id of the lottery that was just created */
    fun showSaved(id: String) { savedId = id; errorMessage = null }

    /**
     * Resets the form to its default creation state.
     *
     * Clears the selected campsites, date ranges, editing state, lottery settings and submission feedback.
     */
    fun reset() {
        selectedCampsiteIds.clear()
        registrationStart = ""
        registrationEnd = ""
        bookingStart = ""
        bookingEnd = ""
        stayFrom = ""
        stayTo = ""
        winnerCount = "1"
        shared = false
        errorMessage = null
        savedId = null
        hasWaitlistCapacity = false
        waitlistCapacity = ""
        editingLottery = null
    }


    /**
     * Enables or disables the optional waitlist capacity.
     * When disabled, the lottery has no limit on the number of entrants that can join its waitlist (US 02.04.07).
     *
     * @param value Whether a maximum waitlist capacity should be enforced.
     */
    fun updateHasWaitlistCapacity(value: Boolean) {
        hasWaitlistCapacity = value
    }

    /**
     * Updates the maximum waitlist capacity entered by the owner.
     *
     * @param text The waitlist capacity entered by the owner.
     */
    fun updateWaitlistCapacity(text: String) {
        waitlistCapacity = text
    }

    /**
     * Initializes the form for creating a new lottery. Clears previous form state and preselects the supplied campsites.
     *
     * @param initialCampsiteIds Firestore document IDs of the campsites
     * to preselect. An empty list indicates no initial selection.
     */
    fun startCreation(initialCampsiteIds: List<String> = emptyList()) {
        reset()
        selectedCampsiteIds.addAll(initialCampsiteIds.distinct())
    }

    /**
     * Initializes the form for editing an existing lottery (US 02.04.06).
     *
     * Populates the form with the existing lottery settings and retains
     * the original lottery in [editingLottery].
     *
     * @param lottery The existing lottery whose settings and selected
     * campsites should populate the form.
     */
    fun startEditing(lottery: Lottery) {
        reset()
        editingLottery = lottery
        selectedCampsiteIds.addAll(lottery.campsiteIds)

        registrationStart = lottery.registrationStart
        registrationEnd = lottery.registrationEnd
        bookingStart = lottery.bookingStart
        bookingEnd = lottery.bookingEnd
        stayFrom = lottery.lotteryStart
        stayTo = lottery.lotteryEnd

        winnerCount = lottery.numberOfWinners.toString()
        hasWaitlistCapacity = lottery.waitlistCapacity != null
        waitlistCapacity = lottery.waitlistCapacity?.toString().orEmpty()
        shared = lottery.shared
    }

    /**
     * Builds a lottery from the current form values.
     *
     * When editing, retains the existing lottery's identity, status, waitlist count and participating owners.
     *
     * Invalid numeric inputs are converted to zero so that [Lottery.validationCheck] can
     * report them as validation errors. A disabled waitlist capacity is represented by null.
     *
     * @param ownerId Firebase UID of the signed-in owner.
     * @return The constructed lottery, which must be validated before saving.
     */
    fun toLottery(ownerId: String): Lottery {
        val lottery = editingLottery ?: Lottery(
            ownerId = ownerId,
            status = LotteryStatus.OPEN,
            participantOwnerIds = listOf(ownerId)
        )

        return lottery.copy(
            campsiteIds = selectedCampsiteIds.toList(),
            registrationStart = registrationStart.trim(),
            registrationEnd = registrationEnd.trim(),
            bookingStart = bookingStart.trim(),
            bookingEnd = bookingEnd.trim(),
            lotteryStart = stayFrom.trim(),
            lotteryEnd = stayTo.trim(),
            numberOfWinners = winnerCount.trim().toIntOrNull() ?: 0,
            waitlistCapacity = if (hasWaitlistCapacity) {
                waitlistCapacity.trim().toLongOrNull() ?: 0L
            } else {
                null
            },
            shared = shared
        )
    }

    /**
     * Validates the current lottery form before creation or editing.
     *
     * Checks campsite selection and editing permissions using the loaded
     * form data. Delegates lottery settings and rules validation to [Lottery.validationCheck].
     *
     * @param ownerId Firebase UID of the signed in owner.
     * @param onDate The current calendar date.
     * @return A list of validation errors. Empty if the form is valid.
     */
    fun validationCheck(ownerId: String, onDate: LocalDate): List<String> {
        val errors = mutableListOf<String>()
        val existing = editingLottery
        val lottery = toLottery(ownerId)

        val ownedIds = ownedCampsites
            .filter { it.ownerId == ownerId }
            .map { it.id }

        if (ownerId.isBlank()) {
            errors.add("Invalid campsite owner.")
        }

        if (existing != null && !existing.canEdit(ownerId, onDate)) {
            errors.add("This lottery can no longer be edited by you.")
        }

        val originalIds = existing?.campsiteIds.orEmpty()

        if (lottery.campsiteIds.any { it !in ownedIds && it !in originalIds }) {
            errors.add("You can only add your own campsites.")
        }

        errors.addAll(lottery.validationCheck(onDate))

        return errors
    }
}