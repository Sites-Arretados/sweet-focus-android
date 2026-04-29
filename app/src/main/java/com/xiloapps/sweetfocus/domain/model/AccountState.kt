package com.xiloapps.sweetfocus.domain.model

import com.xiloapps.sweetfocus.auth.UserProfile

sealed interface AccountState {
    data object GUEST : AccountState
    data class SIGNED_IN(val profile: UserProfile) : AccountState
}
