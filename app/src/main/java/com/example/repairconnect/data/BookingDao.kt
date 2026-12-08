
package com.example.repairconnect.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.repairconnect.model.RepairBookingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {

    @Insert
    suspend fun insertBooking(booking: RepairBookingEntity)

    @Query("SELECT * FROM bookings ORDER BY id DESC")
    fun getAllBookings(): Flow<List<RepairBookingEntity>>

    @Query("UPDATE bookings SET status = 'Cancelled' WHERE id = :bookingId")
    suspend fun cancelBooking(bookingId: Int)
}
