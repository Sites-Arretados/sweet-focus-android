package com.xiloapps.sweetfocus.ui.screens.home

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumConversionPromptDecision
import com.xiloapps.sweetfocus.data.premium.PremiumConversionPromptVariant
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.TextSecondary
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import com.xiloapps.sweetfocus.ui.theme.VeryLightPink

@Composable
fun PremiumMomentumPromptCard(
    decision: PremiumConversionPromptDecision,
    onViewPremiumClick: () -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = when (decision.variant) {
        PremiumConversionPromptVariant.MOMENTUM -> stringResource(R.string.premium_momentum_title)
        PremiumConversionPromptVariant.CONSISTENCY -> stringResource(R.string.premium_consistency_title)
    }
    val body = when (decision.variant) {
        PremiumConversionPromptVariant.MOMENTUM -> stringResource(R.string.premium_momentum_body)
        PremiumConversionPromptVariant.CONSISTENCY -> stringResource(R.string.premium_consistency_body)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("premium_momentum_prompt")
            .border(1.dp, VeryLightLavender, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = VeryLightPink.copy(alpha = 0.56f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = SoftPurple,
                    modifier = Modifier.size(26.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            Text(
                text = stringResource(R.string.premium_momentum_note),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SoftPurple,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                PrimaryButton(
                    text = stringResource(R.string.premium_momentum_cta),
                    onClick = onViewPremiumClick,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onDismissClick) {
                    Text(
                        text = stringResource(R.string.premium_momentum_dismiss),
                        color = SoftPurple,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

