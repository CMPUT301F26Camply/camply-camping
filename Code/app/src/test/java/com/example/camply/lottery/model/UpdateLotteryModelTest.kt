package com.example.camply.lottery.model

import com.example.camply.campsite.model.Campsite
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for the state held for the owner's lottery list and associated campsites.
 */
class UpdateLotteryModelTest {
    private lateinit var model: UpdateLotteryModel
    private fun lottery(id: String, winners: Int) = Lottery(
        id = id,
        ownerId = "owner-1",
        campsiteIds = listOf("site-1"),
        registrationStart = "2027-05-01",
        registrationEnd = "2027-05-10",
        bookingStart = "2027-05-15",
        bookingEnd = "2027-05-20",
        numberOfWinners = winners,
        lotteryStart = "2027-06-01",
        lotteryEnd = "2027-06-10",
        status = LotteryStatus.OPEN
    )

    @Before
    fun setUp() {
        model = UpdateLotteryModel()
    }

    // Showing lotteries stores them with the campsites and stops loading
    @Test
    fun showLotteries_storesListAndStopsLoading() {
        model.showLoading()
        assertTrue(model.isLoading)

        model.showLotteries(
            listOf(lottery("a", 1)),
            listOf(Campsite(id = "site-1", name = "Pine Ridge"))
        )

        assertEquals(1, model.lotteries.size)
        assertEquals("Pine Ridge", model.ownedCampsites.single().name)
        assertFalse(model.isLoading)
        assertNull(model.errorMessage)
    }

    // An error stops loading and stores the message
    @Test
    fun showError_storesMessageAndStopsLoading() {
        model.showLoading()

        model.showError("offline")

        assertEquals("offline", model.errorMessage)
        assertFalse(model.isLoading)
    }

    /**
     * Verifies that owned and contributed campsites are stored separately and combined
     * for displaying lottery campsite names.
     */
    @Test
    fun showLotteries_storesPartnerCampsites() {
        val owned = Campsite(id = "site-1", name = "Pine Ridge")
        val partner = Campsite(id = "site-2", name = "Lakeside")

        model.showLotteries(
            listOf(lottery("a", 1)),
            listOf(owned),
            listOf(partner)
        )

        assertEquals(listOf(owned), model.ownedCampsites)
        assertEquals(listOf(partner), model.partnerCampsites)
        assertEquals(listOf(owned, partner), model.lotteryCampsites)
        assertFalse(model.isLoading)
        assertNull(model.errorMessage)
    }
}