package com.hehe.planduh.ui.notifications

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.hehe.planduh.domain.reminder.notification.NotificationStatus
import com.hehe.planduh.domain.reminder.notification.ReminderNotifications
import com.hehe.planduh.ui.components.molecules.NotificationBanner

/**
 * The current notification status, read again every time the screen comes back to the foreground, so it is
 * up to date after the user returns from the system settings (or from the permission dialog).
 * Call it in a Route and pass the value down, so stateless screens and previews do not touch the system.
 */
@Composable
fun rememberNotificationStatus(): NotificationStatus {
    val context = LocalContext.current
    var status by remember { mutableStateOf(NotificationStatus.read(context)) }
    DisposableEffect(context) {
        val lifecycle = context.findLifecycleOwner()?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) status = NotificationStatus.read(context)
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }
    return status
}

/** Shows the banner when something is switched off, and nothing when all notifications are on. */
@Composable
fun NotificationStatusBanner(status: NotificationStatus, modifier: Modifier = Modifier) {
    if (status.isFullyEnabled) return
    val context = LocalContext.current
    val (title, description) = when {
        !status.appEnabled ->
            "Notifikasi nonaktif" to "Pengingat tidak muncul dan alarm tidak berbunyi sampai notifikasi diaktifkan."
        !status.alarmChannelEnabled ->
            "Saluran Alarm nonaktif" to "Alarm tidak akan berbunyi sampai saluran Alarm diaktifkan."
        else ->
            "Saluran Pengingat nonaktif" to "Pengingat biasa tidak akan muncul. Alarm tetap berfungsi."
    }
    NotificationBanner(
        title = title,
        description = description,
        actionLabel = "Buka pengaturan notifikasi",
        onActionClick = { openNotificationSettings(context, status) },
        modifier = modifier,
    )
}

/** Opens the system page where the user can fix what is switched off: the whole app, or just one channel. */
fun openNotificationSettings(context: Context, status: NotificationStatus) {
    val intent = if (status.appEnabled) {
        val channelId = if (!status.alarmChannelEnabled) ReminderNotifications.CHANNEL_ALARM else ReminderNotifications.CHANNEL_REMINDER
        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
    } else {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
    }
    intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    runCatching { context.startActivity(intent) }
}

private tailrec fun Context.findLifecycleOwner(): LifecycleOwner? = when (this) {
    is LifecycleOwner -> this
    is ContextWrapper -> baseContext.findLifecycleOwner()
    else -> null
}
