package com.example.camply.lottery.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.camply.campsite.model.Campsite

/**
 * Stores the state of the shared lotteries screen (US 02.04.08).
 *
 * The screen lists open lotteries that other owners may add their campsites to, and lets the
 * signed-in owner add their own campsites to them.
 */
class SharedLotteryModel {

    var lotteries: List<Lottery> by mutableStateOf(emptyList())
        private set

    /** Names of each lottery's campsites, keyed by lottery ID. */
    var campsiteNames: Map<String, List<String>> by mutableStateOf(emptyMap())
        private set

    /** The signed-in owner's own campsites, the only ones they can add. */
    var ownedCampsites: List<Campsite> by mutableStateOf(emptyList())
        private set

    var isLoading: Boolean by mutableStateOf(false)
        private set

    var errorMessage: String? by mutableStateOf(null)
        private set

    var isContributing: Boolean by mutableStateOf(false)
        private set

    var actionError: String? by mutableStateOf(null)
        private set

    var confirmation: String? by mutableStateOf(null)
        private set

    /**
     * Returns the names of a lottery's campsites.
     *
     * @param lottery The lottery to describe.
     * @return The names that could be loaded.
     */
    fun namesOf(lottery: Lottery): List<String> = campsiteNames[lottery.id].orEmpty()

    /**
     * Returns the owner's campsites that are not in the lottery yet.
     *
     * @param lottery The lottery to add to.
     * @return The campsites the owner can still add.
     */
    fun campsitesAvailableFor(lottery: Lottery): List<Campsite> =
        ownedCampsites.filter { it.id !in lottery.campsiteIds }

    /** Updates the model while the shared lotteries are loading. */
    fun showLoading() {
        isLoading = true
        errorMessage = null
    }

    /**
     * Stores the loaded shared lotteries.
     *
     * @param list The open shared lotteries.
     * @param names Campsite names keyed by lottery ID.
     * @param campsites The signed-in owner's campsites.
     */
    fun showLotteries(list: List<Lottery>, names: Map<String, List<String>>, campsites: List<Campsite>) {
        lotteries = list
        campsiteNames = names
        ownedCampsites = campsites
        isLoading = false
        errorMessage = null
    }

    /** @param message Why the shared lotteries could not be loaded. */
    fun showError(message: String) {
        isLoading = false
        errorMessage = message
    }

    /** Marks a campsite as being added and clears old messages. */
    fun showContributing() {
        isContributing = true
        actionError = null
        confirmation = null
    }

    /** @param message The success message to display. */
    fun showContributed(message: String) {
        isContributing = false
        confirmation = message
    }

    /** @param message Why the campsite could not be added. */
    fun showContributionError(message: String) {
        isContributing = false
        actionError = message
    }
}