package com.xiloapps.sweetfocus.data.analytics

import android.content.Intent
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallTrigger
import com.xiloapps.sweetfocus.data.premium.PremiumPlanInfo
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.data.sessionimmersion.AmbientSoundPreset

class SweetFocusAnalytics(
    private val gateway: AnalyticsGateway,
    private val stateStore: AnalyticsStateStore
) {
    companion object {
        fun disabled(): SweetFocusAnalytics {
            return SweetFocusAnalytics(
                gateway = NoOpAnalyticsGateway,
                stateStore = NoOpAnalyticsStateStore
            )
        }
    }

    fun trackAppLaunch(intent: Intent?, isColdStart: Boolean) {
        if (!stateStore.isEnabled()) return

        if (isColdStart) {
            log(
                AnalyticsEvent(
                    name = AnalyticsEventName.APP_OPEN,
                    parameters = mapOf(
                        AnalyticsParamKeys.SOURCE_SCREEN to "launcher"
                    )
                )
            )
        }

        if (!stateStore.hasTrackedFirstOpen()) {
            log(
                AnalyticsEvent(
                    name = AnalyticsEventName.FIRST_OPEN,
                    parameters = mapOf(
                        AnalyticsParamKeys.SOURCE_SCREEN to "launcher"
                    )
                )
            )
            stateStore.markFirstOpenTracked()
        }

        val notificationSource = intent?.getStringExtra(AnalyticsIntentExtras.EXTRA_NOTIFICATION_SOURCE)
        if (notificationSource != null) {
            log(
                AnalyticsEvent(
                    name = AnalyticsEventName.NOTIFICATION_OPENED,
                    parameters = mapOf(
                        AnalyticsParamKeys.SOURCE_SCREEN to notificationSource
                    )
                )
            )
        }
    }

    fun trackOnboardingStarted(sourceScreen: String = "onboarding_name") {
        log(AnalyticsEvent(AnalyticsEventName.ONBOARDING_STARTED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackOnboardingCompleted(sourceScreen: String = "onboarding_intro") {
        log(AnalyticsEvent(AnalyticsEventName.ONBOARDING_COMPLETED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackOnboardingSkipped(sourceScreen: String = "onboarding_intro") {
        log(AnalyticsEvent(AnalyticsEventName.ONBOARDING_SKIPPED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackSessionStarted(config: StudySessionConfig, sourceScreen: String) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.SESSION_STARTED,
                parameters = buildMap {
                    put(AnalyticsParamKeys.SOURCE_SCREEN, sourceScreen)
                    put(AnalyticsParamKeys.SESSION_MODE, config.mode.toAnalyticsValue())
                    put(AnalyticsParamKeys.FOCUS_MINUTES_RANGE, AnalyticsParamNormalizer.focusMinutesRange(config.focusMinutes))
                }
            )
        )
        if (config.mode == SessionMode.STOPWATCH) {
            log(
                AnalyticsEvent(
                    name = AnalyticsEventName.STOPWATCH_STARTED,
                    parameters = mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)
                )
            )
        }
    }

    fun trackFocusCompleted(sourceScreen: String, focusMinutes: Int) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.FOCUS_COMPLETED,
                parameters = mapOf(
                    AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen,
                    AnalyticsParamKeys.FOCUS_MINUTES_RANGE to AnalyticsParamNormalizer.focusMinutesRange(focusMinutes)
                )
            )
        )
    }

    fun trackBreakStarted(sourceScreen: String) {
        log(AnalyticsEvent(AnalyticsEventName.BREAK_STARTED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackBreakCompleted(sourceScreen: String) {
        log(AnalyticsEvent(AnalyticsEventName.BREAK_COMPLETED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackSessionCompleted(sourceScreen: String, focusMinutes: Int, sessionCount: Int) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.SESSION_COMPLETED,
                parameters = mapOf(
                    AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen,
                    AnalyticsParamKeys.FOCUS_MINUTES_RANGE to AnalyticsParamNormalizer.focusMinutesRange(focusMinutes),
                    AnalyticsParamKeys.SESSION_COUNT to sessionCount.toString()
                )
            )
        )
    }

    fun trackTimerCanceled(sourceScreen: String, sessionMode: SessionMode) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.TIMER_CANCELED,
                parameters = mapOf(
                    AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen,
                    AnalyticsParamKeys.SESSION_MODE to sessionMode.toAnalyticsValue()
                )
            )
        )
    }

    fun trackStopwatchCompleted(sourceScreen: String) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.STOPWATCH_COMPLETED,
                parameters = mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)
            )
        )
    }

    fun trackAmbientStarted(sourceScreen: String, preset: AmbientSoundPreset, volume: Int) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.AMBIENT_AUDIO_STARTED,
                parameters = mapOf(
                    AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen,
                    AnalyticsParamKeys.AMBIENT_PRESET to preset.preferenceKey,
                    AnalyticsParamKeys.AMBIENT_VOLUME_BUCKET to AnalyticsParamNormalizer.ambientVolumeBucket(volume)
                )
            )
        )
    }

    fun trackAmbientChanged(sourceScreen: String, preset: AmbientSoundPreset, volume: Int) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.AMBIENT_AUDIO_CHANGED,
                parameters = mapOf(
                    AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen,
                    AnalyticsParamKeys.AMBIENT_PRESET to preset.preferenceKey,
                    AnalyticsParamKeys.AMBIENT_VOLUME_BUCKET to AnalyticsParamNormalizer.ambientVolumeBucket(volume)
                )
            )
        )
    }

    fun trackReminderEnabled(sourceScreen: String) {
        log(AnalyticsEvent(AnalyticsEventName.REMINDER_ENABLED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackReminderDisabled(sourceScreen: String) {
        log(AnalyticsEvent(AnalyticsEventName.REMINDER_DISABLED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackStreakMilestoneReached(streak: Int) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.STREAK_MILESTONE_REACHED,
                parameters = mapOf(
                    AnalyticsParamKeys.STREAK_BUCKET to AnalyticsParamNormalizer.streakBucket(streak)
                )
            )
        )
    }

    fun trackPaywallOpened(entryPoint: PremiumPaywallEntryPoint, trigger: PremiumPaywallTrigger) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.PAYWALL_OPENED,
                parameters = mapOf(
                    AnalyticsParamKeys.ENTRY_POINT to entryPoint.name.lowercase(),
                    AnalyticsParamKeys.TRIGGER_CONTEXT to trigger.name.lowercase()
                )
            )
        )
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.PAYWALL_SOURCE,
                parameters = mapOf(
                    AnalyticsParamKeys.SOURCE_SCREEN to entryPoint.name.lowercase(),
                    AnalyticsParamKeys.TRIGGER_CONTEXT to trigger.name.lowercase()
                )
            )
        )
    }

    fun trackPricingOptionSelected(entryPoint: PremiumPaywallEntryPoint, plan: PremiumPlanInfo?) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.PRICING_OPTION_SELECTED,
                parameters = buildMap {
                    put(AnalyticsParamKeys.ENTRY_POINT, entryPoint.name.lowercase())
                    plan?.let { put(AnalyticsParamKeys.PLAN_TYPE, it.billingPeriodMonths.toPlanTypeLabel()) }
                    plan?.offerToken?.let { put("offer_token", it) }
                }
            )
        )
    }

    fun trackPurchaseStarted(
        entryPoint: PremiumPaywallEntryPoint,
        trigger: PremiumPaywallTrigger,
        planId: String?,
        productId: String?
    ) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.PURCHASE_STARTED,
                parameters = mapOfNotNull(
                    AnalyticsParamKeys.ENTRY_POINT to entryPoint.name.lowercase(),
                    AnalyticsParamKeys.TRIGGER_CONTEXT to trigger.name.lowercase(),
                    AnalyticsParamKeys.PLAN_TYPE to planId,
                    AnalyticsParamKeys.PRODUCT_ID to productId
                )
            )
        )
    }

    fun trackPurchaseCompleted(
        entryPoint: PremiumPaywallEntryPoint,
        trigger: PremiumPaywallTrigger,
        planId: String?,
        productId: String?
    ) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.PURCHASE_COMPLETED,
                parameters = mapOfNotNull(
                    AnalyticsParamKeys.ENTRY_POINT to entryPoint.name.lowercase(),
                    AnalyticsParamKeys.TRIGGER_CONTEXT to trigger.name.lowercase(),
                    AnalyticsParamKeys.PLAN_TYPE to planId,
                    AnalyticsParamKeys.PRODUCT_ID to productId
                )
            )
        )
    }

    fun trackPurchaseCanceled(
        entryPoint: PremiumPaywallEntryPoint,
        trigger: PremiumPaywallTrigger,
        planId: String?,
        productId: String?
    ) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.PURCHASE_CANCELED,
                parameters = mapOfNotNull(
                    AnalyticsParamKeys.ENTRY_POINT to entryPoint.name.lowercase(),
                    AnalyticsParamKeys.TRIGGER_CONTEXT to trigger.name.lowercase(),
                    AnalyticsParamKeys.PLAN_TYPE to planId,
                    AnalyticsParamKeys.PRODUCT_ID to productId
                )
            )
        )
    }

    fun trackRestorePurchaseStarted(
        entryPoint: PremiumPaywallEntryPoint,
        trigger: PremiumPaywallTrigger
    ) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.RESTORE_PURCHASE_STARTED,
                parameters = mapOf(
                    AnalyticsParamKeys.ENTRY_POINT to entryPoint.name.lowercase(),
                    AnalyticsParamKeys.TRIGGER_CONTEXT to trigger.name.lowercase()
                )
            )
        )
    }

    fun trackRestorePurchaseCompleted(
        entryPoint: PremiumPaywallEntryPoint,
        trigger: PremiumPaywallTrigger,
        productId: String?
    ) {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.RESTORE_PURCHASE_COMPLETED,
                parameters = mapOfNotNull(
                    AnalyticsParamKeys.ENTRY_POINT to entryPoint.name.lowercase(),
                    AnalyticsParamKeys.TRIGGER_CONTEXT to trigger.name.lowercase(),
                    AnalyticsParamKeys.PRODUCT_ID to productId
                )
            )
        )
    }

    fun trackSignInStarted(method: String = "google") {
        log(AnalyticsEvent(AnalyticsEventName.SIGN_IN_STARTED, mapOf(AnalyticsParamKeys.SIGN_IN_METHOD to method)))
    }

    fun trackSignInSuccess(method: String = "google") {
        log(AnalyticsEvent(AnalyticsEventName.SIGN_IN_SUCCESS, mapOf(AnalyticsParamKeys.SIGN_IN_METHOD to method)))
    }

    fun trackSignInFailed(method: String = "google") {
        log(AnalyticsEvent(AnalyticsEventName.SIGN_IN_FAILED, mapOf(AnalyticsParamKeys.SIGN_IN_METHOD to method)))
    }

    fun trackSignOut() {
        log(AnalyticsEvent(AnalyticsEventName.SIGN_OUT))
    }

    fun trackSyncStarted(sourceScreen: String = "cloud_backup") {
        log(AnalyticsEvent(AnalyticsEventName.SYNC_STARTED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackSyncCompleted(sourceScreen: String = "cloud_backup") {
        log(AnalyticsEvent(AnalyticsEventName.SYNC_COMPLETED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackSyncFailed(sourceScreen: String = "cloud_backup") {
        log(AnalyticsEvent(AnalyticsEventName.SYNC_FAILED, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackRestoreFromCloud(sourceScreen: String = "cloud_backup") {
        log(AnalyticsEvent(AnalyticsEventName.RESTORE_FROM_CLOUD, mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)))
    }

    fun trackReminderOpenedFromNotification(sourceScreen: String = "reminder_notification") {
        log(
            AnalyticsEvent(
                name = AnalyticsEventName.NOTIFICATION_OPENED,
                parameters = mapOf(AnalyticsParamKeys.SOURCE_SCREEN to sourceScreen)
            )
        )
    }

    private fun log(event: AnalyticsEvent) {
        if (!stateStore.isEnabled()) return
        gateway.log(event)
    }
}

object AnalyticsIntentExtras {
    const val EXTRA_NOTIFICATION_SOURCE = "analytics_notification_source"
}

private fun SessionMode.toAnalyticsValue(): String {
    return when (this) {
        SessionMode.TIMER -> "timer"
        SessionMode.STOPWATCH -> "stopwatch"
    }
}

private fun Int.toPlanTypeLabel(): String {
    return when (this) {
        1 -> "monthly"
        12 -> "yearly"
        else -> "custom"
    }
}

private fun mapOfNotNull(vararg pairs: Pair<String, String?>): Map<String, String> {
    return buildMap {
        pairs.forEach { (key, value) ->
            if (!value.isNullOrBlank()) {
                put(key, value)
            }
        }
    }
}
