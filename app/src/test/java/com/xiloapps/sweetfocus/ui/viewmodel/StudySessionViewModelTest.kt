package com.xiloapps.sweetfocus.ui.viewmodel

import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.event.UiEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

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

// Minimal stub to satisfy constructor if needed, but we override methods
private fun mockStudySessionDao(): com.xiloapps.sweetfocus.data.local.dao.StudySessionDao {
    return object : com.xiloapps.sweetfocus.data.local.dao.StudySessionDao {
        override suspend fun insertSession(session: com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity) {}
        override fun getAllSessions(): Flow<List<com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity>> = kotlinx.coroutines.flow.emptyFlow()
        override fun getLastSession(): Flow<com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity?> = kotlinx.coroutines.flow.emptyFlow()
    }
}

@ExperimentalCoroutinesApi
class StudySessionViewModelTest {

    private lateinit var repository: FakeStudySessionRepository
    private lateinit var viewModel: StudySessionViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeStudySessionRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `lastSessionConfig is null when no sessions exist`() = runTest {
        viewModel = StudySessionViewModel(repository)
        
        val lastConfig = viewModel.lastSessionConfig.first()
        assertNull(lastConfig)
    }

    @Test
    fun `lastSessionConfig is correctly retrieved from repository`() = runTest {
        val lastSession = StudySession(
            id = "1",
            subject = "Kotlin",
            focusMinutes = 30,
            breakMinutes = 10,
            totalFocusSessions = 4,
            completedAt = 123456789L
        )
        repository.setSessions(listOf(lastSession))
        
        viewModel = StudySessionViewModel(repository)
        
        val lastConfig = viewModel.lastSessionConfig.first()
        assertEquals("Kotlin", lastConfig?.subject)
        assertEquals(SessionMode.TIMER, lastConfig?.mode)
        assertEquals(30, lastConfig?.focusMinutes)
        assertEquals(10, lastConfig?.breakMinutes)
        assertEquals(4, lastConfig?.totalFocusSessions)
    }

    @Test
    fun `startSession triggers navigation callback with correct config`() = runTest {
        viewModel = StudySessionViewModel(repository)
        
        val config = StudySessionConfig("Design", SessionMode.STOPWATCH, 25, 5, 2)
        var navigated = false
        
        viewModel.startSession(config) {
            navigated = true
        }
        
        assertTrue(navigated)
        assertEquals(config, viewModel.activeSessionConfig.first())
    }

    @Test
    fun `quickPresets correctly generated from history without duplicates`() = runTest {
        val sessions = listOf(
            StudySession("1", "A", 25, 5, 3, 100L),
            StudySession("2", "B", 25, 5, 3, 90L), // Duplicate config of 1
            StudySession("3", "C", 50, 10, 1, 80L),
            StudySession("4", "D", 25, 5, 1, 70L)
        )
        repository.setSessions(sessions)
        viewModel = StudySessionViewModel(repository)

        val presets = viewModel.quickPresets.first()
        
        assertEquals(3, presets.size)
        assertEquals(25, presets[0].focusMinutes)
        assertEquals(5, presets[0].breakMinutes)
        assertEquals(3, presets[0].totalFocusSessions)
        assertEquals(SessionMode.TIMER, presets[0].mode)
        
        assertEquals(50, presets[1].focusMinutes)
        assertEquals(25, presets[2].focusMinutes)
    }

    @Test
    fun `quickPresets limited to max 4 items`() = runTest {
        val sessions = listOf(
            StudySession("1", "A", 10, 5, 1, 100L),
            StudySession("2", "B", 20, 5, 1, 90L),
            StudySession("3", "C", 30, 5, 1, 80L),
            StudySession("4", "D", 40, 5, 1, 70L),
            StudySession("5", "E", 50, 5, 1, 60L)
        )
        repository.setSessions(sessions)
        viewModel = StudySessionViewModel(repository)

        val presets = viewModel.quickPresets.first()
        assertEquals(4, presets.size)
    }

    @Test
    fun `quickPresets is empty when no history exists`() = runTest {
        repository.setSessions(emptyList())
        viewModel = StudySessionViewModel(repository)

        val presets = viewModel.quickPresets.first()
        assertTrue(presets.isEmpty())
    }

    @Test
    fun `startSession sets activeSessionConfig`() = runTest {
        viewModel = StudySessionViewModel(repository)
        val config = StudySessionConfig("Math", SessionMode.TIMER, 25, 5, 3)

        viewModel.startSession(config)

        assertEquals(config, viewModel.activeSessionConfig.first())
    }

    @Test
    fun `saveSession emits ShowSnackbar event`() = runTest {
        viewModel = StudySessionViewModel(repository)
        val session = StudySession("1", "Test", 25, 5, 1, 100L)
        
        val events = mutableListOf<UiEvent>()
        val job = launch {
            viewModel.uiEvents.collect { events.add(it) }
        }
        
        viewModel.saveSession(session)
        
        assertEquals(1, events.size)
        assertTrue(events[0] is UiEvent.ShowSnackbar)
        assertEquals("Session saved successfully", (events[0] as UiEvent.ShowSnackbar).message)
        
        job.cancel()
    }
}
