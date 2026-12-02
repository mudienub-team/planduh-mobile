package com.hehe.planduh.data.dummy

import com.hehe.planduh.domain.model.Period
import com.hehe.planduh.domain.model.Schedule
import com.hehe.planduh.domain.model.Subject
import com.hehe.planduh.domain.model.Task
import com.hehe.planduh.domain.model.TaskStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/** Temporary data for the Home design. Will be replaced by a real data source (Room) later. */
object DummyData {
    /** Thursday, 19 November 2026 09:05. */
    val now: LocalDateTime = LocalDateTime.of(2026, 11, 19, 9, 5)

    // There is no User model in the ERD yet, so the user name lives here for now.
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
        // Thursday (also drives the Home design)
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

    val tasks = listOf(
        Task(
            id = 1,
            subjectId = 1,
            title = "Latihan Soal Bab 4 – MTK",
            deadline = LocalDateTime.of(2026, 11, 20, 19, 0),
            status = TaskStatus.NOT_DONE,
        ),
        Task(
            id = 2,
            subjectId = 1,
            title = "Latihan Soal Bab 4 – MTK",
            deadline = LocalDateTime.of(2026, 11, 20, 19, 0),
            status = TaskStatus.NOT_DONE,
        ),
        Task(
            id = 3,
            subjectId = 1,
            title = "Latihan Soal Bab 4 – MTK",
            deadline = LocalDateTime.of(2026, 11, 20, 19, 0),
            status = TaskStatus.NOT_DONE,
        ),
        Task(
            id = 4,
            subjectId = 1,
            title = "Latihan Soal Bab 4 – MTK",
            deadline = LocalDateTime.of(2026, 11, 20, 19, 0),
            status = TaskStatus.NOT_DONE,
        ),
        Task(
            id = 5,
            subjectId = 1,
            title = "Latihan Soal Bab 4 – MTK",
            deadline = LocalDateTime.of(2026, 11, 20, 19, 0),
            status = TaskStatus.NOT_DONE,
        ),
    )
}
