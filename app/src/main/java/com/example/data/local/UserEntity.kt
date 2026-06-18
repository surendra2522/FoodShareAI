package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val passwordHash: String,
    val name: String,
    val role: String, // "donor", "ngo", "admin"
    val impactScore: Int = 10,
    val mealsSaved: Int = 0,
    val co2OffsetKg: Double = 0.0,
    val totalDonations: Int = 0
)
