
package com.example.repairconnect.model

data class RepairBooking(
    val id: Int = 0,
    val firestoreId: String = "",

    val customerName: String = "",
    val phoneNumber: String = "",
    val address: String = "",

    val preferredDate: String = "",
    val problemDescription: String = "",

    val providerName: String = "",
    val providerPhone: String = "",
    val providerRating: Double = 0.0,
    val providerImage: String = "",
    val providerCategory: String = "",
    val professionalUid: String = "",
    val customerUid: String = "",

    val status: String = "Pending"
)