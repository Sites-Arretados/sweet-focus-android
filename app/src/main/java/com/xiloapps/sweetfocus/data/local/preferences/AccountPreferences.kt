package com.xiloapps.sweetfocus.data.local.preferences

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import com.xiloapps.sweetfocus.domain.model.AccountState
import androidx.core.content.edit

class AccountPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun initializeIfNeeded() {
        if (preferences.getBoolean(KEY_INITIALIZED, false)) {
            return
        }

        preferences.edit(commit = true) {
            putBoolean(KEY_INITIALIZED, true)
                .putString(KEY_ACCOUNT_STATE, AccountState.GUEST.name)
        }
    }

    fun getAccountState(): AccountState {
        val storedValue = preferences.getString(KEY_ACCOUNT_STATE, AccountState.GUEST.name)
        return storedValue
            ?.let(AccountState::valueOf)
            ?: AccountState.GUEST
    }

    fun clearForTesting() {
        preferences.edit(commit = true) { clear() }
    }

    @SuppressLint("UseKtx")
    fun setStateForTesting(accountState: AccountState) {
        preferences.edit(commit = true) {
            putBoolean(KEY_INITIALIZED, true)
                .putString(KEY_ACCOUNT_STATE, accountState.name)
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_account"
        private const val KEY_INITIALIZED = "initialized"
        private const val KEY_ACCOUNT_STATE = "account_state"
    }
}
