package com.hehe.planduh.ui.format

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import com.hehe.planduh.domain.settings.model.AlarmSound
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val DEFAULT_SOUND_NAME = "Bawaan perangkat"
private const val SILENT_SOUND_NAME = "Tanpa suara (hanya getar)"
private const val PICKED_SOUND_NAME = "Suara pilihan"

/**
 * The name shown for a sound setting. A picked sound shows its real title, which needs a content provider
 * query, so it is looked up off the main thread and the row shows a generic name until it arrives.
 */
@Composable
fun AlarmSound.displayName(): String {
    val context = LocalContext.current
    val sound = this
    val name by produceState(initialValue = sound.quickName(), context, sound) {
        value = withContext(Dispatchers.IO) { sound.resolveName(context) }
    }
    return name
}

private fun AlarmSound.quickName(): String = when (this) {
    AlarmSound.SystemDefault -> DEFAULT_SOUND_NAME
    AlarmSound.Silent -> SILENT_SOUND_NAME
    is AlarmSound.Custom -> PICKED_SOUND_NAME
}

private fun AlarmSound.resolveName(context: Context): String = when (this) {
    AlarmSound.SystemDefault -> DEFAULT_SOUND_NAME
    AlarmSound.Silent -> SILENT_SOUND_NAME
    is AlarmSound.Custom -> runCatching {
        RingtoneManager.getRingtone(context, Uri.parse(uri))?.getTitle(context)
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: PICKED_SOUND_NAME
}
