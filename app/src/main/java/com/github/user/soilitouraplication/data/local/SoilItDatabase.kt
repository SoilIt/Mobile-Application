package com.github.user.soilitouraplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.github.user.soilitouraplication.data.model.ScanRecord

@Database(
    entities = [ScanRecord::class],
    version = 7,
    exportSchema = false
)
abstract class SoilItDatabase : RoomDatabase() {
    abstract fun scanRecordDao(): ScanRecordDao

    companion object {
        private const val DB_NAME = "soilit_v2.db"

        @Volatile
        private var instance: SoilItDatabase? = null

        fun create(context: Context): SoilItDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SoilItDatabase::class.java,
                    DB_NAME
                )
                    .setJournalMode(RoomDatabase.JournalMode.AUTOMATIC)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
