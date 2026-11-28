package com.example.camply.lottery.repository

import com.example.camply.lottery.model.Lottery
import com.example.camply.lottery.model.LotteryStatus
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Defines operations for retrieving campsite lotteries
 */
interface LotteryRepository {
    /**
     * Retrieves all lotteries from Firestore
     *
     * @return The list of lotteries
     */
    suspend fun getLotteries(): List<Lottery>

    /**
     * Retrieves a lottery using its document ID
     *
     * @param id The lottery's document ID
     * @return The lottery, or null if it does not exist
     */
    suspend fun getLottery(id: String): Lottery?
    /**
     * Writes one lottery document and returns its new id.
     *
     * @param lottery the listing to save. Its id may still be empty.
     * @return the Firestore document id assigned to the saved lottery
     */
    suspend fun create(lottery: Lottery): String

    /**
     * Retrieves lotteries that the specified entrant has joined.
     *
     * @param entrantId The entrant's Firebase user ID
     * @return The lotteries containing an entry for this entrant
     */
    suspend fun getJoinedLotteries(entrantId: String): List<Lottery>

    /**
     * Retrieves the lotteries created by one campsite owner.
     *
     * @param ownerId The owner's Firebase user ID
     * @return The lotteries created by that owner
     */
    suspend fun getLotteriesByOwner(ownerId: String): List<Lottery> = emptyList()

    /**
     * Saves the edited dates and winner count of an existing lottery.
     *
     * @param lottery The lottery with its edited values. Its id must already exist.
     */
    suspend fun updateLottery(lottery: Lottery) {}

    /**
     * Retrieves the open lotteries that other owners may add their campsites to (US 02.04.08).
     *
     * @return The open shared lotteries
     */
    suspend fun getSharedLotteries(): List<Lottery> = emptyList()

    /**
     * Adds an owner's campsite to a shared lottery (US 02.04.08).
     *
     * The campsite stays registered to its own owner. Only an owner adds their own campsites,
     * so no owner can put another owner's campsite into a lottery.
     *
     * @param lotteryId The shared lottery's document ID
     * @param ownerId The Firebase user ID of the owner who contributes the campsite
     * @param campsiteId The ID of the campsite to add
     */
    suspend fun addCampsite(lotteryId: String, ownerId: String, campsiteId: String) {}
}

/**
 * Retrieves campsite lottery information from Cloud Firestore
 *
 * @param db The Firestore database instance used to retrieve lotteries
 */
class FirestoreLotteryRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : LotteryRepository {
    private val lotteries = db.collection("lotteries")

    override suspend fun getLotteries(): List<Lottery> =
        lotteries.get().await().toObjects(Lottery::class.java)

    override suspend fun getLottery(id: String): Lottery? =
        lotteries.document(id).get().await().toObject(Lottery::class.java)

    override suspend fun create(lottery: Lottery): String {
        val document = lotteries.document()
        document.set(lottery.copy(id = document.id)).await()
        return document.id
    }

    override suspend fun getJoinedLotteries(entrantId: String): List<Lottery> {
        require(entrantId.isNotBlank() && !entrantId.contains('/')) {
            "Invalid entrant ID."
        }

        val joinedLotteries = mutableListOf<Lottery>()

        for (lottery in lotteries.get().await().documents) {
            val entry = lottery.reference
                .collection("entries")
                .document(entrantId).get().await()

            if (entry.exists()) {
                val joinedLottery = lottery.toObject(Lottery::class.java)

                if (joinedLottery != null) {
                    joinedLotteries.add(joinedLottery)
                }
            }
        }

        return joinedLotteries
    }
    override suspend fun getLotteriesByOwner(ownerId: String): List<Lottery> =
        lotteries.whereEqualTo("ownerId", ownerId).get().await().toObjects(Lottery::class.java)

    override suspend fun updateLottery(lottery: Lottery) {
        lotteries.document(lottery.id).update(
            mapOf(
                "registrationStart" to lottery.registrationStart,
                "registrationEnd" to lottery.registrationEnd,
                "bookingStart" to lottery.bookingStart,
                "bookingEnd" to lottery.bookingEnd,
                "lotteryStart" to lottery.lotteryStart,
                "lotteryEnd" to lottery.lotteryEnd,
                "numberOfWinners" to lottery.numberOfWinners
            )
        ).await()
    }

    /** A single-field query avoids a composite index, so the open status is filtered here. */
    override suspend fun getSharedLotteries(): List<Lottery> =
        lotteries.whereEqualTo("shared", true).get().await()
            .toObjects(Lottery::class.java)
            .filter { it.status == LotteryStatus.OPEN }

    /**
     * Adds the campsite and its owner to the lottery in one transaction, so a lottery that was
     * closed or unshared in the meantime is never changed.
     */
    override suspend fun addCampsite(lotteryId: String, ownerId: String, campsiteId: String) {
        require(lotteryId.isNotBlank() && '/' !in lotteryId) { "Invalid lottery ID." }
        require(ownerId.isNotBlank()) { "Invalid owner ID." }
        require(campsiteId.isNotBlank()) { "Invalid campsite ID." }

        val reference = lotteries.document(lotteryId)
        db.runTransaction { transaction ->
            val lottery = transaction.get(reference).toObject(Lottery::class.java)
            checkNotNull(lottery) { "Lottery not found." }
            check(lottery.shared) { "This lottery is not open to other owners." }
            check(lottery.status == LotteryStatus.OPEN) { "This lottery is no longer open." }
            transaction.update(
                reference,
                "campsiteIds", FieldValue.arrayUnion(campsiteId),
                "participantOwnerIds", FieldValue.arrayUnion(ownerId)
            )
        }.await()
    }
}