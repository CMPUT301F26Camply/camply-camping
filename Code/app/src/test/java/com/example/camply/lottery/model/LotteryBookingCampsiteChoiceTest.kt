package com.example.camply.lottery.model

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.controller.LotteryBookingController
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryBookingModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests that winners of a multiple campsite lottery choose which campsite to book (US 01.04.02). */
class LotteryBookingCampsiteChoiceTest {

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

    private val pine = Campsite(id = "c1", name = "Pine Ridge", ownerId = "o1")
    private val lake = Campsite(id = "c2", name = "Lakeview", ownerId = "o2")
    private fun lottery(vararg ids: String) =
        Lottery(id = "l1", campsiteIds = ids.toList(), lotteryStart = "2027-05-01", lotteryEnd = "2027-05-03")

    private fun controller(model: LotteryBookingModel) =
        LotteryBookingController(model, FakeCampsites(listOf(pine, lake)))

    @Test
    fun singleCampsiteLottery_goesStraightToBooking() = runBlocking {
        val model = LotteryBookingModel()
        controller(model).loadBooking(lottery("c1"))
        assertEquals("c1", model.campsite?.id)
        assertFalse(model.isChoosingCampsite)
    }

    @Test
    fun multipleCampsiteLottery_offersEveryCampsiteInsteadOfTheFirst() = runBlocking {
        val model = LotteryBookingModel()
        controller(model).loadBooking(lottery("c1", "c2"))
        assertNull(model.campsite)
        assertTrue(model.isChoosingCampsite)
        assertEquals(listOf("c1", "c2"), model.campsiteChoices.map { it.id })
    }

    @Test
    fun choosingACampsite_startsBookingForThatCampsite() = runBlocking {
        val model = LotteryBookingModel()
        val controller = controller(model)
        controller.loadBooking(lottery("c1", "c2"))
        controller.onCampsiteChosen(lake)
        assertEquals("c2", model.campsite?.id)
        assertEquals("l1", model.lotteryId)
        assertFalse(model.isChoosingCampsite)
    }

    @Test
    fun aCampsiteThatWasNotOffered_isIgnored() = runBlocking {
        val model = LotteryBookingModel()
        val controller = controller(model)
        controller.loadBooking(lottery("c1", "c2"))
        controller.onCampsiteChosen(Campsite(id = "other", name = "Elsewhere"))
        assertNull(model.campsite)
        assertTrue(model.isChoosingCampsite)
    }

    @Test
    fun lotteryWithoutCampsites_showsAnError() = runBlocking {
        val model = LotteryBookingModel()
        controller(model).loadBooking(lottery())
        assertEquals("No campsite is linked to this lottery.", model.errorMessage)
    }
}