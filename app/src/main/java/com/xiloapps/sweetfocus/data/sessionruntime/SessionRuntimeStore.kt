package com.xiloapps.sweetfocus.data.sessionruntime

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.xiloapps.sweetfocus.domain.model.SessionMode
import org.json.JSONObject

interface SessionRuntimeStore {
    fun getSessionRuntimeSnapshot(): SessionRuntimeSnapshot?
    fun setSessionRuntimeSnapshot(snapshot: SessionRuntimeSnapshot?)
}

class SharedPreferencesSessionRuntimeStore(context: Context) : SessionRuntimeStore {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getSessionRuntimeSnapshot(): SessionRuntimeSnapshot? {
        val raw = preferences.getString(KEY_RUNTIME_SNAPSHOT, null) ?: return null
        return runCatching {
            JSONObject(raw).toSnapshot()
        }.getOrNull()
    }

    override fun setSessionRuntimeSnapshot(snapshot: SessionRuntimeSnapshot?) {
        preferences.edit(commit = true) {
            if (snapshot == null) {
                remove(KEY_RUNTIME_SNAPSHOT)
            } else {
                putString(KEY_RUNTIME_SNAPSHOT, snapshot.toJson().toString())
            }
        }
    }

    fun clearForTesting() {
        preferences.edit(commit = true) { clear() }
    }

    private fun JSONObject.toSnapshot(): SessionRuntimeSnapshot {
        return SessionRuntimeSnapshot(
            subject = optString("subject"),
            mode = SessionMode.valueOf(optString("mode", SessionMode.TIMER.name)),
            focusMinutes = optInt("focusMinutes"),
            breakMinutes = optInt("breakMinutes"),
            totalFocusSessions = optInt("totalFocusSessions"),
            secondsPerMinute = optInt("secondsPerMinute", SessionRuntimeSnapshot.DEFAULT_SECONDS_PER_MINUTE),
            phase = SessionPhase.valueOf(optString("phase", SessionPhase.FOCUS.name)),
            currentSession = optInt("currentSession", 1),
            isRunning = optBoolean("isRunning", false),
            isStarted = optBoolean("isStarted", false),
            showAdvancePrompt = optBoolean("showAdvancePrompt", false),
            pendingAdvanceTarget = if (has("pendingAdvanceTarget") && !isNull("pendingAdvanceTarget")) {
                AdvanceTarget.valueOf(optString("pendingAdvanceTarget"))
            } else {
                null
            },
            phaseStartedAtMillis = optLong("phaseStartedAtMillis", 0L),
            phaseEndsAtMillis = optLong("phaseEndsAtMillis", 0L),
            stopwatchStartedAtMillis = optLong("stopwatchStartedAtMillis", 0L),
            pausedRemainingSeconds = optInt("pausedRemainingSeconds", 0),
            pausedElapsedSeconds = optInt("pausedElapsedSeconds", 0)
        )
    }

    private fun SessionRuntimeSnapshot.toJson(): JSONObject {
        return JSONObject().apply {
            put("subject", subject)
            put("mode", mode.name)
            put("focusMinutes", focusMinutes)
            put("breakMinutes", breakMinutes)
            put("totalFocusSessions", totalFocusSessions)
            put("secondsPerMinute", secondsPerMinute)
            put("phase", phase.name)
            put("currentSession", currentSession)
            put("isRunning", isRunning)
            put("isStarted", isStarted)
            put("showAdvancePrompt", showAdvancePrompt)
            put("pendingAdvanceTarget", pendingAdvanceTarget?.name)
            put("phaseStartedAtMillis", phaseStartedAtMillis)
            put("phaseEndsAtMillis", phaseEndsAtMillis)
            put("stopwatchStartedAtMillis", stopwatchStartedAtMillis)
            put("pausedRemainingSeconds", pausedRemainingSeconds)
            put("pausedElapsedSeconds", pausedElapsedSeconds)
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_session_runtime"
        private const val KEY_RUNTIME_SNAPSHOT = "runtime_snapshot"
    }
}
