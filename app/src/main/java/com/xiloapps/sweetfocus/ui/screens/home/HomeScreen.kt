package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import com.xiloapps.sweetfocus.ui.viewmodel.StudySessionViewModel

@Composable
fun HomeScreen(
    studyViewModel: StudySessionViewModel? = null,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    onStartSession: (StudySessionConfig) -> Unit = {}
) {
    val lastSessionConfig by studyViewModel?.lastSessionConfig?.collectAsState()
        ?: remember { mutableStateOf(null) }
    val quickPresets by studyViewModel?.quickPresets?.collectAsState()
        ?: remember { mutableStateOf(emptyList()) }
    val currentStreak by studyViewModel?.currentStreak?.collectAsState()
        ?: remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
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
                GreetingSection(name = "Willi 🌸")

                if (quickPresets.isNotEmpty()) {
                    QuickPresetsSection(
                        presets = quickPresets,
                        onPresetClick = onStartSession
                    )
                }

                lastSessionConfig?.let { config ->
                    FocusSessionCard(
                        title = stringResource(R.string.last_session_title),
                        subtitle = "${config.subject} • ${
                            stringResource(R.string.duration_minutes_short, config.focusMinutes)
                        }",
                        buttonText = stringResource(R.string.btn_start_last_session),
                        onStartClick = { onStartSession(config) },
                        modifier = Modifier.testTag("start_last_session_card")
                    )
                }

                FocusSessionCard(
                    onStartClick = { onNavigate(SweetFocusDestinations.CREATE_SESSION) }
                )
                TodayProgressSection(
                    sessions = 2,
                    focusMinutes = 50,
                    streak = currentStreak
                )
                QuoteCard(quote = stringResource(R.string.home_quote))

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun QuickPresetsSection(
    presets: List<StudySessionConfig>,
    onPresetClick: (StudySessionConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.quick_start_title),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = SoftPurple
            )
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 24.dp)
        ) {
            items(presets) { preset ->
                PresetChip(
                    config = preset,
                    onClick = { onPresetClick(preset) }
                )
            }
        }
    }
}

@Composable
fun PresetChip(
    config: StudySessionConfig,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("preset_chip_${config.focusMinutes}_${config.breakMinutes}_${config.totalFocusSessions}"),
        color = VeryLightLavender,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${config.focusMinutes} / ${config.breakMinutes}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SoftPurple
                )
            )
            Text(
                text = "×${config.totalFocusSessions}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = SoftPurple.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            )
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
