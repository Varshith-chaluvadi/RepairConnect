package com.example.repairconnect

import com.example.repairconnect.data.FirestoreBookingRepository
import com.example.repairconnect.data.toRepairBooking
import com.example.repairconnect.model.FirestoreRepairBooking
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.model.RepairBookingEntity
import com.example.repairconnect.model.RepairProvider
import com.example.repairconnect.screens.isValidBookingDate
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingMappingTest {

    @Test
    fun firestoreBooking_mapsToRepairBooking_preservingUidsAndStatus() {
        val firestoreBooking = FirestoreRepairBooking(
            id = "booking_123",
            customerUid = "cust_uid_1",
            professionalUid = "pro_uid_rahul",
            customerName = "Ananya Rao",
            phoneNumber = "9876543210",
            address = "MG Road, Bengaluru",
            preferredDate = "12/12/2026",
            problemDescription = "Screen cracked",
            providerName = "Rahul Sharma",
            providerPhone = "9123456780",
            providerRating = 4.8,
            providerImage = "",
            providerCategory = "Mobile Repair Specialist",
            status = FirestoreBookingRepository.STATUS_ACCEPTED,
            createdAt = Timestamp.now()
        )

        val mapped = firestoreBooking.toRepairBooking()

        assertEquals(0, mapped.id)
        assertEquals("booking_123", mapped.firestoreId)
        assertEquals("cust_uid_1", mapped.customerUid)
        assertEquals("pro_uid_rahul", mapped.professionalUid)
        assertEquals("Ananya Rao", mapped.customerName)
        assertEquals("Rahul Sharma", mapped.providerName)
        assertEquals("Accepted", mapped.status)
    }

    @Test
    fun roomBookingEntity_mapsToRepairBooking_preservingLegacyHistory() {
        val entity = RepairBookingEntity(
            id = 42,
            customerName = "Vikram",
            phoneNumber = "9999999999",
            address = "Indiranagar",
            preferredDate = "10/12/2026",
            problemDescription = "Battery drain",
            providerName = "Rahul Sharma",
            providerRating = 4.8,
            providerCategory = "Mobile Repair Specialist",
            status = FirestoreBookingRepository.STATUS_COMPLETED
        )

        val mapped = entity.toRepairBooking()

        assertEquals(42, mapped.id)
        assertEquals("", mapped.firestoreId)
        assertEquals("Completed", mapped.status)
        assertEquals("Rahul Sharma", mapped.providerName)
    }

    @Test
    fun repairProvider_and_repairBooking_defaultsAreConsistent() {
        val provider = RepairProvider(
            name = "Rahul Sharma",
            service = "Mobile Repair Specialist",
            rating = "4.8",
            price = "From ₹299",
            icon = "📱"
        )
        val booking = RepairBooking()

        assertEquals("", provider.professionalUid)
        assertEquals(FirestoreBookingRepository.STATUS_PENDING, booking.status)
        assertEquals("Pending", FirestoreBookingRepository.STATUS_PENDING)
        assertEquals("Accepted", FirestoreBookingRepository.STATUS_ACCEPTED)
        assertEquals("Completed", FirestoreBookingRepository.STATUS_COMPLETED)
        assertEquals("Cancelled", FirestoreBookingRepository.STATUS_CANCELLED)
    }

    @Test
    fun isValidBookingDate_validatesStrictDdMmYyyy() {
        assertTrue(isValidBookingDate("25/12/2026"))
        assertFalse(isValidBookingDate("31/02/2026"))
        assertFalse(isValidBookingDate("2026-12-25"))
        assertFalse(isValidBookingDate(""))
    }
}
