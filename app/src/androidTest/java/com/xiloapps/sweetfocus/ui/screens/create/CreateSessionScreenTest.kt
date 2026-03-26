package com.xiloapps.sweetfocus.ui.screens.create

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CreateSessionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun stepperNode(tag: String) = composeTestRule.onNodeWithTag(tag, useUnmergedTree = true)
    private fun scrollTo(tag: String) = composeTestRule.onNodeWithTag(tag).performScrollTo()
    private fun startButton() = composeTestRule.onNodeWithTag("start_focus_button")
    private fun renderCreateSessionScreen(
        onStartSession: (StudySessionConfig) -> Unit = {},
        onBack: () -> Unit = {},
        initialSubject: String = "",
        initialMode: SessionMode = SessionMode.TIMER,
        initialFocusMinutes: Int = 25,
        initialBreakMinutes: Int = 5,
        initialTotalFocusSessions: Int = 3
    ) {
        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(
                    onStartSession = onStartSession,
                    onBack = onBack,
                    initialSubject = initialSubject,
                    initialMode = initialMode,
                    initialFocusMinutes = initialFocusMinutes,
                    initialBreakMinutes = initialBreakMinutes,
                    initialTotalFocusSessions = initialTotalFocusSessions
                )
            }
        }
    }

    @Test
    fun createSessionScreen_displaysInitialState() {
        renderCreateSessionScreen()

        composeTestRule.onNodeWithText(context.getString(R.string.create_session_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.create_session_subtitle)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_selector").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_tab_timer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_tab_stopwatch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("subject_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("break_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sessions_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_summary").assertIsDisplayed()
        startButton().assertExists()
        scrollTo("start_focus_button")
        startButton().assertIsNotEnabled()
    }

    @Test
    fun createSessionScreen_stepperInput_updatesState() {
        renderCreateSessionScreen()

        // Subject Input
        composeTestRule.onNodeWithTag("subject_input").performTextInput("Kotlin Study")

        // Focus Stepper (initial 25, click plus once -> 26)
        stepperNode("focus_plus").performClick()
        stepperNode("focus_value").assertTextEquals("26")

        // Break Stepper (initial 5, click minus once -> 4)
        stepperNode("break_minus").performClick()
        stepperNode("break_value").assertTextEquals("4")

        // Sessions Stepper (initial 3, click plus once -> 4)
        stepperNode("sessions_plus").performClick()
        stepperNode("sessions_value").assertTextEquals("4")
    }

    @Test
    fun createSessionScreen_minuteStepper_isVisuallyBalanced() {
        renderCreateSessionScreen()

        val minusBounds = composeTestRule.onNodeWithTag("focus_minus").fetchSemanticsNode().boundsInRoot
        val plusBounds = composeTestRule.onNodeWithTag("focus_plus").fetchSemanticsNode().boundsInRoot
        val valueBounds = composeTestRule.onNodeWithTag("focus_value").fetchSemanticsNode().boundsInRoot

        val midpointBetweenButtons = (minusBounds.center.x + plusBounds.center.x) / 2f
        assertEquals(midpointBetweenButtons, valueBounds.center.x, 1f)
    }

    @Test
    fun createSessionScreen_startFocus_triggersCallback() {
        var capturedConfig: StudySessionConfig? = null

        renderCreateSessionScreen(
            onStartSession = { capturedConfig = it },
            initialSubject = "Design",
            initialFocusMinutes = 29,
            initialBreakMinutes = 9,
            initialTotalFocusSessions = 2
        )

        stepperNode("focus_plus").performClick()
        stepperNode("break_plus").performClick()
        stepperNode("sessions_minus").performClick()

        scrollTo("start_focus_button")
        startButton().assertIsEnabled()
        startButton().performClick()

        assertEquals("Design", capturedConfig?.subject)
        assertEquals(SessionMode.TIMER, capturedConfig?.mode)
        assertEquals(30, capturedConfig?.focusMinutes)
        assertEquals(10, capturedConfig?.breakMinutes)
        assertEquals(1, capturedConfig?.totalFocusSessions)
    }

    @Test
    fun createSessionScreen_summaryUpdates() {
        renderCreateSessionScreen(initialTotalFocusSessions = 2)

        // Initial: 2 sessions, 25 focus, 5 break -> 55min
        val expectedInitial = context.getString(R.string.time_format_m, 55)
        composeTestRule.onNodeWithTag("session_summary").assertTextContains(expectedInitial, substring = true)

        // Change sessions to 1 -> 25min
        stepperNode("sessions_minus").performClick()
        val expectedFinal = context.getString(R.string.time_format_m, 25)
        composeTestRule.onNodeWithTag("session_summary").assertTextContains(expectedFinal, substring = true)
    }

    @Test
    fun createSessionScreen_minuteSteppers_stopAtNinetyNine() {
        renderCreateSessionScreen(
            initialFocusMinutes = 98,
            initialBreakMinutes = 98
        )

        stepperNode("focus_plus").performClick()
        stepperNode("break_plus").performClick()

        stepperNode("focus_value").assertTextEquals("99")
        stepperNode("break_value").assertTextEquals("99")

        stepperNode("focus_plus").performClick()
        stepperNode("break_plus").performClick()

        stepperNode("focus_value").assertTextEquals("99")
        stepperNode("break_value").assertTextEquals("99")

        stepperNode("focus_minus").performClick()
        stepperNode("break_minus").performClick()

        stepperNode("focus_value").assertTextEquals("98")
        stepperNode("break_value").assertTextEquals("98")
    }

    @Test
    fun createSessionScreen_discardDialog_onCancelWithChanges() {
        var backed = false
        renderCreateSessionScreen(onBack = { backed = true })

        // 1. Make a change
        composeTestRule.onNodeWithTag("subject_input").performTextInput("Change")

        // 2. Click Cancel
        scrollTo("cancel_button")
        composeTestRule.onNodeWithTag("cancel_button").performClick()

        // 3. Verify dialog shows
        composeTestRule.onNodeWithText(context.getString(R.string.discard_dialog_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.discard_dialog_message)).assertIsDisplayed()

        // 4. Click Keep Editing
        composeTestRule.onNodeWithTag("discard_cancel_button").performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.discard_dialog_title)).assertDoesNotExist()
        assert(!backed)

        // 5. Click Cancel again then Discard
        scrollTo("cancel_button")
        composeTestRule.onNodeWithTag("cancel_button").performClick()
        composeTestRule.onNodeWithTag("confirm_discard_button").performClick()
        assert(backed)
    }

    @Test
    fun createSessionScreen_noDialog_onCancelWithoutChanges() {
        var backed = false
        renderCreateSessionScreen(onBack = { backed = true })

        // Click Cancel without any changes
        scrollTo("cancel_button")
        composeTestRule.onNodeWithTag("cancel_button").performClick()

        composeTestRule.waitForIdle()

        // Should back immediately
        assertTrue(backed)
        composeTestRule.onNodeWithText(context.getString(R.string.discard_dialog_title)).assertDoesNotExist()
    }

    @Test
    fun createSessionScreen_modeSwitching_updatesUiCorrectly() {
        renderCreateSessionScreen()

        composeTestRule.onNodeWithTag("mode_tab_stopwatch").performClick()

        composeTestRule.onNodeWithText(
            context.getString(R.string.create_session_stopwatch_subtitle)
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_stepper").assertDoesNotExist()
        composeTestRule.onNodeWithTag("break_stepper").assertDoesNotExist()
        composeTestRule.onNodeWithTag("sessions_stepper").assertDoesNotExist()
        composeTestRule.onNodeWithTag("session_summary").assertDoesNotExist()
        composeTestRule.onNodeWithTag("stopwatch_tip").assertIsDisplayed()

        composeTestRule.onNodeWithTag("mode_tab_timer").performClick()

        composeTestRule.onNodeWithText(context.getString(R.string.create_session_subtitle)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("break_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sessions_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_summary").assertIsDisplayed()
    }

    @Test
    fun createSessionScreen_stopwatchMode_hidesTimerFields() {
        renderCreateSessionScreen()

        composeTestRule.onNodeWithTag("mode_tab_stopwatch").performClick()

        composeTestRule.onNodeWithTag("subject_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_stepper").assertDoesNotExist()
        composeTestRule.onNodeWithTag("break_stepper").assertDoesNotExist()
        composeTestRule.onNodeWithTag("sessions_stepper").assertDoesNotExist()
        composeTestRule.onNodeWithTag("session_summary").assertDoesNotExist()
    }

    @Test
    fun createSessionScreen_timerMode_showsAllFields() {
        renderCreateSessionScreen()

        composeTestRule.onNodeWithTag("focus_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("break_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sessions_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_summary").assertIsDisplayed()
    }

    @Test
    fun createSessionScreen_durationSteppers_stackOnCompactWidth() {
        composeTestRule.setContent {
            SweetFocusTheme {
                Box(modifier = Modifier.width(320.dp)) {
                    CreateSessionScreen(onStartSession = {})
                }
            }
        }

        val focusBounds = composeTestRule.onNodeWithTag("focus_stepper").fetchSemanticsNode().boundsInRoot
        val breakBounds = composeTestRule.onNodeWithTag("break_stepper").fetchSemanticsNode().boundsInRoot

        assertTrue(breakBounds.top >= focusBounds.bottom)
    }

    @Test
    fun sessionStepper_largeValue_preservesFixedButtons() {
        composeTestRule.setContent {
            SweetFocusTheme {
                Box(modifier = Modifier.width(240.dp)) {
                    SessionStepper(
                        value = 120,
                        onValueChange = {}
                    )
                }
            }
        }

        stepperNode("sessions_value").assertTextEquals("120")

        val minusBounds = composeTestRule.onNodeWithTag("sessions_minus").fetchSemanticsNode().boundsInRoot
        val plusBounds = composeTestRule.onNodeWithTag("sessions_plus").fetchSemanticsNode().boundsInRoot

        assertEquals(minusBounds.width, plusBounds.width, 0.01f)
        assertEquals(minusBounds.height, plusBounds.height, 0.01f)
        assertTrue(minusBounds.width > 0f)
    }

    @Test
    fun createSessionScreen_startStopwatch_triggersStopwatchConfig() {
        var capturedConfig: StudySessionConfig? = null

        renderCreateSessionScreen(
            onStartSession = { capturedConfig = it },
            initialSubject = "Reading",
            initialMode = SessionMode.STOPWATCH
        )

        scrollTo("start_focus_button")
        startButton().performClick()

        assertEquals("Reading", capturedConfig?.subject)
        assertEquals(SessionMode.STOPWATCH, capturedConfig?.mode)
        assertEquals(25, capturedConfig?.focusMinutes)
        assertEquals(5, capturedConfig?.breakMinutes)
        assertEquals(3, capturedConfig?.totalFocusSessions)
    }

    @Test
    fun createSessionScreen_emptySubject_cannotStart() {
        var capturedConfig: StudySessionConfig? = null

        renderCreateSessionScreen(onStartSession = { capturedConfig = it })

        scrollTo("start_focus_button")
        startButton().assertIsNotEnabled()
        assertEquals(null, capturedConfig)
    }

    @Test
    fun createSessionScreen_singleCharacterSubject_cannotStart() {
        var capturedConfig: StudySessionConfig? = null

        renderCreateSessionScreen(onStartSession = { capturedConfig = it })

        composeTestRule.onNodeWithTag("subject_input").performTextInput("A")

        scrollTo("start_focus_button")
        startButton().assertIsNotEnabled()
        assertEquals(null, capturedConfig)
    }

    @Test
    fun createSessionScreen_twoCharacterSubject_canStart() {
        var capturedConfig: StudySessionConfig? = null

        renderCreateSessionScreen(
            onStartSession = { capturedConfig = it },
            initialSubject = "AI"
        )

        scrollTo("start_focus_button")
        startButton().assertIsEnabled()
        startButton().performClick()

        assertEquals("AI", capturedConfig?.subject)
    }

    @Test
    fun createSessionScreen_trimmedSingleCharacterSubject_cannotStart() {
        var capturedConfig: StudySessionConfig? = null

        renderCreateSessionScreen(
            onStartSession = { capturedConfig = it },
            initialSubject = " A "
        )

        scrollTo("start_focus_button")
        startButton().assertIsNotEnabled()
        assertEquals(null, capturedConfig)
    }

    @Test
    fun createSessionScreen_trimmedTwoCharacterSubject_submitsTrimmedValue() {
        var capturedConfig: StudySessionConfig? = null

        renderCreateSessionScreen(
            onStartSession = { capturedConfig = it },
            initialSubject = "  AB  "
        )

        scrollTo("start_focus_button")
        startButton().assertIsEnabled()
        startButton().performClick()

        assertEquals("AB", capturedConfig?.subject)
    }
}
