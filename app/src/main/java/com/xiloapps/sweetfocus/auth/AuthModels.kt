package com.xiloapps.sweetfocus.auth

data class UserProfile(
    val name: String?,
    val email: String?,
    val photoUrl: String?
)

data class AuthUiState(
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isSignedIn: Boolean get() = userProfile != null
}
