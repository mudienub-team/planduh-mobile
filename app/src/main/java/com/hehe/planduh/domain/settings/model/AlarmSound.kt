package com.hehe.planduh.domain.settings.model

/** What plays when an alarm rings. Tasks and schedules each have their own setting (see [AppSettings]). */
sealed interface AlarmSound {
    /** The device's default alarm sound. */
    data object SystemDefault : AlarmSound

    /** No sound at all. The alarm still shows the full-screen alarm and vibrates (when vibration is on). */
    data object Silent : AlarmSound

    /** A sound the user picked in the system sound picker, as the string form of its content Uri. */
    data class Custom(val uri: String) : AlarmSound
}

private const val STORED_DEFAULT = "default"
private const val STORED_SILENT = "silent"
private const val STORED_CUSTOM_PREFIX = "uri:"

/** The text kept in SharedPreferences for this sound. Read it back with [alarmSoundFromStored]. */
fun AlarmSound.toStoredValue(): String = when (this) {
    AlarmSound.SystemDefault -> STORED_DEFAULT
    AlarmSound.Silent -> STORED_SILENT
    is AlarmSound.Custom -> STORED_CUSTOM_PREFIX + uri
}

/** Reads a value written by [toStoredValue]. Anything missing or unknown falls back to the default sound. */
fun alarmSoundFromStored(value: String?): AlarmSound = when {
    value == null || value == STORED_DEFAULT -> AlarmSound.SystemDefault
    value == STORED_SILENT -> AlarmSound.Silent
    value.startsWith(STORED_CUSTOM_PREFIX) && value.length > STORED_CUSTOM_PREFIX.length ->
        AlarmSound.Custom(value.removePrefix(STORED_CUSTOM_PREFIX))
    else -> AlarmSound.SystemDefault
}
