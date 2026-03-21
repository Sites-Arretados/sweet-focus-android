package com.xiloapps.sweetfocus.ui.navigation

object SweetFocusDestinations {
    const val HOME = "home"
    const val CREATE_SESSION = "create_session"
    const val HISTORY = "history"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"
    const val SHARE = "share"
    const val LOGIN = "login"
    const val SPLASH = "splash"

    fun createTimerRoute(subject: String, focusMinutes: Int, breakMinutes: Int, totalFocusSessions: Int): String {
        return "timer/$subject/$focusMinutes/$breakMinutes/$totalFocusSessions"
    }

    const val TIMER_ROUTE_TEMPLATE = "timer/{subject}/{focusMinutes}/{breakMinutes}/{totalFocusSessions}"

    fun createSummaryRoute(subject: String, focusMinutes: Int, breakMinutes: Int, totalFocusSessions: Int): String {
        return "summary/$subject/$focusMinutes/$breakMinutes/$totalFocusSessions"
    }

    const val SUMMARY_ROUTE_TEMPLATE = "summary/{subject}/{focusMinutes}/{breakMinutes}/{totalFocusSessions}"
}
