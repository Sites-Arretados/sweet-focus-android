package com.xiloapps.sweetfocus.ui.viewmodel

import com.xiloapps.sweetfocus.data.local.dao.StudySessionDao
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

class FakeStudySessionRepository : StudySessionRepository(mockStudySessionDao()) {
    private val sessionsFlow = MutableStateFlow<List<StudySession>>(emptyList())

    override fun getSessions(): Flow<List<StudySession>> = sessionsFlow
    
    override fun getLastSession(): Flow<StudySession?> = sessionsFlow.map { it.firstOrNull() }

    override suspend fun saveSession(session: StudySession) {
        sessionsFlow.value = listOf(session) + sessionsFlow.value
    }

    fun setSessions(sessions: List<StudySession>) {
        sessionsFlow.value = sessions
    }
}

private fun mockStudySessionDao(): StudySessionDao {
    return object : StudySessionDao {
        override suspend fun insertSession(session: StudySessionEntity) {}
        override fun getAllSessions(): Flow<List<StudySessionEntity>> = emptyFlow()
        override fun getLastSession(): Flow<StudySessionEntity?> = emptyFlow()
    }
}
