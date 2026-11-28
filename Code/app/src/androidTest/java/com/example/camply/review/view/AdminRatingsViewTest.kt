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
import com.example.camply.notification.repository.RecipientNameRepository
import com.example.camply.review.controller.AdminRatingController
import com.example.camply.review.model.AdminRatingModel
import com.example.camply.review.model.Rating
import com.example.camply.review.repository.AdminRatingRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Compose UI tests for removing campsite ratings as an admin (US 03.09.01).
 */
class AdminRatingsViewTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var repository: TestAdminRatingRepository
    private lateinit var refreshed: MutableList<String>

    private val names = RecipientNameRepository { mapOf("entrant1" to "Alex", "entrant2" to "Sam")[it] }

    /**
     * Creates the fake repository before each test.
     */
    @Before
    fun setUp() {
        repository = TestAdminRatingRepository()
        refreshed = mutableListOf()
    }

    /**
     * Checks that the average is shown, and selecting it lists each entrant's rating.
     */
    @Test
    fun viewRatings_showsAverageThenIndividualRatings() {
        repository.ratings = mutableListOf(Rating("entrant1", 5), Rating("entrant2", 1))
        showScreen()

        compose.onNodeWithText("3.0 / 5 · 2 ratings").assertIsDisplayed()
        compose.onNodeWithText("Alex").assertDoesNotExist()

        compose.onNodeWithText("View ratings").performClick()

        compose.onNodeWithText("Alex").assertIsDisplayed()
        compose.onNodeWithText("5 / 5").assertIsDisplayed()
        compose.onNodeWithText("Sam").assertIsDisplayed()
        compose.onNodeWithText("1 / 5").assertIsDisplayed()
    }

    /**
     * Checks that a campsite without ratings shows an empty message.
     */
    @Test
    fun display_noRatings_showsEmptyMessage() {
        showScreen()

        compose.onNodeWithText("No ratings yet.").assertIsDisplayed()
    }

    /**
     * Checks that confirming a removal deletes the rating and updates the average.
     */
    @Test
    fun removeRating_confirm_removesRatingAndUpdatesAverage() {
        repository.ratings = mutableListOf(Rating("entrant1", 5), Rating("entrant2", 1))
        showScreen()
        compose.onNodeWithText("View ratings").performClick()

        compose.onAllNodesWithText("Remove rating")[1].performClick()
        compose.onNodeWithText("Remove this rating?").assertIsDisplayed()
        compose.onNodeWithText("Remove").performClick()

        compose.onNodeWithText("Remove this rating?").assertDoesNotExist()
        compose.onNodeWithText("Sam").assertDoesNotExist()
        compose.onNodeWithText("5.0 / 5 · 1 rating").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(listOf("entrant2"), repository.removed)
            assertEquals(listOf(CAMPSITE_ID), refreshed)
        }
    }

    /**
     * Checks that cancelling keeps the rating.
     */
    @Test
    fun removeRating_cancel_keepsRating() {
        repository.ratings = mutableListOf(Rating("entrant1", 5))
        showScreen()
        compose.onNodeWithText("View ratings").performClick()

        compose.onNodeWithText("Remove rating").performClick()
        compose.onNodeWithText("Cancel").performClick()

        compose.onNodeWithText("Remove this rating?").assertDoesNotExist()
        compose.onNodeWithText("Alex").assertIsDisplayed()
        compose.runOnIdle { assertTrue(repository.removed.isEmpty()) }
    }

    /**
     * Checks that a failed removal shows an error, and trying again removes the rating.
     */
    @Test
    fun removeRating_failure_showsErrorAndRetries() {
        repository.ratings = mutableListOf(Rating("entrant1", 5))
        repository.failRemove = true
        showScreen()
        compose.onNodeWithText("View ratings").performClick()

        compose.onNodeWithText("Remove rating").performClick()
        compose.onNodeWithText("Remove").performClick()

        compose.onNodeWithText("Could not remove the rating. Try again.").assertIsDisplayed()

        compose.runOnIdle { repository.failRemove = false }
        compose.onNodeWithText("Remove").performClick()

        compose.onNodeWithText("Remove this rating?").assertDoesNotExist()
        compose.onNodeWithText("No ratings yet.").assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf("entrant1"), repository.removed) }
    }

    private fun showScreen() {
        val model = AdminRatingModel()
        val controller = AdminRatingController(model, repository, names) { refreshed.add(it) }
        val view = AdminRatingsView(model, controller)

        compose.setContent {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                view.Display(CAMPSITE_ID)
            }
        }
    }

    /**
     * Provides ratings and records removals without accessing Firestore.
     */
    private class TestAdminRatingRepository : AdminRatingRepository {
        var ratings = mutableListOf<Rating>()
        val removed = mutableListOf<String>()
        var failRemove = false

        override suspend fun getRatings(campsiteId: String): List<Rating> = ratings.toList()

        override suspend fun removeRating(campsiteId: String, entrantId: String) {
            if (failRemove) throw Exception("Could not delete.")
            removed.add(entrantId)
            ratings.removeAll { it.entrantId == entrantId }
        }
    }

    private companion object {
        const val CAMPSITE_ID = "campsite1"
    }
}
