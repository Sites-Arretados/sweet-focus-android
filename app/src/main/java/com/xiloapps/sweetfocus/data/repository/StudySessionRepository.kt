package com.xiloapps.sweetfocus.data.repository

import com.xiloapps.sweetfocus.data.local.dao.DailyStreakDao
import com.xiloapps.sweetfocus.data.local.dao.StudySessionDao
import com.xiloapps.sweetfocus.data.local.entity.DailyStreakEntity
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity
import com.xiloapps.sweetfocus.domain.logic.DailyStreakCalculator
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

open class StudySessionRepository(
    private val studySessionDao: StudySessionDao,
    private val dailyStreakDao: DailyStreakDao,
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) {
    private val activeSessionConfig = MutableStateFlow<StudySessionConfig?>(null)

    open fun observeActiveSession(): StateFlow<StudySessionConfig?> = activeSessionConfig

    open fun setActiveSession(config: StudySessionConfig) {
        activeSessionConfig.value = config.takeIf { it.isValid }
    }

    open fun clearActiveSession() {
        activeSessionConfig.value = null
    }

    open fun getSessions(): Flow<List<StudySession>> {
        return studySessionDao.getAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    open fun getLastSession(): Flow<StudySession?> {
        return studySessionDao.getLastSession().map { it?.toDomain() }
    }

    open suspend fun getAllSessionsOnce(): List<StudySession> {
        return studySessionDao.getAllSessionsOnce().map { it.toDomain() }
    }

    open fun getDailyStreak(): Flow<DailyStreak> {
        return dailyStreakDao.observeDailyStreak().map { streak -> 
            streak?.toDomain() ?: DailyStreak(currentStreak = 0, lastSessionDate = null)
        }
    }

    open suspend fun saveSession(session: StudySession) {
        studySessionDao.insertSession(session.toEntity())
        val updatedStreak = DailyStreakCalculator.update(
            current = dailyStreakDao.getDailyStreakOnce()?.toDomain(),
            today = todayProvider()
        )
        dailyStreakDao.upsertDailyStreak(updatedStreak.toEntity())
    }

    open suspend fun replaceAllData(
        sessions: List<StudySession>,
        dailyStreak: DailyStreak
    ) {
        studySessionDao.clearAllSessions()
        sessions.forEach { session ->
            studySessionDao.insertSession(session.toEntity())
        }
        dailyStreakDao.clearDailyStreak()
        dailyStreakDao.upsertDailyStreak(dailyStreak.toEntity())
    }
}

private fun DailyStreakEntity.toDomain(): DailyStreak {
    return DailyStreak(
        currentStreak = currentStreak,
        lastSessionDate = lastSessionDate?.let(LocalDate::parse)
    )
}

private fun StudySessionEntity.toDomain(): StudySession {
    return StudySession(
        id = id,
        subject = subject,
        focusMinutes = focusMinutes,
        breakMinutes = breakMinutes,
        totalFocusSessions = totalFocusSessions,
        completedAt = completedAt
    )
}

private fun DailyStreak.toEntity(): DailyStreakEntity {
    return DailyStreakEntity(
        currentStreak = currentStreak,
        lastSessionDate = lastSessionDate?.toString()
    )
}

private fun StudySession.toEntity(): StudySessionEntity {
    return StudySessionEntity(
        id = id,
        subject = subject,
        focusMinutes = focusMinutes,
        breakMinutes = breakMinutes,
        totalFocusSessions = totalFocusSessions,
        completedAt = completedAt
    )
}
