package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.Nunito
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.TextSecondary

@Composable
fun GreetingSection(name: String?) {
    val greetingText = if (name.isNullOrBlank()) {
        stringResource(R.string.hi_there)
    } else {
        stringResource(R.string.hi_name, name)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = greetingText,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                color = SoftPurple,
                fontSize = 28.sp
            )
        )
        Text(
            text = stringResource(R.string.ready_to_focus),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = Nunito,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                fontSize = 15.sp
            )
        )
    }
}
