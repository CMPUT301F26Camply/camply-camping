package com.example.camply.lottery.controller

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.UpdateLotteryModel
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.lottery.repository.LotteryRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Loads the owner's open lotteries and their associated campsites, including campsites
 * contributed by other owners.
 *
 * @param model the state the view is showing
 * @param lotteryRepository where lotteries are loaded from and saved to
 * @param campsiteRepository where the owner's campsites are loaded from
 */

class UpdateLotteryController (
    private val model: UpdateLotteryModel,
    private val lotteryRepository: LotteryRepository,
    private val campsiteRepository: CampsiteRepository
) {
    /** @param ownerId the Firebase uid of the signed-in owner */
    suspend fun loadLotteries(ownerId: String) {
        model.showLoading()
        try {
            val open = lotteryRepository.getLotteriesByOwner(ownerId)
                .filter { it.status == LotteryStatus.OPEN }
                .sortedBy { it.registrationStart }
            val owned = campsiteRepository.getCampsitesByOwner(ownerId)
            model.showLotteries(open, owned, findPartnerCampsites(open, owned))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showError(e.message ?: "Could not load your lotteries.")
        }
    }

    /**
     * Loads the campsites of other owners that were added to these lotteries (US 02.04.08).
     *
     * @param lotteries the owner's lotteries
     * @param owned the owner's own campsites, which do not need to be loaded again
     * @return the partner campsites that still exist
     */
    private suspend fun findPartnerCampsites(lotteries: List<Lottery>, owned: List<Campsite>): List<Campsite> =
        lotteries.flatMap { it.campsiteIds }.distinct()
            .filter { id -> owned.none { it.id == id } }
            .mapNotNull { campsiteRepository.getCampsite(it) }
}