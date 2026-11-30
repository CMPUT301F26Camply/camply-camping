package com.example.camply.review.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for the admin's rating list and removal state (US 03.09.01).
 */
class AdminRatingModelTest {

    private lateinit var model: AdminRatingModel

    private val alex = AdminRating("entrant1", "Alex", 5)
    private val sam = AdminRating("entrant2", "Sam", 1)

    /**
     * Creates a fresh model before each test.
     */
    @Before
    fun setUp() {
        model = AdminRatingModel()
    }

    /**
     * Checks that the average is calculated from the ratings shown.
     */
    @Test
    fun averageRating_isAverageOfRatings() {
        showTwoRatings()

        assertEquals(3.0, model.averageRating, 0.0001)
    }

    /**
     * Checks that ratings for a campsite that is no longer open are ignored.
     */
    @Test
    fun showRatings_oldCampsite_isIgnored() {
        model.showLoading("campsite1")
        model.showLoading("campsite2")

        model.showRatings("campsite1", listOf(alex))

        assertTrue(model.ratings.isEmpty())
        assertTrue(model.isLoading)
    }

    /**
     * Checks that removing a rating takes out only that rating and updates the average.
     */
    @Test
    fun showRemoved_removesRatingAndUpdatesAverage() {
        showTwoRatings()
        model.requestRemoval(sam)
        model.showRemoving()

        model.showRemoved("entrant2")

        assertEquals(listOf(alex), model.ratings)
        assertEquals(5.0, model.averageRating, 0.0001)
        assertNull(model.pendingRemoval)
        assertFalse(model.isRemoving)
    }

    /**
     * Checks that a failed removal keeps the confirmation open so the admin can try again.
     */
    @Test
    fun showRemoveError_keepsConfirmationOpen() {
        showTwoRatings()
        model.requestRemoval(sam)
        model.showRemoving()

        model.showRemoveError("Could not remove the rating. Try again.")

        assertEquals(sam, model.pendingRemoval)
        assertEquals("Could not remove the rating. Try again.", model.removeError)
        assertFalse(model.isRemoving)
        assertEquals(2, model.ratings.size)
    }

    /**
     * Checks that the confirmation cannot be closed while a removal is running.
     */
    @Test
    fun dismissRemoval_whileRemoving_keepsConfirmation() {
        showTwoRatings()
        model.requestRemoval(sam)
        model.showRemoving()

        model.dismissRemoval()

        assertEquals(sam, model.pendingRemoval)
        assertTrue(model.isRemoving)
    }

    /**
     * Checks that opening another campsite closes the list of individual ratings.
     */
    @Test
    fun showLoading_closesRatingsList() {
        showTwoRatings()
        model.toggleRatings()
        assertTrue(model.isShowingRatings)

        model.showLoading("campsite2")

        assertFalse(model.isShowingRatings)
    }

    private fun showTwoRatings() {
        model.showLoading("campsite1")
        model.showRatings("campsite1", listOf(alex, sam))
    }
}
