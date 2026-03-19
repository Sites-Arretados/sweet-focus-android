package com.xiloapps.sweetfocus.data.repository

import com.xiloapps.sweetfocus.domain.model.StudySession

class InMemoryStudySessionRepository {
    private val sessions = mutableListOf<StudySession>()

    fun saveSession(session: StudySession) {
        sessions.add(session)
    }

    fun getSessions(): List<StudySession> {
        return sessions.toList()
    }

    companion object {
        private var instance: InMemoryStudySessionRepository? = null

        fun getInstance(): InMemoryStudySessionRepository {
            if (instance == null) {
                instance = InMemoryStudySessionRepository()
            }
            return instance!!
        }
    }
}
