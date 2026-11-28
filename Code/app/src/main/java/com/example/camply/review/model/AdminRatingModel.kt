package com.example.camply.review.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * One rating as the admin sees it, with the name of the entrant who gave it.
 *
 * @property entrantId Firebase user ID of the entrant who gave the rating.
 * @property name The entrant's name, or null if they could not be found.
 * @property value The star value, from 1 to 5.
 */
data class AdminRating(
    val entrantId: String,
    val name: String?,
    val value: Int
)

/**
 * Stores the ratings an admin sees on a campsite's details screen,
 * and the rating they are removing (US 03.09.01).
 */
class AdminRatingModel {

    /** The campsite whose ratings are shown. */
    var campsiteId: String? by mutableStateOf(null)
        private set

    var ratings: List<AdminRating> by mutableStateOf(emptyList())
        private set

    var isLoading: Boolean by mutableStateOf(false)
        private set

    var loadError: String? by mutableStateOf(null)
        private set

    /** Whether the admin opened the list of individual ratings. */
    var isShowingRatings: Boolean by mutableStateOf(false)
        private set

    /** The rating the admin was asked to confirm removing, or null if no dialog is open. */
    var pendingRemoval: AdminRating? by mutableStateOf(null)
        private set

    var isRemoving: Boolean by mutableStateOf(false)
        private set

    var removeError: String? by mutableStateOf(null)
        private set

    /** Average of the campsite's ratings, or 0.0 if there are none. */
    val averageRating: Double
        get() = if (ratings.isEmpty()) 0.0 else ratings.map { it.value }.average()

    /**
     * Shows the loading state for a campsite's ratings.
     *
     * @param campsiteId The campsite being loaded.
     */
    fun showLoading(campsiteId: String) {
        this.campsiteId = campsiteId
        ratings = emptyList()
        isLoading = true
        loadError = null
        isShowingRatings = false
        clearRemoval()
    }

    /**
     * Shows a campsite's ratings, unless another campsite was opened meanwhile.
     *
     * @param campsiteId The campsite the ratings belong to.
     * @param list The ratings with their entrants' names.
     */
    fun showRatings(campsiteId: String, list: List<AdminRating>) {
        if (campsiteId != this.campsiteId) return
        ratings = list
        isLoading = false
    }

    /**
     * Shows why a campsite's ratings could not be loaded, unless another campsite was opened meanwhile.
     *
     * @param campsiteId The campsite that failed to load.
     * @param message The error to display.
     */
    fun showLoadError(campsiteId: String, message: String) {
        if (campsiteId != this.campsiteId) return
        isLoading = false
        loadError = message
    }

    /** Opens or closes the list of individual ratings. */
    fun toggleRatings() {
        isShowingRatings = !isShowingRatings
    }

    /**
     * Opens the confirmation for removing a rating.
     *
     * @param rating The rating to remove.
     */
    fun requestRemoval(rating: AdminRating) {
        if (isRemoving) return
        pendingRemoval = rating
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
     * Takes a removed rating out of the list, which also updates the average, and closes the confirmation.
     *
     * @param entrantId The ID of the entrant whose rating was removed.
     */
    fun showRemoved(entrantId: String) {
        ratings = ratings.filterNot { it.entrantId == entrantId }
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
