package com.hehe.planduh.ui.components.organisms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton

/**
 * Bottom bar of the note editor: bold, italic, heading, bullet list, code, quote and a preview toggle.
 * While previewing, only the preview toggle is shown.
 */
@Composable
fun NoteFormatToolbar(
    isPreview: Boolean,
    onTogglePreview: () -> Unit,
    modifier: Modifier = Modifier,
    onBold: () -> Unit = {},
    onItalic: () -> Unit = {},
    onHeading: () -> Unit = {},
    onBulletList: () -> Unit = {},
    onCode: () -> Unit = {},
    onQuote: () -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            if (!isPreview) {
                ToolbarButton(onBold) { Icon(Icons.Outlined.FormatBold, contentDescription = "Tebal") }
                ToolbarButton(onItalic) { Icon(Icons.Outlined.FormatItalic, contentDescription = "Miring") }
                ToolbarButton(onHeading) { Icon(Icons.Outlined.Title, contentDescription = "Judul") }
                ToolbarButton(onBulletList) { Icon(Icons.Outlined.FormatListBulleted, contentDescription = "Daftar") }
                ToolbarButton(onCode) { Icon(Icons.Outlined.Code, contentDescription = "Kode") }
                ToolbarButton(onQuote) { Icon(Icons.Outlined.FormatQuote, contentDescription = "Kutipan") }
            }
        }
        ToolbarButton(onTogglePreview) {
            Icon(
                if (isPreview) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (isPreview) "Kembali menulis" else "Pratinjau",
            )
        }
    }
}

@Composable
private fun ToolbarButton(onClick: () -> Unit, icon: @Composable () -> Unit) {
    IconButton(onClick = onClick, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm) { icon() }
}
