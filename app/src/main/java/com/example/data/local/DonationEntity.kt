package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "donations")
data class DonationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val foodType: String,
    val eventType: String, // Wedding, Party, Restaurant, Corporate Event, Hostel, Other
    val quantity: Int, // meals
    val expectedGuests: Int,
    val pickupTime: String,
    val expiryTime: String,
    val location: String,
    val description: String,
    val imageUrl: String = "",
    val status: String = "Created", // Created, Accepted, Picked Up, In Transit, Delivered, Completed
    val donorName: String,
    val donorId: Int,
    val ngoName: String? = null,
    val ngoId: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)
