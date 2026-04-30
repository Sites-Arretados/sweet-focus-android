package com.xiloapps.sweetfocus.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.local.preferences.NoOpStreakMilestoneStore
import com.xiloapps.sweetfocus.data.local.preferences.StreakMilestoneStore
import com.xiloapps.sweetfocus.data.analytics.SweetFocusAnalytics
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.logic.HomeNudgeSelector
import com.xiloapps.sweetfocus.domain.logic.SessionDateHelper
import com.xiloapps.sweetfocus.domain.logic.StreakMilestoneEvaluator
import com.xiloapps.sweetfocus.domain.logic.WeeklyProgressCalculator
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.data.sessionruntime.SessionRuntimeController
import com.xiloapps.sweetfocus.ui.event.UiEvent
import com.xiloapps.sweetfocus.ui.screens.home.HomeRetentionUiState
import com.xiloapps.sweetfocus.ui.screens.home.HomeStreakStateResolver
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class StudySessionViewModel(
    private val repository: StudySessionRepository,
    private val milestoneStore: StreakMilestoneStore = NoOpStreakMilestoneStore,
    private val analytics: SweetFocusAnalytics = SweetFocusAnalytics.disabled(),
    private val sessionRuntimeController: SessionRuntimeController? = null,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val zoneIdProvider: () -> ZoneId = { ZoneId.systemDefault() }
) : ViewModel() {

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()
    val activeSessionConfig: StateFlow<StudySessionConfig?> =
        sessionRuntimeController?.activeSessionConfig ?: repository.observeActiveSession()

    val sessions: StateFlow<List<StudySession>> = repository.getSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    private val dailyStreak: StateFlow<DailyStreak> = repository.getDailyStreak()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyStreak(currentStreak = 0, lastSessionDate = null)
        )

    val lastSessionConfig: StateFlow<StudySessionConfig?> = sessions
        .map { sessionList ->
            sessionList.firstNotNullOfOrNull { session ->
                StudySessionConfig.fromStudySessionOrNull(session, SessionMode.TIMER)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val quickPresets: StateFlow<List<StudySessionConfig>> = sessions
        .map { sessionList ->
            sessionList
                .mapNotNull { session ->
                    StudySessionConfig.fromStudySessionOrNull(session, SessionMode.TIMER)
                }
                .distinctBy { Triple(it.focusMinutes, it.breakMinutes, it.totalFocusSessions) }
                .take(4)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentStreak: StateFlow<Int> = dailyStreak
        .map { it.currentStreak }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val homeRetentionState: StateFlow<HomeRetentionUiState> = combine(
        sessions,
        dailyStreak
    ) { sessionList, streak ->
        val today = todayProvider()
        val zoneId = zoneIdProvider()
        val todaySessions = sessionList.filter { session ->
            SessionDateHelper.resolveLocalDate(session.completedAt, zoneId) == today
        }

        HomeRetentionUiState(
            todaySessions = todaySessions.size,
            todayFocusMinutes = todaySessions.sumOf { it.focusMinutes },
            totalSessions = sessionList.size,
            currentStreak = streak.currentStreak,
            streakState = HomeStreakStateResolver.resolve(streak.currentStreak),
            weeklyProgress = WeeklyProgressCalculator.calculate(sessionList, today, zoneId),
            nudgeType = HomeNudgeSelector.select(sessionList, today, streak.currentStreak, zoneId)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeRetentionUiState()
    )

    fun saveSession(session: StudySession) {
        viewModelScope.launch {
            repository.saveSession(session)
            _uiEvents.emit(UiEvent.ShowSnackbar(messageRes = R.string.snackbar_session_saved))
            emitMilestoneIfNeeded()
        }
    }

    /**
     * Prepares to start a session with the given config.
     */
    fun startSession(
        config: StudySessionConfig,
        onNavigateToFocus: () -> Unit = {}
    ) {
        if (!config.isValid) {
            repository.clearActiveSession()
            sessionRuntimeController?.stopSession()
            return
        }

        repository.setActiveSession(config)
        sessionRuntimeController?.activateSession(config)
        onNavigateToFocus()
    }

    fun clearActiveSession() {
        repository.clearActiveSession()
        sessionRuntimeController?.stopSession()
    }

    private suspend fun emitMilestoneIfNeeded() {
        val milestone = StreakMilestoneEvaluator.newlyReachedMilestone(
            currentStreak = repository.getDailyStreak().first().currentStreak,
            acknowledgedMilestones = milestoneStore.getAcknowledgedMilestones()
        ) ?: return

        milestoneStore.acknowledgeMilestone(milestone)
        analytics.trackStreakMilestoneReached(milestone)
        _uiEvents.emit(
            UiEvent.ShowSnackbar(
                messageRes = R.string.snackbar_streak_milestone,
                messageArgs = listOf(milestone)
            )
        )
    }
}
