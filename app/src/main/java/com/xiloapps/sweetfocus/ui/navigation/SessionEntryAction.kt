package com.xiloapps.sweetfocus.ui.navigation

import androidx.annotation.StringRes
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig

data class SessionEntryAction(
    @param:StringRes val textResId: Int,
    val destination: String
)

fun resolveSessionEntryAction(activeSessionConfig: StudySessionConfig?): SessionEntryAction {
    return if (activeSessionConfig?.takeIf { it.isValid } != null) {
        SessionEntryAction(
            textResId = R.string.btn_go_to_active_session,
            destination = SweetFocusDestinations.FOCUS
        )
    } else {
        SessionEntryAction(
            textResId = R.string.btn_start_new_session,
            destination = SweetFocusDestinations.CREATE_SESSION
        )
    }
}
