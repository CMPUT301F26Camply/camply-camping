package com.example.camply.review.controller

import com.example.camply.notification.repository.RecipientNameRepository
import com.example.camply.review.model.AdminRating
import com.example.camply.review.model.AdminRatingModel
import com.example.camply.review.model.Rating
import com.example.camply.review.repository.AdminRatingRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Loads a campsite's ratings for the admin and removes the ones they confirm (US 03.09.01).
 *
 * @param model The model storing the ratings and removal state.
 * @param repository The repository used to read and remove ratings.
 * @param nameRepository The repository used to find the name of each rating's entrant.
 * @param onRatingRemoved Called after a rating is removed, so screens showing the campsite's
 * average (such as the details header) can refresh. Defaults to doing nothing.
 */
class AdminRatingController(
    private val model: AdminRatingModel,
    private val repository: AdminRatingRepository,
    private val nameRepository: RecipientNameRepository,
    private val onRatingRemoved: suspend (campsiteId: String) -> Unit = {}
) {

    /**
     * Loads a campsite's ratings and the names of the entrants who gave them.
     *
     * @param campsiteId The campsite's Firestore document ID.
     */
    suspend fun loadRatings(campsiteId: String) {
        model.showLoading(campsiteId)
        try {
            val ratings = repository.getRatings(campsiteId)
                .map { AdminRating(it.entrantId, findName(it), it.value) }
                .sortedBy { it.name ?: "" }
            model.showRatings(campsiteId, ratings)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            model.showLoadError(campsiteId, "Could not load ratings.")
        }
    }

    /** Opens or closes the list of individual ratings. */
    fun onToggleRatings() = model.toggleRatings()

    /**
     * Asks the admin to confirm removing a rating.
     *
     * @param rating The rating to remove.
     */
    fun onRemoveRequested(rating: AdminRating) = model.requestRemoval(rating)

    /** Closes the confirmation without removing the rating. */
    fun onDismissRemoval() = model.dismissRemoval()

    /**
     * Removes the rating the admin confirmed, which also updates the campsite's average.
     */
    suspend fun onConfirmRemoval() {
        val rating = model.pendingRemoval ?: return
        val campsiteId = model.campsiteId ?: return
        if (model.isRemoving) return

        model.showRemoving()
        try {
            repository.removeRating(campsiteId, rating.entrantId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            model.showRemoveError("Could not remove the rating. Try again.")
            return
        }
        model.showRemoved(rating.entrantId)

        // The rating is already removed, so a failed refresh elsewhere is not shown as an error.
        try {
            onRatingRemoved(campsiteId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    // A missing name only hides that entrant's name, so the rest of the list still loads.
    private suspend fun findName(rating: Rating): String? =
        try {
            nameRepository.getRecipientName(rating.entrantId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
}
