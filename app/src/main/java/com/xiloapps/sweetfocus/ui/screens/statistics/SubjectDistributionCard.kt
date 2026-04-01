package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R

@Composable
internal fun SubjectDistributionCard(bySubject: Map<String, Int>) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(
            elevation = 12.dp,
            shape = RoundedCornerShape(24.dp),
            spotColor = Color(0xFF7A4DA3).copy(alpha = 0.05f)
        ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.study_by_subject_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5B2D8E)
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val totalMinutes = bySubject.values.sum().coerceAtLeast(1)
                bySubject.forEach { (subject, minutes) ->
                    SubjectRow(subject, minutes, minutes.toFloat() / totalMinutes)
                }
            }
        }
    }
}

@Composable
internal fun SubjectRow(subject: String, minutes: Int, fraction: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subject,
                fontSize = 15.sp,
                color = Color(0xFF7A4DA3),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.duration_minutes_short, minutes),
                fontSize = 15.sp,
                color = Color(0xFF5B2D8E),
                fontWeight = FontWeight.Bold
            )
        }
        
        // Simple horizontal bar "chart"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(Color(0xFFF1ECFF), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF7A4DA3), Color(0xFF9B6FC4))
                        ),
                        RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}
