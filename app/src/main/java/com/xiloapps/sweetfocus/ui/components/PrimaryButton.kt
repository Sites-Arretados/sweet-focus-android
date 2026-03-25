package com.xiloapps.sweetfocus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.BorderLight
import com.xiloapps.sweetfocus.ui.theme.MediumPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    // Design gradient from SoftPurple to MediumPurple
    val primaryGradient = Brush.verticalGradient(
        colors = listOf(
            SoftPurple,
            MediumPurple
        )
    )
    val disabledGradient = Brush.verticalGradient(
        colors = listOf(
            MutedText.copy(alpha = 0.85f),
            BorderLight
        )
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 4.dp,
            disabledElevation = 0.dp
        ),
        contentPadding = PaddingValues(0.dp) // Reset padding to allow Row/Box to fill with gradient
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(if (enabled) primaryGradient else disabledGradient)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp) // Design is 16, but Material Icons look better with slightly more
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrimaryButtonPreview() {
    SweetFocusTheme {
        val text = stringResource(R.string.btn_start_focus_session)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PrimaryButton(
                text = text,
                onClick = {}
            )
            PrimaryButton(
                text = text,
                onClick = {},
                icon = Icons.Rounded.PlayArrow
            )
        }
    }
}
