package com.example.camply.review.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.camply.review.controller.AdminReviewController
import com.example.camply.review.model.AdminReviewModel
import com.example.camply.review.model.Review
import com.example.camply.review.repository.AdminReviewRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Compose UI tests for removing campsite reviews as an admin (US 03.10.01).
 */
class AdminReviewsViewTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var repository: TestAdminReviewRepository

    private val first = Review(id = "review1", authorName = "Alex", text = "Great spot by the lake.")
    private val second = Review(id = "review2", authorName = "Sam", text = "Rude and offensive review.")

    /**
     * Creates the fake repository before each test.
     */
    @Before
    fun setUp() {
        repository = TestAdminReviewRepository()
    }

    /**
     * Checks that each review shows its author and text.
     */
    @Test
    fun display_reviews_showsAuthorsAndText() {
        repository.reviews = mutableListOf(first, second)

        showScreen()

        compose.onNodeWithText("REVIEWS (2)").assertIsDisplayed()
        compose.onNodeWithText("Alex").assertIsDisplayed()
        compose.onNodeWithText("Great spot by the lake.").assertIsDisplayed()
        compose.onNodeWithText("Sam").assertIsDisplayed()
        compose.onNodeWithText("Rude and offensive review.").assertIsDisplayed()
    }

    /**
     * Checks that a campsite without reviews shows an empty message.
     */
    @Test
    fun display_noReviews_showsEmptyMessage() {
        showScreen()

        compose.onNodeWithText("No reviews yet.").assertIsDisplayed()
    }

    /**
     * Checks that confirming a removal deletes the review and takes it off the screen.
     */
    @Test
    fun removeReview_confirm_removesReview() {
        repository.reviews = mutableListOf(first, second)
        showScreen()

        compose.onAllNodesWithText("Remove review")[1].performClick()
        compose.onNodeWithText("Remove this review?").assertIsDisplayed()
        compose.onNodeWithText("Remove").performClick()

        compose.onNodeWithText("Remove this review?").assertDoesNotExist()
        compose.onNodeWithText("Rude and offensive review.").assertDoesNotExist()
        compose.onNodeWithText("Great spot by the lake.").assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf("review2"), repository.removed) }
    }

    /**
     * Checks that cancelling keeps the review.
     */
    @Test
    fun removeReview_cancel_keepsReview() {
        repository.reviews = mutableListOf(first)
        showScreen()

        compose.onNodeWithText("Remove review").performClick()
        compose.onNodeWithText("Cancel").performClick()

        compose.onNodeWithText("Remove this review?").assertDoesNotExist()
        compose.onNodeWithText("Great spot by the lake.").assertIsDisplayed()
        compose.runOnIdle { assertTrue(repository.removed.isEmpty()) }
    }

    /**
     * Checks that a failed removal shows an error, and trying again removes the review.
     */
    @Test
    fun removeReview_failure_showsErrorAndRetries() {
        repository.reviews = mutableListOf(first)
        repository.failRemove = true
        showScreen()

        compose.onNodeWithText("Remove review").performClick()
        compose.onNodeWithText("Remove").performClick()

        compose.onNodeWithText("Could not remove the review. Try again.").assertIsDisplayed()
        compose.onNodeWithText("Great spot by the lake.").assertIsDisplayed()

        compose.runOnIdle { repository.failRemove = false }
        compose.onNodeWithText("Remove").performClick()

        compose.onNodeWithText("Remove this review?").assertDoesNotExist()
        compose.onNodeWithText("No reviews yet.").assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf("review1"), repository.removed) }
    }

    private fun showScreen() {
        val model = AdminReviewModel()
        val view = AdminReviewsView(model, AdminReviewController(model, repository))

        compose.setContent {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                view.Display(CAMPSITE_ID)
            }
        }
    }

    /**
     * Provides reviews and records removals without accessing Firestore.
     */
    private class TestAdminReviewRepository : AdminReviewRepository {
        var reviews = mutableListOf<Review>()
        val removed = mutableListOf<String>()
        var failRemove = false

        override suspend fun getReviews(campsiteId: String): List<Review> = reviews.toList()

        override suspend fun removeReview(campsiteId: String, reviewId: String) {
            if (failRemove) throw Exception("Could not delete.")
            removed.add(reviewId)
            reviews.removeAll { it.id == reviewId }
        }
    }

    private companion object {
        const val CAMPSITE_ID = "campsite1"
    }
}
