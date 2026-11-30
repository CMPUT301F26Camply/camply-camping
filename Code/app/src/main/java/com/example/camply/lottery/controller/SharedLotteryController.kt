package com.example.camply.lottery.controller

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.model.getCampsiteNames
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.SharedLotteryModel
import com.example.camply.lottery.repository.LotteryRepository
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException
import com.example.camply.lottery.model.ALBERTA

/**
 * Lets campsite owners add their own campsites to a shared lottery (US 02.04.08).
 *
 * A shared lottery is created by one owner (the host), who controls its dates and winner count
 * through the existing lottery editing. Other owners can only add their own campsites, so nobody's
 * campsite is ever included without that owner's action.
 *
 * @param model The model storing the screen state.
 * @param lotteryRepository The repository used to read and update lotteries.
 * @param campsiteRepository The repository used to read campsites.
 * @param currentDate Provides the current Alberta calendar date.
 */
class SharedLotteryController(
    private val model: SharedLotteryModel,
    private val lotteryRepository: LotteryRepository,
    private val campsiteRepository: CampsiteRepository,
    private val currentDate: () -> LocalDate = { LocalDate.now(ALBERTA) }
) {

    /**
     * Loads the open shared lotteries and the owner's campsites.
     *
     * @param ownerId The signed-in owner's Firebase user ID.
     */
    suspend fun loadSharedLotteries(ownerId: String) {
        model.showLoading()
        try {
            fetch(ownerId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showError(e.message ?: "Could not load shared lotteries.")
        }
    }

    /**
     * Adds one of the owner's campsites to a shared lottery.
     *
     * The campsite must belong to the owner, must not already be in the lottery, and must not
     * duplicate another open lottery on the same stay dates. Contributions are only accepted
     * before registration begins, and hosts must also satisfy the lottery's editing restrictions.
     * The lottery keeps the host's registration, booking and stay periods, so every campsite
     * shares the same settings.
     *
     * @param ownerId The signed-in owner's Firebase user ID.
     * @param lottery The shared lottery to add to.
     * @param campsite The owner's campsite to add.
     */
    suspend fun contributeCampsite(ownerId: String, lottery: Lottery, campsite: Campsite) {
        if (model.isContributing) return
        model.showContributing()

        try {
            val today = currentDate()

            val error = when {
                campsite.ownerId != ownerId -> "You can only add campsites that you own."
                !lottery.canAcceptContributions(today) -> "This lottery is no longer accepting campsite contributions."
                lottery.ownerId == ownerId && !lottery.canEdit(ownerId, today) -> "This lottery can no longer be edited by you."
                campsite.id in lottery.campsiteIds -> "This campsite is already part of the lottery."
                clashesWithAnotherLottery(lottery, campsite) -> "Lottery for these dates already exists"
                else -> null
            }
            if (error != null) {
                model.showContributionError(error)
                return
            }
            lotteryRepository.addCampsite(lottery.id, ownerId, campsite.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            model.showContributionError(e.message ?: "Could not add your campsite.")
            return
        }

        model.showContributed("${campsite.name} was added to the shared lottery.")
        refresh(ownerId)
    }

    private suspend fun clashesWithAnotherLottery(lottery: Lottery, campsite: Campsite): Boolean {
        val proposed = lottery.copy(campsiteIds = listOf(campsite.id))
        return lotteryRepository.getLotteries().any { it.id != lottery.id && proposed.clashesWith(it) }
    }

    private suspend fun fetch(ownerId: String) {
        val owned = campsiteRepository.getCampsitesByOwner(ownerId)
        val shared = lotteryRepository.getSharedLotteries().sortedBy { it.registrationStart }
        val names = shared.associate { it.id to campsiteRepository.getCampsiteNames(it.campsiteIds) }
        model.showLotteries(shared, names, owned)
    }

    // The campsite is already saved, so a failed refresh keeps what is shown instead of an error.
    private suspend fun refresh(ownerId: String) {
        try {
            fetch(ownerId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }
}