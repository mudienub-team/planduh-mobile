package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.SubjectBadge
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.SubjectColor

/**
 * Task card of the Tugas list: subject-colored accent bar, round check, title, subject badge,
 * deadline, work plan and a reminder bell.
 */
@Composable
fun TaskCard(
    title: String,
    subjectName: String,
    subjectColor: SubjectColor,
    deadlineText: String,
    planText: String,
    isDone: Boolean,
    hasReminder: Boolean,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
            .clickable(onClick = onClick),
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(subjectColor.solid),
        )
        Row(
            Modifier
                .weight(1f)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CheckCircle(checked = isDone, onCheckedChange = { onToggleDone() })
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PlanduhColors.TextPrimary)
                SubjectBadge(subjectName, subjectColor)
                Text(deadlineText, style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
                Text(
                    planText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = PlanduhColors.Primary,
                )
            }
            Icon(
                Icons.Outlined.NotificationsNone,
                contentDescription = if (hasReminder) "Pengingat aktif" else "Tanpa pengingat",
                modifier = Modifier.size(20.dp),
                tint = if (hasReminder) PlanduhColors.Primary else PlanduhColors.TextMuted,
            )
        }
    }
}

/** Round "done" toggle: empty ring when open, green with a check when done. */
@Composable
private fun CheckCircle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Box(
        Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (checked) PlanduhColors.Success else PlanduhColors.Surface)
            .border(
                BorderStroke(1.5.dp, if (checked) PlanduhColors.Success else PlanduhColors.BorderStrong),
                CircleShape,
            )
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                Icons.Outlined.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = PlanduhColors.TextInverse,
            )
        }
    }
}
