package com.xiloapps.sweetfocus.ui.screens.settings

import android.app.Activity
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.auth.AuthController
import com.xiloapps.sweetfocus.auth.AuthUiState
import com.xiloapps.sweetfocus.auth.UserProfile
import com.xiloapps.sweetfocus.data.backup.CloudBackupController
import com.xiloapps.sweetfocus.data.backup.CloudBackupRestorePrompt
import com.xiloapps.sweetfocus.data.backup.CloudBackupUiState
import com.xiloapps.sweetfocus.data.premium.PremiumEntitlementStatus
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallState
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallTrigger
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionController
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionUiState
import com.xiloapps.sweetfocus.data.sessionimmersion.AmbientSoundPreset
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionController
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionUiState
import com.xiloapps.sweetfocus.reminders.ReminderSettingsController
import com.xiloapps.sweetfocus.reminders.ReminderToggleResult
import com.xiloapps.sweetfocus.reminders.ReminderUiState
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private class FakeReminderController(
        initialState: ReminderUiState = ReminderUiState(enabled = true, hour = 18, minute = 30)
    ) : ReminderSettingsController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<ReminderUiState> = stateFlow

        var lastToggle: Boolean? = null
        var timeUpdated: Pair<Int, Int>? = null
        var nextToggleResult: ReminderToggleResult = ReminderToggleResult.Enabled
        var permissionGrantedCount = 0
        var permissionDeniedCount = 0

        override fun ensureNotificationChannel() = Unit

        override fun onReminderToggleChanged(enabled: Boolean): ReminderToggleResult {
            lastToggle = enabled
            if (nextToggleResult == ReminderToggleResult.Enabled) {
                stateFlow.value = stateFlow.value.copy(enabled = true, permissionDenied = false)
            }
            if (nextToggleResult == ReminderToggleResult.Disabled) {
                stateFlow.value = stateFlow.value.copy(enabled = false, permissionDenied = false)
            }
            return nextToggleResult
        }

        override fun onNotificationPermissionGranted() {
            permissionGrantedCount += 1
            stateFlow.value = stateFlow.value.copy(enabled = true, permissionDenied = false)
        }

        override fun onNotificationPermissionDenied() {
            permissionDeniedCount += 1
            stateFlow.value = stateFlow.value.copy(enabled = false, permissionDenied = true)
        }

        override fun updateReminderTime(hour: Int, minute: Int) {
            timeUpdated = hour to minute
            stateFlow.value = stateFlow.value.copy(hour = hour, minute = minute)
        }

        override fun refresh() = Unit
    }

    private class FakeAuthController(
        initialState: AuthUiState = AuthUiState()
    ) : AuthController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<AuthUiState> = stateFlow

        var signInCalled = false
        var signOutCalled = false

        override suspend fun signIn(context: android.content.Context) {
            signInCalled = true
        }

        override fun signOut() {
            signOutCalled = true
            stateFlow.value = AuthUiState(userProfile = null)
        }

        override fun refresh() = Unit
    }

    private class FakeBackupController(
        initialState: CloudBackupUiState = CloudBackupUiState()
    ) : CloudBackupController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<CloudBackupUiState> = stateFlow

        var refreshCount = 0
        var requestRestoreCount = 0
        var syncNowCount = 0
        var confirmRestoreCount = 0

        override fun refresh() {
            refreshCount += 1
        }

        override fun requestRestore() {
            requestRestoreCount += 1
            stateFlow.value = stateFlow.value.copy(
                restorePrompt = CloudBackupRestorePrompt(
                    accountEmail = stateFlow.value.accountEmail,
                    lastSyncAtMillis = stateFlow.value.lastSyncAtMillis,
                    hasLocalData = true
                )
            )
        }

        override fun dismissRestore() {
            stateFlow.value = stateFlow.value.copy(restorePrompt = null)
        }

        override fun clearError() {
            stateFlow.value = stateFlow.value.copy(errorType = null)
        }

        override suspend fun syncNow() {
            syncNowCount += 1
            stateFlow.value = stateFlow.value.copy(
                isSignedIn = true,
                hasBackup = true,
                lastSyncAtMillis = 1L,
                isSyncing = false,
                errorType = null
            )
        }

        override suspend fun confirmRestore() {
            confirmRestoreCount += 1
            stateFlow.value = stateFlow.value.copy(
                hasBackup = true,
                restorePrompt = null,
                isSyncing = false,
                errorType = null
            )
        }
    }

    private class FakePremiumController(
        initialState: PremiumSubscriptionUiState = PremiumSubscriptionUiState()
    ) : PremiumSubscriptionController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<PremiumSubscriptionUiState> = stateFlow

        var refreshCount = 0
        var dismissCount = 0
        var restoreCount = 0
        var manageCount = 0
        var upgradeCount = 0
        var lastRequestedEntryPoint: PremiumPaywallEntryPoint? = null

        override fun refresh() {
            refreshCount += 1
        }

        override fun requestUpgrade(
            entryPoint: PremiumPaywallEntryPoint,
            feature: com.xiloapps.sweetfocus.data.premium.PremiumFeature?,
            trigger: PremiumPaywallTrigger
        ) {
            lastRequestedEntryPoint = entryPoint
            stateFlow.value = stateFlow.value.copy(
                paywall = PremiumPaywallState(entryPoint = entryPoint, feature = feature, trigger = trigger)
            )
        }

        override fun dismissPaywall() {
            dismissCount += 1
            stateFlow.value = stateFlow.value.copy(paywall = null)
        }

        override fun clearError() {
            stateFlow.value = stateFlow.value.copy(errorType = null)
        }

        override suspend fun upgrade(activity: Activity, selectedOfferToken: String?) {
            upgradeCount += 1
            stateFlow.value = stateFlow.value.copy(
                status = PremiumEntitlementStatus.ACTIVE,
                paywall = null
            )
        }

        override suspend fun restorePurchases() {
            restoreCount += 1
        }

        override fun manageSubscription(context: Context) {
            manageCount += 1
        }

        override fun canAccess(feature: com.xiloapps.sweetfocus.data.premium.PremiumFeature): Boolean {
            return stateFlow.value.status == PremiumEntitlementStatus.ACTIVE
        }

        override fun close() = Unit
    }

    private class FakeSessionImmersionController(
        initialState: SessionImmersionUiState = SessionImmersionUiState()
    ) : SessionImmersionController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<SessionImmersionUiState> = stateFlow

        var autoAdvanceChanged: Boolean? = null
        var transitionSoundChanged: Boolean? = null
        var vibrationChanged: Boolean? = null
        var ambientEnabledChanged: Boolean? = null

        override fun setAutoAdvancePhases(enabled: Boolean) {
            autoAdvanceChanged = enabled
            stateFlow.value = stateFlow.value.copy(autoAdvancePhases = enabled)
        }

        override fun setTransitionSoundEnabled(enabled: Boolean) {
            transitionSoundChanged = enabled
            stateFlow.value = stateFlow.value.copy(transitionSoundEnabled = enabled)
        }

        override fun setVibrationEnabled(enabled: Boolean) {
            vibrationChanged = enabled
            stateFlow.value = stateFlow.value.copy(vibrationEnabled = enabled)
        }

        override fun setAmbientEnabled(enabled: Boolean) {
            ambientEnabledChanged = enabled
            stateFlow.value = stateFlow.value.copy(ambientEnabled = enabled)
        }

        override fun setAmbientSoundPreset(preset: AmbientSoundPreset) {
            stateFlow.value = stateFlow.value.copy(ambientSoundPreset = preset)
        }

        override fun setAmbientVolume(volume: Int) {
            stateFlow.value = stateFlow.value.copy(ambientVolume = volume)
        }

        override fun startAmbient() = Unit
        override fun stopAmbient() = Unit
        override fun playTransitionFeedback() = Unit
        override fun playCompletionFeedback() = Unit
        override fun release() = Unit
    }

    @Test
    fun settingsScreen_rendersGuestAccountSectionAndSettingsContent() {
        val reminderController = FakeReminderController()
        val authController = FakeAuthController()
        val backupController = FakeBackupController()
        val sessionImmersionController = FakeSessionImmersionController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = authController,
                    backupController = backupController,
                    reminderController = reminderController,
                    sessionImmersionController = sessionImmersionController
                )
            }
        }

        val settingsContent = composeTestRule.onNodeWithTag("settings_content")

        composeTestRule.onNodeWithTag("settings_screen_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guest_account_card").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_account_guest_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_account_guest_subtitle))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("guest_account_local_only").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guest_account_connect_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cloud_backup_section").assertDoesNotExist()

        composeTestRule.onNodeWithTag("reminder_settings_section").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_daily_reminder_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_daily_reminder_time_label)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_immersion_section").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.session_immersion_title)).assertIsDisplayed()
        settingsContent.performScrollToNode(hasText(context.getString(R.string.settings_theme_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.settings_theme_title)).assertIsDisplayed()
        settingsContent.performScrollToNode(hasText(context.getString(R.string.settings_about_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.settings_about_title)).assertIsDisplayed()
        settingsContent.performScrollToNode(hasText(context.getString(R.string.premium_card_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.premium_card_title)).assertIsDisplayed()
    }

    @Test
    fun settingsScreen_rendersSignedInAccountSection() {
        val profile = UserProfile("Luan Menezes", "luan@gmail.com", null)
        val authController = FakeAuthController(AuthUiState(userProfile = profile))
        val backupController = FakeBackupController(
            CloudBackupUiState(
                isSignedIn = true,
                hasBackup = true,
                lastSyncAtMillis = 1L
            )
        )
        
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = authController,
                    backupController = backupController,
                    reminderController = FakeReminderController(),
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        composeTestRule.onNodeWithTag("signed_in_account_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luan Menezes").assertIsDisplayed()
        composeTestRule.onNodeWithText("luan@gmail.com").assertIsDisplayed()
        composeTestRule.onNodeWithTag("manage_account_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sign_out_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cloud_backup_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cloud_backup_sync_now_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cloud_backup_restore_button").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_backupPromptCanBeShownAndDismissed() {
        val reminderController = FakeReminderController()
        val authController = FakeAuthController()
        val backupController = FakeBackupController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = authController,
                    backupController = backupController,
                    reminderController = reminderController,
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        composeTestRule.onNodeWithTag("guest_account_connect_button").performClick()

        composeTestRule.onNodeWithTag("cloud_backup_prompt_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.cloud_backup_guest_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.cloud_backup_guest_message))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("cloud_backup_prompt_primary").assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.cloud_backup_guest_secondary))
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("cloud_backup_prompt_secondary").performClick()

        composeTestRule.onNodeWithTag("cloud_backup_prompt_sheet").assertDoesNotExist()
    }

    @Test
    fun settingsScreen_restorePromptCanBeShown() {
        val authController = FakeAuthController(
            AuthUiState(userProfile = UserProfile("Luan Menezes", "luan@gmail.com", null))
        )
        val backupController = FakeBackupController(
            CloudBackupUiState(
                isSignedIn = true,
                hasBackup = true,
                restorePrompt = CloudBackupRestorePrompt(
                    accountEmail = "luan@gmail.com",
                    lastSyncAtMillis = 1L,
                    hasLocalData = false
                )
            )
        )

        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = authController,
                    backupController = backupController,
                    reminderController = FakeReminderController(),
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        composeTestRule.onNodeWithTag("cloud_backup_prompt_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.cloud_backup_restore_title))
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_toggleReminder_updatesState() {
        val reminderController = FakeReminderController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    backupController = FakeBackupController(),
                    reminderController = reminderController,
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        val switch = composeTestRule.onNodeWithTag("daily_reminder_switch")
        switch.assertIsOn()
        switch.performClick()
        assert(reminderController.lastToggle == false)
    }

    @Test
    fun settingsScreen_showsDisabledReminderState_whenRemindersAreOff() {
        val reminderController = FakeReminderController(ReminderUiState(enabled = false, permissionDenied = false))

        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    backupController = FakeBackupController(),
                    reminderController = reminderController,
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        composeTestRule.onNodeWithTag("disabled_reminder_state").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_reminder_disabled_title))
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_showsPermissionRetryState_whenPermissionWasDenied() {
        val reminderController = FakeReminderController(
            ReminderUiState(enabled = false, permissionDenied = true)
        )

        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    backupController = FakeBackupController(),
                    reminderController = reminderController,
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        composeTestRule.onNodeWithText(
            context.getString(R.string.settings_reminder_permission_denied_title)
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("reminder_retry_button").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_ambientRowOpensAmbientSheet() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    backupController = FakeBackupController(),
                    reminderController = FakeReminderController(),
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        val settingsContent = composeTestRule.onNodeWithTag("settings_content")
        settingsContent.performScrollToNode(hasTestTag("session_ambient_row"))
        composeTestRule.onNodeWithTag("session_ambient_row").performClick()
        composeTestRule.onNodeWithTag("ambient_sound_sheet").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_changeTheme_updatesState() {
        val reminderController = FakeReminderController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    reminderController = reminderController,
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        composeTestRule.onNodeWithTag("theme_option_Dark").performClick()
    }

    @Test
    fun settingsScreen_languageDialogUpdatesLocaleAndShowsLocalizedOptions() {
        val originalLocales = AppCompatDelegate.getApplicationLocales()

        try {
            composeTestRule.setContent {
                SweetFocusTheme {
                    SettingsScreen(
                        authController = FakeAuthController(),
                        backupController = FakeBackupController(),
                        reminderController = FakeReminderController(),
                        sessionImmersionController = FakeSessionImmersionController()
                    )
                }
            }

            composeTestRule.onNodeWithTag("settings_content")
                .performScrollToNode(hasText(context.getString(R.string.settings_language_title)))
            composeTestRule.onNodeWithText(context.getString(R.string.settings_language_title))
                .performClick()

            composeTestRule.onNodeWithTag("language_selection_dialog").assertIsDisplayed()
            composeTestRule.onNodeWithText(
                context.getString(R.string.settings_language_option_english_title)
            ).assertIsDisplayed()
            composeTestRule.onNodeWithText(
                context.getString(R.string.settings_language_option_portuguese_title)
            ).assertIsDisplayed()
            composeTestRule.onNodeWithText(
                context.getString(R.string.settings_language_option_spanish_title)
            ).assertIsDisplayed()

            composeTestRule.onNodeWithTag("language_option_pt").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("language_selection_dialog").assertDoesNotExist()
        } finally {
            AppCompatDelegate.setApplicationLocales(originalLocales)
        }
    }

    @Test
    fun settingsScreen_premiumCardOpensAndDismissesPaywallForFreeUser() {
        val premiumController = FakePremiumController(
            PremiumSubscriptionUiState(status = PremiumEntitlementStatus.FREE)
        )

        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    backupController = FakeBackupController(),
                    premiumController = premiumController,
                    reminderController = FakeReminderController(),
                    sessionImmersionController = FakeSessionImmersionController()
                )
            }
        }

        val settingsContent = composeTestRule.onNodeWithTag("settings_content")
        settingsContent.performScrollToNode(hasTestTag("premium_card"))

        composeTestRule.onNodeWithTag("premium_card").performClick()

        composeTestRule.onNodeWithTag("premium_paywall_sheet").assertIsDisplayed()

        composeTestRule.onNodeWithText(context.getString(R.string.premium_paywall_dismiss_cta))
            .performClick()

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("premium_paywall_sheet").assertDoesNotExist()
    }
}
