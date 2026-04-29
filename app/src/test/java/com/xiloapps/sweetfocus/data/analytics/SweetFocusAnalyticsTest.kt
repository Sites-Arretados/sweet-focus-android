package com.xiloapps.sweetfocus.data.analytics

import com.xiloapps.sweetfocus.data.premium.PremiumPlanInfo
import com.xiloapps.sweetfocus.data.sessionimmersion.AmbientSoundPreset
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SweetFocusAnalyticsTest {
    @Test
    fun trackAppLaunch_emitsFirstOpenOnlyOnce() {
        val gateway = RecordingGateway()
        val stateStore = InMemoryAnalyticsStateStore(enabled = true, firstOpenTracked = false)
        val analytics = SweetFocusAnalytics(gateway, stateStore)

        analytics.trackAppLaunch(intent = null, isColdStart = true)
        analytics.trackAppLaunch(intent = null, isColdStart = false)

        assertEquals(
            listOf(
                AnalyticsEventName.APP_OPEN,
                AnalyticsEventName.FIRST_OPEN
            ),
            gateway.events.map { it.name }
        )
    }

    @Test
    fun trackSessionStarted_normalizesParametersAndTracksStopwatch() {
        val gateway = RecordingGateway()
        val analytics = SweetFocusAnalytics(gateway, InMemoryAnalyticsStateStore())
        val config = StudySessionConfig.createOrNull(
            subject = "Math",
            mode = SessionMode.STOPWATCH,
            focusMinutes = 45,
            breakMinutes = 5,
            totalFocusSessions = 1
        )!!

        analytics.trackSessionStarted(config, sourceScreen = "home")

        assertEquals(2, gateway.events.size)
        assertEquals(AnalyticsEventName.SESSION_STARTED, gateway.events[0].name)
        assertEquals("home", gateway.events[0].parameters[AnalyticsParamKeys.SOURCE_SCREEN])
        assertEquals("stopwatch", gateway.events[0].parameters[AnalyticsParamKeys.SESSION_MODE])
        assertEquals("31-45", gateway.events[0].parameters[AnalyticsParamKeys.FOCUS_MINUTES_RANGE])
        assertEquals(AnalyticsEventName.STOPWATCH_STARTED, gateway.events[1].name)
    }

    @Test
    fun trackFocusCompleted_usesSafeParameters() {
        val gateway = RecordingGateway()
        val analytics = SweetFocusAnalytics(gateway, InMemoryAnalyticsStateStore())

        analytics.trackFocusCompleted(sourceScreen = "timer", focusMinutes = 25)

        assertEquals(1, gateway.events.size)
        assertEquals(AnalyticsEventName.FOCUS_COMPLETED, gateway.events[0].name)
        assertEquals("timer", gateway.events[0].parameters[AnalyticsParamKeys.SOURCE_SCREEN])
        assertEquals("16-30", gateway.events[0].parameters[AnalyticsParamKeys.FOCUS_MINUTES_RANGE])
        assertTrue(!gateway.events[0].parameters.containsKey(AnalyticsParamKeys.STREAK_BUCKET))
    }

    @Test
    fun trackSessionCompleted_usesSessionCount() {
        val gateway = RecordingGateway()
        val analytics = SweetFocusAnalytics(gateway, InMemoryAnalyticsStateStore())

        analytics.trackSessionCompleted(sourceScreen = "timer", focusMinutes = 50, sessionCount = 3)

        assertEquals(1, gateway.events.size)
        assertEquals(AnalyticsEventName.SESSION_COMPLETED, gateway.events[0].name)
        assertEquals("timer", gateway.events[0].parameters[AnalyticsParamKeys.SOURCE_SCREEN])
        assertEquals("46-60", gateway.events[0].parameters[AnalyticsParamKeys.FOCUS_MINUTES_RANGE])
        assertEquals("3", gateway.events[0].parameters[AnalyticsParamKeys.SESSION_COUNT])
    }

    @Test
    fun disabledStateSuppressesEvents() {
        val gateway = RecordingGateway()
        val stateStore = InMemoryAnalyticsStateStore(enabled = false)
        val analytics = SweetFocusAnalytics(gateway, stateStore)

        analytics.trackReminderEnabled("settings")
        analytics.trackAmbientStarted("timer", AmbientSoundPreset.RAIN, 42)
        analytics.trackPricingOptionSelected(
            entryPoint = com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint.SETTINGS_CARD,
            plan = PremiumPlanInfo(
                planId = "monthly",
                title = "Monthly",
                formattedPrice = "$4.99",
                billingPeriodMonths = 1,
                offerToken = "offer-token"
            )
        )

        assertTrue(gateway.events.isEmpty())
    }

    private class RecordingGateway : AnalyticsGateway {
        val events = mutableListOf<AnalyticsEvent>()

        override fun log(event: AnalyticsEvent) {
            events += event
        }
    }
}
