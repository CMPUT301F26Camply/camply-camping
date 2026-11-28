package com.example.camply.review.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Stores the reviews an admin sees on a campsite's details screen,
 * and the review they are removing (US 03.10.01).
 */
class AdminReviewModel {

    /** The campsite whose reviews are shown. */
    var campsiteId: String? by mutableStateOf(null)
        private set

    /** The campsite's reviews, newest first. */
    var reviews: List<Review> by mutableStateOf(emptyList())
        private set

    var isLoading: Boolean by mutableStateOf(false)
        private set

    var loadError: String? by mutableStateOf(null)
        private set

    /** The review the admin was asked to confirm removing, or null if no dialog is open. */
    var pendingRemoval: Review? by mutableStateOf(null)
        private set

    var isRemoving: Boolean by mutableStateOf(false)
        private set

    var removeError: String? by mutableStateOf(null)
        private set

    /**
     * Shows the loading state for a campsite's reviews.
     *
     * @param campsiteId The campsite being loaded.
     */
    fun showLoading(campsiteId: String) {
        this.campsiteId = campsiteId
        reviews = emptyList()
        isLoading = true
        loadError = null
        clearRemoval()
    }

    /**
     * Shows a campsite's reviews, unless another campsite was opened meanwhile.
     *
     * @param campsiteId The campsite the reviews belong to.
     * @param list The reviews, newest first.
     */
    fun showReviews(campsiteId: String, list: List<Review>) {
        if (campsiteId != this.campsiteId) return
        reviews = list
        isLoading = false
    }

    /**
     * Shows why a campsite's reviews could not be loaded, unless another campsite was opened meanwhile.
     *
     * @param campsiteId The campsite that failed to load.
     * @param message The error to display.
     */
    fun showLoadError(campsiteId: String, message: String) {
        if (campsiteId != this.campsiteId) return
        isLoading = false
        loadError = message
    }

    /**
     * Opens the confirmation for removing a review.
     *
     * @param review The review to remove.
     */
    fun requestRemoval(review: Review) {
        if (isRemoving) return
        pendingRemoval = review
        removeError = null
    }

    /** Closes the confirmation without removing anything. Does nothing while a removal is running. */
    fun dismissRemoval() {
        if (isRemoving) return
        clearRemoval()
    }

    /** Marks the pending removal as running. */
    fun showRemoving() {
        isRemoving = true
        removeError = null
    }

    /**
     * Takes a removed review out of the list and closes the confirmation.
     *
     * @param reviewId The ID of the removed review.
     */
    fun showRemoved(reviewId: String) {
        reviews = reviews.filterNot { it.id == reviewId }
        clearRemoval()
    }

    /**
     * Keeps the confirmation open with an error so the admin can try again.
     *
     * @param message The error to display.
     */
    fun showRemoveError(message: String) {
        isRemoving = false
        removeError = message
    }

    private fun clearRemoval() {
        pendingRemoval = null
        isRemoving = false
        removeError = null
    }
}
