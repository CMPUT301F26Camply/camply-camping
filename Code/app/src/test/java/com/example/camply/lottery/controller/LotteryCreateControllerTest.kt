package com.example.camply.lottery.controller

import com.example.camply.campsite.model.Campsite
import com.example.camply.campsite.model.CampsiteRepository
import com.example.camply.campsite.service.PreparedCampsiteImages
import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryCreateModel
import com.example.camply.lottery.model.LotteryStatus
import com.example.camply.lottery.repository.LotteryRepository
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/**
 * Unit tests for creating an owner lottery.
 * US 02.04.01, US 02.04.02, US 02.04.03, US 02.04.04, US 02.04.05.
 */
class LotteryCreateControllerTest {

    private lateinit var model: LotteryCreateModel
    private lateinit var lotteries: FakeLotteryRepository
    private lateinit var campsites: FakeCampsiteRepository
    private lateinit var controller: LotteryCreateController

    @Before
    fun setUp() {
        model = LotteryCreateModel()
        lotteries = FakeLotteryRepository()
        campsites = FakeCampsiteRepository()
        controller = LotteryCreateController(model, lotteries, campsites) {
            LocalDate.of(2026, 10, 31)
        }
    }

    @Test
    fun createLottery_validForm_savesOwnedCampsitePeriodsAndWinners() = runBlocking {
        campsites.owned += Campsite(id = "site-1", ownerId = "owner-1")
        controller.loadOwnedCampsites("owner-1")
        controller.onCampsiteSelected("site-1")
        controller.onRegistrationStart("2026-11-01")
        controller.onRegistrationEnd("2026-11-05")
        controller.onBookingStart("2026-11-06")
        controller.onBookingEnd("2026-11-10")
        controller.onStayFrom("2026-12-01")
        controller.onStayTo("2026-12-05")
        controller.onWinnerCount("2")

        controller.createLottery("owner-1")

        assertEquals(1, lotteries.created.size)
        assertEquals(
            Lottery(
                lotteryStart = "2026-12-01",
                lotteryEnd = "2026-12-05",
                ownerId = "owner-1",
                campsiteIds = listOf("site-1"),
                registrationStart = "2026-11-01",
                registrationEnd = "2026-11-05",
                bookingStart = "2026-11-06",
                bookingEnd = "2026-11-10",
                numberOfWinners = 2,
                status = LotteryStatus.OPEN,
                participantOwnerIds = listOf("owner-1") // the creating owner is a participant by default
            ),
            lotteries.created.single()
        )
        assertEquals("new-id", model.savedId)
        assertNull(model.errorMessage)
    }

    @Test
    fun createLottery_noCampsiteSelected_doesNotSave() = runBlocking {
        fillValidForm()
        controller.onCampsiteSelected("site-1")

        controller.createLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals("Select at least one campsite.", model.errorMessage)
    }

    @Test
    fun createLottery_registrationEndBeforeStart_doesNotSave() = runBlocking {
        fillValidForm()
        controller.onRegistrationEnd("2026-10-01")

        controller.createLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals("Registration end must be on or after registration start.", model.errorMessage)
    }

    @Test
    fun createLottery_bookingEndBeforeStart_doesNotSave() = runBlocking {
        fillValidForm()
        controller.onBookingEnd("2026-11-01")

        controller.createLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals("Booking end must be on or after booking start.", model.errorMessage)
    }

    @Test
    fun createLottery_winnerCountBelowOne_doesNotSave() = runBlocking {
        fillValidForm()
        controller.onWinnerCount("0")

        controller.createLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals("Winner count must be at least 1.", model.errorMessage)
    }
    @Test
    fun createLottery_lotteryEndBeforeStart_doesNotSave() = runBlocking {
        fillValidForm()
        controller.onStayTo("2026-11-01")

        controller.createLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals("Stay end must be on or after stay start.", model.errorMessage)
    }

    @Test
    fun createLottery_lotteryDateNotARealDay_doesNotSave() = runBlocking {
        fillValidForm()
        controller.onStayFrom("2026-02-31")

        controller.createLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals("Enter a valid stay period.", model.errorMessage)
    }

    // testing for multiple campsites in lottery
    @Test
    fun createLottery_ForMultipleCampsitesTest() = runBlocking {
        fillValidForm()
        campsites.owned += Campsite(id = "site-2", ownerId = "owner-1")
        controller.loadOwnedCampsites("owner-1")
        controller.onCampsiteSelected("site-2")
        controller.createLottery("owner-1")

        assertEquals(1, lotteries.created.size)
        assertEquals(listOf("site-1", "site-2"), lotteries.created.single().campsiteIds)
        assertNull(model.errorMessage)

    }

    /**
     * Verifies that a lottery can be created with a limited waitlist capacity (US 02.04.07).
     */
    @Test
    fun createLottery_limitedCapacity_savesCapacity() = runBlocking {
        fillValidForm()
        controller.onHasWaitlistCapacityChanged(true)
        controller.onWaitlistCapacityChanged("25")

        controller.saveLottery("owner-1")

        assertEquals(1, lotteries.created.size)
        assertEquals(25L, lotteries.created.single().waitlistCapacity)
        assertNull(model.errorMessage)
    }

    /**
     * Verifies that a decimal waitlist capacity is rejected.
     */
    @Test
    fun createLottery_invalidCapacity_doesNotSave() = runBlocking {
        fillValidForm()
        controller.onHasWaitlistCapacityChanged(true)
        controller.onWaitlistCapacityChanged("1.5")

        controller.saveLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals("Waitlist capacity must be at least 1.", model.errorMessage)
    }

    /**
     * Verifies that campsite preselection initializes a new lottery with multiple unique campsite IDs (US 02.04.02).
     */
    @Test
    fun startCreation_preselectedCampsites_initializesSelection() {
        controller.startCreation(listOf("site-1", "site-2", "site-1"))

        assertEquals(listOf("site-1", "site-2"), model.selectedCampsiteIds)
        assertNull(model.editingLottery)
    }

    /**
     * Verifies that editing updates the existing lottery instead of creating a duplicate (US 02.04.06, US 02.04.07).
     */
    @Test
    fun saveLottery_editing_updatesExistingLottery() = runBlocking {
        fillValidForm()

        val existing = model.toLottery("owner-1").copy(id = "lottery-1")
        lotteries.existing.add(existing)

        controller.startEditing(existing)
        controller.onWinnerCount("4")
        controller.onHasWaitlistCapacityChanged(true)
        controller.onWaitlistCapacityChanged("25")

        controller.saveLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals(1, lotteries.updated.size)
        assertEquals(
            existing.copy(
                numberOfWinners = 4,
                waitlistCapacity = 25L
            ),
            lotteries.updated.single()
        )
        assertEquals("lottery-1", model.savedId)
        assertNull(model.errorMessage)
    }

    /**
     * Verifies that lottery settings cannot be edited once registration has started.
     */
    @Test
    fun saveLottery_registrationStarted_doesNotUpdate() = runBlocking {
        fillValidForm()

        val existing = model.toLottery("owner-1").copy(
            id = "lottery-1",
            registrationStart = "2026-10-31"
        )
        lotteries.existing.add(existing)

        controller.startEditing(existing)
        controller.onWinnerCount("4")

        controller.saveLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertTrue(lotteries.updated.isEmpty())
        assertEquals(
            "This lottery can no longer be edited by you.",
            model.errorMessage
        )
    }

    /**
     * Verifies that the host can remove a contributed campsite
     * while retaining the original membership for repository validation.
     */
    @Test
    fun saveLottery_removeContributedCampsite_updatesSelection() = runBlocking {
        fillValidForm()

        val existing = model.toLottery("owner-1").copy(
            id = "lottery-1",
            registrationStart = "2026-11-03",
            shared = true,
            campsiteIds = listOf("site-1", "site-2"),
            participantOwnerIds = listOf("owner-1", "owner-2")
        )

        lotteries.existing.add(existing)

        controller.startEditing(existing)
        controller.onCampsiteSelected("site-2")
        controller.saveLottery("owner-1")

        assertTrue(lotteries.created.isEmpty())
        assertEquals(1, lotteries.updated.size)

        assertEquals(
            listOf("site-1"),
            lotteries.updated.single().campsiteIds
        )

        assertEquals(
            listOf("site-1", "site-2"),
            lotteries.originalCampsiteIdsReceived
        )

        assertNull(model.errorMessage)
    }

    /**
     * Verifies that the host cannot add a campsite belonging
     * to another owner that was not already part of the lottery.
     */
    @Test
    fun saveLottery_addUnownedCampsite_doesNotUpdate() = runBlocking {
        fillValidForm()

        val existing = model.toLottery("owner-1").copy(
            id = "lottery-1"
        )

        lotteries.existing.add(existing)

        controller.startEditing(existing)
        controller.onCampsiteSelected("site-2")
        controller.saveLottery("owner-1")

        assertTrue(lotteries.updated.isEmpty())
        assertEquals(
            "You can only add your own campsites.",
            model.errorMessage
        )
    }

    private suspend fun fillValidForm() {
        campsites.owned += Campsite(id = "site-1", ownerId = "owner-1")
        controller.loadOwnedCampsites("owner-1")
        controller.onCampsiteSelected("site-1")
        controller.onRegistrationStart("2026-11-01")
        controller.onRegistrationEnd("2026-11-05")
        controller.onStayFrom("2026-12-01")
        controller.onStayTo("2026-12-05")
        controller.onBookingStart("2026-11-06")
        controller.onBookingEnd("2026-11-10")
        controller.onWinnerCount("2")
    }

    private class FakeLotteryRepository : LotteryRepository {
        val created = mutableListOf<Lottery>()
        val existing = mutableListOf<Lottery>()
        val updated = mutableListOf<Lottery>()
        var originalCampsiteIdsReceived: List<String> = emptyList()
        val testGetLottery = false

        override suspend fun getLotteries(): List<Lottery> {
            if(testGetLottery) {
                throw RuntimeException("Runtime Error")

            }
            return existing + created
        }
        override suspend fun getLottery(id: String): Lottery? = (existing + created).find { it.id == id }
        override suspend fun create(lottery: Lottery): String {
            created += lottery
            return "new-id"
        }
        override suspend fun getJoinedLotteries(entrantId: String): List<Lottery> = emptyList()

        /**
         * Updates an existing lottery in the fake repository.
         *
         * @param lottery The lottery containing the updated settings.
         * @param originalCampsiteIds The campsite IDs present before editing.
         */
        override suspend fun updateLottery(
            lottery: Lottery,
            originalCampsiteIds: List<String>
        ) {
            val index = existing.indexOfFirst { it.id == lottery.id }
            require(index >= 0) { "Lottery not found." }

            originalCampsiteIdsReceived = originalCampsiteIds.toList()

            existing[index] = lottery
            updated.add(lottery)
        }
    }

    private class FakeCampsiteRepository : CampsiteRepository {
        val owned = mutableListOf<Campsite>()

        override suspend fun getCampsites(): List<Campsite> = owned
        override suspend fun getCampsite(id: String): Campsite? = owned.find { it.id == id }
        override suspend fun getCampsitesByOwner(ownerId: String): List<Campsite> =
            owned.filter { it.ownerId == ownerId }
        override suspend fun saveCampsite(
            campsite: Campsite,
            photosToSave: Map<String, PreparedCampsiteImages>,
            photosToRemove: List<String>
        ): String = error("not used")

        override suspend fun getCampsitePreview(
            campsiteId: String,
            photoId: String
        ): ByteArray? = null

        override suspend fun getCampsitePhoto(
            campsiteId: String,
            photoId: String
        ): ByteArray? = null

        override suspend fun deleteCampsite(id: String) = error("not used")
    }

}