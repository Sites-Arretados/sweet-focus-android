package com.xiloapps.sweetfocus

import android.app.Application
import com.xiloapps.sweetfocus.data.crash.LaunchCrashReporter

class SweetFocusApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LaunchCrashReporter(this).install()
    }
}
