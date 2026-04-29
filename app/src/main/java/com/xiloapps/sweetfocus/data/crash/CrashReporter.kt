package com.xiloapps.sweetfocus.data.crash

import android.content.Context
import android.util.Log

interface CrashReporter {
    fun install()
    fun report(throwable: Throwable)
}

class LaunchCrashReporter(
    private val context: Context,
    private val store: CrashReportStore = SharedPreferencesCrashReportStore(context)
) : CrashReporter {
    private var installed = false

    override fun install() {
        if (installed) return
        installed = true

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            reportInternal(thread.name, throwable)
            previousHandler?.uncaughtException(thread, throwable)
                ?: Log.e(TAG, "Uncaught exception in launch build", throwable)
        }
    }

    override fun report(throwable: Throwable) {
        reportInternal(Thread.currentThread().name, throwable)
    }

    private fun reportInternal(threadName: String, throwable: Throwable) {
        val report = CrashReport(
            timestampMillis = System.currentTimeMillis(),
            threadName = threadName,
            exceptionClass = throwable::class.java.name,
            message = throwable.message,
            stackTrace = Log.getStackTraceString(throwable)
        )
        store.save(report)
        Log.e(TAG, "Captured crash report", throwable)
        runCatching {
            val crashlytics = Class.forName("com.google.firebase.crashlytics.FirebaseCrashlytics")
                .getMethod("getInstance")
                .invoke(null)
            crashlytics.javaClass
                .getMethod("recordException", Throwable::class.java)
                .invoke(crashlytics, throwable)
        }.onFailure {
            Log.d(TAG, "Crashlytics unavailable; persisted local crash report instead.", it)
        }
    }

    private companion object {
        const val TAG = "SweetFocusCrash"
    }
}
