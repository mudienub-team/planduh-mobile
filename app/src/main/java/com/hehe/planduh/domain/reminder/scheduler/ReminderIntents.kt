package com.hehe.planduh.domain.reminder.scheduler

import android.content.Intent
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import com.hehe.planduh.domain.reminder.model.ReminderSource
import java.time.LocalDateTime

/** Packs a [ReminderRequest] into the intents that travel between AlarmManager, the receiver, the service and the alarm screen. */
internal object ReminderIntents {
    const val ACTION_FIRE = "com.hehe.planduh.action.REMINDER_FIRE"
    private const val EXTRA_KEY = "reminder_key"
    private const val EXTRA_TITLE = "reminder_title"
    private const val EXTRA_TEXT = "reminder_text"
    private const val EXTRA_ALARM = "reminder_alarm"
    private const val EXTRA_SOURCE = "reminder_source"

    fun put(intent: Intent, request: ReminderRequest): Intent = intent
        .putExtra(EXTRA_KEY, request.key)
        .putExtra(EXTRA_TITLE, request.title)
        .putExtra(EXTRA_TEXT, request.text)
        .putExtra(EXTRA_ALARM, request.isAlarm)
        .putExtra(EXTRA_SOURCE, request.source.name)

    /** The request inside [intent], or null when it carries none. [ReminderRequest.triggerAt] is "now" (it already fired). */
    fun read(intent: Intent?): ReminderRequest? {
        intent ?: return null
        val key = intent.getStringExtra(EXTRA_KEY) ?: return null
        return ReminderRequest(
            key = key,
            triggerAt = LocalDateTime.now(),
            title = intent.getStringExtra(EXTRA_TITLE).orEmpty(),
            text = intent.getStringExtra(EXTRA_TEXT).orEmpty(),
            isAlarm = intent.getBooleanExtra(EXTRA_ALARM, false),
            source = intent.getStringExtra(EXTRA_SOURCE)
                ?.let { name -> runCatching { ReminderSource.valueOf(name) }.getOrNull() }
                ?: ReminderSource.TASK,
        )
    }
}
