package com.xiloapps.sweetfocus.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthCoordinatorTest {

    private lateinit var authStore: FakeAuthStore
    private lateinit var coordinator: AuthCoordinator

    @Before
    fun setup() {
        authStore = FakeAuthStore()
        coordinator = AuthCoordinator(authStore)
    }

    @Test
    fun `refresh updates UI state from store`() = runTest {
        val profile = UserProfile("Luan", "luan@test.com", null)
        authStore.setUserProfile(profile)
        
        coordinator.refresh()
        
        val state = coordinator.uiState.value
        assertEquals(profile, state.userProfile)
        assertTrue(state.isSignedIn)
    }

    @Test
    fun `signOut clears store and UI state`() = runTest {
        authStore.setUserProfile(UserProfile("Luan", "luan@test.com", null))
        coordinator.refresh()
        
        coordinator.signOut()
        
        assertNull(authStore.getUserProfile())
        assertNull(coordinator.uiState.value.userProfile)
        assertFalse(coordinator.uiState.value.isSignedIn)
    }

    @Test
    fun `initial state is guest when store is empty`() = runTest {
        val state = coordinator.uiState.value
        assertNull(state.userProfile)
        assertFalse(state.isSignedIn)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    private class FakeAuthStore : AuthStore {
        private var profile: UserProfile? = null

        override fun getUserProfile(): UserProfile? = profile
        override fun setUserProfile(profile: UserProfile?) {
            this.profile = profile
        }
        override fun clear() {
            profile = null
        }
    }
}
