package com.xiloapps.sweetfocus.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation

@Composable
internal fun PlaceholderDestinationScreen(
    name: String,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(text = name)
        }
    }
}
