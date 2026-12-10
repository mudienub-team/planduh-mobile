package com.hehe.planduh.domain.reminder.alarm

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import com.hehe.planduh.domain.reminder.notification.NotificationStatus
import com.hehe.planduh.domain.reminder.notification.ReminderNotifications
import com.hehe.planduh.domain.reminder.scheduler.ReminderIntents
import com.hehe.planduh.domain.reminder.scheduler.ReminderScheduler
import com.hehe.planduh.domain.reminder.service.alarmSettings
import com.hehe.planduh.domain.settings.model.AlarmSound
import com.hehe.planduh.domain.settings.model.AppSettings
import java.time.LocalDateTime

/**
 * Foreground service that rings an alarm (sound + vibration) until the user taps "Matikan" or "Tunda",
 * or the ring duration from the settings passes. After the timeout the alarm becomes a normal notification
 * so it is not lost.
 *
 * Which sound plays depends on what the alarm is for: tasks and schedules each have their own sound setting.
 * Snooze length, ring duration and vibration also come from the settings.
 */
class AlarmService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var ringtone: Ringtone? = null
    private var current: ReminderRequest? = null
    private val timeout = Runnable { stopAlarm(timedOut = true) }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopAlarm()
            ACTION_SNOOZE -> {
                ReminderIntents.read(intent)?.let(::snooze)
                stopAlarm()
            }
            // Started with startForegroundService(): startForeground() must be called, even for a broken intent.
            else -> startAlarm(ReminderIntents.read(intent) ?: FALLBACK)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopSound()
        handler.removeCallbacks(timeout)
        super.onDestroy()
    }

    private fun startAlarm(request: ReminderRequest) {
        val settings = alarmSettings()
        current = request
        ServiceCompat.startForeground(
            this,
            ReminderNotifications.ALARM_NOTIFICATION_ID,
            ReminderNotifications.alarmNotification(this, request),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
        )
        stopSound() // A newer alarm replaces the one that is still ringing.
        startSound(request, settings)
        handler.removeCallbacks(timeout)
        handler.postDelayed(timeout, settings.alarmRingMinutes * MS_PER_MINUTE)
    }

    private fun stopAlarm(timedOut: Boolean = false) {
        handler.removeCallbacks(timeout)
        stopSound()
        if (timedOut) current?.takeIf { it !== FALLBACK }?.let { ReminderNotifications.show(this, it) }
        current = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun snooze(request: ReminderRequest) {
        val original = request.key.removePrefix(SNOOZE_PREFIX)
        ReminderScheduler(this).schedule(
            request.copy(
                key = SNOOZE_PREFIX + original,
                triggerAt = LocalDateTime.now().plusMinutes(alarmSettings().snoozeMinutes.toLong()),
                isAlarm = true,
            ),
        )
    }

    private fun startSound(request: ReminderRequest, settings: AppSettings) {
        ringtone = playAlarmSound(settings.alarmSoundFor(request.source))
        if (settings.alarmVibrationEnabled) {
            getSystemService(Vibrator::class.java)
                ?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 600, 400), 0))
        }
    }

    /**
     * Plays [sound] on the alarm stream. A picked sound that can no longer be played (the file was deleted,
     * permission lost) falls back to the default alarm sound, so an alarm is never silent by accident.
     */
    private fun playAlarmSound(sound: AlarmSound): Ringtone? = when (sound) {
        AlarmSound.Silent -> null
        AlarmSound.SystemDefault -> play(defaultAlarmUri())
        is AlarmSound.Custom -> play(runCatching { Uri.parse(sound.uri) }.getOrNull()) ?: play(defaultAlarmUri())
    }

    private fun defaultAlarmUri(): Uri? =
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

    private fun play(uri: Uri?): Ringtone? {
        uri ?: return null
        return try {
            RingtoneManager.getRingtone(this, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                isLooping = true
                play()
            }?.takeIf { it.isPlaying }
        } catch (_: Exception) {
            null
        }
    }

    private fun stopSound() {
        ringtone?.stop()
        ringtone = null
        getSystemService(Vibrator::class.java)?.cancel()
    }

    companion object {
        private const val MS_PER_MINUTE = 60_000L
        private const val SNOOZE_PREFIX = "snooze:"
        private const val ACTION_START = "com.hehe.planduh.action.ALARM_START"
        private const val ACTION_STOP = "com.hehe.planduh.action.ALARM_STOP"
        private const val ACTION_SNOOZE = "com.hehe.planduh.action.ALARM_SNOOZE"
        private val FALLBACK = ReminderRequest("alarm", LocalDateTime.MIN, "Alarm Planduh", "", isAlarm = true)

        /** Called by the receiver when an alarm fires. */
        fun start(context: Context, request: ReminderRequest) {
            // No notifications, no alarm: the alarm UI (stop, snooze, full screen) lives in the notification.
            if (!NotificationStatus.read(context).alarmsAvailable) return
            val intent = ReminderIntents.put(Intent(context, AlarmService::class.java).setAction(ACTION_START), request)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopIntent(context: Context, request: ReminderRequest): Intent =
            ReminderIntents.put(Intent(context, AlarmService::class.java).setAction(ACTION_STOP), request)

        fun snoozeIntent(context: Context, request: ReminderRequest): Intent =
            ReminderIntents.put(Intent(context, AlarmService::class.java).setAction(ACTION_SNOOZE), request)

        fun stopPendingIntent(context: Context, request: ReminderRequest): PendingIntent = PendingIntent.getService(
            context, 2, stopIntent(context, request), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        fun snoozePendingIntent(context: Context, request: ReminderRequest): PendingIntent = PendingIntent.getService(
            context, 3, snoozeIntent(context, request), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
