package com.example.camply.review.repository

import com.example.camply.review.model.Review
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Reads and removes campsite reviews for the admin (US 03.10.01).
 */
interface AdminReviewRepository {

    /**
     * Retrieves a campsite's reviews.
     *
     * @param campsiteId The campsite's Firestore document ID.
     * @return The reviews, newest first.
     */
    suspend fun getReviews(campsiteId: String): List<Review>

    /**
     * Removes one review from a campsite.
     *
     * @param campsiteId The campsite's Firestore document ID.
     * @param reviewId The review's Firestore document ID.
     */
    suspend fun removeReview(campsiteId: String, reviewId: String)
}

/**
 * Firestore implementation. Reviews are stored at campsites/{campsiteId}/reviews/{reviewId}.
 */
class FirestoreAdminReviewRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AdminReviewRepository {

    private val campsites = db.collection("campsites")

    override suspend fun getReviews(campsiteId: String): List<Review> {
        requireDocumentId(campsiteId)
        return campsites.document(campsiteId).collection("reviews")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await().toObjects(Review::class.java)
    }

    override suspend fun removeReview(campsiteId: String, reviewId: String) {
        requireDocumentId(campsiteId)
        requireDocumentId(reviewId)
        campsites.document(campsiteId).collection("reviews").document(reviewId).delete().await()
    }

    private fun requireDocumentId(id: String) =
        require(id.isNotBlank() && '/' !in id) { "Invalid ID." }
}
