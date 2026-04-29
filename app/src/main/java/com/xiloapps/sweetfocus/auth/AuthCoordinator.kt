package com.xiloapps.sweetfocus.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.xiloapps.sweetfocus.BuildConfig
import com.xiloapps.sweetfocus.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.xiloapps.sweetfocus.data.analytics.SweetFocusAnalytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface AuthController {
    val uiState: StateFlow<AuthUiState>
    suspend fun signIn(context: Context)
    fun signOut()
    fun refresh()
}

class AuthCoordinator(
    private val authStore: AuthStore,
    private val analytics: SweetFocusAnalytics = SweetFocusAnalytics.disabled()
) : AuthController {

    private val _uiState = MutableStateFlow(AuthUiState())
    override val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    override fun refresh() {
        val profile = authStore.getUserProfile()
        _uiState.update { it.copy(userProfile = profile) }
    }

    override suspend fun signIn(context: Context) {
        analytics.trackSignInStarted()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val credentialManager = CredentialManager.create(context)
        val serverClientId = BuildConfig.GOOGLE_SERVER_CLIENT_ID
        if (serverClientId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = context.getString(R.string.auth_sign_in_not_configured)
                )
            }
            analytics.trackSignInFailed()
            return
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        try {
            val result = credentialManager.getCredential(context, request)
            handleSignInSuccess(context, result)
        } catch (e: GetCredentialCancellationException) {
            _uiState.update { it.copy(isLoading = false) }
        } catch (e: Exception) {
            _uiState.update { 
                it.copy(
                    isLoading = false, 
                    errorMessage = e.localizedMessage ?: context.getString(R.string.auth_sign_in_failed)
                ) 
            }
            analytics.trackSignInFailed()
        }
    }

    private fun handleSignInSuccess(context: Context, result: GetCredentialResponse) {
        val credential = result.credential
        
        if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val profile = UserProfile(
                name = googleIdTokenCredential.displayName,
                email = googleIdTokenCredential.id,
                photoUrl = googleIdTokenCredential.profilePictureUri?.toString()
            )
            authStore.setUserProfile(profile)
            _uiState.update { it.copy(userProfile = profile, isLoading = false) }
            analytics.trackSignInSuccess()
        } else {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = context.getString(R.string.auth_sign_in_unexpected_credential)
                )
            }
            analytics.trackSignInFailed()
        }
    }

    override fun signOut() {
        authStore.clear()
        _uiState.update { it.copy(userProfile = null) }
        analytics.trackSignOut()
    }
}
