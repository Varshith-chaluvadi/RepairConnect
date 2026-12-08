
package com.example.repairconnect.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class FirestoreRepairBooking(
    val id: String = "",
    val customerUid: String = "",
    val professionalUid: String = "",

    // Customer details
    val customerName: String = "",
    val phoneNumber: String = "",
    val address: String = "",

    // Booking details
    val preferredDate: String = "",
    val problemDescription: String = "",

    // Professional details
    val providerName: String = "",
    val providerPhone: String = "",
    val providerRating: Double = 0.0,
    val providerImage: String = "",
    val providerCategory: String = "",

    // Booking status
    val status: String = "Pending",

    @ServerTimestamp
    val createdAt: Timestamp? = null
)