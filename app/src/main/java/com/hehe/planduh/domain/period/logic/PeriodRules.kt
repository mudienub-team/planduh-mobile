package com.hehe.planduh.domain.period.logic

val SEMESTER_OPTIONS = listOf("Ganjil", "Genap")

const val MIN_START_YEAR = 2000
const val MAX_START_YEAR = 2100

/** "Semester Ganjil 2026/2027". */
fun periodName(semester: String, academicYear: String) = "Semester $semester $academicYear"

/** The school year that starts in [startYear]: 2026 -> "2026/2027". */
fun academicYearOf(startYear: Int) = "$startYear/${startYear + 1}"

fun isValidStartYear(startYear: Int?) = startYear != null && startYear in MIN_START_YEAR..MAX_START_YEAR

/** Odd semesters start in July (Indonesian school year), so months before July belong to the previous year. */
fun currentAcademicStartYear(year: Int, month: Int) = if (month >= 7) year else year - 1

fun currentSemester(month: Int) = if (month >= 7) SEMESTER_OPTIONS[0] else SEMESTER_OPTIONS[1]
