package com.xiloapps.sweetfocus.ui.screens.settings

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.auth.AuthController
import com.xiloapps.sweetfocus.auth.AuthCoordinator
import com.xiloapps.sweetfocus.auth.AuthUiState
import com.xiloapps.sweetfocus.data.local.preferences.AuthPreferences
import com.xiloapps.sweetfocus.data.local.preferences.ReminderPreferences
import com.xiloapps.sweetfocus.reminders.AndroidReminderScheduler
import com.xiloapps.sweetfocus.reminders.ReminderSettingsController
import com.xiloapps.sweetfocus.reminders.ReminderSettingsCoordinator
import com.xiloapps.sweetfocus.reminders.ReminderToggleResult
import com.xiloapps.sweetfocus.ui.components.AccountRequiredDialog
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.Lilac
import com.xiloapps.sweetfocus.ui.theme.SoftPink
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    authController: AuthController? = null,
    reminderController: ReminderSettingsController? = null,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {}
) {
    var selectedTheme by remember { mutableStateOf("Light") }
    var showAccountPrompt by remember { mutableStateOf(false) }
    var showReminderPermissionDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val resolvedAuthController = authController ?: remember(context) {
        AuthCoordinator(authStore = AuthPreferences(context))
    }
    val authUiState by resolvedAuthController.uiState.collectAsState()

    val resolvedReminderController = reminderController ?: remember(context) {
        ReminderSettingsCoordinator(
            reminderStore = ReminderPreferences(context),
            reminderScheduler = AndroidReminderScheduler(context),
            notificationsPermissionChecker = {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    true
                } else {
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                }
            }
        )
    }
    val reminderUiState by resolvedReminderController.uiState.collectAsState()

    LaunchedEffect(resolvedReminderController) {
        resolvedReminderController.ensureNotificationChannel()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            resolvedReminderController.onNotificationPermissionGranted()
        } else {
            resolvedReminderController.onNotificationPermissionDenied()
        }
        showReminderPermissionDialog = false
    }

    val currentLocale = AppCompatDelegate.getApplicationLocales().get(0)?.language ?: "en"
    val selectedLanguage = when (currentLocale) {
        "pt" -> stringResource(R.string.language_portuguese_short)
        "es" -> stringResource(R.string.language_spanish_short)
        else -> stringResource(R.string.language_english_short)
    }

    if (showAccountPrompt) {
        AccountRequiredDialog(
            title = stringResource(R.string.account_required_dialog_title),
            message = stringResource(R.string.account_required_dialog_message),
            primaryActionLabel = stringResource(R.string.account_required_dialog_primary_cta),
            secondaryActionLabel = stringResource(R.string.account_required_dialog_not_now),
            onDismiss = { showAccountPrompt = false },
            onPrimaryActionClick = { 
                showAccountPrompt = false
                scope.launch { resolvedAuthController.signIn(context) }
            },
            primaryActionEnabled = true // Enabled now that we have real auth
        )
    }

    if (showReminderPermissionDialog) {
        ReminderPermissionDialog(
            onDismiss = { showReminderPermissionDialog = false },
            onAllowClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    resolvedReminderController.onNotificationPermissionGranted()
                    showReminderPermissionDialog = false
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(SoftPink.copy(alpha = 0.22f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.12f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8D5F5).copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.82f, 0.18f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Lilac.copy(alpha = 0.16f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.75f, 0.72f)
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                HomeBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .testTag("settings_content")
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = DeepPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .testTag("settings_screen_title")
                )

                if (authUiState.isSignedIn) {
                    SignedInAccountCard(
                        profile = authUiState.userProfile!!,
                        onManageAccountClick = { /* Future: Open account management */ },
                        onSignOutClick = { resolvedAuthController.signOut() }
                    )
                } else {
                    GuestAccountCard(
                        onConnectAccountClick = { scope.launch { resolvedAuthController.signIn(context) } }
                    )
                }

                ReminderSettingsSection(
                    uiState = reminderUiState,
                    onToggleChanged = { enabled ->
                        when (resolvedReminderController.onReminderToggleChanged(enabled)) {
                            ReminderToggleResult.Enabled,
                            ReminderToggleResult.Disabled -> Unit
                            is ReminderToggleResult.NeedsPermission -> {
                                showReminderPermissionDialog = true
                            }
                        }
                    },
                    onTimeClick = {
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                resolvedReminderController.updateReminderTime(hourOfDay, minute)
                            },
                            reminderUiState.hour,
                            reminderUiState.minute,
                            true
                        ).show()
                    },
                    onRetryPermissionClick = { showReminderPermissionDialog = true }
                )

                SettingsList(
                    selectedTheme = selectedTheme,
                    onThemeChange = { selectedTheme = it },
                    selectedLanguage = selectedLanguage
                )

                PremiumCard(onClick = {})

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SweetFocusTheme {
        SettingsScreen(
            authController = object : AuthController {
                override val uiState: StateFlow<AuthUiState> = MutableStateFlow(AuthUiState())
                override suspend fun signIn(context: android.content.Context) = Unit
                override fun signOut() = Unit
                override fun refresh() = Unit
            },
            reminderController = ReminderSettingsCoordinator(
                reminderStore = object : com.xiloapps.sweetfocus.data.local.preferences.ReminderConfigStore {
                    private var config = com.xiloapps.sweetfocus.reminders.ReminderConfig()
                    override fun getReminderConfig() = config
                    override fun setReminderConfig(config: com.xiloapps.sweetfocus.reminders.ReminderConfig) {
                        this.config = config
                    }
                },
                reminderScheduler = object : com.xiloapps.sweetfocus.reminders.ReminderScheduler {
                    override fun ensureNotificationChannel() = Unit
                    override fun scheduleDailyReminder(config: com.xiloapps.sweetfocus.reminders.ReminderConfig) = Unit
                    override fun cancelDailyReminder() = Unit
                    override fun rescheduleFromConfig(config: com.xiloapps.sweetfocus.reminders.ReminderConfig) = Unit
                },
                notificationsPermissionChecker = { true }
            )
        )
    }
}
