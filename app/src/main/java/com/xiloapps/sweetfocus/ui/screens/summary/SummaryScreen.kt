package com.xiloapps.sweetfocus.ui.screens.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.theme.*

@Composable
fun SummaryScreen(
    subject: String,
    focusMinutes: Int,
    breakMinutes: Int,
    onSave: () -> Unit,
    onDiscard: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Background gradients (same as other screens)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8D5F5).copy(alpha = 0.15f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.8f, 0.2f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Hero Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Placeholder for Illustration
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(VeryLightLavender, RoundedCornerShape(30.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🌸", fontSize = 48.sp)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Well done! 🌸",
                        color = Color(0xFF5B2D8E),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "You completed a focus session",
                        color = Color(0xFFB8A5CC),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Session Card
            Card(
                modifier = Modifier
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
                    HorizontalDivider(Modifier, thickness = 1.dp, color = Color(0xFFF1ECFF))
                    SummaryRow(
                        icon = Icons.Rounded.Timer,
                        label = "Focus time",
                        value = "$focusMinutes minutes",
                        iconBackground = Color(0xFFFFEAF4),
                        iconTint = Color(0xFFF8C8DC)
                    )
                    HorizontalDivider(Modifier, thickness = 1.dp, color = Color(0xFFF1ECFF))
                    SummaryRow(
                        icon = Icons.Rounded.Coffee,
                        label = "Break time",
                        value = "$breakMinutes minutes",
                        iconBackground = Color(0xFFF1ECFF),
                        iconTint = Color(0xFF7A4DA3)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = "Save Session",
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Button(
                    onClick = onDiscard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.5.dp, Color(0xFFF1ECFF), RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF7A4DA3)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Text(
                        text = "Discard",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryRow(
    icon: ImageVector,
    label: String,
    value: String,
    iconBackground: Color,
    iconTint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBackground, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                color = Color(0xFFB8A5CC),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = value,
            color = Color(0xFF5B2D8E),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SummaryScreenPreview() {
    SweetFocusTheme {
        SummaryScreen(
            subject = "Mathematics",
            focusMinutes = 25,
            breakMinutes = 5,
            onSave = {},
            onDiscard = {}
        )
    }
}
