package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumEntitlementStatus
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionUiState
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import com.xiloapps.sweetfocus.ui.theme.VeryLightPink

@Composable
internal fun PremiumCard(
    uiState: PremiumSubscriptionUiState,
    onOpenPaywallClick: () -> Unit,
    onManageSubscriptionClick: () -> Unit,
    onRefreshStatusClick: () -> Unit,
    onRestorePurchasesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryLabel = when (uiState.status) {
        PremiumEntitlementStatus.ACTIVE -> stringResource(R.string.premium_card_manage_subscription)
        PremiumEntitlementStatus.PENDING -> stringResource(R.string.premium_card_refresh_status)
        PremiumEntitlementStatus.EXPIRED -> stringResource(R.string.premium_card_upgrade_now)
        PremiumEntitlementStatus.UNAVAILABLE -> stringResource(R.string.premium_card_try_again)
        PremiumEntitlementStatus.FREE -> stringResource(R.string.premium_card_upgrade_now)
    }
    val statusLabel = when (uiState.status) {
        PremiumEntitlementStatus.ACTIVE -> stringResource(R.string.premium_card_status_active)
        PremiumEntitlementStatus.PENDING -> stringResource(R.string.premium_card_status_pending)
        PremiumEntitlementStatus.EXPIRED -> stringResource(R.string.premium_card_status_expired)
        PremiumEntitlementStatus.UNAVAILABLE -> stringResource(R.string.premium_card_status_unavailable)
        PremiumEntitlementStatus.FREE -> stringResource(R.string.premium_card_status_free)
    }
    val subtitle = when (uiState.status) {
        PremiumEntitlementStatus.ACTIVE -> stringResource(R.string.premium_card_subtitle_active)
        PremiumEntitlementStatus.PENDING -> stringResource(R.string.premium_card_subtitle_pending)
        PremiumEntitlementStatus.EXPIRED -> stringResource(R.string.premium_card_subtitle_expired)
        PremiumEntitlementStatus.UNAVAILABLE -> stringResource(R.string.premium_card_subtitle_unavailable)
        PremiumEntitlementStatus.FREE -> stringResource(R.string.premium_card_subtitle_free)
    }
    val primaryAction = when (uiState.status) {
        PremiumEntitlementStatus.ACTIVE -> onManageSubscriptionClick
        PremiumEntitlementStatus.PENDING,
        PremiumEntitlementStatus.UNAVAILABLE -> onRefreshStatusClick
        PremiumEntitlementStatus.EXPIRED,
        PremiumEntitlementStatus.FREE -> onOpenPaywallClick
    }
    val secondaryLabel = when (uiState.status) {
        PremiumEntitlementStatus.ACTIVE -> null
        else -> stringResource(R.string.premium_card_restore_purchases)
    }

    Card(
        modifier = modifier
            .testTag("premium_card")
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = SoftPurple.copy(alpha = 0.12f)
            )
            .border(
                width = 1.dp,
                color = Color(0xFFE0D4F0).copy(alpha = 0.25f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        onClick = primaryAction
    ) {
        Column(
            modifier = Modifier.background(
                Brush.linearGradient(colors = listOf(VeryLightLavender, VeryLightPink))
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    modifier = Modifier.size(42.dp)
                ) {
                    BoxContent()
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.premium_card_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SoftPurple,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = SoftPurple,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 0.dp)
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = primaryAction,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(primaryLabel)
                }

                if (secondaryLabel != null) {
                    TextButton(onClick = onRestorePurchasesClick) {
                        Text(
                            text = secondaryLabel,
                            color = SoftPurple,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = SoftPurple,
            modifier = Modifier.size(20.dp)
        )
    }
}
