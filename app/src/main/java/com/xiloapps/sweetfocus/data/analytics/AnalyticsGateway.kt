package com.xiloapps.sweetfocus.data.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log

interface AnalyticsGateway {
    fun log(event: AnalyticsEvent)
}

object NoOpAnalyticsGateway : AnalyticsGateway {
    override fun log(event: AnalyticsEvent) = Unit
}

class FirebaseAnalyticsGateway(
    context: Context
) : AnalyticsGateway {
    private val appContext = context.applicationContext
    private val firebaseAnalytics = runCatching {
        val firebaseClass = Class.forName("com.google.firebase.analytics.FirebaseAnalytics")
        firebaseClass.getMethod("getInstance", Context::class.java).invoke(null, appContext)
    }.getOrNull()

    override fun log(event: AnalyticsEvent) {
        val parameters = event.parameters.filterValues { it.isNotBlank() }
        val instance = firebaseAnalytics
        if (instance != null) {
            runCatching {
                val bundle = Bundle().apply {
                    parameters.forEach { (key, value) ->
                        putString(key, value)
                    }
                }
                instance.javaClass
                    .getMethod("logEvent", String::class.java, Bundle::class.java)
                    .invoke(instance, event.name.toEventName(), bundle)
            }.onFailure {
                Log.d(TAG, "Firebase analytics logging failed; falling back to logcat.", it)
                logToLogcat(event)
            }
        } else {
            logToLogcat(event)
        }
    }

    private fun logToLogcat(event: AnalyticsEvent) {
        Log.d(TAG, "${event.name.toEventName()} ${event.parameters}")
    }

    private companion object {
        const val TAG = "SweetFocusAnalytics"
    }
}

interface AnalyticsStateStore {
    fun isEnabled(): Boolean
    fun setEnabled(enabled: Boolean)
    fun hasTrackedFirstOpen(): Boolean
    fun markFirstOpenTracked()
}

object NoOpAnalyticsStateStore : AnalyticsStateStore {
    override fun isEnabled(): Boolean = false
    override fun setEnabled(enabled: Boolean) = Unit
    override fun hasTrackedFirstOpen(): Boolean = true
    override fun markFirstOpenTracked() = Unit
}

class SharedPreferencesAnalyticsStateStore(
    context: Context
) : AnalyticsStateStore {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREF_NAME,
        Context.MODE_PRIVATE
    )

    override fun isEnabled(): Boolean {
        return preferences.getBoolean(KEY_ENABLED, true)
    }

    override fun setEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    override fun hasTrackedFirstOpen(): Boolean {
        return preferences.getBoolean(KEY_FIRST_OPEN_TRACKED, false)
    }

    override fun markFirstOpenTracked() {
        preferences.edit().putBoolean(KEY_FIRST_OPEN_TRACKED, true).apply()
    }

    private companion object {
        const val PREF_NAME = "analytics_state"
        const val KEY_ENABLED = "analytics_enabled"
        const val KEY_FIRST_OPEN_TRACKED = "analytics_first_open_tracked"
    }
}

class InMemoryAnalyticsStateStore(
    private var enabled: Boolean = true,
    private var firstOpenTracked: Boolean = false
) : AnalyticsStateStore {
    override fun isEnabled(): Boolean = enabled
    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    override fun hasTrackedFirstOpen(): Boolean = firstOpenTracked

    override fun markFirstOpenTracked() {
        firstOpenTracked = true
    }
}
