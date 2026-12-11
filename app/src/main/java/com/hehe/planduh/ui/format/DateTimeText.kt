package com.hehe.planduh.ui.format

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.Locale

/** "07:05". */
fun LocalTime.toClockText(): String = String.format(Locale.ROOT, "%02d:%02d", hour, minute)

/** "07:00 – 08:30", or just "07:00" when there is no end time. */
fun timeRangeText(start: LocalTime, end: LocalTime?): String =
    if (end != null) "${start.toClockText()} – ${end.toClockText()}" else start.toClockText()

/** "Kamis, 19 November 2026". */
fun LocalDate.toFullDateText(): String =
    "${dayOfWeek.displayName()}, $dayOfMonth ${month.displayName()} $year"

/** "2 Des 2026". */
fun LocalDate.toMediumDateText(): String = "$dayOfMonth ${month.shortName()} $year"

/** "19 Nov". */
fun LocalDate.toShortDateText(): String = "$dayOfMonth ${month.shortName()}"

/** "25 menit lagi", "2 jam lagi", "1 jam 30 menit lagi". */
fun countdownText(minutes: Long): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0L -> "$m menit lagi"
        m == 0L -> "$h jam lagi"
        else -> "$h jam $m menit lagi"
    }
}

/** "Deadline hari ini, 19 Nov · 19:00" / "besok, ..." / "20 Nov · 19:00". */
fun deadlineText(now: LocalDateTime, deadline: LocalDateTime): String {
    val date = deadline.toLocalDate().toShortDateText()
    val label = when (ChronoUnit.DAYS.between(now.toLocalDate(), deadline.toLocalDate())) {
        0L -> "hari ini, $date"
        1L -> "besok, $date"
        else -> date
    }
    return "Deadline $label · ${deadline.toLocalTime().toClockText()}"
}

/** "09:30–10:00" (no spaces; used in the clash message). */
fun timeSpanText(start: LocalTime, end: LocalTime): String = "${start.toClockText()}–${end.toClockText()}"

/** "16 – 22 November 2026", "30 Nov – 6 Des 2026", "29 Des 2026 – 4 Jan 2027". */
fun weekRangeText(start: LocalDate, end: LocalDate): String = when {
    start.year == end.year && start.month == end.month ->
        "${start.dayOfMonth} – ${end.dayOfMonth} ${end.month.displayName()} ${end.year}"
    start.year == end.year ->
        "${start.toShortDateText()} – ${end.toShortDateText()} ${end.year}"
    else ->
        "${start.toShortDateText()} ${start.year} – ${end.toShortDateText()} ${end.year}"
}

/** "Deadline: Besok, 20 Nov · 19:00" / "Deadline: Sen, 23 Nov · 07:00" / "Tanpa deadline". */
fun taskDeadlineText(now: LocalDateTime, deadline: LocalDateTime?): String {
    if (deadline == null) return "Tanpa deadline"
    val date = deadline.toLocalDate()
    val day = when (ChronoUnit.DAYS.between(now.toLocalDate(), date)) {
        0L -> "Hari ini"
        1L -> "Besok"
        else -> date.dayOfWeek.shortName()
    }
    return "Deadline: $day, ${date.toShortDateText()} · ${deadline.toLocalTime().toClockText()}"
}

/** "Kam 16:00" within the coming week, otherwise "19 Nov 16:00". */
fun taskPlanText(now: LocalDateTime, planAt: LocalDateTime): String {
    val date = planAt.toLocalDate()
    val days = ChronoUnit.DAYS.between(now.toLocalDate(), date)
    val day = if (days in 0L..6L) date.dayOfWeek.shortName() else date.toShortDateText()
    return "$day ${planAt.toLocalTime().toClockText()}"
}

/** "Lewat 5 menit", "Lewat 3 jam", "Lewat 2 hari": how long ago [deadline] passed. */
fun overdueText(now: LocalDateTime, deadline: LocalDateTime): String {
    val minutes = Duration.between(deadline, now).toMinutes().coerceAtLeast(1)
    return when {
        minutes < 60 -> "Lewat $minutes menit"
        minutes < 24 * 60 -> "Lewat ${minutes / 60} jam"
        else -> "Lewat ${minutes / (24 * 60)} hari"
    }
}

/** "Hari ini 09:55", "Kemarin 19:00", "12 Nov 07:30": when a reminder fired. */
fun firedAtText(now: LocalDateTime, firedAt: LocalDateTime): String {
    val date = firedAt.toLocalDate()
    val day = when (ChronoUnit.DAYS.between(date, now.toLocalDate())) {
        0L -> "Hari ini"
        1L -> "Kemarin"
        else -> date.toShortDateText()
    }
    return "$day ${firedAt.toLocalTime().toClockText()}"
}
