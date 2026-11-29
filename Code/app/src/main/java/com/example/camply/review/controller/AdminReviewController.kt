package com.example.camply.review.controller

import com.example.camply.review.model.AdminReviewModel
import com.example.camply.review.model.Review
import com.example.camply.review.repository.AdminReviewRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Loads a campsite's reviews for the admin and removes the ones they confirm (US 03.10.01).
 *
 * @param model The model storing the reviews and removal state.
 * @param repository The repository used to read and remove reviews.
 */
class AdminReviewController(
    private val model: AdminReviewModel,
    private val repository: AdminReviewRepository
) {

    /**
     * Loads a campsite's reviews.
     *
     * @param campsiteId The campsite's Firestore document ID.
     */
    suspend fun loadReviews(campsiteId: String) {
        model.showLoading(campsiteId)
        try {
            model.showReviews(campsiteId, repository.getReviews(campsiteId))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            model.showLoadError(campsiteId, "Could not load reviews.")
        }
    }

    /**
     * Asks the admin to confirm removing a review.
     *
     * @param review The review to remove.
     */
    fun onRemoveRequested(review: Review) = model.requestRemoval(review)

    /** Closes the confirmation without removing the review. */
    fun onDismissRemoval() = model.dismissRemoval()

    /**
     * Removes the review the admin confirmed.
     */
    suspend fun onConfirmRemoval() {
        val review = model.pendingRemoval ?: return
        val campsiteId = model.campsiteId ?: return
        if (model.isRemoving) return

        model.showRemoving()
        try {
            repository.removeReview(campsiteId, review.id)
            model.showRemoved(review.id)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            model.showRemoveError("Could not remove the review. Try again.")
        }
    }
}
