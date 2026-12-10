package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.PlanduhIndicator
import com.hehe.planduh.ui.components.atoms.PlanduhTextLink
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.StatusTone
import com.komoui.components.Alert
import com.komoui.components.AlertStyle

/** Red banner that says notifications (and so alarms) are off, with a link to the system settings. */
@Composable
fun NotificationBanner(
    title: String,
    description: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tone = StatusTone.Error
    Alert(
        modifier = modifier.fillMaxWidth(),
        colors = AlertStyle(
            borderColors = Color.Transparent,
            backgroundColor = tone.container,
            titleColor = tone.content,
            descriptionColor = tone.content.copy(alpha = 0.8f),
        ),
        icon = {
            PlanduhIndicator(
                glyph = "!",
                size = 20.dp,
                container = PlanduhColors.Error,
                content = PlanduhColors.TextInverse,
            )
        },
        title = {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = tone.content,
            )
        },
        description = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(description, style = MaterialTheme.typography.bodySmall, color = tone.content.copy(alpha = 0.8f))
                PlanduhTextLink(text = actionLabel, onClick = onActionClick)
            }
        },
    )
}
