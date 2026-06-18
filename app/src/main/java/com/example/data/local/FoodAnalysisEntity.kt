package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_analyses")
data class FoodAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUrl: String = "",
    val title: String,
    val status: String, // "Fresh", "Medium Risk", "Expired"
    val confidence: Double,
    val freshnessPercentage: Int,
    val timestamp: Long = System.currentTimeMillis()
)
