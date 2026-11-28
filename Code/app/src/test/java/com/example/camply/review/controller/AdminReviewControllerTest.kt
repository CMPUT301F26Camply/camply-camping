package com.example.camply.review.controller

import com.example.camply.review.model.AdminReviewModel
import com.example.camply.review.model.Review
import com.example.camply.review.repository.AdminReviewRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for loading and removing campsite reviews as an admin (US 03.10.01).
 */
class AdminReviewControllerTest {

    private lateinit var model: AdminReviewModel
    private lateinit var repository: TestAdminReviewRepository
    private lateinit var controller: AdminReviewController

    private val first = Review(id = "review1", authorName = "Alex", text = "Great spot.")
    private val second = Review(id = "review2", authorName = "Sam", text = "Too noisy.")

    /**
     * Creates the controller with a fake repository before each test.
     */
    @Before
    fun setUp() {
        model = AdminReviewModel()
        repository = TestAdminReviewRepository()
        repository.reviews = mutableListOf(first, second)
        controller = AdminReviewController(model, repository)
    }

    /**
     * Checks that a campsite's reviews are loaded.
     */
    @Test
    fun loadReviews_success_showsReviews() = runBlocking {
        controller.loadReviews(CAMPSITE_ID)

        assertEquals(listOf(first, second), model.reviews)
        assertNull(model.loadError)
    }

    /**
     * Checks that a failed load shows an error.
     */
    @Test
    fun loadReviews_failure_showsError() = runBlocking {
        repository.failLoad = true

        controller.loadReviews(CAMPSITE_ID)

        assertEquals("Could not load reviews.", model.loadError)
        assertTrue(model.reviews.isEmpty())
    }

    /**
     * Checks that confirming removes the chosen review from the open campsite.
     */
    @Test
    fun confirmRemoval_removesReview() = runBlocking {
        controller.loadReviews(CAMPSITE_ID)
        controller.onRemoveRequested(second)

        controller.onConfirmRemoval()

        assertEquals(listOf(CAMPSITE_ID to "review2"), repository.removed)
        assertEquals(listOf(first), model.reviews)
        assertNull(model.pendingRemoval)
    }

    /**
     * Checks that a failed removal keeps the review and shows an error.
     */
    @Test
    fun confirmRemoval_failure_keepsReviewAndShowsError() = runBlocking {
        controller.loadReviews(CAMPSITE_ID)
        controller.onRemoveRequested(first)
        repository.failRemove = true

        controller.onConfirmRemoval()

        assertEquals(listOf(first, second), model.reviews)
        assertEquals("Could not remove the review. Try again.", model.removeError)
        assertEquals(first, model.pendingRemoval)
    }

    /**
     * Checks that trying again after a failed removal removes the review.
     */
    @Test
    fun confirmRemoval_retryAfterFailure_removesReview() = runBlocking {
        controller.loadReviews(CAMPSITE_ID)
        controller.onRemoveRequested(first)
        repository.failRemove = true
        controller.onConfirmRemoval()

        repository.failRemove = false
        controller.onConfirmRemoval()

        assertEquals(listOf(second), model.reviews)
        assertNull(model.removeError)
        assertNull(model.pendingRemoval)
    }

    /**
     * Checks that dismissing the confirmation removes nothing.
     */
    @Test
    fun dismissRemoval_removesNothing() = runBlocking {
        controller.loadReviews(CAMPSITE_ID)
        controller.onRemoveRequested(first)

        controller.onDismissRemoval()
        controller.onConfirmRemoval()

        assertTrue(repository.removed.isEmpty())
        assertEquals(listOf(first, second), model.reviews)
    }

    /**
     * Provides reviews and records removals without accessing Firestore.
     */
    private class TestAdminReviewRepository : AdminReviewRepository {
        var reviews = mutableListOf<Review>()
        val removed = mutableListOf<Pair<String, String>>()
        var failLoad = false
        var failRemove = false

        override suspend fun getReviews(campsiteId: String): List<Review> {
            if (failLoad) throw Exception("Could not read reviews.")
            return reviews.toList()
        }

        override suspend fun removeReview(campsiteId: String, reviewId: String) {
            if (failRemove) throw Exception("Could not delete.")
            removed.add(campsiteId to reviewId)
            reviews.removeAll { it.id == reviewId }
        }
    }

    private companion object {
        const val CAMPSITE_ID = "campsite1"
    }
}
