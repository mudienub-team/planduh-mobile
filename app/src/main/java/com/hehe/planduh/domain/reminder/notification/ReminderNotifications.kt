package com.hehe.planduh.domain.reminder.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.hehe.planduh.MainActivity
import com.hehe.planduh.R
import com.hehe.planduh.domain.reminder.alarm.AlarmService
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import com.hehe.planduh.domain.reminder.scheduler.ReminderIntents
import com.hehe.planduh.domain.reminder.service.alarmSettings
import com.hehe.planduh.ui.screens.alarm.AlarmActivity
/** Notification channels and the notifications themselves (normal reminder and ringing alarm). */
object ReminderNotifications {
    const val CHANNEL_REMINDER = "planduh_reminders"
    const val CHANNEL_ALARM = "planduh_alarms"

    /** The service shows one ringing alarm at a time, so one fixed id is enough. */
    const val ALARM_NOTIFICATION_ID = 7001

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDER, "Pengingat", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Pengingat tugas dan jadwal pelajaran"
            },
        )
        manager.createNotificationChannel(
            // The sound is played by AlarmService on the alarm stream, so the channel itself stays silent.
            NotificationChannel(CHANNEL_ALARM, "Alarm", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Alarm yang berbunyi untuk tugas dan jadwal"
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
    }

    /** Shows a normal notification. Does nothing when the user denied the notification permission. */
    fun show(context: Context, request: ReminderRequest) {
        if (!appNotificationsEnabled(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_stat_planduh)
            .setContentTitle(request.title)
            .setContentText(request.text)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(request.key.hashCode(), notification)
    }

    /** The ongoing notification of a ringing alarm, with "Tunda" and "Matikan" and a full-screen alarm screen. */
    fun alarmNotification(context: Context, request: ReminderRequest): Notification {
        val fullScreen = PendingIntent.getActivity(
            context,
            1,
            ReminderIntents.put(Intent(context, AlarmActivity::class.java), request)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(context, CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_stat_planduh)
            .setContentTitle(request.title)
            .setContentText(request.text)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreen)
            .setFullScreenIntent(fullScreen, true)
            .addAction(0, "Tunda ${context.alarmSettings().snoozeMinutes} menit", AlarmService.snoozePendingIntent(context, request))
            .addAction(0, "Matikan", AlarmService.stopPendingIntent(context, request))
            .build()
    }

    /** The notification permission is granted and the app's notifications are not switched off in system settings. */
    fun appNotificationsEnabled(context: Context): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** False when the user switched this notification channel off ("Alarm" or "Pengingat") in system settings. */
    fun isChannelEnabled(context: Context, channelId: String): Boolean {
        val channel = context.getSystemService(NotificationManager::class.java)?.getNotificationChannel(channelId)
        return channel == null || channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    private fun openAppIntent(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}
