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
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.PlanduhTextLink
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Badge

/**
 * Study period card. The active period is filled with the primary color and has an "Aktif" pill;
 * an archived one is a white card with a "Buka" action.
 */
@Composable
fun PeriodCard(
    name: String,
    summary: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onOpenClick: () -> Unit = {},
) {
    val shape = RoundedCornerShape(16.dp)
    val titleColor = if (isActive) PlanduhColors.TextInverse else PlanduhColors.TextPrimary
    val summaryColor = if (isActive) PlanduhColors.TextInverse.copy(alpha = 0.8f) else PlanduhColors.TextSecondary

    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isActive) PlanduhColors.Primary else PlanduhColors.Surface)
            .then(if (isActive) Modifier else Modifier.border(BorderStroke(1.dp, PlanduhColors.Border), shape))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = MaterialTheme.typography.titleSmall, color = titleColor)
            Text(summary, style = MaterialTheme.typography.bodySmall, color = summaryColor)
        }
        if (isActive) {
            Badge(backgroundColor = PlanduhColors.Surface) {
                Text("Aktif", color = PlanduhColors.Primary)
            }
        } else {
            PlanduhTextLink("Buka", onOpenClick)
        }
    }
}
