package com.xiloapps.sweetfocus.ui.screens.settings

import android.Manifest
import android.app.Activity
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
import com.xiloapps.sweetfocus.data.backup.CloudBackupController
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionController
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionUiState
import com.xiloapps.sweetfocus.auth.AuthController
import com.xiloapps.sweetfocus.auth.AuthCoordinator
import com.xiloapps.sweetfocus.auth.AuthUiState
import com.xiloapps.sweetfocus.data.local.preferences.AuthPreferences
import com.xiloapps.sweetfocus.data.local.preferences.ReminderPreferences
import com.xiloapps.sweetfocus.data.sessionimmersion.AndroidSessionAmbientAudioPlayer
import com.xiloapps.sweetfocus.data.sessionimmersion.AndroidSessionTransitionFeedbackPlayer
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionCoordinator
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionController
import com.xiloapps.sweetfocus.data.sessionimmersion.SharedPreferencesSessionImmersionStore
import com.xiloapps.sweetfocus.reminders.AndroidReminderScheduler
import com.xiloapps.sweetfocus.reminders.ReminderSettingsController
import com.xiloapps.sweetfocus.reminders.ReminderSettingsCoordinator
import com.xiloapps.sweetfocus.reminders.ReminderToggleResult
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.components.SessionAmbientSoundSheet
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
    backupController: CloudBackupController? = null,
    premiumController: PremiumSubscriptionController? = null,
    reminderController: ReminderSettingsController? = null,
    sessionImmersionController: SessionImmersionController? = null,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {}
) {
    var selectedTheme by remember { mutableStateOf("Light") }
    var showBackupUpsell by remember { mutableStateOf(false) }
    var showReminderPermissionDialog by remember { mutableStateOf(false) }
    var showSessionAmbientSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val resolvedAuthController = authController ?: remember(context) {
        AuthCoordinator(authStore = AuthPreferences(context))
    }
    val authUiState by resolvedAuthController.uiState.collectAsState()
    val resolvedBackupController = backupController
    val backupUiState = resolvedBackupController?.uiState?.collectAsState()?.value
    val resolvedPremiumController = premiumController
    val premiumUiState = resolvedPremiumController?.uiState?.collectAsState()?.value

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
    val resolvedSessionImmersionController = sessionImmersionController ?: remember(context) {
        SessionImmersionCoordinator(
            store = SharedPreferencesSessionImmersionStore(context),
            ambientAudioPlayer = AndroidSessionAmbientAudioPlayer(context),
            feedbackPlayer = AndroidSessionTransitionFeedbackPlayer(context)
        )
    }
    val sessionImmersionUiState by resolvedSessionImmersionController.uiState.collectAsState()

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

    LaunchedEffect(authUiState.userProfile) {
        resolvedBackupController?.refresh()
    }

    LaunchedEffect(resolvedPremiumController) {
        resolvedPremiumController?.refresh()
    }

    LaunchedEffect(backupUiState?.restorePrompt) {
        if (backupUiState?.restorePrompt != null) {
            showBackupUpsell = false
        }
    }

    if (premiumUiState?.paywall != null) {
        PremiumPaywallSheet(
            uiState = premiumUiState,
            onDismiss = { resolvedPremiumController?.dismissPaywall() },
            onUpgradeClick = { selectedOfferToken ->
                scope.launch {
                    val activity = context.findActivity()
                    if (activity != null) {
                        resolvedPremiumController?.upgrade(activity, selectedOfferToken)
                    }
                }
            },
            onRestoreClick = {
                scope.launch { resolvedPremiumController?.restorePurchases() }
            }
        )
    }

    if (showBackupUpsell) {
        CloudBackupPromptSheet(
            title = stringResource(R.string.cloud_backup_guest_title),
            message = stringResource(R.string.cloud_backup_guest_message),
            primaryActionLabel = stringResource(R.string.cloud_backup_guest_primary),
            secondaryActionLabel = stringResource(R.string.cloud_backup_guest_secondary),
            footerNote = stringResource(R.string.cloud_backup_guest_note),
            onDismiss = { showBackupUpsell = false },
            onPrimaryActionClick = {
                showBackupUpsell = false
                scope.launch { resolvedAuthController.signIn(context) }
            },
            onSecondaryActionClick = { showBackupUpsell = false }
        )
    }

    if (backupUiState?.restorePrompt != null) {
        CloudBackupPromptSheet(
            title = stringResource(R.string.cloud_backup_restore_title),
            message = stringResource(R.string.cloud_backup_restore_message),
            primaryActionLabel = stringResource(R.string.cloud_backup_restore_primary),
            secondaryActionLabel = stringResource(R.string.cloud_backup_restore_secondary),
            footerNote = stringResource(R.string.cloud_backup_restore_note),
            onDismiss = { resolvedBackupController?.dismissRestore() },
            onPrimaryActionClick = {
                scope.launch { resolvedBackupController?.confirmRestore() }
            },
            onSecondaryActionClick = { resolvedBackupController?.dismissRestore() },
            primaryActionEnabled = backupUiState?.isSyncing != true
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

    if (showSessionAmbientSheet) {
        SessionAmbientSoundSheet(
            uiState = sessionImmersionUiState,
            onDismiss = { showSessionAmbientSheet = false },
            onAmbientEnabledChange = { enabled ->
                resolvedSessionImmersionController.setAmbientEnabled(enabled)
            },
            onPresetSelected = { preset ->
                resolvedSessionImmersionController.setAmbientSoundPreset(preset)
            },
            onVolumeChange = { volume ->
                resolvedSessionImmersionController.setAmbientVolume(volume)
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
                        onSignOutClick = {
                            resolvedAuthController.signOut()
                            resolvedBackupController?.refresh()
                        }
                    )

                    resolvedBackupController?.let { controller ->
                        CloudBackupSection(
                            controller = controller,
                            onRestoreClick = { controller.requestRestore() },
                            onSyncNowClick = { scope.launch { controller.syncNow() } }
                        )
                    }
                } else {
                    GuestAccountCard(
                        onConnectAccountClick = { showBackupUpsell = true }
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

                SessionImmersionSection(
                    uiState = sessionImmersionUiState,
                    onAutoAdvanceChanged = { enabled ->
                        resolvedSessionImmersionController.setAutoAdvancePhases(enabled)
                    },
                    onTransitionSoundChanged = { enabled ->
                        resolvedSessionImmersionController.setTransitionSoundEnabled(enabled)
                    },
                    onVibrationChanged = { enabled ->
                        resolvedSessionImmersionController.setVibrationEnabled(enabled)
                    },
                    onAmbientClick = { showSessionAmbientSheet = true }
                )

                SettingsList(
                    selectedTheme = selectedTheme,
                    onThemeChange = { selectedTheme = it },
                    selectedLanguage = selectedLanguage
                )

                PremiumCard(
                    uiState = premiumUiState ?: PremiumSubscriptionUiState(),
                    onOpenPaywallClick = {
                        resolvedPremiumController?.requestUpgrade(
                            PremiumPaywallEntryPoint.SETTINGS_CARD,
                            trigger = com.xiloapps.sweetfocus.data.premium.PremiumPaywallTrigger.SETTINGS
                        )
                    },
                    onManageSubscriptionClick = {
                        resolvedPremiumController?.manageSubscription(context)
                    },
                    onRefreshStatusClick = {
                        resolvedPremiumController?.refresh()
                    },
                    onRestorePurchasesClick = {
                        scope.launch { resolvedPremiumController?.restorePurchases() }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private tailrec fun android.content.Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is android.content.ContextWrapper -> baseContext.findActivity()
        else -> null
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
            backupController = null,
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
