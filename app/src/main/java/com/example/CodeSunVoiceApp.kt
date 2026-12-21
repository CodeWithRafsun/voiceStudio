package com.example

import android.app.Application
import com.example.core.database.AppDatabase
import com.example.core.database.StudioRepository
import com.example.core.preferences.StudioPreferences

class CodeSunVoiceApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: StudioRepository by lazy {
        StudioRepository(
            historyDao = database.audioHistoryDao(),
            profileDao = database.voiceProfileDao(),
            reportDao = database.userReportDao()
        )
    }
    val preferences: StudioPreferences by lazy { StudioPreferences(this) }
}
