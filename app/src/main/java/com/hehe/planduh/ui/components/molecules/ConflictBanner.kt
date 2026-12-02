package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.PlanduhIndicator
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.StatusTone
import com.komoui.components.Alert
import com.komoui.components.AlertStyle

/** Orange warning banner for clashing schedules, built on KomoUI Alert. */
@Composable
fun ConflictBanner(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    val tone = StatusTone.Warning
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
                container = PlanduhColors.Warning,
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
            Text(description, style = MaterialTheme.typography.bodySmall, color = tone.content.copy(alpha = 0.8f))
        },
    )
}
