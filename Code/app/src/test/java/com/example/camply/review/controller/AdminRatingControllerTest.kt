package com.example.camply.review.controller

import com.example.camply.notification.repository.RecipientNameRepository
import com.example.camply.review.model.AdminRating
import com.example.camply.review.model.AdminRatingModel
import com.example.camply.review.model.Rating
import com.example.camply.review.repository.AdminRatingRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for loading and removing campsite ratings as an admin (US 03.09.01).
 */
class AdminRatingControllerTest {

    private lateinit var model: AdminRatingModel
    private lateinit var repository: TestAdminRatingRepository
    private lateinit var names: TestNameRepository
    private lateinit var refreshed: MutableList<String>
    private lateinit var controller: AdminRatingController

    /**
     * Creates the controller with fake repositories before each test.
     */
    @Before
    fun setUp() {
        model = AdminRatingModel()
        repository = TestAdminRatingRepository()
        repository.ratings = mutableListOf(Rating("entrant2", 1), Rating("entrant1", 5))
        names = TestNameRepository()
        names.names = mapOf("entrant1" to "Alex", "entrant2" to "Sam")
        refreshed = mutableListOf()
        controller = AdminRatingController(model, repository, names) { refreshed.add(it) }
    }

    /**
     * Checks that ratings are loaded with their entrants' names, sorted by name.
     */
    @Test
    fun loadRatings_showsRatingsWithNames() = runBlocking {
        controller.loadRatings(CAMPSITE_ID)

        assertEquals(
            listOf(AdminRating("entrant1", "Alex", 5), AdminRating("entrant2", "Sam", 1)),
            model.ratings
        )
        assertEquals(3.0, model.averageRating, 0.0001)
    }

    /**
     * Checks that a rating whose entrant cannot be found is still shown.
     */
    @Test
    fun loadRatings_nameLookupFails_keepsRating() = runBlocking {
        names.failingIds = setOf("entrant2")

        controller.loadRatings(CAMPSITE_ID)

        assertEquals(2, model.ratings.size)
        assertNull(model.ratings.first { it.entrantId == "entrant2" }.name)
    }

    /**
     * Checks that a failed load shows an error.
     */
    @Test
    fun loadRatings_failure_showsError() = runBlocking {
        repository.failLoad = true

        controller.loadRatings(CAMPSITE_ID)

        assertEquals("Could not load ratings.", model.loadError)
        assertTrue(model.ratings.isEmpty())
    }

    /**
     * Checks that confirming removes the chosen rating and refreshes the campsite's average.
     */
    @Test
    fun confirmRemoval_removesRatingAndRefreshes() = runBlocking {
        controller.loadRatings(CAMPSITE_ID)
        controller.onRemoveRequested(model.ratings.first { it.entrantId == "entrant2" })

        controller.onConfirmRemoval()

        assertEquals(listOf(CAMPSITE_ID to "entrant2"), repository.removed)
        assertEquals(listOf(AdminRating("entrant1", "Alex", 5)), model.ratings)
        assertEquals(5.0, model.averageRating, 0.0001)
        assertEquals(listOf(CAMPSITE_ID), refreshed)
        assertNull(model.pendingRemoval)
    }

    /**
     * Checks that a failed removal keeps the rating, shows an error, and does not refresh.
     */
    @Test
    fun confirmRemoval_failure_keepsRatingAndShowsError() = runBlocking {
        controller.loadRatings(CAMPSITE_ID)
        controller.onRemoveRequested(model.ratings.first())
        repository.failRemove = true

        controller.onConfirmRemoval()

        assertEquals(2, model.ratings.size)
        assertEquals("Could not remove the rating. Try again.", model.removeError)
        assertTrue(refreshed.isEmpty())
    }

    /**
     * Checks that a failed refresh after a successful removal is not shown as an error.
     */
    @Test
    fun confirmRemoval_refreshFails_stillRemoved() = runBlocking {
        controller = AdminRatingController(model, repository, names) { throw Exception("Offline.") }
        controller.loadRatings(CAMPSITE_ID)
        controller.onRemoveRequested(model.ratings.first())

        controller.onConfirmRemoval()

        assertEquals(1, model.ratings.size)
        assertNull(model.removeError)
        assertNull(model.pendingRemoval)
    }

    /**
     * Checks that dismissing the confirmation removes nothing.
     */
    @Test
    fun dismissRemoval_removesNothing() = runBlocking {
        controller.loadRatings(CAMPSITE_ID)
        controller.onRemoveRequested(model.ratings.first())

        controller.onDismissRemoval()
        controller.onConfirmRemoval()

        assertTrue(repository.removed.isEmpty())
        assertEquals(2, model.ratings.size)
    }

    /**
     * Provides ratings and records removals without accessing Firestore.
     */
    private class TestAdminRatingRepository : AdminRatingRepository {
        var ratings = mutableListOf<Rating>()
        val removed = mutableListOf<Pair<String, String>>()
        var failLoad = false
        var failRemove = false

        override suspend fun getRatings(campsiteId: String): List<Rating> {
            if (failLoad) throw Exception("Could not read ratings.")
            return ratings.toList()
        }

        override suspend fun removeRating(campsiteId: String, entrantId: String) {
            if (failRemove) throw Exception("Could not delete.")
            removed.add(campsiteId to entrantId)
            ratings.removeAll { it.entrantId == entrantId }
        }
    }

    /**
     * Provides entrant names without accessing Firestore, and fails for chosen entrants.
     */
    private class TestNameRepository : RecipientNameRepository {
        var names: Map<String, String> = emptyMap()
        var failingIds: Set<String> = emptySet()

        override suspend fun getRecipientName(userId: String): String? {
            if (userId in failingIds) throw Exception("Could not read user.")
            return names[userId]
        }
    }

    private companion object {
        const val CAMPSITE_ID = "campsite1"
    }
}
