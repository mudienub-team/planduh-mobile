package com.hehe.planduh.ui.screens.notes

import com.hehe.planduh.ui.theme.SubjectPalette

/**
 * Sample cards (taken from the design), used by @Preview functions only.
 * The real list comes from the data layer (see the TODOs in NotesRoute).
 */
internal object NotesPlaceholder {
    val filters = listOf(
        NoteFilterUi(NoteFilter.All, "Semua"),
        NoteFilterUi(NoteFilter.Subject(1), "Matematika"),
        NoteFilterUi(NoteFilter.Subject(2), "IPA"),
        NoteFilterUi(NoteFilter.General, "Umum"),
    )

    val notes = listOf(
        NoteUi(
            id = 1, title = "Rumus Turunan",
            preview = "Turunan fungsi aljabar, aturan rantai, dan contoh soal yang sering keluar di ulangan.",
            subjectName = "Matematika", color = SubjectPalette.forId(1),
            footerText = "Pertemuan 8 · 17 Nov",
        ),
        NoteUi(
            id = 2, title = "Sel & Organel",
            preview = "Ringkasan bagian-bagian sel dan fungsi tiap organel.",
            subjectName = "IPA", color = SubjectPalette.forId(2),
            footerText = "Pertemuan 7 · 16 Nov",
        ),
        NoteUi(
            id = 3, title = "Struktur Teks Esai",
            preview = "Pendahuluan, isi, dan penutup. Tesis harus jelas di paragraf pertama.",
            subjectName = "B. Indonesia", color = SubjectPalette.forId(5),
            footerText = "Pertemuan 6 · 13 Nov",
        ),
        NoteUi(
            id = 4, title = "Ide Proyek Akhir",
            preview = "",
            subjectName = "Umum", color = SubjectPalette.Orange,
            footerText = "Tanpa mata pelajaran",
        ),
    )
}
