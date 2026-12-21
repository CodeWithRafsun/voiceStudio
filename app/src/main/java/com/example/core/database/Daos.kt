package com.example.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioHistoryDao {
    @Query("SELECT * FROM audio_history ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<AudioHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AudioHistoryEntity): Long

    @Query("UPDATE audio_history SET title = :newTitle WHERE id = :id")
    suspend fun rename(id: Long, newTitle: String)

    @Delete
    suspend fun delete(item: AudioHistoryEntity)

    @Query("DELETE FROM audio_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM audio_history")
    suspend fun deleteAll()
}

@Dao
interface VoiceProfileDao {
    @Query("SELECT * FROM voice_profiles ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<VoiceProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: VoiceProfileEntity): Long

    @Query("UPDATE voice_profiles SET name = :newName WHERE id = :id")
    suspend fun rename(id: Long, newName: String)

    @Query("UPDATE voice_profiles SET isSelected = CASE WHEN id = :id THEN 1 ELSE 0 END")
    suspend fun selectOnly(id: Long)

    @Delete
    suspend fun delete(profile: VoiceProfileEntity)

    @Query("DELETE FROM voice_profiles")
    suspend fun deleteAll()
}

@Dao
interface UserReportDao {
    @Query("SELECT * FROM user_reports ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<UserReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: UserReportEntity): Long

    @Query("DELETE FROM user_reports WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM user_reports")
    suspend fun deleteAll()
}
