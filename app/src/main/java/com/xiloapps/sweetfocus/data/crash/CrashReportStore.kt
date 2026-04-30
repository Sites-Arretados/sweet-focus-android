package com.xiloapps.sweetfocus.data.crash

import android.content.Context

interface CrashReportStore {
    fun save(report: CrashReport)
    fun getLastReport(): CrashReport?
    fun clear()
}

class SharedPreferencesCrashReportStore(
    context: Context
) : CrashReportStore {
    private val preferences = context.createDeviceProtectedStorageContext().getSharedPreferences(
        PREF_NAME,
        Context.MODE_PRIVATE
    )

    override fun save(report: CrashReport) {
        preferences.edit()
            .putLong(KEY_TIMESTAMP, report.timestampMillis)
            .putString(KEY_THREAD, report.threadName)
            .putString(KEY_EXCEPTION_CLASS, report.exceptionClass)
            .putString(KEY_MESSAGE, report.message)
            .putString(KEY_STACK_TRACE, report.stackTrace)
            .apply()
    }

    override fun getLastReport(): CrashReport? {
        val timestamp = preferences.getLong(KEY_TIMESTAMP, 0L)
        if (timestamp == 0L) return null
        return CrashReport(
            timestampMillis = timestamp,
            threadName = preferences.getString(KEY_THREAD, "") ?: "",
            exceptionClass = preferences.getString(KEY_EXCEPTION_CLASS, "") ?: "",
            message = preferences.getString(KEY_MESSAGE, null),
            stackTrace = preferences.getString(KEY_STACK_TRACE, "") ?: ""
        )
    }

    override fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val PREF_NAME = "sweet_focus_crash_reports"
        const val KEY_TIMESTAMP = "timestamp_millis"
        const val KEY_THREAD = "thread_name"
        const val KEY_EXCEPTION_CLASS = "exception_class"
        const val KEY_MESSAGE = "message"
        const val KEY_STACK_TRACE = "stack_trace"
    }
}
