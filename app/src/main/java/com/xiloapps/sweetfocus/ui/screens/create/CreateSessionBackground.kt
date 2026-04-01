package com.xiloapps.sweetfocus.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush as GraphicsBrush
import androidx.compose.ui.graphics.Color
import com.xiloapps.sweetfocus.ui.theme.*

@Composable
fun CreateSessionBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Simple mesh-like gradient approximation with radial gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(SoftPink.copy(alpha = 0.25f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.15f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(VeryLightLavender.copy(alpha = 0.2f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.8f, 0.2f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(Lilac.copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.75f, 0.7f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(SoftPink.copy(alpha = 0.15f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.8f)
                    )
                )
        )

        content()
    }
}
