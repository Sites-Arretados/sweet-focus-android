package com.xiloapps.sweetfocus.data.repository

import com.xiloapps.sweetfocus.domain.model.StudySession
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class InMemoryStudySessionRepositoryTest {

    private lateinit var repository: InMemoryStudySessionRepository

    @Before
    fun setUp() {
        // We use a fresh instance for each test to ensure isolation
        // Since the production one is a singleton for app lifecycle, 
        // we can just create a new one here if the constructor is accessible.
        // Let's check the constructor accessibility first.
        repository = InMemoryStudySessionRepository()
    }

    @Test
    fun saveSession_increasesListSize() {
        val session = createTestSession("1")
        repository.saveSession(session)
        
        assertEquals(1, repository.getSessions().size)
    }

    @Test
    fun saveSession_isRetrievedCorrectly() {
        val session = createTestSession("1", subject = "Biology")
        repository.saveSession(session)
        
        val savedSession = repository.getSessions().first()
        assertEquals("1", savedSession.id)
        assertEquals("Biology", savedSession.subject)
    }

    @Test
    fun saveMultipleSessions_storedInOrder() {
        val session1 = createTestSession("1")
        val session2 = createTestSession("2")
        
        repository.saveSession(session1)
        repository.saveSession(session2)
        
        val sessions = repository.getSessions()
        assertEquals(2, sessions.size)
        assertEquals("1", sessions[0].id)
        assertEquals("2", sessions[1].id)
    }

    private fun createTestSession(id: String, subject: String = "Test") = StudySession(
        id = id,
        subject = subject,
        focusMinutes = 25,
        breakMinutes = 5,
        completedAt = System.currentTimeMillis()
    )
}
