package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.*
import com.xiloapps.sweetfocus.ui.viewmodel.StudySessionViewModel

@Composable
fun HomeScreen(
    studyViewModel: StudySessionViewModel? = null,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {}
) {
    val lastSessionConfig by studyViewModel?.lastSessionConfig?.collectAsState() ?: remember { mutableStateOf(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Approximate the complex background gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFF8C8DC).copy(alpha = 0.15f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.15f)
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { 
                HomeBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                ) 
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                GreetingSection(name = "Luan 🌸")
                
                lastSessionConfig?.let { config ->
                    FocusSessionCard(
                        title = "Last Session",
                        subtitle = "${config.subject} • ${config.focusMinutes}min",
                        buttonText = "Start Last Session",
                        onStartClick = {
                            studyViewModel?.startSession(config) {
                                onNavigate(SweetFocusDestinations.createTimerRoute(
                                    it.subject, it.focusMinutes, it.breakMinutes, it.totalFocusSessions
                                ))
                            }
                        },
                        modifier = Modifier.testTag("start_last_session_card")
                    )
                }

                FocusSessionCard(onStartClick = { 
                    onNavigate(SweetFocusDestinations.CREATE_SESSION)
                })
                TodayProgressSection(sessions = 2, focusMinutes = 50)
                QuoteCard(quote = "Small steps every day lead to big results")
                
                // Extra padding for bottom
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SweetFocusTheme {
        HomeScreen()
    }
}
