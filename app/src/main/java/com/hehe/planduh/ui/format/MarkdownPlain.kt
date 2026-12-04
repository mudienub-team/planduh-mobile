package com.hehe.planduh.ui.format

private val BLOCK_PREFIX = Regex("^\\s*(#{1,6}\\s+|>\\s?|[-*+]\\s+|\\d+\\.\\s+)")
private val INLINE_MARKERS = Regex("(\\*\\*|\\*|`)")

/**
 * Turns markdown into one line of plain text for a note card preview:
 * "## Bentuk\n**1NF**: atomic" becomes "Bentuk 1NF: atomic".
 */
fun markdownToPlainPreview(markdown: String, maxLength: Int = 160): String =
    markdown.lineSequence()
        .filterNot { it.trim().startsWith("```") }
        .map { it.replace(BLOCK_PREFIX, "").replace(INLINE_MARKERS, "").trim() }
        .filter { it.isNotEmpty() }
        .joinToString(" ")
        .take(maxLength)
