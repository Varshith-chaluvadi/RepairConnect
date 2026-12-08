package com.example.repairconnect.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.repairconnect.model.RepairBookingEntity

@Database(
    entities = [RepairBookingEntity::class],
    version = 3,
    exportSchema = false
)
abstract class RepairConnectDatabase : RoomDatabase() {

    abstract fun bookingDao(): BookingDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE bookings ADD COLUMN status TEXT NOT NULL DEFAULT 'Pending'"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {

                database.execSQL(
                    "ALTER TABLE bookings ADD COLUMN providerPhone TEXT NOT NULL DEFAULT ''"
                )

                database.execSQL(
                    "ALTER TABLE bookings ADD COLUMN providerRating REAL NOT NULL DEFAULT 0.0"
                )

                database.execSQL(
                    "ALTER TABLE bookings ADD COLUMN providerImage TEXT NOT NULL DEFAULT ''"
                )

                database.execSQL(
                    "ALTER TABLE bookings ADD COLUMN providerCategory TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        @Volatile
        private var INSTANCE: RepairConnectDatabase? = null

        fun getDatabase(context: Context): RepairConnectDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RepairConnectDatabase::class.java,
                    "repairconnect_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}