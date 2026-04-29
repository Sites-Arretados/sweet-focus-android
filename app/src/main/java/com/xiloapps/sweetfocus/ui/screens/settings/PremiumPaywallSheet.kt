package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumPlanInfo
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionUiState
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallTrigger
import com.xiloapps.sweetfocus.ui.components.SecondaryButton
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import com.xiloapps.sweetfocus.ui.theme.VeryLightPink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PremiumPaywallSheet(
    uiState: PremiumSubscriptionUiState,
    onDismiss: () -> Unit,
    onUpgradeClick: (String?) -> Unit,
    onRestoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paywall = uiState.paywall
    val plans = remember(uiState.product) {
        val productPlans = uiState.product?.plans.orEmpty()
        if (productPlans.isNotEmpty()) {
            productPlans
        } else {
            listOf(
                PremiumPlanInfo(
                    planId = uiState.product?.productId ?: "premium",
                    title = uiState.product?.title.orEmpty(),
                    formattedPrice = uiState.product?.formattedPrice.orEmpty(),
                    billingPeriodMonths = 1,
                    offerToken = uiState.product?.offerToken,
                    isBestValue = true,
                    description = uiState.product?.description
                )
            )
        }
    }
    val defaultSelection = remember(plans) {
        plans.firstOrNull { it.isBestValue } ?: plans.firstOrNull()
    }
    var selectedPlanToken by rememberSaveable(paywall?.entryPoint, uiState.product?.productId) {
        mutableStateOf(defaultSelection?.offerToken)
    }

    val title = when (paywall?.trigger) {
        PremiumPaywallTrigger.PROGRESS -> stringResource(R.string.premium_paywall_progress_title)
        PremiumPaywallTrigger.VALUE -> stringResource(R.string.premium_paywall_value_title)
        PremiumPaywallTrigger.SETTINGS -> stringResource(R.string.premium_paywall_settings_title)
        PremiumPaywallTrigger.RESTORE -> stringResource(R.string.premium_paywall_restore_title)
        PremiumPaywallTrigger.FEATURE,
        null -> when (paywall?.entryPoint) {
            PremiumPaywallEntryPoint.FEATURE_PROMPT -> stringResource(R.string.premium_paywall_feature_title)
            PremiumPaywallEntryPoint.HOME_PROMPT -> stringResource(R.string.premium_paywall_progress_title)
            PremiumPaywallEntryPoint.STATISTICS_PREVIEW -> stringResource(R.string.premium_paywall_value_title)
            PremiumPaywallEntryPoint.RESTORE_PROMPT -> stringResource(R.string.premium_paywall_restore_title)
            PremiumPaywallEntryPoint.SETTINGS_CARD,
            null -> stringResource(R.string.premium_paywall_settings_title)
        }
    }
    val subtitle = when (paywall?.trigger) {
        PremiumPaywallTrigger.PROGRESS -> stringResource(R.string.premium_paywall_progress_subtitle)
        PremiumPaywallTrigger.VALUE -> stringResource(R.string.premium_paywall_value_subtitle)
        PremiumPaywallTrigger.SETTINGS -> stringResource(R.string.premium_paywall_settings_subtitle)
        PremiumPaywallTrigger.RESTORE -> stringResource(R.string.premium_paywall_restore_subtitle)
        PremiumPaywallTrigger.FEATURE,
        null -> when (paywall?.entryPoint) {
            PremiumPaywallEntryPoint.FEATURE_PROMPT -> stringResource(R.string.premium_paywall_feature_subtitle)
            PremiumPaywallEntryPoint.HOME_PROMPT -> stringResource(R.string.premium_paywall_progress_subtitle)
            PremiumPaywallEntryPoint.STATISTICS_PREVIEW -> stringResource(R.string.premium_paywall_value_subtitle)
            PremiumPaywallEntryPoint.RESTORE_PROMPT -> stringResource(R.string.premium_paywall_restore_subtitle)
            PremiumPaywallEntryPoint.SETTINGS_CARD,
            null -> stringResource(R.string.premium_paywall_settings_subtitle)
        }
    }
    val outcomeBullets = when (paywall?.trigger) {
        PremiumPaywallTrigger.PROGRESS -> listOf(
            R.string.premium_paywall_bullet_progress_1,
            R.string.premium_paywall_bullet_progress_2,
            R.string.premium_paywall_bullet_progress_3
        )
        PremiumPaywallTrigger.VALUE -> listOf(
            R.string.premium_paywall_bullet_value_1,
            R.string.premium_paywall_bullet_value_2,
            R.string.premium_paywall_bullet_value_3
        )
        PremiumPaywallTrigger.SETTINGS,
        PremiumPaywallTrigger.FEATURE,
        PremiumPaywallTrigger.RESTORE,
        null -> listOf(
            R.string.premium_paywall_bullet_default_1,
            R.string.premium_paywall_bullet_default_2,
            R.string.premium_paywall_bullet_default_3
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("premium_paywall_sheet"),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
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
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MutedText,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                outcomeBullets.forEach { textRes ->
                    PremiumFeatureBullet(text = stringResource(textRes))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.premium_paywall_plans_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = DeepPurple,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = stringResource(R.string.premium_paywall_plans_subtitle),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    plans.forEach { plan ->
                        PremiumPlanRow(
                            plan = plan,
                            selected = selectedPlanToken == plan.offerToken || plans.size == 1,
                            onClick = { selectedPlanToken = plan.offerToken }
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.premium_paywall_secure_note),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SoftPurple,
                    fontWeight = FontWeight.SemiBold
                )
            )

            SecondaryButton(
                text = stringResource(
                    R.string.premium_paywall_upgrade_cta,
                    plans.firstOrNull { it.offerToken == selectedPlanToken }?.formattedPrice
                        ?: defaultSelection?.formattedPrice
                        ?: stringResource(R.string.premium_paywall_price_placeholder)
                ),
                onClick = { onUpgradeClick(selectedPlanToken) },
                enabled = !uiState.isPurchasing && !uiState.isRestoring,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftPurple)
                Text(
                    text = stringResource(R.string.premium_paywall_restore_hint),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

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

@Composable
private fun PremiumPlanRow(
    plan: PremiumPlanInfo,
    selected: Boolean,
    onClick: () -> Unit
) {
    val title = when (plan.billingPeriodMonths) {
        1 -> stringResource(R.string.premium_plan_monthly)
        12 -> stringResource(R.string.premium_plan_yearly)
        else -> stringResource(R.string.premium_plan_custom, plan.billingPeriodMonths)
    }
    val subtitle = plan.description ?: stringResource(R.string.premium_plan_transparent_pricing)
    val borderColor = if (selected) SoftPurple else VeryLightLavender
    val backgroundColor = if (selected) VeryLightLavender else VeryLightPink.copy(alpha = 0.45f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .background(backgroundColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (plan.isBestValue) {
                        Text(
                            text = stringResource(R.string.premium_plan_best_value),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SoftPurple,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Text(
                text = plan.formattedPrice.ifBlank { stringResource(R.string.premium_paywall_price_placeholder) },
                style = MaterialTheme.typography.titleMedium.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}
