package com.xiloapps.sweetfocus.ui.screens.summary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun SessionSummaryCard(
    subject: String,
    focusMinutes: Int,
    breakMinutes: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 24.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color(0xFF7A4DA3).copy(alpha = 0.04f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SummaryRow(
                icon = Icons.Rounded.Book,
                label = "Subject",
                value = subject,
                iconBackground = Color(0xFFF1ECFF),
                iconTint = Color(0xFF7A4DA3)
            )
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFF1ECFF))
            SummaryRow(
                icon = Icons.Rounded.Timer,
                label = "Focus time",
                value = "$focusMinutes minutes",
                iconBackground = Color(0xFFFFEAF4),
                iconTint = Color(0xFFF8C8DC)
            )
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFF1ECFF))
            SummaryRow(
                icon = Icons.Rounded.Coffee,
                label = "Break time",
                value = "$breakMinutes minutes",
                iconBackground = Color(0xFFF1ECFF),
                iconTint = Color(0xFF7A4DA3)
            )
        }
    }
}
