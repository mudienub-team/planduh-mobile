package com.hehe.planduh.domain.reminder.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hehe.planduh.PlanduhApplication
import com.hehe.planduh.domain.reminder.alarm.AlarmService
import com.hehe.planduh.domain.reminder.notification.ReminderNotifications
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Receives the AlarmManager broadcast: shows the notification or starts the ringing alarm, then plans the next ones. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val request = ReminderIntents.read(intent) ?: return
        if (request.isAlarm) AlarmService.start(context, request) else ReminderNotifications.show(context, request)
        runAsync(context) { app ->
            // The history is kept even when the notification itself was blocked, so a missed reminder can still be found.
            app.sessionRepository.currentUserId.value?.let { userId ->
                runCatching { app.reminderLogRepository.record(userId, request, request.triggerAt) }
            }
            app.reminderService.sync()
        }
    }
}

/**
 * Reschedules everything after a reboot, an app update, or a change of the clock or time zone
 * (AlarmManager forgets its alarms on reboot; the stored local times shift with the time zone).
 */
class ReminderRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = resync(context)
}

/** Weekly classes only have their next occurrence scheduled, so every fired reminder plans the following one. */
private fun BroadcastReceiver.resync(context: Context) = runAsync(context) { it.reminderService.sync() }

/** Runs [block] off the main thread and keeps the receiver alive until it is done. */
private fun BroadcastReceiver.runAsync(context: Context, block: suspend (PlanduhApplication) -> Unit) {
    val pending = goAsync()
    val app = context.applicationContext as PlanduhApplication
    CoroutineScope(Dispatchers.IO).launch {
        try {
            block(app)
        } finally {
            pending.finish()
        }
    }
}
