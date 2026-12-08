package com.example.repairconnect.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class RepairBookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Customer details
    val customerName: String,
    val phoneNumber: String,
    val address: String,

    // Booking details
    val preferredDate: String,
    val problemDescription: String,

    // Assigned professional details
    val providerName: String,
    val providerPhone: String = "",
    val providerRating: Double = 0.0,
    val providerImage: String = "",
    val providerCategory: String = "",

    // Booking status
    val status: String = "Pending"
)