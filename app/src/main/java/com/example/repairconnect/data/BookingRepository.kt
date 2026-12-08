
package com.example.repairconnect.data

import com.example.repairconnect.model.RepairBookingEntity
import kotlinx.coroutines.flow.Flow

class BookingRepository(private val bookingDao: BookingDao) {

    suspend fun insertBooking(booking: RepairBookingEntity) {
        bookingDao.insertBooking(booking)
    }

    fun getAllBookings(): Flow<List<RepairBookingEntity>> {
        return bookingDao.getAllBookings()
    }

    suspend fun cancelBooking(bookingId: Int) {
        bookingDao.cancelBooking(bookingId)
    }
}
