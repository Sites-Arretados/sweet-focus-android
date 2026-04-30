package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumEntitlementStatus
import com.xiloapps.sweetfocus.data.premium.PremiumFeature
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallState
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallTrigger
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionController
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionUiState
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import java.time.LocalDate
import java.time.ZoneId
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test

class StatisticsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val zoneId = ZoneId.systemDefault()

    @Test
    fun statisticsScreen_whenEmpty_displaysEmptyState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                StatisticsScreen(sessions = emptyList())
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.statistics_empty_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.statistics_empty_message)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_new_session)).assertIsDisplayed()
    }

    @Test
    fun statisticsScreen_whenEmpty_andActiveSession_displaysResumeCta() {
        var navigatedRoute: String? = null
        val activeSession = StudySessionConfig("Math", SessionMode.TIMER, 25, 5, 1)

        composeTestRule.setContent {
            SweetFocusTheme {
                StatisticsScreen(
                    sessions = emptyList(),
                    activeSessionConfig = activeSession,
                    onNavigate = { navigatedRoute = it }
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.btn_go_to_active_session))
            .assertIsDisplayed()
            .performClick()

        assert(navigatedRoute == SweetFocusDestinations.FOCUS)
    }

    @Test
    fun statisticsScreen_whenFreeUser_displaysPreviewAndBasicStats() {
        val sessions = listOf(
            createSession("1", LocalDate.now(zoneId).minusDays(1), "Math", 30),
            createSession("2", LocalDate.now(zoneId), "Science", 25)
        )
        val premiumController = FakePremiumController(PremiumEntitlementStatus.FREE)

        composeTestRule.setContent {
            SweetFocusTheme {
                StatisticsScreen(
                    sessions = sessions,
                    premiumController = premiumController
                )
            }
        }

        scrollToText(context.getString(R.string.analytics_basic_weekly_title))
        scrollToText(context.getString(R.string.analytics_free_preview_title))
        scrollToText(context.getString(R.string.analytics_upgrade_cta))
        scrollToText(context.getString(R.string.total_sessions_label))
    }

    @Test
    fun statisticsScreen_whenPremiumUserAndEnoughData_displaysPremiumAnalytics() {
        val sessions = listOf(
            createSession("1", LocalDate.now(zoneId).minusDays(7), "Math", 30),
            createSession("2", LocalDate.now(zoneId).minusDays(6), "Math", 25),
            createSession("3", LocalDate.now(zoneId).minusDays(5), "Science", 35),
            createSession("4", LocalDate.now(zoneId).minusDays(2), "Science", 40),
            createSession("5", LocalDate.now(zoneId).minusDays(1), "Math", 45),
            createSession("6", LocalDate.now(zoneId), "Math", 50)
        )
        val premiumController = FakePremiumController(PremiumEntitlementStatus.ACTIVE)

        composeTestRule.setContent {
            SweetFocusTheme {
                StatisticsScreen(
                    sessions = sessions,
                    premiumController = premiumController
                )
            }
        }

        scrollToText(context.getString(R.string.analytics_premium_title))
        scrollToText(context.getString(R.string.analytics_weekly_rhythm_title))
        scrollToText(context.getString(R.string.analytics_best_day_title))
        scrollToText(context.getString(R.string.analytics_monthly_evolution_title))
    }

    @Test
    fun statisticsScreen_whenPremiumUserAndLowData_displaysLowDataGuidance() {
        val sessions = listOf(
            createSession("1", LocalDate.now(zoneId).minusDays(1), "Math", 25),
            createSession("2", LocalDate.now(zoneId), "Science", 35)
        )
        val premiumController = FakePremiumController(PremiumEntitlementStatus.ACTIVE)

        composeTestRule.setContent {
            SweetFocusTheme {
                StatisticsScreen(
                    sessions = sessions,
                    premiumController = premiumController
                )
            }
        }

        scrollToText(context.getString(R.string.analytics_low_data_heading))
        composeTestRule.onNodeWithText(
            context.getString(
                R.string.analytics_low_data_progress,
                sessions.size,
                5
            )
        ).assertIsDisplayed()
        scrollToText(context.getString(R.string.analytics_start_focus_session))
    }

    private fun scrollToText(text: String) {
        composeTestRule.onNodeWithText(text).performScrollTo().assertIsDisplayed()
    }

    private fun createSession(
        id: String,
        date: LocalDate,
        subject: String,
        minutes: Int
    ) = StudySession(
        id = id,
        subject = subject,
        focusMinutes = minutes,
        breakMinutes = 5,
        totalFocusSessions = 1,
        completedAt = ZonedDateTime.of(date, LocalTime.NOON, zoneId).toInstant().toEpochMilli()
    )

    private class FakePremiumController(
        initialStatus: PremiumEntitlementStatus
    ) : PremiumSubscriptionController {
        private val state = MutableStateFlow(
            PremiumSubscriptionUiState(status = initialStatus)
        )

        override val uiState: StateFlow<PremiumSubscriptionUiState> = state

        override fun refresh() = Unit

        override fun requestUpgrade(
            entryPoint: PremiumPaywallEntryPoint,
            feature: PremiumFeature?,
            trigger: PremiumPaywallTrigger
        ) {
            state.value = state.value.copy(
                paywall = PremiumPaywallState(entryPoint = entryPoint, feature = feature, trigger = trigger)
            )
        }

        override fun dismissPaywall() = Unit
        override fun clearError() = Unit
        override suspend fun upgrade(activity: android.app.Activity, selectedOfferToken: String?) = Unit
        override suspend fun restorePurchases() = Unit
        override fun manageSubscription(context: android.content.Context) = Unit
        override fun canAccess(feature: PremiumFeature): Boolean = state.value.status == PremiumEntitlementStatus.ACTIVE
        override fun close() = Unit
    }
}
