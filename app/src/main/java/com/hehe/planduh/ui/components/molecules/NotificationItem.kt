package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.PlanduhDot
import com.hehe.planduh.ui.components.atoms.PlanduhIndicator
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.StatusTone

/**
 * One row of the notification screen: tinted icon, title, detail and an optional small line ([meta], e.g. the time).
 * [unread] tints the card and adds a dot; [onClick] null = not clickable.
 */
@Composable
fun NotificationItem(
    icon: ImageVector,
    tone: StatusTone,
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    meta: String? = null,
    unread: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (unread) PlanduhColors.PrimaryLight.copy(alpha = 0.35f) else PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlanduhIndicator(icon = icon, tone = tone, size = 40.dp, shape = RoundedCornerShape(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = PlanduhColors.TextPrimary,
            )
            Text(detail, style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
            if (meta != null) {
                Text(meta, style = MaterialTheme.typography.labelSmall, color = PlanduhColors.TextSecondary)
            }
        }
        if (unread) PlanduhDot(color = PlanduhColors.Primary)
    }
}
