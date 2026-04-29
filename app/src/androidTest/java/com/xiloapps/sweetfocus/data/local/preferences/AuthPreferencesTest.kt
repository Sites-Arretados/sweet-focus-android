package com.xiloapps.sweetfocus.data.local.preferences

import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.auth.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthPreferencesTest {

    private lateinit var authPreferences: AuthPreferences

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        authPreferences = AuthPreferences(context)
        authPreferences.clear()
    }

    @Test
    fun saveAndGetUserProfile() {
        val profile = UserProfile("Luan", "luan@test.com", "https://photo.url")
        authPreferences.setUserProfile(profile)

        val retrieved = authPreferences.getUserProfile()
        assertEquals(profile, retrieved)
    }

    @Test
    fun clearUserProfile() {
        val profile = UserProfile("Luan", "luan@test.com", null)
        authPreferences.setUserProfile(profile)
        authPreferences.clear()

        assertNull(authPreferences.getUserProfile())
    }

    @Test
    fun getInitialProfile_isNull() {
        assertNull(authPreferences.getUserProfile())
    }
}
