package com.example.camply.lottery.controller

import android.util.Log.e
import com.example.camply.lottery.repository.LotteryRepository
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryCreateModel
import kotlin.coroutines.cancellation.CancellationException
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.lottery.model.ALBERTA
import java.time.LocalDate

/**
 * Turns the create-lottery form into one saved lottery.
 *
 * Loads the owner's campsites, delegates validation to the model and coordinates lottery
 * creation and updates through the repository.
 * US 02.04.01, US 02.04.02, US 02.04.03, US 02.04.04, US 02.04.05, US 02.04.08.
 *
 * @param model the form state the view is showing
 * @param lotteryRepository where the finished lottery is saved
 * @param campsiteRepository where the owner's campsites are loaded from
 * @param currentDate Provides the current Alberta calendar date.
 */
class LotteryCreateController(
    private val model: LotteryCreateModel,
    private val lotteryRepository: LotteryRepository,
    private val campsiteRepository: CampsiteRepository,
    private val currentDate: () -> LocalDate = { LocalDate.now(ALBERTA) }
) {
    /**
     * Loads campsites owned by this user so the form can list them.
     *
     * @param ownerId the Firebase uid of the signed-in owner
     */
    suspend fun loadOwnedCampsites(ownerId: String) {
        try {
            model.showOwnedCampsites(campsiteRepository.getCampsitesByOwner(ownerId))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showError(e.message ?: "Could not load your campsites.")
        }
    }
    /** @param id the campsite the owner tapped */
    fun onCampsiteSelected(id: String) = model.selectMultipleCampsites(id)
    /** @param text the typed registration start, YYYY-MM-DD */
    fun onRegistrationStart(text: String) = model.updateRegistrationStart(text)
    /** @param text the typed registration end, YYYY-MM-DD */
    fun onRegistrationEnd(text: String) = model.updateRegistrationEnd(text)
    /** @param text the typed booking start, YYYY-MM-DD */
    fun onBookingStart(text: String) = model.updateBookingStart(text)
    /** @param text the typed booking end, YYYY-MM-DD */
    fun onBookingEnd(text: String) = model.updateBookingEnd(text)
    /** @param text the first stay date winners may reserve, YYYY-MM-DD */
    fun onStayFrom(text: String) = model.updateStayFrom(text)
    /** @param text the last stay date winners may reserve, YYYY-MM-DD */
    fun onStayTo(text: String) = model.updateStayTo(text)
    /** @param text the typed winner count. */
    fun onWinnerCount(text: String) = model.updateWinnerCount(text)
    /** @param value whether other owners may add their campsites to this lottery. US 02.04.08. */
    fun onSharedChanged(value: Boolean) = model.updateShared(value)

    /**
     * Validates and saves the lottery form (US 02.04.01, US 02.04.06,
     * US 02.04.07).
     *
     * Creates a new lottery or updates an existing lottery depending
     * on the current form state. Validation errors and repository
     * failures are displayed through the model.
     *
     * @param ownerId Firebase UID of the signed-in owner.
     */
    suspend fun saveLottery(ownerId: String) {
        val errors = model.validationCheck(ownerId, currentDate())

        if (errors.isNotEmpty()) {
            model.showError(errors.joinToString("\n"))
            return
        }

        val lottery = model.toLottery(ownerId)
        val isEditing = model.isEditing

        try {
            if (lotteryDatesExist(lottery)) {
                model.showError("Lottery for these dates already exists")
                return
            }

            val savedId = if (isEditing) {
                val original = checkNotNull(model.editingLottery)
                lotteryRepository.updateLottery(lottery, original.campsiteIds)
                lottery.id
            } else {
                lotteryRepository.create(lottery)
            }

            model.showSaved(savedId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showError(e.message ?: "Could not save the lottery.")
        }
    }

    /**
     * Saves the lottery through the existing creation screen.
     * Retained for compatibility until the reusable form replaces it.
     *
     * @param ownerId Firebase UID of the signed-in owner.
     */
    suspend fun createLottery(ownerId: String) = saveLottery(ownerId)

    /**
     * Checks whether another open lottery lists any of the selected campsites for exactly the same stay dates.
     *
     * Excludes the lottery being edited from duplicate detection.
     *
     * @param lottery The proposed lottery to save.
     * @return True if a duplicate lottery exists.
     */
    private suspend fun lotteryDatesExist(lottery: Lottery): Boolean =
        lotteryRepository.getLotteries().any {
            (lottery.id.isBlank() || it.id != lottery.id) && lottery.clashesWith(it)
        }

    /**
     * Updates whether the lottery has a maximum waitlist capacity (US 02.04.07).
     *
     * @param value Whether the waitlist capacity is enabled.
     */
    fun onHasWaitlistCapacityChanged(value: Boolean) = model.updateHasWaitlistCapacity(value)

    /**
     * Updates the waitlist capacity entered in the form.
     *
     * @param text The maximum number of entrants entered by the owner.
     */
    fun onWaitlistCapacityChanged(text: String) = model.updateWaitlistCapacity(text)

    /**
     * Initializes the form for creating a lottery with optional preselected campsites.
     *
     * @param initialCampsiteIds Firestore document IDs of the campsites to preselect.
     */
    fun startCreation(initialCampsiteIds: List<String> = emptyList()) = model.startCreation(initialCampsiteIds)

    /**
     * Initializes the form with an existing lottery's settings (US 02.04.06).
     *
     * @param lottery The lottery to edit.
     */
    fun startEditing(lottery: Lottery) = model.startEditing(lottery)

    /**
     * Clears the form and restores its default creation state.
     */
    fun resetForm() = model.reset()
}