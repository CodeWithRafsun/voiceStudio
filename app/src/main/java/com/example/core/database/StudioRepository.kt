package com.example.core.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class StudioRepository(
    private val historyDao: AudioHistoryDao,
    private val profileDao: VoiceProfileDao,
    private val reportDao: UserReportDao
) {
    val audioHistory: Flow<List<AudioHistoryEntity>> = historyDao.observeAll()
    val voiceProfiles: Flow<List<VoiceProfileEntity>> = profileDao.observeAll()
    val reports: Flow<List<UserReportEntity>> = reportDao.observeAll()

    suspend fun addHistory(item: AudioHistoryEntity): Long = historyDao.insert(item)

    suspend fun renameHistory(id: Long, newTitle: String) = historyDao.rename(id, newTitle.trim())

    suspend fun deleteHistoryItem(item: AudioHistoryEntity) {
        withContext(Dispatchers.IO) {
            runCatching {
                val f = File(item.filePath)
                if (f.exists()) f.delete()
            }
        }
        historyDao.delete(item)
    }

    suspend fun clearAllHistory(items: List<AudioHistoryEntity>) {
        withContext(Dispatchers.IO) {
            items.forEach { item ->
                runCatching {
                    val f = File(item.filePath)
                    if (f.exists()) f.delete()
                }
            }
        }
        historyDao.deleteAll()
    }

    suspend fun addVoiceProfile(profile: VoiceProfileEntity): Long = profileDao.insert(profile)

    suspend fun renameVoiceProfile(id: Long, newName: String) = profileDao.rename(id, newName.trim())

    suspend fun selectVoiceProfile(id: Long) = profileDao.selectOnly(id)

    suspend fun deleteVoiceProfile(profile: VoiceProfileEntity) {
        withContext(Dispatchers.IO) {
            runCatching {
                val f = File(profile.filePath)
                if (f.exists()) f.delete()
            }
        }
        profileDao.delete(profile)
    }

    suspend fun clearAllVoiceProfiles(profiles: List<VoiceProfileEntity>) {
        withContext(Dispatchers.IO) {
            profiles.forEach { profile ->
                runCatching {
                    val f = File(profile.filePath)
                    if (f.exists()) f.delete()
                }
            }
        }
        profileDao.deleteAll()
    }

    suspend fun addReport(report: UserReportEntity): Long = reportDao.insert(report)

    suspend fun deleteReport(id: Long) = reportDao.deleteById(id)

    suspend fun clearAllReports() = reportDao.deleteAll()
}
