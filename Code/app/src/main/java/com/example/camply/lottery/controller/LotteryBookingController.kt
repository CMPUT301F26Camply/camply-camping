package com.example.camply.lottery.controller

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryBookingModel
import kotlin.coroutines.cancellation.CancellationException


/**
 * Handles loading the campsites when an entrant chooses to book a winning lottery.
 * A lottery with several campsites lets the winner choose which one to book.
 * US 01.04.01, US 01.04.02.
 *
 * @param model The model storing the selected lottery and campsite.
 * @param campsiteRepository The repository used to retrieve campsite information.
 */
class LotteryBookingController(
    private val model: LotteryBookingModel,
    private val campsiteRepository: CampsiteRepository
) {

    /**
     * Loads the campsites associated with a lottery and prepares the booking screen.
     *
     * One campsite goes straight to booking. Several campsites are offered to the winner to choose from.
     *
     * @param lottery The lottery selected by the entrant.
     */
    suspend fun loadBooking(lottery: Lottery) {
        model.showLoading()

        try {
            if (lottery.campsiteIds.isEmpty()) {
                model.showError("No campsite is linked to this lottery.")
                return
            }

            val campsites = lottery.campsiteIds.mapNotNull { campsiteRepository.getCampsite(it) }

            when (campsites.size) {
                0 -> model.showError("Campsite not found.")
                1 -> model.showBooking(lottery, campsites.single())
                else -> model.showCampsiteChoices(lottery, campsites)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showError(e.message ?: "Could not load campsite.")
        }
    }

    /**
     * Clears the selected booking when the entrant returns to My Lotteries.
     */
    fun clearBooking() {
        model.clearBooking()
    }

    /**
     * Records which campsite of a multiple campsite lottery the winner wants to book (US 01.04.02).
     *
     * @param campsite One of the campsites that was offered.
     */
    fun onCampsiteChosen(campsite: Campsite) {
        model.chooseCampsite(campsite)
    }
}