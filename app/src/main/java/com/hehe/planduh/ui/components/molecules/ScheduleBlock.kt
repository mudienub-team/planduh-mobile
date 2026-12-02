package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.SubjectColor

/** One colored block in the weekly calendar. A red outline marks a schedule that clashes with another. */
@Composable
fun ScheduleBlock(
    label: String,
    color: SubjectColor,
    modifier: Modifier = Modifier,
    hasConflict: Boolean = false,
    onClick: () -> Unit = {},
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier
            .clip(shape)
            .background(color.solid)
            .then(if (hasConflict) Modifier.border(1.5.dp, PlanduhColors.Error, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = PlanduhColors.TextInverse,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
