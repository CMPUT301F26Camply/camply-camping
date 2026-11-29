package com.example.camply.review.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for updating a campsite's rating summary after a rating is removed (US 03.09.01).
 */
class RatingRemovalTest {

    /**
     * Checks that removing a rating lowers the total and count, and updates the average.
     */
    @Test
    fun withoutRating_removesValueFromAverage() {
        // Ratings of 5, 4 and 1.
        val summary = RatingSummary(sum = 10, count = 3)

        val updated = summary.withoutRating(1)

        assertEquals(RatingSummary(sum = 9, count = 2), updated)
        assertEquals(4.5, updated.average(), 0.0001)
    }

    /**
     * Checks that removing the last rating leaves no average.
     */
    @Test
    fun withoutRating_lastRating_leavesEmptySummary() {
        val updated = RatingSummary(sum = 4, count = 1).withoutRating(4)

        assertEquals(RatingSummary(), updated)
        assertEquals(0.0, updated.average(), 0.0)
    }

    /**
     * Checks that a summary built from ratings has their total and count.
     */
    @Test
    fun summaryOf_buildsTotalAndCount() {
        val summary = summaryOf(listOf(Rating("entrant1", 5), Rating("entrant2", 2)))

        assertEquals(RatingSummary(sum = 7, count = 2), summary)
        assertEquals(3.5, summary.average(), 0.0001)
    }

    /**
     * Checks that a campsite without ratings has an empty summary.
     */
    @Test
    fun summaryOf_noRatings_isEmpty() {
        assertEquals(RatingSummary(), summaryOf(emptyList()))
    }
}
