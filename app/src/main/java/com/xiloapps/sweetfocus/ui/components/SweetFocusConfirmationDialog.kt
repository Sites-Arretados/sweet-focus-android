package com.xiloapps.sweetfocus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.stringResource
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.*

@Composable
fun SweetFocusConfirmationDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    title: String,
    message: String,
    confirmButtonText: String,
    cancelButtonText: String = stringResource(R.string.btn_cancel),
    icon: ImageVector,
    isDestructive: Boolean = false,
    confirmButtonTag: String = "confirm_button",
    cancelButtonTag: String = "cancel_button"
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .width(320.dp)
                .padding(horizontal = 16.dp)
                .shadow(
                    elevation = 32.dp,
                    shape = RoundedCornerShape(24.dp),
                    spotColor = SoftPurple.copy(alpha = 0.3f),
                    ambientColor = SoftPurple.copy(alpha = 0.3f)
                ),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp, bottom = 20.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Icon Circle
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (isDestructive) VeryLightPink else VeryLightLavender),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isDestructive) DestructiveRed else SoftPurple,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Text Group
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepPurple,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF9C9B99),
                            textAlign = TextAlign.Center,
                            lineHeight = 21.sp
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Button Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Secondary Button (Cancel)
                    DialogButton(
                        text = cancelButtonText,
                        onClick = onDismissRequest,
                        containerColor = VeryLightLavender,
                        contentColor = SoftPurple,
                        borderColor = Color(0xFFE0D4F0),
                        modifier = Modifier
                            .weight(1f)
                            .testTag(cancelButtonTag)
                    )

                    // Primary Button (Confirm)
                    if (isDestructive) {
                        DialogButton(
                            text = confirmButtonText,
                            onClick = onConfirm,
                            containerColor = VeryLightPink,
                            contentColor = DestructiveRed,
                            borderColor = SoftPink.copy(alpha = 0.6f),
                            modifier = Modifier
                                .weight(1f)
                                .testTag(confirmButtonTag)
                        )
                    } else {
                        PrimaryDialogButton(
                            text = confirmButtonText,
                            onClick = onConfirm,
                            modifier = Modifier
                                .weight(1f)
                                .testTag(confirmButtonTag)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PrimaryDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryGradient = Brush.verticalGradient(
        colors = listOf(SoftPurple, MediumPurple)
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = SoftPurple.copy(alpha = 0.2f),
                ambientColor = SoftPurple.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(primaryGradient)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
