package com.xiloapps.sweetfocus.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SoftPurple

@Composable
fun HomeBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.shadow(12.dp),
        tonalElevation = 0.dp
    ) {
        val items = listOf(
            NavigationItem(
                route = SweetFocusDestinations.HOME,
                icon = Icons.Rounded.Home,
                labelRes = R.string.bottom_nav_home
            ),
            NavigationItem(
                route = SweetFocusDestinations.FOCUS,
                icon = Icons.Rounded.TrackChanges,
                labelRes = R.string.bottom_nav_focus
            ),
            NavigationItem(
                route = SweetFocusDestinations.HISTORY,
                icon = Icons.Rounded.History,
                labelRes = R.string.bottom_nav_history
            ),
            NavigationItem(
                route = SweetFocusDestinations.STATISTICS,
                icon = Icons.Rounded.BarChart,
                labelRes = R.string.bottom_nav_stats
            ),
            NavigationItem(
                route = SweetFocusDestinations.SETTINGS,
                icon = Icons.Rounded.Settings,
                labelRes = R.string.bottom_nav_settings
            )
        )

        items.forEach { item ->
            val isSelected = currentRoute == item.route
            val label = stringResource(item.labelRes)
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                alwaysShowLabel = true,
                modifier = Modifier.testTag("bottom_nav_${item.route}"),
                icon = { Icon(item.icon, contentDescription = label) },
                label = { 
                    Text(
                        text = label, 
                        fontSize = 11.sp, 
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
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
    @param:StringRes val labelRes: Int
)
