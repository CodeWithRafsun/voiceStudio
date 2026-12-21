package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AudioHistoryEntity::class,
        VoiceProfileEntity::class,
        UserReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun audioHistoryDao(): AudioHistoryDao
    abstract fun voiceProfileDao(): VoiceProfileDao
    abstract fun userReportDao(): UserReportDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "codesun_voice_studio.db"
                ).build().also { instance = it }
            }
        }
    }
}
