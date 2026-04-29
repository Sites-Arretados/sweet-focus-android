package com.xiloapps.sweetfocus.ui.viewmodel

import com.xiloapps.sweetfocus.data.local.dao.DailyStreakDao
import com.xiloapps.sweetfocus.data.local.dao.StudySessionDao
import com.xiloapps.sweetfocus.data.local.entity.DailyStreakEntity
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.logic.DailyStreakCalculator
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FakeStudySessionRepository(
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : StudySessionRepository(mockStudySessionDao(), mockDailyStreakDao(), todayProvider) {
    private val sessionsFlow = MutableStateFlow<List<StudySession>>(emptyList())
    private val streakFlow = MutableStateFlow(DailyStreak(currentStreak = 0, lastSessionDate = null))
    private val activeSessionFlow = MutableStateFlow<StudySessionConfig?>(null)

    override fun getSessions(): Flow<List<StudySession>> = sessionsFlow
    
    override fun getLastSession(): Flow<StudySession?> = sessionsFlow.map { it.firstOrNull() }

    override fun getDailyStreak(): Flow<DailyStreak> = streakFlow

    override fun observeActiveSession(): StateFlow<StudySessionConfig?> = activeSessionFlow

    override fun setActiveSession(config: StudySessionConfig) {
        activeSessionFlow.value = config.takeIf { it.isValid }
    }

    override fun clearActiveSession() {
        activeSessionFlow.value = null
    }

    override suspend fun saveSession(session: StudySession) {
        sessionsFlow.value = listOf(session) + sessionsFlow.value
        streakFlow.value = DailyStreakCalculator.update(streakFlow.value, todayProvider())
    }

    override suspend fun getAllSessionsOnce(): List<StudySession> {
        return sessionsFlow.value
    }

    override suspend fun replaceAllData(
        sessions: List<StudySession>,
        dailyStreak: DailyStreak
    ) {
        sessionsFlow.value = sessions
        streakFlow.value = dailyStreak
    }

    fun setSessions(sessions: List<StudySession>) {
        sessionsFlow.value = sessions
    }

    fun setDailyStreak(streak: DailyStreak) {
        streakFlow.value = streak
    }
}

private fun mockStudySessionDao(): StudySessionDao {
    return object : StudySessionDao {
        override suspend fun insertSession(session: StudySessionEntity) {}
        override suspend fun getAllSessionsOnce(): List<StudySessionEntity> = emptyList()
        override fun getAllSessions(): Flow<List<StudySessionEntity>> = emptyFlow()
        override fun getLastSession(): Flow<StudySessionEntity?> = emptyFlow()
        override suspend fun clearAllSessions() = Unit
    }
}

private fun mockDailyStreakDao(): DailyStreakDao {
    return object : DailyStreakDao {
        override suspend fun upsertDailyStreak(streak: DailyStreakEntity) {}
        override suspend fun getDailyStreakOnce(): DailyStreakEntity? = null
        override fun observeDailyStreak(): Flow<DailyStreakEntity?> = emptyFlow()
        override suspend fun getDailyStreak(): DailyStreakEntity? = null
        override suspend fun clearDailyStreak() = Unit
    }
}
