package com.xiloapps.sweetfocus.ui.viewmodel

import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.local.dao.DailyStreakDao
import com.xiloapps.sweetfocus.data.local.entity.DailyStreakEntity
import com.xiloapps.sweetfocus.data.local.preferences.StreakMilestoneStore
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.logic.DailyStreakCalculator
import com.xiloapps.sweetfocus.domain.logic.HomeNudgeType
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.event.UiEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class FakeStudySessionRepository(
    private var today: LocalDate = LocalDate.of(2026, 3, 25)
) : StudySessionRepository(mockStudySessionDao(), mockDailyStreakDao(), { today }) {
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
        streakFlow.value = DailyStreakCalculator.update(streakFlow.value, today)
    }

    fun setSessions(sessions: List<StudySession>) {
        sessionsFlow.value = sessions
    }

    fun setToday(today: LocalDate) {
        this.today = today
    }

    fun setDailyStreak(streak: DailyStreak) {
        streakFlow.value = streak
    }
}

// Minimal stub to satisfy constructor if needed, but we override methods
private fun mockStudySessionDao(): com.xiloapps.sweetfocus.data.local.dao.StudySessionDao {
    return object : com.xiloapps.sweetfocus.data.local.dao.StudySessionDao {
        override suspend fun insertSession(session: com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity) {}
        override suspend fun getAllSessionsOnce(): List<com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity> = emptyList()
        override fun getAllSessions(): Flow<List<com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity>> = emptyFlow()
        override fun getLastSession(): Flow<com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity?> = emptyFlow()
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

private class FakeStreakMilestoneStore(
    acknowledgedMilestones: Set<Int> = emptySet()
) : StreakMilestoneStore {
    private val milestones = acknowledgedMilestones.toMutableSet()

    override fun getAcknowledgedMilestones(): Set<Int> = milestones.toSet()

    override fun acknowledgeMilestone(milestone: Int) {
        milestones.add(milestone)
    }
}

@ExperimentalCoroutinesApi
class StudySessionViewModelTest {

    private lateinit var repository: FakeStudySessionRepository
    private lateinit var viewModel: StudySessionViewModel
    private lateinit var milestoneStore: FakeStreakMilestoneStore
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeStudySessionRepository()
        milestoneStore = FakeStreakMilestoneStore()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `lastSessionConfig is null when no sessions exist`() = runTest {
        viewModel = createViewModel()
        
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
        
        viewModel = createViewModel()
        
        val lastConfig = viewModel.lastSessionConfig.first()
        assertEquals("Kotlin", lastConfig?.subject)
        assertEquals(SessionMode.TIMER, lastConfig?.mode)
        assertEquals(30, lastConfig?.focusMinutes)
        assertEquals(10, lastConfig?.breakMinutes)
        assertEquals(4, lastConfig?.totalFocusSessions)
    }

    @Test
    fun `lastSessionConfig skips invalid latest session and uses latest valid config`() = runTest {
        repository.setSessions(
            listOf(
                StudySession("1", "Broken", 0, 0, 0, 200L),
                StudySession("2", "Kotlin", 30, 10, 4, 100L)
            )
        )

        viewModel = createViewModel()

        val lastConfig = viewModel.lastSessionConfig.first()
        assertEquals("Kotlin", lastConfig?.subject)
        assertEquals(30, lastConfig?.focusMinutes)
        assertEquals(10, lastConfig?.breakMinutes)
        assertEquals(4, lastConfig?.totalFocusSessions)
    }

    @Test
    fun `startSession triggers navigation callback with correct config`() = runTest {
        viewModel = createViewModel()
        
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
            StudySession("1", "Algebra", 25, 5, 3, 100L),
            StudySession("2", "Biology", 25, 5, 3, 90L), // Duplicate config of 1
            StudySession("3", "Chemistry", 50, 10, 1, 80L),
            StudySession("4", "Design", 25, 5, 1, 70L)
        )
        repository.setSessions(sessions)
        viewModel = createViewModel()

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
            StudySession("1", "Math", 10, 5, 1, 100L),
            StudySession("2", "Biology", 20, 5, 1, 90L),
            StudySession("3", "Chemistry", 30, 5, 1, 80L),
            StudySession("4", "Design", 40, 5, 1, 70L),
            StudySession("5", "French", 50, 5, 1, 60L)
        )
        repository.setSessions(sessions)
        viewModel = createViewModel()

        val presets = viewModel.quickPresets.first()
        assertEquals(4, presets.size)
    }

    @Test
    fun `quickPresets is empty when no history exists`() = runTest {
        repository.setSessions(emptyList())
        viewModel = createViewModel()

        val presets = viewModel.quickPresets.first()
        assertTrue(presets.isEmpty())
    }

    @Test
    fun `quickPresets filters out invalid persisted sessions`() = runTest {
        repository.setSessions(
            listOf(
                StudySession("1", "Broken", 0, 0, 0, 200L),
                StudySession("2", "Math", 25, 5, 3, 100L)
            )
        )
        viewModel = createViewModel()

        val presets = viewModel.quickPresets.first()
        assertEquals(1, presets.size)
        assertEquals("Math", presets.single().subject)
        assertTrue(presets.all { it.isValid })
    }

    @Test
    fun `startSession sets activeSessionConfig`() = runTest {
        viewModel = createViewModel()
        val config = StudySessionConfig("Math", SessionMode.TIMER, 25, 5, 3)

        viewModel.startSession(config)

        assertEquals(config, viewModel.activeSessionConfig.first())
    }

    @Test
    fun `startSession ignores invalid config`() = runTest {
        viewModel = createViewModel()
        val invalidConfig = StudySessionConfig("Math", SessionMode.TIMER, 0, 0, 0)
        var navigated = false

        viewModel.startSession(invalidConfig) {
            navigated = true
        }

        assertNull(viewModel.activeSessionConfig.first())
        assertFalse(navigated)
    }

    @Test
    fun `clearActiveSession resets activeSessionConfig`() = runTest {
        viewModel = createViewModel()
        val config = StudySessionConfig("Math", SessionMode.TIMER, 25, 5, 3)

        viewModel.startSession(config)
        viewModel.clearActiveSession()

        assertNull(viewModel.activeSessionConfig.first())
    }

    @Test
    fun `saveSession updates currentStreak to one for first session`() = runTest {
        viewModel = createViewModel()

        viewModel.saveSession(StudySession("1", "Math", 25, 5, 1, 100L))

        assertEquals(1, viewModel.currentStreak.first())
    }

    @Test
    fun `saveSession same day does not increment streak`() = runTest {
        viewModel = createViewModel()

        viewModel.saveSession(StudySession("1", "Math", 25, 5, 1, 100L))
        viewModel.saveSession(StudySession("2", "Design", 25, 5, 1, 200L))

        assertEquals(1, viewModel.currentStreak.first())
    }

    @Test
    fun `saveSession on next day increments streak`() = runTest {
        viewModel = createViewModel()

        viewModel.saveSession(StudySession("1", "Math", 25, 5, 1, 100L))
        repository.setToday(LocalDate.of(2026, 3, 26))
        viewModel.saveSession(StudySession("2", "Design", 25, 5, 1, 200L))

        assertEquals(2, viewModel.currentStreak.first())
    }

    @Test
    fun `saveSession after skipping a day resets streak`() = runTest {
        viewModel = createViewModel()

        viewModel.saveSession(StudySession("1", "Math", 25, 5, 1, 100L))
        repository.setToday(LocalDate.of(2026, 3, 27))
        viewModel.saveSession(StudySession("2", "Design", 25, 5, 1, 200L))

        assertEquals(1, viewModel.currentStreak.first())
    }

    @Test
    fun `saveSession emits ShowSnackbar event`() = runTest {
        viewModel = createViewModel()
        val session = StudySession("1", "Test", 25, 5, 1, 100L)

        val eventDeferred = async(start = CoroutineStart.UNDISPATCHED) { viewModel.uiEvents.first() }
        viewModel.saveSession(session)
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertTrue(event is UiEvent.ShowSnackbar)
        assertEquals(R.string.snackbar_session_saved, (event as UiEvent.ShowSnackbar).messageRes)
    }

    @Test
    fun `homeRetentionState summarizes today week and nudge`() = runTest {
        repository.setSessions(
            listOf(
                StudySession("1", "Math", 25, 5, 1, atLocalNoon(LocalDate.of(2026, 3, 25))),
                StudySession("2", "Design", 40, 5, 1, atLocalNoon(LocalDate.of(2026, 3, 24))),
                StudySession("3", "History", 15, 5, 1, atLocalNoon(LocalDate.of(2026, 3, 25)))
            )
        )
        repository.setDailyStreak(DailyStreak(currentStreak = 2, lastSessionDate = LocalDate.of(2026, 3, 25)))
        viewModel = createViewModel()

        val homeState = viewModel.homeRetentionState.first()

        assertEquals(2, homeState.todaySessions)
        assertEquals(40, homeState.todayFocusMinutes)
        assertEquals(80, homeState.weeklyProgress.totalFocusMinutes)
        assertEquals(3, homeState.weeklyProgress.completedSessions)
        assertEquals(2, homeState.weeklyProgress.activeDays)
        assertEquals(HomeNudgeType.PROGRESS_TODAY, homeState.nudgeType)
    }

    @Test
    fun `saveSession emits milestone snackbar only once`() = runTest {
        repository.setDailyStreak(DailyStreak(currentStreak = 2, lastSessionDate = LocalDate.of(2026, 3, 24)))
        viewModel = createViewModel()

        val milestoneEventDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEvents.first { event ->
                event is UiEvent.ShowSnackbar && event.messageRes == R.string.snackbar_streak_milestone
            }
        }

        viewModel.saveSession(StudySession("1", "Math", 25, 5, 1, atLocalNoon(LocalDate.of(2026, 3, 25))))
        advanceUntilIdle()

        val milestoneEvent = milestoneEventDeferred.await() as UiEvent.ShowSnackbar
        assertEquals(listOf(3), milestoneEvent.messageArgs)
        assertEquals(setOf(3), milestoneStore.getAcknowledgedMilestones())

        val repeatedEventDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiEvents.first { event ->
                event is UiEvent.ShowSnackbar && event.messageRes == R.string.snackbar_streak_milestone
            }
        }

        viewModel.saveSession(StudySession("2", "Math", 25, 5, 1, atLocalNoon(LocalDate.of(2026, 3, 25))))
        advanceUntilIdle()

        assertFalse(repeatedEventDeferred.isCompleted)
        repeatedEventDeferred.cancel()
    }

    private fun createViewModel(): StudySessionViewModel {
        return StudySessionViewModel(
            repository = repository,
            milestoneStore = milestoneStore,
            todayProvider = { LocalDate.of(2026, 3, 25) }
        )
    }

    private fun atLocalNoon(date: LocalDate): Long {
        return date.atTime(12, 0)
            .atZone(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
