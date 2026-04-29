package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionUiState
import com.xiloapps.sweetfocus.ui.components.SecondaryButton
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PremiumPaywallSheet(
    uiState: PremiumSubscriptionUiState,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit,
    onRestoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("premium_paywall_sheet"),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VeryLightLavender,
                    modifier = Modifier.size(52.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SoftPurple
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.premium_paywall_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = stringResource(
                            R.string.premium_paywall_subtitle,
                            uiState.product?.formattedPrice ?: stringResource(R.string.premium_paywall_price_placeholder)
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MutedText,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            PremiumFeatureBullet(text = stringResource(R.string.premium_paywall_feature_analytics))
            PremiumFeatureBullet(text = stringResource(R.string.premium_paywall_feature_presets))
            PremiumFeatureBullet(text = stringResource(R.string.premium_paywall_feature_themes))
            PremiumFeatureBullet(text = stringResource(R.string.premium_paywall_feature_sounds))

            uiState.errorType?.let {
                Text(
                    text = stringResource(R.string.premium_paywall_error_reassurance),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            SecondaryButton(
                text = stringResource(
                    R.string.premium_paywall_upgrade_cta,
                    uiState.product?.formattedPrice ?: stringResource(R.string.premium_paywall_price_placeholder)
                ),
                onClick = onUpgradeClick,
                enabled = !uiState.isPurchasing && !uiState.isRestoring,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onRestoreClick, enabled = !uiState.isPurchasing && !uiState.isRestoring) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, tint = SoftPurple)
                        Text(text = stringResource(R.string.premium_paywall_restore_cta), color = SoftPurple)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.premium_paywall_dismiss_cta), color = SoftPurple)
                }
            }
        }
    }
}

@Composable
private fun PremiumFeatureBullet(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = SoftPurple
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = DeepPurple,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

