package com.xiloapps.sweetfocus.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.xiloapps.sweetfocus.auth.AuthStore
import com.xiloapps.sweetfocus.auth.UserProfile

class AuthPreferences(context: Context) : AuthStore {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getUserProfile(): UserProfile? {
        val name = preferences.getString(KEY_NAME, null)
        val email = preferences.getString(KEY_EMAIL, null)
        val photoUrl = preferences.getString(KEY_PHOTO_URL, null)

        return if (name == null && email == null && photoUrl == null) {
            null
        } else {
            UserProfile(name, email, photoUrl)
        }
    }

    override fun setUserProfile(profile: UserProfile?) {
        preferences.edit(commit = true) {
            if (profile != null) {
                putString(KEY_NAME, profile.name)
                putString(KEY_EMAIL, profile.email)
                putString(KEY_PHOTO_URL, profile.photoUrl)
            } else {
                remove(KEY_NAME)
                remove(KEY_EMAIL)
                remove(KEY_PHOTO_URL)
            }
        }
    }

    override fun clear() {
        preferences.edit(commit = true) {
            clear()
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_auth"
        private const val KEY_NAME = "user_name"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_PHOTO_URL = "user_photo_url"
    }
}
