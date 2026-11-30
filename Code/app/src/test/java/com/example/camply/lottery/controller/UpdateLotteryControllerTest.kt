package com.example.camply.lottery.controller

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.UpdateLotteryModel
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.lottery.repository.LotteryRepository
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for loading an owner's open lotteries
 * and their associated campsites.
 */
class UpdateLotteryControllerTest {

    private lateinit var model: UpdateLotteryModel
    private lateinit var lotteries: MockLotteryRepository
    private lateinit var campsites: MockCampsiteRepository
    private lateinit var controller: UpdateLotteryController

    @Before
    fun setUp() {
        model = UpdateLotteryModel()
        lotteries = MockLotteryRepository()
        campsites = MockCampsiteRepository()
        campsites.owned += Campsite(id = "site-1", name = "Pine Ridge", ownerId = "owner-1")
        controller = UpdateLotteryController(model, lotteries, campsites)
    }

    private fun lottery(
        id: String = "lottery-1",
        ownerId: String = "owner-1",
        campsiteIds: List<String> = listOf("site-1"),
        registrationStart: String = "2027-05-01",
        registrationEnd: String = "2027-05-10",
        status: LotteryStatus = LotteryStatus.OPEN
    ) = Lottery(
        id = id,
        ownerId = ownerId,
        campsiteIds = campsiteIds,
        registrationStart = registrationStart,
        registrationEnd = registrationEnd,
        bookingStart = "2027-05-15",
        bookingEnd = "2027-05-20",
        numberOfWinners = 2,
        lotteryStart = "2027-06-01",
        lotteryEnd = "2027-06-10",
        status = status
    )

    // Only this owner's open lotteries are shown, earliest registration first
    @Test
    fun loadLotteries_showsOnlyOwnersOpenLotteriesInOrder() = runBlocking {
        lotteries.stored += lottery(
            id = "late",
            registrationStart = "2027-08-01",
            registrationEnd = "2027-08-10"
        )
        lotteries.stored += lottery(
            id = "early",
            registrationStart = "2027-03-01",
            registrationEnd = "2027-03-10"
        )
        lotteries.stored += lottery(id = "other-owner", ownerId = "owner-2")

        lotteries.stored += lottery(id = "closed",status = LotteryStatus.CLOSED)

        controller.loadLotteries("owner-1")

        assertEquals(listOf("early", "late"), model.lotteries.map { it.id })
        assertEquals("site-1", model.ownedCampsites.single().id)
        assertFalse(model.isLoading)
    }

    // A failed load shows the error and stops the spinner
    @Test
    fun loadLotteries_failure_setsError() = runBlocking {
        lotteries.failOnGet = true

        controller.loadLotteries("owner-1")

        assertEquals("offline", model.errorMessage)
        assertFalse(model.isLoading)
        assertTrue(model.lotteries.isEmpty())
    }

    /**
     * Verifies that contributed campsites are loaded alongside the owner's own campsites (US 02.04.08).
     */
    @Test
    fun loadLotteries_loadsPartnerCampsites() = runBlocking {
        campsites.owned += Campsite(
            id = "site-2",
            name = "Lakeside",
            ownerId = "owner-2"
        )

        lotteries.stored += lottery(
            campsiteIds = listOf("site-1", "site-2")
        ).copy(
            shared = true,
            participantOwnerIds = listOf("owner-1", "owner-2")
        )

        controller.loadLotteries("owner-1")

        assertEquals(listOf("site-1"), model.ownedCampsites.map { it.id })
        assertEquals(listOf("site-2"), model.partnerCampsites.map { it.id })
        assertEquals(
            listOf("site-1", "site-2"),
            model.lotteryCampsites.map { it.id }
        )
        assertFalse(model.isLoading)
        assertNull(model.errorMessage)
    }

    private class MockLotteryRepository : LotteryRepository {
        val stored = mutableListOf<Lottery>()
        var failOnGet = false

        override suspend fun getLotteries(): List<Lottery> {
            if (failOnGet) throw RuntimeException("offline")
            return stored
        }

        override suspend fun getLottery(id: String): Lottery? = stored.find { it.id == id }

        override suspend fun create(lottery: Lottery): String = "new-id"

        override suspend fun getJoinedLotteries(entrantId: String): List<Lottery> = emptyList()

        override suspend fun getLotteriesByOwner(ownerId: String): List<Lottery> {
            if (failOnGet) throw RuntimeException("offline")
            return stored.filter { it.ownerId == ownerId }
        }
    }

    private class MockCampsiteRepository : CampsiteRepository {
        val owned = mutableListOf<Campsite>()

        override suspend fun getCampsites(): List<Campsite> = owned

        override suspend fun getCampsite(id: String): Campsite? = owned.find { it.id == id }

        override suspend fun getCampsitesByOwner(ownerId: String): List<Campsite> =
            owned.filter { it.ownerId == ownerId }

        override suspend fun saveCampsite(
            campsite: Campsite,
            photosToSave: Map<String, PreparedCampsiteImages>,
            photosToRemove: List<String>
        ): String = campsite.id

        override suspend fun deleteCampsite(id: String) {}

        override suspend fun getCampsitePreview(
            campsiteId: String,
            photoId: String
        ): ByteArray? = null

        override suspend fun getCampsitePhoto(campsiteId: String, photoId: String): ByteArray? =
            null
    }
}
