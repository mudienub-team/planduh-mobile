package com.hehe.planduh.ui.screens.settings

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.content.IntentCompat
import com.hehe.planduh.domain.settings.model.AlarmSound
/**
 * Opens the system sound picker (alarm sounds only) and reports what the user chose through [onPicked].
 * Returns a function that opens the picker for the given current sound and dialog title.
 *
 * The picker returns the default alarm Uri when "Default" is chosen and no Uri at all when "Silent" is chosen.
 * Cancelling reports nothing.
 */
@Composable
fun rememberAlarmSoundPicker(onPicked: (AlarmSound) -> Unit): (current: AlarmSound, title: String) -> Unit {
    val latestOnPicked by rememberUpdatedState(onPicked)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val picked = result.data?.let {
            IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        }
        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        latestOnPicked(
            when (picked) {
                null -> AlarmSound.Silent
                defaultUri -> AlarmSound.SystemDefault
                else -> AlarmSound.Custom(picked.toString())
            },
        )
    }
    return { current, title ->
        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val existing: Uri? = when (current) {
            AlarmSound.SystemDefault -> defaultUri
            AlarmSound.Silent -> null
            is AlarmSound.Custom -> Uri.parse(current.uri)
        }
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, title)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, defaultUri)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
        launcher.launch(intent)
    }
}
