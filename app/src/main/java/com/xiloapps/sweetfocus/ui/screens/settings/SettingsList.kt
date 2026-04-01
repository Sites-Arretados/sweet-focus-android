package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.*

@Composable
internal fun SettingsList(
    notificationsEnabled: Boolean,
    onNotificationsToggle: (Boolean) -> Unit,
    selectedTheme: String,
    onThemeChange: (String) -> Unit,
    selectedLanguage: String,
) {
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            onDismiss = { showLanguageDialog = false },
            onLanguageSelected = { langCode ->
                val appLocales: LocaleListCompat = LocaleListCompat.forLanguageTags(langCode)
                AppCompatDelegate.setApplicationLocales(appLocales)
                showLanguageDialog = false
            }
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = SoftPurple.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            SettingsRow(
                icon = Icons.Rounded.Notifications,
                iconContainerColor = VeryLightLavender,
                title = stringResource(R.string.settings_notifications_title),
                subtitle = stringResource(R.string.settings_notifications_subtitle),
                action = {
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onNotificationsToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SoftPurple,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFE0D4F0),
                            uncheckedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .graphicsLayer(scaleX = 0.8f, scaleY = 0.8f)
                            .testTag("notifications_switch")
                    )
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 1.dp,
                color = VeryLightLavender
            )

            SettingsRow(
                icon = Icons.Rounded.Palette,
                iconContainerColor = VeryLightPink,
                title = stringResource(R.string.settings_theme_title),
                subtitle = stringResource(R.string.settings_theme_subtitle),
                action = {
                    val lightLabel = stringResource(R.string.theme_light)
                    val darkLabel = stringResource(R.string.theme_dark)
                    SegmentedControl(
                        options = listOf(lightLabel, darkLabel),
                        selectedOption = if (selectedTheme == "Light") lightLabel else darkLabel,
                        onOptionSelected = {
                            onThemeChange(if (it == lightLabel) "Light" else "Dark")
                        }
                    )
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 1.dp,
                color = VeryLightLavender
            )

            SettingsRow(
                icon = Icons.Rounded.Language,
                iconContainerColor = VeryLightLavender,
                title = stringResource(R.string.settings_language_title),
                subtitle = selectedLanguage,
                action = {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFFD4CCE0),
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = { showLanguageDialog = true }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 1.dp,
                color = VeryLightLavender
            )

            SettingsRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                iconContainerColor = VeryLightLavender,
                title = stringResource(R.string.settings_sound_title),
                subtitle = stringResource(R.string.settings_sound_subtitle),
                action = {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFFD4CCE0),
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {}
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 1.dp,
                color = VeryLightLavender
            )

            SettingsRow(
                icon = Icons.Rounded.Info,
                iconContainerColor = VeryLightLavender,
                title = stringResource(R.string.settings_about_title),
                subtitle = stringResource(R.string.settings_about_subtitle, "1.0.0"),
                action = {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFFD4CCE0),
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {}
            )
        }
    }
}
