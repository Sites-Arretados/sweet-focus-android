package com.xiloapps.sweetfocus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity)

    @Query("SELECT * FROM study_sessions ORDER BY completedAt DESC")
    suspend fun getAllSessionsOnce(): List<StudySessionEntity>

    @Query("SELECT * FROM study_sessions ORDER BY completedAt DESC")
    fun getAllSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions ORDER BY completedAt DESC LIMIT 1")
    fun getLastSession(): Flow<StudySessionEntity?>

    @Query("DELETE FROM study_sessions")
    suspend fun clearAllSessions()
}
