package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "predictions")
data class PredictionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventType: String,
    val expectedGuests: Int,
    val predictedSurplusMeals: Int,
    val surplusPercentage: Int,
    val recommendation: String,
    val timestamp: Long = System.currentTimeMillis()
)
