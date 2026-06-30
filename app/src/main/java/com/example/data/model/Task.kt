package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val dueDateMillis: Long? = null,
    val isCompleted: Boolean = false,
    val priority: String = "LOW", // HIGH, MEDIUM, LOW
    val aiRecommendation: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
