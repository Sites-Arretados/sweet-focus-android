package com.xiloapps.sweetfocus.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.components.EmptyState
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.CREATE_SESSION
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    sessions: List<StudySession> = emptyList()
) {
    val reversedSessions = remember(sessions) { sessions.reversed() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Background gradients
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
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = stringResource(R.string.history_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF5B2D8E)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (reversedSessions.isEmpty()) {
                    EmptyState(
                        title = stringResource(R.string.history_empty_title),
                        message = stringResource(R.string.history_empty_message),
                        icon = Icons.Rounded.AutoStories,
                        ctaText = stringResource(R.string.btn_start_session),
                        ctaIcon = Icons.Rounded.PlayArrow,
                        onCtaClick = { onNavigate(CREATE_SESSION) }
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(reversedSessions) { session ->
                            HistoryItem(session)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItem(session: StudySession) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = session.subject,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5B2D8E)
                )
                Text(
                    text = formatDate(session.completedAt),
                    fontSize = 12.sp,
                    color = Color(0xFFB8A5CC)
                )
            }
            
            Text(
                text = stringResource(R.string.duration_minutes_short, session.focusMinutes),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7A4DA3)
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    // Better to use DateFormat.getDateTimeInstance() for localized format
    val sdf = SimpleDateFormat.getDateTimeInstance(SimpleDateFormat.MEDIUM, SimpleDateFormat.SHORT, Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    SweetFocusTheme {
        HistoryScreen()
    }
}
