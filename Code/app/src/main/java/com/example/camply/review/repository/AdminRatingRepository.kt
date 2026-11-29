package com.example.camply.review.repository

import com.example.camply.review.model.Rating
import com.example.camply.review.model.RatingSummary
import com.example.camply.review.model.summaryOf
import com.example.camply.review.model.withoutRating
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Reads and removes campsite ratings for the admin (US 03.09.01).
 */
interface AdminRatingRepository {

    /**
     * Retrieves every rating given to a campsite.
     *
     * @param campsiteId The campsite's Firestore document ID.
     * @return The campsite's ratings.
     */
    suspend fun getRatings(campsiteId: String): List<Rating>

    /**
     * Removes an entrant's rating and updates the campsite's average.
     *
     * @param campsiteId The campsite's Firestore document ID.
     * @param entrantId The ID of the entrant whose rating is removed.
     */
    suspend fun removeRating(campsiteId: String, entrantId: String)
}

/**
 * Firestore implementation. Ratings are stored at campsites/{campsiteId}/ratings/{entrantId},
 * their running total at campsites/{campsiteId}/ratingSummary/summary,
 * and the average in the campsite's "rating" field.
 */
class FirestoreAdminRatingRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AdminRatingRepository {

    private val campsites = db.collection("campsites")

    override suspend fun getRatings(campsiteId: String): List<Rating> {
        requireDocumentId(campsiteId)
        return campsites.document(campsiteId).collection("ratings")
            .get().await().toObjects(Rating::class.java)
    }

    override suspend fun removeRating(campsiteId: String, entrantId: String) {
        requireDocumentId(campsiteId)
        requireDocumentId(entrantId)

        val campsiteRef = campsites.document(campsiteId)
        val ratingRef = campsiteRef.collection("ratings").document(entrantId)
        val summaryRef = campsiteRef.collection("ratingSummary").document(SUMMARY_ID)

        // Campsites rated before the summary existed have no summary to subtract from,
        // so it is rebuilt from the ratings that remain.
        if (!summaryRef.get().await().exists()) {
            val remaining = getRatings(campsiteId).filter { it.entrantId != entrantId }
            val summary = summaryOf(remaining)
            db.batch()
                .delete(ratingRef)
                .set(summaryRef, summary)
                .update(campsiteRef, "rating", summary.average())
                .commit()
                .await()
            return
        }

        // The rating, the summary and the average change together, or not at all.
        db.runTransaction { transaction ->
            // Firestore transactions require every read to come before any write.
            val rating = transaction.get(ratingRef).toObject(Rating::class.java)
            val summary = transaction.get(summaryRef).toObject(RatingSummary::class.java)
                ?: RatingSummary()

            // Already removed, so the summary must not be reduced again.
            if (rating == null) return@runTransaction

            val updated = summary.withoutRating(rating.value)
            transaction.delete(ratingRef)
            transaction.set(summaryRef, updated)
            transaction.update(campsiteRef, "rating", updated.average())
        }.await()
    }

    private fun requireDocumentId(id: String) =
        require(id.isNotBlank() && '/' !in id) { "Invalid ID." }

    private companion object {
        const val SUMMARY_ID = "summary"
    }
}
