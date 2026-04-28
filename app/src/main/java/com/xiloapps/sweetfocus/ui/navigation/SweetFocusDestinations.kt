package com.xiloapps.sweetfocus.ui.navigation

import android.net.Uri

object SweetFocusDestinations {
    const val ONBOARDING_NAME = "onboarding_name"
    const val ONBOARDING_INTRO = "onboarding_intro"
    const val ONBOARDING_INTRO_TEMPLATE = "onboarding_intro/{displayName}"
    const val HOME = "home"
    const val FOCUS = "focus"
    const val CREATE_SESSION = "create_session"
    const val HISTORY = "history"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"
    const val SHARE = "share"
    const val LOGIN = "login"

    fun createOnboardingIntroRoute(displayName: String): String {
        return "$ONBOARDING_INTRO/${Uri.encode(displayName)}"
    }

    fun createSummaryRoute(subject: String, focusMinutes: Int, breakMinutes: Int, totalFocusSessions: Int): String {
        return "summary/$subject/$focusMinutes/$breakMinutes/$totalFocusSessions"
    }

    const val SUMMARY_ROUTE_TEMPLATE = "summary/{subject}/{focusMinutes}/{breakMinutes}/{totalFocusSessions}"
}
