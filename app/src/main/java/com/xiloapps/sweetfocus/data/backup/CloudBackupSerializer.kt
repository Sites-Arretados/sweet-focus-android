package com.xiloapps.sweetfocus.data.backup

import com.xiloapps.sweetfocus.auth.UserProfile
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.reminders.ReminderConfig
import org.json.JSONArray
import org.json.JSONObject

internal object CloudBackupSerializer {
    private const val KEY_SCHEMA_VERSION = "schemaVersion"
    private const val KEY_UPDATED_AT_MILLIS = "updatedAtMillis"
    private const val KEY_ACCOUNT_EMAIL = "accountEmail"
    private const val KEY_USER_PROFILE = "userProfile"
    private const val KEY_SESSIONS = "sessions"
    private const val KEY_DAILY_STREAK = "dailyStreak"
    private const val KEY_REMINDER_CONFIG = "reminderConfig"

    fun toJson(snapshot: CloudBackupSnapshot): String {
        return JSONObject()
            .put(KEY_SCHEMA_VERSION, snapshot.schemaVersion)
            .put(KEY_UPDATED_AT_MILLIS, snapshot.updatedAtMillis)
            .put(KEY_ACCOUNT_EMAIL, snapshot.accountEmail)
            .put(KEY_USER_PROFILE, snapshot.userProfile?.let(::toJson))
            .put(KEY_SESSIONS, JSONArray(snapshot.sessions.map(::toJson)))
            .put(KEY_DAILY_STREAK, toJson(snapshot.dailyStreak))
            .put(KEY_REMINDER_CONFIG, toJson(snapshot.reminderConfig))
            .toString()
    }

    fun fromJson(raw: String): CloudBackupSnapshot {
        val json = JSONObject(raw)
        val sessions = json.optJSONArray(KEY_SESSIONS)
            ?.let { array ->
                buildList {
                    for (index in 0 until array.length()) {
                        add(fromSessionJson(array.getJSONObject(index)))
                    }
                }
            }
            .orEmpty()

        return CloudBackupSnapshot(
            schemaVersion = json.getInt(KEY_SCHEMA_VERSION),
            updatedAtMillis = json.getLong(KEY_UPDATED_AT_MILLIS),
            accountEmail = json.getStringOrNull(KEY_ACCOUNT_EMAIL),
            userProfile = json.optJSONObject(KEY_USER_PROFILE)?.let(::fromUserProfileJson),
            sessions = sessions,
            dailyStreak = fromDailyStreakJson(json.getJSONObject(KEY_DAILY_STREAK)),
            reminderConfig = fromReminderConfigJson(json.getJSONObject(KEY_REMINDER_CONFIG))
        )
    }

    private fun toJson(profile: UserProfile): JSONObject {
        return JSONObject()
            .put("name", profile.name)
            .put("email", profile.email)
            .put("photoUrl", profile.photoUrl)
    }

    private fun fromUserProfileJson(json: JSONObject): UserProfile {
        return UserProfile(
            name = json.getStringOrNull("name"),
            email = json.getStringOrNull("email"),
            photoUrl = json.getStringOrNull("photoUrl")
        )
    }

    private fun toJson(session: StudySession): JSONObject {
        return JSONObject()
            .put("id", session.id)
            .put("subject", session.subject)
            .put("focusMinutes", session.focusMinutes)
            .put("breakMinutes", session.breakMinutes)
            .put("totalFocusSessions", session.totalFocusSessions)
            .put("completedAt", session.completedAt)
    }

    private fun fromSessionJson(json: JSONObject): StudySession {
        return StudySession(
            id = json.getString("id"),
            subject = json.getString("subject"),
            focusMinutes = json.getInt("focusMinutes"),
            breakMinutes = json.getInt("breakMinutes"),
            totalFocusSessions = json.getInt("totalFocusSessions"),
            completedAt = json.getLong("completedAt")
        )
    }

    private fun toJson(streak: DailyStreak): JSONObject {
        return JSONObject()
            .put("currentStreak", streak.currentStreak)
            .put("lastSessionDate", streak.lastSessionDate?.toString())
    }

    private fun fromDailyStreakJson(json: JSONObject): DailyStreak {
        return DailyStreak(
            currentStreak = json.getInt("currentStreak"),
            lastSessionDate = json.getStringOrNull("lastSessionDate")?.takeIf { it.isNotBlank() }?.let(java.time.LocalDate::parse)
        )
    }

    private fun toJson(config: ReminderConfig): JSONObject {
        return JSONObject()
            .put("enabled", config.enabled)
            .put("hour", config.hour)
            .put("minute", config.minute)
            .put("tone", config.tone)
            .put("permissionDenied", config.permissionDenied)
    }

    private fun fromReminderConfigJson(json: JSONObject): ReminderConfig {
        return ReminderConfig(
            enabled = json.getBoolean("enabled"),
            hour = json.getInt("hour"),
            minute = json.getInt("minute"),
            tone = json.getString("tone"),
            permissionDenied = json.getBoolean("permissionDenied")
        )
    }

    private fun JSONObject.getStringOrNull(name: String): String? {
        if (!has(name) || isNull(name)) {
            return null
        }
        return getString(name)
    }
}
