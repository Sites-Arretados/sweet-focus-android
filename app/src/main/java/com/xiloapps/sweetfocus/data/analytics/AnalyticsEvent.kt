package com.xiloapps.sweetfocus.data.analytics

enum class AnalyticsEventName(val eventName: String) {
    FIRST_OPEN("first_open"),
    APP_OPEN("app_open"),
    ONBOARDING_STARTED("onboarding_started"),
    ONBOARDING_COMPLETED("onboarding_completed"),
    ONBOARDING_SKIPPED("onboarding_skipped"),
    SESSION_STARTED("session_started"),
    FOCUS_COMPLETED("focus_completed"),
    BREAK_STARTED("break_started"),
    BREAK_COMPLETED("break_completed"),
    SESSION_COMPLETED("session_completed"),
    TIMER_CANCELED("timer_canceled"),
    STOPWATCH_STARTED("stopwatch_started"),
    STOPWATCH_COMPLETED("stopwatch_completed"),
    AMBIENT_AUDIO_STARTED("ambient_audio_started"),
    AMBIENT_AUDIO_CHANGED("ambient_audio_changed"),
    REMINDER_ENABLED("reminder_enabled"),
    REMINDER_DISABLED("reminder_disabled"),
    NOTIFICATION_OPENED("notification_opened"),
    STREAK_MILESTONE_REACHED("streak_milestone_reached"),
    PAYWALL_OPENED("paywall_opened"),
    PAYWALL_SOURCE("paywall_source"),
    PRICING_OPTION_SELECTED("pricing_option_selected"),
    PURCHASE_STARTED("purchase_started"),
    PURCHASE_COMPLETED("purchase_completed"),
    PURCHASE_CANCELED("purchase_canceled"),
    RESTORE_PURCHASE_STARTED("restore_purchase_started"),
    RESTORE_PURCHASE_COMPLETED("restore_purchase_completed"),
    SIGN_IN_STARTED("sign_in_started"),
    SIGN_IN_SUCCESS("sign_in_success"),
    SIGN_IN_FAILED("sign_in_failed"),
    SIGN_OUT("sign_out"),
    SYNC_STARTED("sync_started"),
    SYNC_COMPLETED("sync_completed"),
    SYNC_FAILED("sync_failed"),
    RESTORE_FROM_CLOUD("restore_from_cloud")
}

data class AnalyticsEvent(
    val name: AnalyticsEventName,
    val parameters: Map<String, String> = emptyMap()
)

object AnalyticsParamKeys {
    const val SOURCE_SCREEN = "source_screen"
    const val TRIGGER_CONTEXT = "trigger_context"
    const val PLAN_TYPE = "plan_type"
    const val SESSION_MODE = "session_mode"
    const val FOCUS_MINUTES_RANGE = "focus_minutes_range"
    const val SESSION_COUNT = "session_count"
    const val STREAK_BUCKET = "streak_bucket"
    const val AMBIENT_PRESET = "ambient_preset"
    const val AMBIENT_VOLUME_BUCKET = "ambient_volume_bucket"
    const val RESULT = "result"
    const val ENTRY_POINT = "entry_point"
    const val FEATURE = "feature"
    const val PRODUCT_ID = "product_id"
    const val PURCHASE_ORIGIN = "purchase_origin"
    const val SIGN_IN_METHOD = "sign_in_method"
}

object AnalyticsParamNormalizer {
    fun focusMinutesRange(minutes: Int): String {
        return when (minutes.coerceAtLeast(0)) {
            in 0..5 -> "0-5"
            in 6..15 -> "6-15"
            in 16..30 -> "16-30"
            in 31..45 -> "31-45"
            in 46..60 -> "46-60"
            else -> "60+"
        }
    }

    fun streakBucket(streak: Int): String {
        return when (streak.coerceAtLeast(0)) {
            0 -> "0"
            in 1..3 -> "1-3"
            in 4..7 -> "4-7"
            in 8..14 -> "8-14"
            else -> "15+"
        }
    }

    fun ambientVolumeBucket(volume: Int): String {
        return when (volume.coerceIn(0, 100)) {
            0 -> "muted"
            in 1..25 -> "quiet"
            in 26..50 -> "balanced"
            in 51..75 -> "present"
            else -> "high"
        }
    }
}

fun AnalyticsEventName.toEventName(): String = eventName
