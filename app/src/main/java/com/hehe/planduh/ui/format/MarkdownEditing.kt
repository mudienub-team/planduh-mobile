package com.hehe.planduh.ui.format

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/*
 * Pure helpers for the note editor toolbar. Notes are stored as markdown text (Note.content),
 * so every toolbar button just edits the markdown around the current selection.
 */

/**
 * Wraps the selection in [marker] ("**" bold, "*" italic, "`" inline code), or removes the marker when the
 * selection is already wrapped. With no selection it inserts an empty pair and puts the cursor between.
 */
fun TextFieldValue.toggleInline(marker: String): TextFieldValue {
    val start = selection.min
    val end = selection.max
    val before = text.substring(0, start)
    val selected = text.substring(start, end)
    val after = text.substring(end)

    // "*" must not match the inside of a "**bold**" pair.
    val isBoldPair = marker == "*" && before.endsWith("**") && after.startsWith("**")
    if (!isBoldPair && before.endsWith(marker) && after.startsWith(marker)) {
        val s = start - marker.length
        return copy(
            text = before.dropLast(marker.length) + selected + after.drop(marker.length),
            selection = TextRange(s, s + selected.length),
        )
    }
    if (selected.length > marker.length * 2 && selected.startsWith(marker) && selected.endsWith(marker)) {
        val inner = selected.substring(marker.length, selected.length - marker.length)
        return copy(text = before + inner + after, selection = TextRange(start, start + inner.length))
    }
    return copy(
        text = before + marker + selected + marker + after,
        selection = if (selected.isEmpty()) {
            TextRange(start + marker.length)
        } else {
            TextRange(start + marker.length, end + marker.length)
        },
    )
}

/** Heading: toggles "## " on the selected lines, replacing any other heading level. */
fun TextFieldValue.toggleHeading(): TextFieldValue = transformLines { lines ->
    val allHeading = lines.all { it.startsWith("## ") }
    lines.map { line ->
        if (allHeading) line.removePrefix("## ") else "## " + line.replace(HEADING_PREFIX, "")
    }
}

/** Bullet list: toggles "- " on the selected lines. */
fun TextFieldValue.toggleBulletList(): TextFieldValue = toggleLinePrefix("- ")

/** Quote: toggles "> " on the selected lines. */
fun TextFieldValue.toggleQuote(): TextFieldValue = toggleLinePrefix("> ")

/** Code: `inline` for a single line, a fenced block when the selection spans several lines. */
fun TextFieldValue.toggleCode(): TextFieldValue {
    val selected = text.substring(selection.min, selection.max)
    if (!selected.contains('\n')) return toggleInline("`")

    val before = text.substring(0, selection.min)
    val after = text.substring(selection.max)
    if (selected.startsWith("```\n") && selected.endsWith("\n```")) {
        val inner = selected.removePrefix("```\n").removeSuffix("\n```")
        return copy(text = before + inner + after, selection = TextRange(before.length, before.length + inner.length))
    }
    val wrapped = "```\n$selected\n```"
    return copy(text = before + wrapped + after, selection = TextRange(before.length, before.length + wrapped.length))
}

private val HEADING_PREFIX = Regex("^#{1,6}\\s+")

private fun TextFieldValue.toggleLinePrefix(prefix: String): TextFieldValue = transformLines { lines ->
    val allHave = lines.all { it.startsWith(prefix) }
    lines.map { if (allHave) it.removePrefix(prefix) else if (it.startsWith(prefix)) it else prefix + it }
}

/** Applies [transform] to every line touched by the selection and keeps the selection in place. */
private fun TextFieldValue.transformLines(transform: (List<String>) -> List<String>): TextFieldValue {
    val lineStart = text.lastIndexOf('\n', selection.min - 1) + 1
    val rawEnd = text.indexOf('\n', selection.max)
    val lineEnd = if (rawEnd == -1) text.length else rawEnd

    val oldLines = text.substring(lineStart, lineEnd).split('\n')
    val newLines = transform(oldLines)
    val firstDelta = newLines.first().length - oldLines.first().length
    val totalDelta = newLines.sumOf { it.length } - oldLines.sumOf { it.length }

    val newText = text.substring(0, lineStart) + newLines.joinToString("\n") + text.substring(lineEnd)
    val newStart = (selection.min + firstDelta).coerceIn(lineStart, newText.length)
    val newEnd = (selection.max + totalDelta).coerceIn(newStart, newText.length)
    return copy(text = newText, selection = TextRange(newStart, newEnd))
}
