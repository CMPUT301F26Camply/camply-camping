package com.example.camply.lottery.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.DateRange

/**
 * Stores the selected lottery and campsite for an entrant's booking.
 * When the lottery lists several campsites, the winner first chooses one of [campsiteChoices].
 * US 01.04.01, US 01.04.02.
 */
class LotteryBookingModel {

    var lotteryId: String? by mutableStateOf(null)
        private set

    var campsite: Campsite? by mutableStateOf(null)
        private set

    var isLoading: Boolean by mutableStateOf(false)
        private set

    var errorMessage: String? by mutableStateOf(null)
        private set

    var stayDates: DateRange? by mutableStateOf(null)
        private set

    /** The campsites a winner can choose from when the lottery lists several (US 01.04.02). */
    var campsiteChoices: List<Campsite> by mutableStateOf(emptyList())
        private set

    /** True while the winner still has to choose which campsite to book. */
    val isChoosingCampsite: Boolean
        get() = campsite == null && campsiteChoices.isNotEmpty()

    /**
     * Clears the previous selection while the campsite is being loaded.
     */
    fun showLoading() {
        lotteryId = null
        campsite = null
        isLoading = true
        errorMessage = null
        stayDates = null
        campsiteChoices = emptyList()
    }

    /**
     * Stores the selected lottery, campsite, and permitted stay dates.
     *
     * @param lottery The selected winning lottery.
     * @param selectedCampsite The campsite linked to the lottery.
     */
    fun showBooking(lottery: Lottery, selectedCampsite: Campsite) {
        lotteryId = lottery.id
        campsite = selectedCampsite
        stayDates = DateRange(lottery.lotteryStart, lottery.lotteryEnd)
        campsiteChoices = emptyList()
        isLoading = false
        errorMessage = null
    }

    /**
     * Displays an error when the campsite cannot be loaded.
     *
     * @param message The error message to display.
     */
    fun showError(message: String) {
        lotteryId = null
        campsite = null
        isLoading = false
        errorMessage = message
        stayDates = null
        campsiteChoices = emptyList()
    }

    /**
     * Clears the selected booking when returning to My Lotteries.
     */
    fun clearBooking() {
        lotteryId = null
        campsite = null
        isLoading = false
        errorMessage = null
        stayDates = null
        campsiteChoices = emptyList()
    }

    /**
     * Stores the campsites of a multiple campsite lottery so the winner can choose one (US 01.04.02).
     *
     * @param lottery The selected winning lottery.
     * @param campsites The lottery's campsites that still exist.
     */
    fun showCampsiteChoices(lottery: Lottery, campsites: List<Campsite>) {
        lotteryId = lottery.id
        campsite = null
        campsiteChoices = campsites
        stayDates = DateRange(lottery.lotteryStart, lottery.lotteryEnd)
        isLoading = false
        errorMessage = null
    }

    /**
     * Stores the campsite the winner chose to book. Campsites that were not offered are ignored.
     *
     * @param chosen The campsite the winner selected.
     */
    fun chooseCampsite(chosen: Campsite) {
        if (campsiteChoices.none { it.id == chosen.id }) return
        campsite = chosen
        campsiteChoices = emptyList()
    }
}