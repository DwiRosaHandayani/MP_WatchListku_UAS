package com.example.firebase.data.model

enum class WatchType { MOVIE, SERIES }
enum class WatchStatus { PLAN, WATCHING, COMPLETED }

data class WatchList(
    val id: String = "",
    val title: String = "",
    val type: String = WatchType.MOVIE.name, // MOVIE atau SERIES
    val status: String = WatchStatus.PLAN.name, // PLAN, WATCHING, COMPLETED
    val rating: Float = 0f, // 0-5 (opsional, 0 = belum dirating)
    val notes: String = "", // catatan user (opsional)
    val createdAt: Long = System.currentTimeMillis()
)