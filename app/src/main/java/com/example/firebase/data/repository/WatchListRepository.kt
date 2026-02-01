package com.example.firebase.data.repository

import com.example.firebase.data.model.WatchList
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class WatchListRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private fun getWatchListCollection(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection("watchlist")

    // ✅ REALTIME READ - Get all watchlist
    fun getWatchLists(userId: String): Flow<List<WatchList>> = callbackFlow {
        val subscription = getWatchListCollection(userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList()) // biar UI gak meledak
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val watchLists = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(WatchList::class.java)?.copy(id = doc.id)
                    }
                    trySend(watchLists)
                }
            }

        awaitClose { subscription.remove() }
    }

    // ✅ READ - Get single watchlist by ID
    suspend fun getWatchListById(userId: String, watchListId: String): WatchList? {
        return try {
            val doc = getWatchListCollection(userId)
                .document(watchListId)
                .get()
                .await()
            doc.toObject(WatchList::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            null
        }
    }

    // ✅ CREATE - Add new watchlist
    suspend fun addWatchList(
        userId: String,
        title: String,
        type: String,
        status: String,
        rating: Float = 0f,
        notes: String = ""
    ) {
        val watchList = WatchList(
            title = title,
            type = type,
            status = status,
            rating = rating,
            notes = notes
        )
        getWatchListCollection(userId).add(watchList).await()
    }

    // ✅ UPDATE - Update entire watchlist
    suspend fun updateWatchList(
        userId: String,
        watchListId: String,
        title: String,
        type: String,
        status: String,
        rating: Float,
        notes: String
    ) {
        getWatchListCollection(userId)
            .document(watchListId)
            .update(
                mapOf(
                    "title" to title,
                    "type" to type,
                    "status" to status,
                    "rating" to rating,
                    "notes" to notes
                )
            )
            .await()
    }

    // ✅ UPDATE - Update only status (quick action)
    suspend fun updateStatus(userId: String, watchListId: String, status: String) {
        getWatchListCollection(userId)
            .document(watchListId)
            .update("status", status)
            .await()
    }

    // ✅ UPDATE - Update only rating (quick action)
    suspend fun updateRating(userId: String, watchListId: String, rating: Float) {
        getWatchListCollection(userId)
            .document(watchListId)
            .update("rating", rating)
            .await()
    }

    // ✅ DELETE - Delete watchlist
    suspend fun deleteWatchList(userId: String, watchListId: String) {
        getWatchListCollection(userId)
            .document(watchListId)
            .delete()
            .await()
    }
}