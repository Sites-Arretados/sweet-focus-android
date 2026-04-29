package com.xiloapps.sweetfocus.reminders

import com.xiloapps.sweetfocus.data.local.preferences.ReminderConfigStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderSettingsCoordinatorTest {

    @Test
    fun `enabling reminders schedules when permission is already granted`() {
        val store = FakeReminderConfigStore()
        val scheduler = FakeReminderScheduler()
        val coordinator = ReminderSettingsCoordinator(
            reminderStore = store,
            reminderScheduler = scheduler,
            notificationsPermissionChecker = { true }
        )

        val result = coordinator.onReminderToggleChanged(true)

        assertEquals(ReminderToggleResult.Enabled, result)
        assertTrue(store.config.enabled)
        assertEquals(store.config, scheduler.lastScheduledConfig)
    }

    @Test
    fun `disabling reminders cancels scheduling`() {
        val store = FakeReminderConfigStore(ReminderConfig(enabled = true))
        val scheduler = FakeReminderScheduler()
        val coordinator = ReminderSettingsCoordinator(
            reminderStore = store,
            reminderScheduler = scheduler,
            notificationsPermissionChecker = { true }
        )

        val result = coordinator.onReminderToggleChanged(false)

        assertEquals(ReminderToggleResult.Disabled, result)
        assertEquals(1, scheduler.cancelCount)
        assertEquals(false, store.config.enabled)
    }

    @Test
    fun `changing reminder time reschedules current reminder`() {
        val store = FakeReminderConfigStore(ReminderConfig(enabled = true, hour = 18, minute = 30))
        val scheduler = FakeReminderScheduler()
        val coordinator = ReminderSettingsCoordinator(
            reminderStore = store,
            reminderScheduler = scheduler,
            notificationsPermissionChecker = { true }
        )

        coordinator.updateReminderTime(20, 15)

        assertEquals(20, store.config.hour)
        assertEquals(15, store.config.minute)
        assertEquals(store.config, scheduler.lastScheduledConfig)
    }

    @Test
    fun `denied permission keeps reminder disabled and marks denied state`() {
        val store = FakeReminderConfigStore()
        val scheduler = FakeReminderScheduler()
        val coordinator = ReminderSettingsCoordinator(
            reminderStore = store,
            reminderScheduler = scheduler,
            notificationsPermissionChecker = { false }
        )

        val result = coordinator.onReminderToggleChanged(true)
        assertEquals(ReminderToggleResult.NeedsPermission(previouslyDenied = false), result)

        coordinator.onNotificationPermissionDenied()

        assertEquals(false, store.config.enabled)
        assertEquals(true, store.config.permissionDenied)
        assertEquals(1, scheduler.cancelCount)
    }

    @Test
    fun `granted permission after prompt enables and schedules reminder`() {
        val store = FakeReminderConfigStore()
        val scheduler = FakeReminderScheduler()
        val coordinator = ReminderSettingsCoordinator(
            reminderStore = store,
            reminderScheduler = scheduler,
            notificationsPermissionChecker = { false }
        )

        coordinator.onNotificationPermissionGranted()

        assertTrue(store.config.enabled)
        assertEquals(false, store.config.permissionDenied)
        assertEquals(store.config, scheduler.lastScheduledConfig)
    }
}

private class FakeReminderConfigStore(
    initialConfig: ReminderConfig = ReminderConfig()
) : ReminderConfigStore {
    var config: ReminderConfig = initialConfig

    override fun getReminderConfig(): ReminderConfig = config

    override fun setReminderConfig(config: ReminderConfig) {
        this.config = config
    }
}

private class FakeReminderScheduler : ReminderScheduler {
    var lastScheduledConfig: ReminderConfig? = null
    var cancelCount: Int = 0

    override fun ensureNotificationChannel() = Unit

    override fun scheduleDailyReminder(config: ReminderConfig) {
        lastScheduledConfig = config
    }

    override fun cancelDailyReminder() {
        cancelCount += 1
    }

    override fun rescheduleFromConfig(config: ReminderConfig) {
        if (config.enabled) {
            scheduleDailyReminder(config)
        } else {
            cancelDailyReminder()
        }
    }
}
