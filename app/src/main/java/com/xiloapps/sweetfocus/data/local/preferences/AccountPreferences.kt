package com.xiloapps.sweetfocus.data.local.preferences

import android.content.Context
import com.xiloapps.sweetfocus.domain.model.AccountState

class AccountPreferences(context: Context) {
    private val authPreferences = AuthPreferences(context)

    fun initializeIfNeeded() {
        // No-op for now, AuthPreferences handles its own state
    }

    fun getAccountState(): AccountState {
        val profile = authPreferences.getUserProfile()
        return if (profile != null) {
            AccountState.SIGNED_IN(profile)
        } else {
            AccountState.GUEST
        }
    }

    fun clearForTesting() {
        authPreferences.clear()
    }

    fun setStateForTesting(accountState: AccountState) {
        when (accountState) {
            is AccountState.GUEST -> authPreferences.setUserProfile(null)
            is AccountState.SIGNED_IN -> authPreferences.setUserProfile(accountState.profile)
        }
    }
}
