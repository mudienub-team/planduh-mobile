package com.hehe.planduh.domain.schedule.logic

import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.schedule.model.datesOverlap
import com.hehe.planduh.domain.schedule.model.effectiveEnd
import java.time.DayOfWeek
import java.time.LocalTime

/** Two schedules on the same day whose time ranges overlap between [overlapStart] and [overlapEnd]. */
data class ScheduleConflict(
    val first: Schedule,
    val second: Schedule,
    val overlapStart: LocalTime,
    val overlapEnd: LocalTime,
) {
    val day: DayOfWeek get() = first.dayOfWeek
    fun involves(scheduleId: Int): Boolean = first.id == scheduleId || second.id == scheduleId
}

/** Finds every pair of schedules that overlap on the same day (and whose date ranges overlap). Back-to-back (11:00 / 11:00) is not a clash. */
fun findConflicts(schedules: List<Schedule>): List<ScheduleConflict> =
    schedules
        .groupBy { it.dayOfWeek }
        .values
        .flatMap { sameDay ->
            val sorted = sameDay.sortedBy { it.startTime }
            buildList {
                for (i in sorted.indices) {
                    val a = sorted[i]
                    for (j in i + 1 until sorted.size) {
                        val b = sorted[j]
                        // Sorted by start time, so once b starts after a ends, every later one does too.
                        if (!b.startTime.isBefore(a.effectiveEnd)) break
                        // Same weekday and clock overlap, but they only clash if their date ranges meet too.
                        if (!a.datesOverlap(b)) continue
                        add(ScheduleConflict(a, b, b.startTime, minOf(a.effectiveEnd, b.effectiveEnd)))
                    }
                }
            }
        }
        .sortedWith(compareBy({ it.day }, { it.overlapStart }))
