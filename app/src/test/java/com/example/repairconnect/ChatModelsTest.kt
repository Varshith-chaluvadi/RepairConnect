package com.example.repairconnect

import com.example.repairconnect.data.buildInitialConversationData
import com.example.repairconnect.model.ChatConversation
import com.example.repairconnect.model.ChatMessage
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.screens.formatMessageTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatModelsTest {

    @Test
    fun chatConversation_statusHelpers_reflectActiveAndClosed() {
        val active = ChatConversation(conversationId = "b1", bookingId = "b1", status = ChatConversation.STATUS_ACTIVE)
        val closed = ChatConversation(conversationId = "b1", bookingId = "b1", status = ChatConversation.STATUS_CLOSED)

        assertTrue(active.isActive)
        assertFalse(active.isClosed)
        assertFalse(closed.isActive)
        assertTrue(closed.isClosed)
    }

    @Test
    fun buildInitialConversationData_usesDeterministicBookingIdAndZeroedUnread() {
        val booking = RepairBooking(
            firestoreId = "booking_abc",
            customerUid = "cust_1",
            professionalUid = "pro_1",
            customerName = "Riya Patel",
            providerName = "Rahul Sharma",
            providerImage = "https://example.com/rahul.png",
            providerCategory = "Mobile Repair Specialist",
            preferredDate = "15/12/2026",
            status = "Accepted"
        )

        val data = buildInitialConversationData(
            booking = booking,
            status = ChatConversation.STATUS_ACTIVE
        )

        assertEquals("booking_abc", data["conversationId"])
        assertEquals("booking_abc", data["bookingId"])
        assertEquals("cust_1", data["customerUid"])
        assertEquals("pro_1", data["professionalUid"])
        assertEquals("Riya Patel", data["customerName"])
        assertEquals("Rahul Sharma", data["professionalName"])
        assertEquals("Mobile Repair Specialist", data["serviceCategory"])
        assertEquals("15/12/2026", data["preferredDate"])
        assertEquals("Active", data["status"])
        assertEquals("", data["lastMessage"])
        assertEquals("", data["lastSenderUid"])
        assertEquals(0, data["unreadCountForCustomer"])
        assertEquals(0, data["unreadCountForProfessional"])
    }

    @Test
    fun formatMessageTime_showsSendingForPendingLocalWrites() {
        val pending = ChatMessage(
            id = "m1",
            messageText = "Hello",
            timestampMillis = 0L,
            isPendingLocalWrite = true
        )
        assertEquals("Sending...", formatMessageTime(pending))
    }
}
