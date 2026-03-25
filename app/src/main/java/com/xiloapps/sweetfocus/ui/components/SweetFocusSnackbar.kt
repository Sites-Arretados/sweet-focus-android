package com.xiloapps.sweetfocus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.ui.event.SnackbarType
import com.xiloapps.sweetfocus.ui.theme.*

@Composable
fun SweetFocusSnackbar(
    message: String,
    type: SnackbarType = SnackbarType.SUCCESS,
    actionLabel: String? = null,
    onActionClick: () -> Unit = {}
) {
    val icon = when (type) {
        SnackbarType.SUCCESS -> Icons.Rounded.Check
        SnackbarType.ERROR -> Icons.Rounded.Close
        SnackbarType.DELETE -> Icons.Rounded.Delete
    }

    val iconTint = when (type) {
        SnackbarType.SUCCESS -> SuccessGreen
        SnackbarType.ERROR, SnackbarType.DELETE -> DestructiveRed
    }

    val iconBackground = when (type) {
        SnackbarType.SUCCESS -> SuccessGreenBackground
        SnackbarType.ERROR, SnackbarType.DELETE -> ErrorBackground
    }
    
    val strokeColor = when (type) {
        SnackbarType.ERROR -> Color(0xFFF8C8DC).copy(alpha = 0.38f) // Pencil: #F8C8DC60
        else -> Color(0xFFE0D4F0)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = SoftPurple.copy(alpha = 0.12f)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, strokeColor)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .heightIn(min = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon Circle
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(iconBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = iconTint
                )
            }

            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            )

            if (actionLabel != null) {
                val actionColor = when (type) {
                    SnackbarType.ERROR -> DestructiveRed
                    SnackbarType.DELETE -> SoftPurple
                    else -> SoftPurple
                }
                
                TextButton(onClick = onActionClick) {
                    Text(
                        text = actionLabel,
                        color = actionColor,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                }
            }
        }
    }
}
