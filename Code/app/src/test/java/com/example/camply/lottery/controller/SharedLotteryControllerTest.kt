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
import java.time.LocalDate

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
        registrationStart = "2027-03-01", registrationEnd = "2027-03-10",
        bookingStart = "2027-04-01", bookingEnd = "2027-04-10",
        lotteryStart = "2027-05-01", lotteryEnd = "2027-05-03", status = LotteryStatus.OPEN, shared = true
    )

    private fun controller(
        lotteries: FakeLotteries,
        model: SharedLotteryModel,
        today: LocalDate = LocalDate.of(2027, 2, 27)
    ) = SharedLotteryController(model, lotteries, FakeCampsites(listOf(hostCampsite, myCampsite))) { today }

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

    /**
     * Checks that a campsite already included in a lottery cannot be added again.
     */
    @Test
    fun ownerCannotAddCampsiteAlreadyIncluded() = runBlocking {
        val sharedLottery = lottery.copy(
            campsiteIds = listOf("c1", "c2"),
            participantOwnerIds = listOf("o1", "o2")
        )
        val lotteries = FakeLotteries(listOf(sharedLottery))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", sharedLottery, myCampsite)

        assertTrue(lotteries.added.isEmpty())
        assertEquals("This campsite is already part of the lottery.", model.actionError)
    }

    /**
     * Checks that partially overlapping lottery stay dates do not prevent
     * an owner from contributing their campsite.
     */
    @Test
    fun partiallyOverlappingStayDatesAreAllowed() = runBlocking {
        val other = lottery.copy(
            id = "l2", ownerId = "o2", campsiteIds = listOf("c2"),
            lotteryStart = "2027-05-02", lotteryEnd = "2027-05-05"
        )
        val lotteries = FakeLotteries(listOf(lottery), listOf(lottery, other))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", lottery, myCampsite)

        assertEquals(listOf(Triple("l1", "o2", "c2")), lotteries.added)
        assertNotNull(model.confirmation)
    }

    /**
     * Checks that a previous closed lottery does not prevent
     * an owner from contributing their campsite.
     */
    @Test
    fun closedLotteryDoesNotPreventContribution() = runBlocking {
        val other = lottery.copy(
            id = "l2", ownerId = "o2", campsiteIds = listOf("c2"),
            status = LotteryStatus.CLOSED
        )
        val lotteries = FakeLotteries(listOf(lottery), listOf(lottery, other))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", lottery, myCampsite)

        assertEquals(listOf(Triple("l1", "o2", "c2")), lotteries.added)
        assertNotNull(model.confirmation)
    }

    /**
     * Checks that loading shared lotteries retrieves only the signed-in
     * owner's campsites as available contributions.
     */
    @Test
    fun loadSharedLotteries_loadsOwnedCampsites() = runBlocking {
        val lotteries = FakeLotteries(listOf(lottery))
        val model = SharedLotteryModel()
        controller(lotteries, model).loadSharedLotteries("o2")

        assertEquals(listOf(lottery), model.lotteries)
        assertEquals(listOf(myCampsite), model.ownedCampsites)
        assertEquals(listOf(myCampsite), model.campsitesAvailableFor(lottery))
        assertEquals(listOf("Pine"), model.namesOf(lottery))
        assertFalse(model.isLoading)
    }

    /**
     * Checks that owners cannot contribute campsites once registration begins.
     */
    @Test
    fun contributionAfterRegistrationStartsIsRejected() = runBlocking {
        val lotteries = FakeLotteries(listOf(lottery))
        val model = SharedLotteryModel()
        controller(lotteries, model, LocalDate.of(2027, 3, 1))
            .contributeCampsite("o2", lottery, myCampsite)

        assertTrue(lotteries.added.isEmpty())
        assertEquals("This lottery is no longer accepting campsite contributions.", model.actionError)
    }

    /**
     * Checks that owners cannot contribute campsites to a non-shared lottery.
     */
    @Test
    fun contributionToNonSharedLotteryIsRejected() = runBlocking {
        val privateLottery = lottery.copy(shared = false)
        val lotteries = FakeLotteries(listOf(privateLottery))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", privateLottery, myCampsite)

        assertTrue(lotteries.added.isEmpty())
        assertEquals("This lottery is no longer accepting campsite contributions.", model.actionError)
    }

    /**
     * Checks that owners cannot contribute campsites to a closed lottery.
     */
    @Test
    fun contributionToClosedLotteryIsRejected() = runBlocking {
        val closedLottery = lottery.copy(status = LotteryStatus.CLOSED)
        val lotteries = FakeLotteries(listOf(closedLottery))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o2", closedLottery, myCampsite)

        assertTrue(lotteries.added.isEmpty())
        assertEquals("This lottery is no longer accepting campsite contributions.", model.actionError)
    }

    /**
     * Checks that another owner can contribute a campsite the day before registration.
     */
    @Test
    fun contributionDayBeforeRegistrationIsAllowed() = runBlocking {
        val lotteries = FakeLotteries(listOf(lottery))
        val model = SharedLotteryModel()
        controller(lotteries, model, LocalDate.of(2027, 2, 28))
            .contributeCampsite("o2", lottery, myCampsite)

        assertEquals(listOf(Triple("l1", "o2", "c2")), lotteries.added)
        assertNotNull(model.confirmation)
    }

    /**
     * Checks that a host without contributing owners can add another
     * campsite the day before registration.
     */
    @Test
    fun hostWithoutContributorsCanAddCampsiteDayBeforeRegistration() = runBlocking {
        val anotherCampsite = Campsite(id = "c3", name = "Cedar", ownerId = "o1")
        val lotteries = FakeLotteries(listOf(lottery))
        val model = SharedLotteryModel()
        controller(lotteries, model, LocalDate.of(2027, 2, 28))
            .contributeCampsite("o1", lottery, anotherCampsite)

        assertEquals(listOf(Triple("l1", "o1", "c3")), lotteries.added)
        assertNotNull(model.confirmation)
    }

    /**
     * Checks that a host with contributing owners cannot bypass
     * the editing notice period by adding another campsite.
     */
    @Test
    fun hostWithContributorsCannotAddCampsiteDuringNoticePeriod() = runBlocking {
        val sharedLottery = lottery.copy(
            campsiteIds = listOf("c1", "c2"),
            participantOwnerIds = listOf("o1", "o2")
        )
        val anotherCampsite = Campsite(id = "c3", name = "Cedar", ownerId = "o1")
        val lotteries = FakeLotteries(listOf(sharedLottery))
        val model = SharedLotteryModel()
        controller(lotteries, model, LocalDate.of(2027, 2, 28))
            .contributeCampsite("o1", sharedLottery, anotherCampsite)

        assertTrue(lotteries.added.isEmpty())
        assertEquals("This lottery can no longer be edited by you.", model.actionError)
    }

    /**
     * Checks that a host with contributing owners can add another
     * campsite when sufficient notice is provided.
     */
    @Test
    fun hostWithContributorsCanAddCampsiteWithSufficientNotice() = runBlocking {
        val sharedLottery = lottery.copy(
            campsiteIds = listOf("c1", "c2"),
            participantOwnerIds = listOf("o1", "o2")
        )
        val anotherCampsite = Campsite(id = "c3", name = "Cedar", ownerId = "o1")
        val lotteries = FakeLotteries(listOf(sharedLottery))
        val model = SharedLotteryModel()
        controller(lotteries, model).contributeCampsite("o1", sharedLottery, anotherCampsite)

        assertEquals(listOf(Triple("l1", "o1", "c3")), lotteries.added)
        assertNotNull(model.confirmation)
    }
}