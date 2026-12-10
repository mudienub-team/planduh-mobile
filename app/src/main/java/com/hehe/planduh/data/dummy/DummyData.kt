package com.hehe.planduh.data.dummy

import com.hehe.planduh.domain.period.model.Period
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Sample data. The screens read from the database, never from this object. It is used by @Preview functions,
 * and in the dev flavor by DataSeeder (src/dev), which copies it into Room. The prod flavor seeds nothing.
 */
object DummyData {
    /** Fixed moment for previews only (Thursday, 19 November 2026 09:05). The app uses the device clock. */
    val now: LocalDateTime = LocalDateTime.of(2026, 11, 19, 9, 5)

    const val USER_NAME = "Rina"

    val periods = listOf(
        Period(
            id = 1,
            userId = 1,
            name = "Semester Ganjil 2026/2027",
            academicYear = "2026/2027",
            semester = "Ganjil",
            isActive = true,
        ),
    )

    val subjects = listOf(
        Subject(id = 1, periodId = 1, name = "Matematika"),
        Subject(id = 2, periodId = 1, name = "IPA"),
        Subject(id = 3, periodId = 1, name = "Bahasa Inggris"),
        Subject(id = 4, periodId = 1, name = "PJOK"),
        Subject(id = 5, periodId = 1, name = "Bahasa Indonesia"),
        Subject(id = 6, periodId = 1, name = "IPS"),
        Subject(id = 7, periodId = 1, name = "Sejarah"),
        Subject(id = 8, periodId = 1, name = "Seni"),
        Subject(id = 9, periodId = 1, name = "Agama"),
        Subject(id = 10, periodId = 1, name = "PKn"),
        Subject(id = 11, periodId = 1, name = "Informatika"),
    )

    private fun schedule(
        id: Int, subjectId: Int, day: DayOfWeek,
        start: Pair<Int, Int>, end: Pair<Int, Int>, room: String? = null,
    ) = Schedule(
        id = id, subjectId = subjectId, dayOfWeek = day,
        startTime = LocalTime.of(start.first, start.second),
        endTime = LocalTime.of(end.first, end.second),
        room = room,
    )

    // Weekly schedule from the "Jadwal Pelajaran" design. Wednesday has one deliberate clash (MTK / IPA).
    val schedules = listOf(
        // Thursday
        schedule(1, 3, DayOfWeek.THURSDAY, 7 to 0, 8 to 30, "Ruang 08"),
        schedule(2, 1, DayOfWeek.THURSDAY, 9 to 30, 11 to 0, "Ruang 12"),
        schedule(3, 2, DayOfWeek.THURSDAY, 11 to 0, 12 to 30, "Lab. Sains"),
        schedule(4, 5, DayOfWeek.THURSDAY, 13 to 0, 14 to 30),
        // Monday
        schedule(5, 1, DayOfWeek.MONDAY, 7 to 0, 8 to 30),
        schedule(6, 2, DayOfWeek.MONDAY, 9 to 0, 10 to 30),
        schedule(7, 4, DayOfWeek.MONDAY, 11 to 0, 12 to 0),
        // Tuesday
        schedule(8, 5, DayOfWeek.TUESDAY, 7 to 0, 8 to 30),
        schedule(9, 7, DayOfWeek.TUESDAY, 9 to 0, 10 to 0),
        schedule(10, 3, DayOfWeek.TUESDAY, 10 to 30, 12 to 0),
        // Wednesday
        schedule(11, 6, DayOfWeek.WEDNESDAY, 7 to 0, 8 to 0),
        schedule(12, 1, DayOfWeek.WEDNESDAY, 8 to 30, 10 to 0),
        schedule(13, 2, DayOfWeek.WEDNESDAY, 9 to 30, 11 to 0),
        schedule(14, 8, DayOfWeek.WEDNESDAY, 11 to 30, 12 to 30),
        // Friday
        schedule(15, 9, DayOfWeek.FRIDAY, 7 to 0, 8 to 0),
        schedule(16, 10, DayOfWeek.FRIDAY, 8 to 0, 9 to 30),
        schedule(17, 11, DayOfWeek.FRIDAY, 10 to 0, 12 to 0),
    )

    /**
     * A dummy task. The deadline is relative ([daysAhead] days after the moment of seeding) so the Home
     * "Tugas Terdekat" list is never empty because the dates are in the past. The subject is matched by
     * name, so it works even if the subject ids in the database are not 1..11.
     */
    data class TaskSeed(
        val subjectName: String,
        val title: String,
        val daysAhead: Long,
        val hour: Int,
        val minute: Int = 0,
    )

    val taskSeeds = listOf(
        TaskSeed("Matematika", "Latihan Soal Bab 4 – MTK", daysAhead = 1, hour = 19),
        TaskSeed("IPA", "Laporan Praktikum Fotosintesis", daysAhead = 2, hour = 16),
        TaskSeed("Bahasa Inggris", "Essay: My Holiday", daysAhead = 3, hour = 20),
        TaskSeed("IPS", "Rangkuman Bab 2 – IPS", daysAhead = 5, hour = 18),
        TaskSeed("Bahasa Indonesia", "Membaca Cerpen & Ringkasan", daysAhead = 7, hour = 19),
    )

    /** Builds domain tasks from [taskSeeds] relative to [base], for a given list of subjects. */
    fun tasksFor(base: LocalDateTime, subjects: List<Subject>): List<Task> {
        val byName = subjects.associateBy { it.name.lowercase() }
        return taskSeeds.mapNotNull { seed ->
            val subject = byName[seed.subjectName.lowercase()] ?: return@mapNotNull null
            Task(
                id = 0,
                subjectId = subject.id,
                title = seed.title,
                givenDate = base.toLocalDate(),
                deadline = base.toLocalDate().plusDays(seed.daysAhead).atTime(seed.hour, seed.minute),
                status = TaskStatus.NOT_DONE,
            )
        }
    }

    /** Tasks for previews. */
    val tasks: List<Task> = tasksFor(now, subjects).mapIndexed { i, t -> t.copy(id = i + 1) }
}
