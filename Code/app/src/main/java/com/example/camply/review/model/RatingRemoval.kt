package com.example.camply.review.model

/**
 * Returns the summary after one rating is removed (US 03.09.01).
 *
 * @param value The star value of the removed rating.
 * @return The updated summary; removing the last rating leaves an empty summary.
 */
fun RatingSummary.withoutRating(value: Int): RatingSummary =
    if (count <= 1) RatingSummary() else RatingSummary(sum - value, count - 1)

/**
 * Builds a summary from a campsite's ratings, for campsites saved before the summary existed.
 *
 * @param ratings The campsite's ratings.
 * @return The sum and number of the ratings.
 */
fun summaryOf(ratings: List<Rating>): RatingSummary =
    RatingSummary(ratings.sumOf { it.value.toLong() }, ratings.size.toLong())
