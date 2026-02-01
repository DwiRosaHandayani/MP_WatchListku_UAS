package com.example.firebase.data.model

enum class Priority { HIGH, MEDIUM, LOW }

data class Todo(
    val id: String = "",
    val title: String = "",
    val category: String = "Kerja",          // ✅ baru
    val priority: String = "MEDIUM",         // ✅ baru (biar aman di Firestore)
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
