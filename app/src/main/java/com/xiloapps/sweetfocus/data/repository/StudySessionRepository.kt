package com.xiloapps.sweetfocus.data.repository

import com.xiloapps.sweetfocus.data.local.dao.StudySessionDao
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

open class StudySessionRepository(private val studySessionDao: StudySessionDao) {

    open fun getSessions(): Flow<List<StudySession>> {
        return studySessionDao.getAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    open fun getLastSession(): Flow<StudySession?> {
        return studySessionDao.getLastSession().map { it?.toDomain() }
    }

    open suspend fun saveSession(session: StudySession) {
        studySessionDao.insertSession(session.toEntity())
    }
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
