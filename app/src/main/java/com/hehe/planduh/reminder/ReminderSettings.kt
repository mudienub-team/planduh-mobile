package com.hehe.planduh.reminder

import android.content.Context
import com.hehe.planduh.PlanduhApplication
import com.hehe.planduh.domain.model.AppSettings

/** The latest app settings, for code that runs outside Compose and coroutines (services, notifications, alarm screen). */
internal fun Context.alarmSettings(): AppSettings =
    (applicationContext as PlanduhApplication).settingsRepository.current
