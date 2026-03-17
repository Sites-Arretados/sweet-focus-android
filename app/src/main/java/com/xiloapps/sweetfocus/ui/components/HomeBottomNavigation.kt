package com.xiloapps.sweetfocus.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.ui.theme.SoftPurple

@Composable
fun HomeBottomNavigation() {
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier
            .height(80.dp)
            .shadow(12.dp),
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = { Icon(Icons.Rounded.Timer, contentDescription = "Timer") },
            label = { Text("Timer", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SoftPurple,
                selectedTextColor = SoftPurple,
                unselectedIconColor = Color(0xFFB8B7B5),
                unselectedTextColor = Color(0xFFB8B7B5),
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = { Icon(Icons.Rounded.History, contentDescription = "History") },
            label = { Text("History", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = Color(0xFFB8B7B5),
                unselectedTextColor = Color(0xFFB8B7B5)
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = { Icon(Icons.Rounded.BarChart, contentDescription = "Stats") },
            label = { Text("Statistics", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = Color(0xFFB8B7B5),
                unselectedTextColor = Color(0xFFB8B7B5)
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = { Icon(Icons.Rounded.Settings, contentDescription = "Settings") },
            label = { Text("Settings", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = Color(0xFFB8B7B5),
                unselectedTextColor = Color(0xFFB8B7B5)
            )
        )
    }
}
