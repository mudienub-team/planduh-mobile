package com.hehe.planduh.ui.screens.tasks

import com.hehe.planduh.ui.theme.SubjectPalette

/**
 * Sample rows (taken from the design), used by @Preview functions only. The app reads real tasks via TasksViewModel.
 */
internal object TasksPlaceholder {
    val tasks = listOf(
        TaskUi(
            id = 1, title = "Latihan Soal Bab 4", subjectId = 1, subjectName = "Matematika",
            color = SubjectPalette.forId(1),
            deadlineText = "Deadline: Besok, 20 Nov · 19:00",
            planText = "Rencana pengerjaan: Kam 16:00",
            isDone = false, isDueToday = true, hasReminder = true,
        ),
        TaskUi(
            id = 2, title = "Laporan Praktikum", subjectId = 2, subjectName = "IPA",
            color = SubjectPalette.forId(2),
            deadlineText = "Deadline: Sen, 23 Nov · 07:00",
            planText = "Rencana pengerjaan: Sab 10:00",
            isDone = false, isDueToday = false, hasReminder = true,
        ),
        TaskUi(
            id = 5, title = "Esai Sumpah Pemuda", subjectId = 5, subjectName = "B. Indonesia",
            color = SubjectPalette.forId(5),
            deadlineText = "Deadline: Rab, 25 Nov · 23:58",
            planText = "Rencana pengerjaan: Min 14:00",
            isDone = false, isDueToday = false, hasReminder = true,
        ),
        TaskUi(
            id = 3, title = "Presentasi Unit 5", subjectId = 3, subjectName = "B. Inggris",
            color = SubjectPalette.forId(3),
            deadlineText = "Deadline: Jum, 27 Nov · 08:00",
            planText = "Rencana pengerjaan: —",
            isDone = true, isDueToday = false, hasReminder = false,
        ),
    )
}
