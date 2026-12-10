package com.hehe.planduh.ui.format

import com.hehe.planduh.domain.reminder.model.ReminderUnit
/** Label shown on the unit chips: "Menit", "Jam", "Hari". */
fun ReminderUnit.label(): String = when (this) {
    ReminderUnit.MINUTE -> "Menit"
    ReminderUnit.HOUR -> "Jam"
    ReminderUnit.DAY -> "Hari"
}
