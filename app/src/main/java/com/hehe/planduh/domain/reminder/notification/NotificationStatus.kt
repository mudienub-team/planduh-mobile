package com.hehe.planduh.domain.reminder.notification

import android.content.Context

/**
 * Whether the system lets this app show notifications right now.
 *
 * Alarms are built on notifications (the ringing alarm is a foreground-service notification with the stop and
 * snooze buttons and the full-screen alarm screen), so an alarm is only available when notifications are.
 */
data class NotificationStatus(
    /** The notification permission is granted and the app's notifications are not switched off in system settings. */
    val appEnabled: Boolean,
    val alarmChannelEnabled: Boolean,
    val reminderChannelEnabled: Boolean,
) {
    /** Alarms ring only when this is true. Everything alarm-related in the UI follows it. */
    val alarmsAvailable: Boolean get() = appEnabled && alarmChannelEnabled

    val isFullyEnabled: Boolean get() = appEnabled && alarmChannelEnabled && reminderChannelEnabled

    companion object {
        /** Everything on. The default for previews and tests. */
        val Enabled = NotificationStatus(appEnabled = true, alarmChannelEnabled = true, reminderChannelEnabled = true)

        fun read(context: Context): NotificationStatus = NotificationStatus(
            appEnabled = ReminderNotifications.appNotificationsEnabled(context),
            alarmChannelEnabled = ReminderNotifications.isChannelEnabled(context, ReminderNotifications.CHANNEL_ALARM),
            reminderChannelEnabled = ReminderNotifications.isChannelEnabled(context, ReminderNotifications.CHANNEL_REMINDER),
        )
    }
}
