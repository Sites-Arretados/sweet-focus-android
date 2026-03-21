package com.xiloapps.sweetfocus.ui.screens.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // Navigate after 2 seconds
    LaunchedEffect(Unit) {
        delay(2000)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Background Gradients (Faithfully matching Pencil design)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8D5F5).copy(alpha = 0.3f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.5f, 0.35f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFF8C8DC).copy(alpha = 0.2f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.3f, 0.6f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Lilac.copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.75f, 0.7f)
                    )
                )
        )

        // Main Content
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Icon / Logo
            Image(
                painter = painterResource(id = R.drawable.ic_splash_logo),
                contentDescription = "Sweet Focus Logo",
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .shadow(
                        elevation = 32.dp,
                        shape = RoundedCornerShape(32.dp),
                        spotColor = SoftPurple.copy(alpha = 0.25f)
                    ),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            // App Name
            Text(
                text = "Sweet Focus",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Your cozy study companion",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFFB8A5CC),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    letterSpacing = 0.5.sp
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Decorative elements (matching Pencil row)
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(0.25f)
            ) {
                Text("✨", fontSize = 12.sp)
                Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFF8C8DC)))
                Text("🌸", fontSize = 12.sp)
                Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFCFA5FF)))
                Text("✨", fontSize = 12.sp)
            }
        }
    }
}
