package com.example.camply.lottery.repository

import com.example.camply.lottery.model.ALBERTA
import com.example.camply.lottery.model.Lottery
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Transaction
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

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
     * Updates an existing lottery's settings and campsite membership (US 02.04.06, US 02.04.07).
     *
     * @param lottery The lottery containing the proposed changes.
     * @param originalCampsiteIds The campsite IDs present before editing began.
     */
    suspend fun updateLottery(
        lottery: Lottery,
        originalCampsiteIds: List<String>
    ) {}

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

    /**
     * Creates a lottery after validating its settings and campsite ownership.
     *
     * @param lottery The lottery to create.
     * @return The Firestore document ID of the created lottery.
     */
    override suspend fun create(lottery: Lottery): String {
        val ownerId = checkNotNull(FirebaseAuth.getInstance().currentUser?.uid) {
            "You must be signed in."
        }

        check(lottery.ownerId == ownerId) {
            "You cannot create a lottery for another owner."
        }

        val document = lotteries.document()

        db.runTransaction { transaction ->
            val errors = lottery.validationCheck(LocalDate.now(ALBERTA))
            require(errors.isEmpty()) { errors.joinToString("\n") }

            for (campsiteId in lottery.campsiteIds) {
                require(getCampsiteOwner(transaction, campsiteId) == ownerId) {
                    "You can only add your own campsites."
                }
            }

            transaction.set(document, lottery.copy(id = document.id))
        }.await()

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

    /**
     * Updates an existing lottery's settings and campsite membership
     * while preserving its identity, status and waitlist count.
     *
     * The host may remove existing campsites but may only add campsites
     * they own. Participating owners are recalculated from the remaining
     * campsites.
     *
     * @param lottery The lottery containing the proposed changes.
     * @param originalCampsiteIds The campsite IDs present before editing began.
     */
    override suspend fun updateLottery(
        lottery: Lottery,
        originalCampsiteIds: List<String>
    ) {
        val ownerId = checkNotNull(FirebaseAuth.getInstance().currentUser?.uid) {
            "You must be signed in."
        }

        val reference = lotteries.document(lottery.id)

        db.runTransaction { transaction ->
            val current = checkNotNull(transaction.get(reference).toObject(Lottery::class.java)) {
                "Lottery not found."
            }

            val today = LocalDate.now(ALBERTA)

            check(current.canEdit(ownerId, today)) {
                "This lottery can no longer be edited by you."
            }

            check(current.campsiteIds.toSet() == originalCampsiteIds.toSet()) {
                "The participating campsites have changed. Refresh the lottery and try again."
            }

            val campsiteIds = lottery.campsiteIds.distinct()
            val participantOwnerIds = mutableSetOf(ownerId)

            for (campsiteId in campsiteIds) {
                val campsiteOwner = getCampsiteOwner(transaction, campsiteId)

                require(campsiteOwner == ownerId || campsiteId in current.campsiteIds) {
                    "You can only add your own campsites."
                }

                participantOwnerIds.add(campsiteOwner)
            }

            val edited = current.copy(
                campsiteIds = campsiteIds,
                registrationStart = lottery.registrationStart,
                registrationEnd = lottery.registrationEnd,
                bookingStart = lottery.bookingStart,
                bookingEnd = lottery.bookingEnd,
                lotteryStart = lottery.lotteryStart,
                lotteryEnd = lottery.lotteryEnd,
                numberOfWinners = lottery.numberOfWinners,
                waitlistCapacity = lottery.waitlistCapacity,
                shared = lottery.shared
            )

            val errors = edited.validationCheck(today)
            require(errors.isEmpty()) { errors.joinToString("\n") }

            transaction.update(
                reference,
                // mapOf Implementation: https://www.geeksforgeeks.org/kotlin/kotlin-map-mapof/
                mapOf(
                    "campsiteIds" to edited.campsiteIds,
                    "participantOwnerIds" to participantOwnerIds.toList(),
                    "registrationStart" to edited.registrationStart,
                    "registrationEnd" to edited.registrationEnd,
                    "bookingStart" to edited.bookingStart,
                    "bookingEnd" to edited.bookingEnd,
                    "lotteryStart" to edited.lotteryStart,
                    "lotteryEnd" to edited.lotteryEnd,
                    "numberOfWinners" to edited.numberOfWinners,
                    "waitlistCapacity" to edited.waitlistCapacity,
                    "shared" to edited.shared
                )
            )
        }.await()
    }

    /**
     * Retrieves shared lotteries that are still accepting campsite contributions.
     * A single-field query avoids requiring a composite Firestore index.
     *
     * @return Shared lotteries whose registration period has not started.
     */
    override suspend fun getSharedLotteries(): List<Lottery> =
        lotteries.whereEqualTo("shared", true).get().await()
            .toObjects(Lottery::class.java)
            .filter { it.canAcceptContributions(LocalDate.now(ALBERTA)) }

    /**
     * Adds the campsite and its owner to the lottery in one transaction.
     *
     * Verifies campsite ownership and ensures the lottery is still accepting
     * contributions before updating its participating campsites and owners.
     *
     * @param lotteryId The shared lottery's document ID.
     * @param ownerId The Firebase user ID of the contributing owner.
     * @param campsiteId The ID of the campsite to add.
     */
    override suspend fun addCampsite(lotteryId: String, ownerId: String, campsiteId: String) {
        require(lotteryId.isNotBlank() && '/' !in lotteryId) { "Invalid lottery ID." }
        require(ownerId.isNotBlank()) { "Invalid owner ID." }
        require(campsiteId.isNotBlank()) { "Invalid campsite ID." }

        check(FirebaseAuth.getInstance().currentUser?.uid == ownerId) {
            "You can only contribute as yourself."
        }

        val reference = lotteries.document(lotteryId)
        db.runTransaction { transaction ->
            val lottery = transaction.get(reference).toObject(Lottery::class.java)
            checkNotNull(lottery) { "Lottery not found." }

            val today = LocalDate.now(ALBERTA)

            check(lottery.canAcceptContributions(today)) {
                "This lottery is no longer accepting campsite contributions."
            }

            if (lottery.ownerId == ownerId) {
                check(lottery.canEdit(ownerId, today)) {
                    "This lottery can no longer be edited by you."
                }
            }

            require(getCampsiteOwner(transaction, campsiteId) == ownerId) {
                "You can only add campsites that you own."
            }

            check(campsiteId !in lottery.campsiteIds) {
                "This campsite is already part of the lottery."
            }

            transaction.update(
                reference,
                "campsiteIds", FieldValue.arrayUnion(campsiteId),
                "participantOwnerIds", FieldValue.arrayUnion(ownerId)
            )
        }.await()
    }

    /**
     * Retrieves the owner of a campsite within a Firestore transaction.
     *
     * @param transaction The transaction used to read the campsite.
     * @param campsiteId The Firestore document ID of the campsite.
     * @return The Firebase UID of the campsite owner.
     */
    private fun getCampsiteOwner(transaction: Transaction, campsiteId: String): String {
        require(campsiteId.isNotBlank() && '/' !in campsiteId) {
            "Invalid campsite ID."
        }

        val campsite = transaction.get(
            db.collection("campsites").document(campsiteId)
        )

        return checkNotNull(campsite.getString("ownerId")) {
            "Campsite not found or has no owner."
        }
    }
}