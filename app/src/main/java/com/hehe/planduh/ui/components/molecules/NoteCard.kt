package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.SubjectBadge
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.SubjectColor

/**
 * Note card of the Catatan grid: subject badge, title, a short preview of the content and a footer line.
 * Its height follows the preview length, which gives the staggered look of the design.
 */
@Composable
fun NoteCard(
    title: String,
    preview: String,
    subjectName: String,
    subjectColor: SubjectColor,
    footerText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SubjectBadge(subjectName, subjectColor)
        Text(title, style = MaterialTheme.typography.titleSmall, color = PlanduhColors.TextPrimary)
        if (preview.isNotBlank()) {
            Text(
                preview,
                style = MaterialTheme.typography.bodySmall,
                color = PlanduhColors.TextSecondary,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(footerText, style = MaterialTheme.typography.labelSmall, color = PlanduhColors.TextMuted)
    }
}
