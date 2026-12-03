package com.hehe.planduh.ui.navigation

/** Routes of screens that are not a bottom-bar tab (tabs live in [PlanduhTab]). */
object PlanduhRoutes {
    const val AddSchedule = "schedule/add"

    /** Name of the route argument that holds the id of the schedule being edited. */
    const val ScheduleIdArg = "scheduleId"
    const val EditSchedule = "schedule/edit/{$ScheduleIdArg}"

    fun editSchedule(scheduleId: Int) = "schedule/edit/$scheduleId"
}
