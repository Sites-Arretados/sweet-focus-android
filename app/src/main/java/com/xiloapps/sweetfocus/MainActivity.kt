package com.xiloapps.sweetfocus

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.xiloapps.sweetfocus.data.local.database.SweetFocusDatabase
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusNavGraph
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            installSplashScreen()
        } else {
            setTheme(R.style.Theme_SweetFocus)
        }

        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setBackgroundDrawableResource(R.color.very_light_lavender)

        val database = SweetFocusDatabase.getDatabase(this)
        val repository = StudySessionRepository(
            studySessionDao = database.studySessionDao(),
            dailyStreakDao = database.dailyStreakDao()
        )

        setContent {
            SweetFocusTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SweetFocusNavGraph(repository = repository)
                }
            }
        }
    }
}
