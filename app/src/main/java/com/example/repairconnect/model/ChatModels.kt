package com.example.repairconnect.model

data class ChatConversation(
    val conversationId: String = "",
    val bookingId: String = "",
    val customerUid: String = "",
    val professionalUid: String = "",
    val customerName: String = "",
    val professionalName: String = "",
    val customerImage: String = "",
    val professionalImage: String = "",
    val serviceCategory: String = "",
    val preferredDate: String = "",
    val status: String = STATUS_ACTIVE,
    val lastMessage: String = "",
    val lastMessageAtMillis: Long = 0L,
    val lastSenderUid: String = "",
    val unreadCountForCustomer: Int = 0,
    val unreadCountForProfessional: Int = 0,
    val createdAtMillis: Long = 0L
) {
    companion object {
        const val STATUS_ACTIVE = "Active"
        const val STATUS_CLOSED = "Closed"
    }

    val isActive: Boolean
        get() = status == STATUS_ACTIVE

    val isClosed: Boolean
        get() = status == STATUS_CLOSED
}

data class ChatMessage(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "",
    val messageText: String = "",
    val timestampMillis: Long = 0L,
    val isPendingLocalWrite: Boolean = false,
    val messageType: String = MESSAGE_TYPE_TEXT
) {
    companion object {
        const val MESSAGE_TYPE_TEXT = "text"
        const val ROLE_CUSTOMER = "customer"
        const val ROLE_PROFESSIONAL = "professional"
    }
}
