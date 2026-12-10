package com.hehe.planduh.ui.format

import com.hehe.planduh.domain.subject.model.Subject
private val KNOWN = mapOf(
    "matematika" to "MTK",
    "informatika" to "Info",
    "bahasa inggris" to "B.Ing",
    "bahasa indonesia" to "B.Ind",
)

/** Short label for narrow spaces (calendar blocks): "Matematika" -> "MTK", "Bahasa Inggris" -> "B.Ing". */
fun abbreviateSubject(name: String): String {
    val clean = name.trim()
    KNOWN[clean.lowercase()]?.let { return it }
    val words = clean.split(" ").filter { it.isNotBlank() }
    return when {
        clean.length <= 7 -> clean
        words.size > 1 && words[0].equals("Bahasa", ignoreCase = true) ->
            "B." + words[1].take(3).replaceFirstChar { it.uppercase() }
        else -> clean.take(5) + "."
    }
}

fun Subject.abbreviation(): String = abbreviateSubject(name)
