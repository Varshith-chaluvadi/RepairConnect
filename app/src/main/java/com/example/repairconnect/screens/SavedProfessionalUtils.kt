package com.example.repairconnect.screens

import android.util.Base64
import com.example.repairconnect.model.RepairProvider

fun RepairProvider.savedDocumentId(): String {
    val providerKey = "${name.trim()}|${service.trim()}"

    return Base64.encodeToString(
        providerKey.toByteArray(Charsets.UTF_8),
        Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
    )
}