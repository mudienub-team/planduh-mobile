package com.hehe.planduh.domain.reminder.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.hehe.planduh.MainActivity
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import java.time.ZoneId

/** Thin wrapper around [AlarmManager]: one PendingIntent per [ReminderRequest.key]. It does not remember anything. */
class ReminderScheduler(context: Context) {
    private val context = context.applicationContext
    private val alarmManager = this.context.getSystemService(AlarmManager::class.java)

    /** Sets (or replaces) the alarm for [request]. Alarms use setAlarmClock, so they ring on time even in Doze. */
    fun schedule(request: ReminderRequest) {
        val triggerAtMs = request.triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val operation = pendingIntent(request.key, request, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        try {
            when {
                !canScheduleExact() ->
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, operation)
                request.isAlarm ->
                    alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMs, openAppIntent()), operation)
                else ->
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, operation)
            }
        } catch (_: SecurityException) {
            // Exact alarms were revoked while we were scheduling: an inexact one is better than none.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, operation)
        }
    }

    /** Cancels the alarm of [key], if there is one. */
    fun cancel(key: String) {
        pendingIntent(key, request = null, flags = PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    private fun canScheduleExact() =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /** Identity = action + data + component, so the key goes into the data Uri; extras only carry the content. */
    private fun pendingIntent(key: String, request: ReminderRequest?, flags: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(ReminderIntents.ACTION_FIRE)
            .setData(Uri.parse("planduh://reminder/${Uri.encode(key)}"))
        if (request != null) ReminderIntents.put(intent, request)
        return PendingIntent.getBroadcast(context, key.hashCode(), intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}
