package com.example.camply.lottery

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.SharedLotteryController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.lottery.model.SharedLotteryModel
import com.example.camply.lottery.repository.LotteryRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests owners adding their campsites to a shared lottery (US 02.04.08). */
class SharedLotteryControllerTest {

    private class FakeLotteries(val shared: List<Lottery>, val all: List<Lottery> = shared) : LotteryRepository {
        val added = mutableListOf<Triple<String, String, String>>()
        override suspend fun getLotteries() = all
        override suspend fun getLottery(id: String): Lottery? = all.firstOrNull { it.id == id }
        override suspend fun create(lottery: Lottery) = "new"
        override suspend fun getJoinedLotteries(entrantId: String) = emptyList<Lottery>()
        override suspend fun getSharedLotteries() = shared
        override suspend fun addCampsite(lotteryId: String, ownerId: String, campsiteId: String) {
            added += Triple(lotteryId, ownerId, campsiteId)
        }
    }

    private class FakeCampsites(val campsites: List<Campsite>) : CampsiteRepository {
        override suspend fun getCampsites() = campsites
        override suspend fun getCampsite(id: String) = campsites.firstOrNull { it.id == id }
        override suspend fun getCampsitesByOwner(ownerId: String) = campsites.filter { it.ownerId == ownerId }
        override suspend fun saveCampsite(
            campsite: Campsite,
            photosToSave: Map<String, PreparedCampsiteImages>,
            photosToRemove: List<String>
        ) = campsite.id
        override suspend fun getCampsitePreview(campsiteId: String, photoId: String): ByteArray? = null
        override suspend fun getCampsitePhoto(campsiteId: String, photoId: String): ByteArray? = null
        override suspend fun deleteCampsite(id: String) {}
    }

    private val hostCampsite = Campsite(id = "c1", name = "Pine", ownerId = "o1")
    private val myCampsite = Campsite(id = "c2", name = "Lake", ownerId = "o2")
    private val lottery = Lottery(
        id = "l1", ownerId = "o1", campsiteIds = listOf("c1"), participantOwnerIds = listOf("o1"),
        lotteryStart = "2027-05-01", lotteryEnd = "2027-05-03", status = LotteryStatus.OPEN, shared = true
    )

    private fun controller(lotteries: FakeLotteries, model: SharedLotteryModel) =
        SharedLotteryController(model, lotteries, FakeCampsites(listOf(hostCampsite, myCampsite)))

    @Test
    fun ownerCanAddOwnCampsite() = runBlocking {
        val lotteries = FakeLotteries(listOf(lottery))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", lottery, myCampsite)
        assertEquals(listOf(Triple("l1", "o2", "c2")), lotteries.added)
        assertNotNull(model.confirmation)
    }

    @Test
    fun ownerCannotAddSomeoneElsesCampsite() = runBlocking {
        val lotteries = FakeLotteries(listOf(lottery))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", lottery, hostCampsite)
        assertTrue(lotteries.added.isEmpty())
        assertNotNull(model.actionError)
    }

    @Test
    fun duplicateListingOnSameDatesIsRejected() = runBlocking {
        val other = lottery.copy(id = "l2", ownerId = "o2", campsiteIds = listOf("c2"))
        val lotteries = FakeLotteries(listOf(lottery), listOf(lottery, other))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", lottery, myCampsite)
        assertTrue(lotteries.added.isEmpty())
        assertEquals("Lottery for these dates already exists", model.actionError)
    }

    @Test
    fun clashesWith_ignoresClosedLotteriesAndOtherDates() {
        assertFalse(lottery.clashesWith(lottery.copy(status = LotteryStatus.DRAWN)))
        assertFalse(lottery.clashesWith(lottery.copy(lotteryEnd = "2027-05-04")))
        assertTrue(lottery.clashesWith(lottery.copy(id = "x")))
    }
}