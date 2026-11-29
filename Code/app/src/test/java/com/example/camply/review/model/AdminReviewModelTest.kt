package com.example.camply.review.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for the admin's review list and removal state (US 03.10.01).
 */
class AdminReviewModelTest {

    private lateinit var model: AdminReviewModel

    private val first = Review(id = "review1", authorName = "Alex", text = "Great spot.")
    private val second = Review(id = "review2", authorName = "Sam", text = "Too noisy.")

    /**
     * Creates a fresh model before each test.
     */
    @Before
    fun setUp() {
        model = AdminReviewModel()
    }

    /**
     * Checks that reviews for a campsite that is no longer open are ignored.
     */
    @Test
    fun showReviews_oldCampsite_isIgnored() {
        model.showLoading("campsite1")
        model.showLoading("campsite2")

        model.showReviews("campsite1", listOf(first))

        assertTrue(model.reviews.isEmpty())
        assertTrue(model.isLoading)
    }

    /**
     * Checks that removing a review takes out only that review and closes the confirmation.
     */
    @Test
    fun showRemoved_removesOnlyThatReview() {
        showTwoReviews()
        model.requestRemoval(second)
        model.showRemoving()

        model.showRemoved("review2")

        assertEquals(listOf(first), model.reviews)
        assertNull(model.pendingRemoval)
        assertFalse(model.isRemoving)
    }

    /**
     * Checks that a failed removal keeps the confirmation open so the admin can try again.
     */
    @Test
    fun showRemoveError_keepsConfirmationOpen() {
        showTwoReviews()
        model.requestRemoval(first)
        model.showRemoving()

        model.showRemoveError("Could not remove the review. Try again.")

        assertEquals(first, model.pendingRemoval)
        assertEquals("Could not remove the review. Try again.", model.removeError)
        assertFalse(model.isRemoving)
        assertEquals(2, model.reviews.size)
    }

    /**
     * Checks that the confirmation cannot be closed while a removal is running.
     */
    @Test
    fun dismissRemoval_whileRemoving_keepsConfirmation() {
        showTwoReviews()
        model.requestRemoval(first)
        model.showRemoving()

        model.dismissRemoval()

        assertEquals(first, model.pendingRemoval)
        assertTrue(model.isRemoving)
    }

    private fun showTwoReviews() {
        model.showLoading("campsite1")
        model.showReviews("campsite1", listOf(first, second))
    }
}
