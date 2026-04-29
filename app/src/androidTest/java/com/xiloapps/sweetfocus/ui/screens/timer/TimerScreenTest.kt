package com.xiloapps.sweetfocus.ui.screens.timer

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.sessionimmersion.AmbientSoundPreset
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionController
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionUiState
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test
import java.util.Locale

@OptIn(ExperimentalTestApi::class)
class TimerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val testSecondsPerMinute = 1

    private class FakeSessionImmersionController(
        initialState: SessionImmersionUiState = SessionImmersionUiState()
    ) : SessionImmersionController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<SessionImmersionUiState> = stateFlow

        var startAmbientCount = 0
        var stopAmbientCount = 0
        var transitionCueCount = 0
        var completionCueCount = 0

        override fun setAutoAdvancePhases(enabled: Boolean) {
            stateFlow.value = stateFlow.value.copy(autoAdvancePhases = enabled)
        }

        override fun setTransitionSoundEnabled(enabled: Boolean) {
            stateFlow.value = stateFlow.value.copy(transitionSoundEnabled = enabled)
        }

        override fun setVibrationEnabled(enabled: Boolean) {
            stateFlow.value = stateFlow.value.copy(vibrationEnabled = enabled)
        }

        override fun setAmbientEnabled(enabled: Boolean) {
            stateFlow.value = stateFlow.value.copy(ambientEnabled = enabled)
        }

        override fun setAmbientSoundPreset(preset: AmbientSoundPreset) {
            stateFlow.value = stateFlow.value.copy(ambientSoundPreset = preset)
        }

        override fun setAmbientVolume(volume: Int) {
            stateFlow.value = stateFlow.value.copy(ambientVolume = volume)
        }

        override fun startAmbient() {
            startAmbientCount += 1
        }

        override fun stopAmbient() {
            stopAmbientCount += 1
        }

        override fun playTransitionFeedback() {
            transitionCueCount += 1
        }

        override fun playCompletionFeedback() {
            completionCueCount += 1
        }

        override fun release() = Unit
    }

    private fun expectedTimerText(configuredMinutes: Int): String {
        val totalSeconds = configuredMinutes * testSecondsPerMinute
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private fun renderTimerScreen(
        subject: String = "Mathematics",
        mode: SessionMode = SessionMode.TIMER,
        focusMinutes: Int = 25,
        breakMinutes: Int = 5,
        totalFocusSessions: Int = 1,
        sessionImmersionController: SessionImmersionController? = null,
        onTimerFinished: (String, Int, Int, Int) -> Unit = { _, _, _, _ -> },
        onSessionStopped: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    subject = subject,
                    mode = mode,
                    focusMinutes = focusMinutes,
                    breakMinutes = breakMinutes,
                    totalFocusSessions = totalFocusSessions,
                    secondsPerMinute = testSecondsPerMinute,
                    sessionImmersionController = sessionImmersionController,
                    onTimerFinished = onTimerFinished,
                    onSessionStopped = onSessionStopped
                )
            }
        }
    }

    @Test
    fun timerScreen_initialState_showsStart() {
        renderTimerScreen(subject = "Math", totalFocusSessions = 3)

        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_ready).uppercase())
        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals(context.getString(R.string.btn_start))
        composeTestRule.onNodeWithTag("session_progress_label")
            .assertTextEquals(context.getString(R.string.timer_session_progress, 1, 3))
    }

    @Test
    fun timerScreen_singleSession_navigatesOnFinish() {
        var finished = false
        renderTimerScreen(
            focusMinutes = 0,
            totalFocusSessions = 1,
            onTimerFinished = { _, _, _, _ -> finished = true }
        )

        // Timer is 0, so it should be completed immediately
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_completed).uppercase())
        
        // Wait for navigation delay
        composeTestRule.mainClock.advanceTimeBy(2000L)
        
        assert(finished)
    }

    @Test
    fun timerScreen_confirmFirstMode_showsPromptBeforeBreak() {
        val immersionController = FakeSessionImmersionController()
        renderTimerScreen(
            focusMinutes = 0,
            breakMinutes = 5,
            totalFocusSessions = 2,
            sessionImmersionController = immersionController
        )

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("session_phase_advance_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.session_focus_complete_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_phase_prompt_primary")
            .assertTextEquals(context.getString(R.string.session_start_break_cta))

        composeTestRule.onNodeWithTag("session_phase_prompt_primary").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("timer_status_label")
            .assertTextEquals(context.getString(R.string.timer_status_break).uppercase())
        composeTestRule.onNodeWithTag("session_phase_advance_dialog").assertDoesNotExist()
    }

    @Test
    fun timerScreen_autoAdvanceMode_advancesWithoutPrompt() {
        val immersionController = FakeSessionImmersionController(
            SessionImmersionUiState(autoAdvancePhases = true)
        )

        renderTimerScreen(
            focusMinutes = 0,
            breakMinutes = 5,
            totalFocusSessions = 2,
            sessionImmersionController = immersionController
        )

        composeTestRule.mainClock.advanceTimeBy(700L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("session_phase_advance_dialog").assertDoesNotExist()
        composeTestRule.onNodeWithTag("timer_status_label")
            .assertTextEquals(context.getString(R.string.timer_status_break).uppercase())
        assert(immersionController.transitionCueCount > 0)
    }

    @Test
    fun timerScreen_fullCycle_withValues() {
        val immersionController = FakeSessionImmersionController()
        renderTimerScreen(
            focusMinutes = 1,
            breakMinutes = 1,
            totalFocusSessions = 2,
            sessionImmersionController = immersionController
        )

        // 1. Start Focus 1
        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_focusing).uppercase())

        // 2. Complete Focus 1
        composeTestRule.mainClock.advanceTimeBy(1000L)
        composeTestRule.onNodeWithTag("session_phase_advance_dialog").assertIsDisplayed()

        // 3. Confirm break and continue
        composeTestRule.onNodeWithTag("session_phase_prompt_primary").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntilExactlyOneExists(
            hasText(context.getString(R.string.timer_status_break).uppercase())
        )
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_break).uppercase())

        // 4. Complete Break
        composeTestRule.mainClock.advanceTimeBy(1000L)
        composeTestRule.onNodeWithTag("session_phase_advance_dialog").assertIsDisplayed()

        // 5. Confirm next focus
        composeTestRule.onNodeWithTag("session_phase_prompt_primary").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntilExactlyOneExists(
            hasText(context.getString(R.string.timer_status_focusing).uppercase())
        )
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_focusing).uppercase())
        composeTestRule.onNodeWithTag("session_progress_label").assertTextEquals(context.getString(R.string.timer_session_progress, 2, 2))
    }

    @Test
    fun timerScreen_stopAfterProgress_showsConfirmation() {
        renderTimerScreen()

        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.onNodeWithTag("stop_timer_button").performClick()

        composeTestRule.onNodeWithText(context.getString(R.string.stop_dialog_title)).assertIsDisplayed()
    }

    @Test
    fun timerScreen_stopwatch_countsUpCorrectly() {
        composeTestRule.mainClock.autoAdvance = false

        renderTimerScreen(
            subject = "Reading",
            mode = SessionMode.STOPWATCH
        )

        composeTestRule.onNodeWithTag("timer_status_label")
            .assertTextEquals(context.getString(R.string.timer_status_ready_stopwatch).uppercase())
        composeTestRule.onNodeWithTag("session_progress_label").assertDoesNotExist()
        composeTestRule.onNodeWithTag("timer_display_text").assertTextEquals("00:00")

        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(3000L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("timer_status_label")
            .assertTextEquals(context.getString(R.string.timer_status_tracking).uppercase())
        composeTestRule.onNodeWithTag("timer_display_text").assertTextContains("00:0", substring = true)
        composeTestRule.onNodeWithTag("timer_display_text").assert(hasText("00:00").not())
    }

    @Test
    fun timerScreen_timerMode_behaviorRemainsUnchanged() {
        renderTimerScreen(
            subject = "Math",
            mode = SessionMode.TIMER,
            totalFocusSessions = 2
        )

        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_progress_label")
            .assertTextEquals(context.getString(R.string.timer_session_progress, 1, 2))
    }
}
