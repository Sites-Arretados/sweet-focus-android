package com.xiloapps.sweetfocus.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class StreakMilestonePreferences(context: Context) : StreakMilestoneStore {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getAcknowledgedMilestones(): Set<Int> {
        return preferences.getStringSet(KEY_ACKNOWLEDGED_MILESTONES, emptySet())
            .orEmpty()
            .mapNotNull(String::toIntOrNull)
            .toSet()
    }

    override fun acknowledgeMilestone(milestone: Int) {
        val updatedMilestones = getAcknowledgedMilestones()
            .toMutableSet()
            .apply { add(milestone) }
            .map(Int::toString)
            .toSet()

        preferences.edit(commit = true) {
            putStringSet(KEY_ACKNOWLEDGED_MILESTONES, updatedMilestones)
        }
    }

    fun clearForTesting() {
        preferences.edit(commit = true) { clear() }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_streak_milestones"
        private const val KEY_ACKNOWLEDGED_MILESTONES = "acknowledged_milestones"
    }
}
