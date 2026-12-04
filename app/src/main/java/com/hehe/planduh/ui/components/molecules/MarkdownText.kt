package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTextStyles
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState

/**
 * Read-only markdown for the note preview, rendered by Multiplatform Markdown Renderer (Material 3 module)
 * and styled with the Planduh colors and typography.
 */
@Composable
fun MarkdownText(markdown: String, modifier: Modifier = Modifier) {
    val type = MaterialTheme.typography
    // Notes are short, so parse right away (no loading state when toggling the preview).
    val markdownState = rememberMarkdownState(markdown, immediate = true)
    Markdown(
        markdownState = markdownState,
        colors = markdownColor(
            text = PlanduhColors.TextPrimary,
            codeBackground = PlanduhColors.SurfaceMuted,
            inlineCodeBackground = PlanduhColors.SurfaceMuted,
            dividerColor = PlanduhColors.Border,
        ),
        typography = markdownTypography(
            h1 = type.headlineSmall,
            h2 = type.titleMedium,
            h3 = type.titleSmall,
            paragraph = type.bodyMedium,
            code = PlanduhTextStyles.monoSmall,
            inlineCode = PlanduhTextStyles.monoSmall,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
