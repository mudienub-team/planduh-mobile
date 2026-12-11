package com.hehe.planduh.ui.navigation

/** Routes of screens that are not a bottom-bar tab (tabs live in [PlanduhTab]). */
object PlanduhRoutes {
    /** Account selector. Start screen while nobody is signed in. */
    const val Auth = "auth"

    const val AddSchedule = "schedule/add"

    /** Name of the route argument that holds the id of the schedule being edited. */
    const val ScheduleIdArg = "scheduleId"
    const val EditSchedule = "schedule/edit/{$ScheduleIdArg}"

    fun editSchedule(scheduleId: Int) = "schedule/edit/$scheduleId"

    const val AddTask = "tasks/add"

    /** Name of the route argument that holds the id of the task being edited. */
    const val TaskIdArg = "taskId"
    const val EditTask = "tasks/edit/{$TaskIdArg}"

    fun editTask(taskId: Int) = "tasks/edit/$taskId"

    const val AddNote = "notes/add"

    /** Name of the route argument that holds the id of the note being edited. */
    const val NoteIdArg = "noteId"
    const val EditNote = "notes/edit/{$NoteIdArg}"

    fun editNote(noteId: Int) = "notes/edit/$noteId"

    /** Opened from the bell on Home. */
    const val Notifications = "notifications"

    /** Opened from Profil > Kalender Aktivitas. */
    const val Calendar = "profile/calendar"

    /** Opened from Profil > Periode Belajar > "Lihat semua periode". */
    const val Periods = "profile/periods"

    /** Opened from Profil > Pengaturan > Pengingat & Alarm. */
    const val Settings = "profile/settings"

    /** Opened from Profil > the name card. */
    const val Account = "profile/account"
}
