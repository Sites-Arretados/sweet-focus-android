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
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SoftPurple

@Composable
fun HomeBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier
            .height(80.dp)
            .shadow(12.dp),
        tonalElevation = 0.dp
    ) {
        val items = listOf(
            NavigationItem(
                route = SweetFocusDestinations.HOME,
                icon = Icons.Rounded.Timer,
                label = "Timer"
            ),
            NavigationItem(
                route = SweetFocusDestinations.HISTORY,
                icon = Icons.Rounded.History,
                label = "History"
            ),
            NavigationItem(
                route = SweetFocusDestinations.STATISTICS,
                icon = Icons.Rounded.BarChart,
                label = "Stats"
            ),
            NavigationItem(
                route = SweetFocusDestinations.SETTINGS,
                icon = Icons.Rounded.Settings,
                label = "Settings"
            )
        )

        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { 
                    Text(
                        text = item.label, 
                        fontSize = 11.sp, 
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ) 
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SoftPurple,
                    selectedTextColor = SoftPurple,
                    unselectedIconColor = Color(0xFFB8B7B5),
                    unselectedTextColor = Color(0xFFB8B7B5),
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

private data class NavigationItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)
