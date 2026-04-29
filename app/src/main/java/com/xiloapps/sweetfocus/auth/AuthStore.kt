package com.xiloapps.sweetfocus.auth

interface AuthStore {
    fun getUserProfile(): UserProfile?
    fun setUserProfile(profile: UserProfile?)
    fun clear()
}
