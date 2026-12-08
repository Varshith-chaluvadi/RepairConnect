
package com.example.repairconnect.model

data class RepairProvider(
    val name: String,
    val service: String,
    val rating: String,
    val price: String,
    val icon: String,
    val phoneNumber: String = "",
    val imageUrl: String = "",
    val professionalUid: String = ""
)