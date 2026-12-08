package com.example.repairconnect.model

data class CustomerAddress(
    val id: String = "",
    val addressName: String = "",
    val fullAddress: String = "",
    val phoneNumber: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isSelected: Boolean = false
)