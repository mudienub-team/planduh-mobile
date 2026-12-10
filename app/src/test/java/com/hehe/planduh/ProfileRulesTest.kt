package com.hehe.planduh

import com.hehe.planduh.domain.period.logic.academicYearOf
import com.hehe.planduh.domain.period.logic.currentAcademicStartYear
import com.hehe.planduh.domain.period.logic.currentSemester
import com.hehe.planduh.domain.period.logic.isValidStartYear
import com.hehe.planduh.domain.period.logic.periodName
import com.hehe.planduh.domain.period.model.Period
import com.hehe.planduh.domain.settings.model.AppSettings
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.ui.screens.profile.buildProfileUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileRulesTest {
    @Test
    fun periodNameAndYear() {
        assertEquals("2026/2027", academicYearOf(2026))
        assertEquals("Semester Ganjil 2026/2027", periodName("Ganjil", academicYearOf(2026)))
    }

    @Test
    fun startYearRange() {
        assertTrue(isValidStartYear(2026))
        assertFalse(isValidStartYear(1999))
        assertFalse(isValidStartYear(null))
    }

    @Test
    fun currentSemesterFollowsJulyCutoff() {
        assertEquals(2026, currentAcademicStartYear(2026, 12))
        assertEquals(2025, currentAcademicStartYear(2026, 3))
        assertEquals("Ganjil", currentSemester(7))
        assertEquals("Genap", currentSemester(6))
    }

    @Test
    fun activePeriodComesFirstWithCounts() {
        val periods = listOf(
            Period(1, 1, "Semester Genap 2025/2026", "2025/2026", "Genap", isActive = false),
            Period(2, 1, "Semester Ganjil 2026/2027", "2026/2027", "Ganjil", isActive = true),
        )
        val subjects = listOf(Subject(id = 1, periodId = 2, name = "Matematika"), Subject(id = 2, periodId = 2, name = "IPA"))

        val state = buildProfileUiState("Rina", periods, subjects, emptyList(), emptyList())

        assertEquals(listOf(2, 1), state.periods.map { it.id })
        assertEquals("2 mapel · 0 jadwal · 0 tugas", state.periods.first().summary)
        assertEquals("Arsip · pengingat nonaktif", state.periods.last().summary)
    }

    @Test
    fun conflictDetectionSubtitleFollowsSetting() {
        val off = buildProfileUiState("Rina", emptyList(), emptyList(), emptyList(), emptyList(), AppSettings(conflictDetectionEnabled = false))
        assertEquals("Nonaktif", off.settings[1].subtitle)
    }
}
