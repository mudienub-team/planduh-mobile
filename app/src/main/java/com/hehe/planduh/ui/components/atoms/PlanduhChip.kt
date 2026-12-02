package com.hehe.planduh.ui.components.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.theme.PlanduhColors

/** Filter chip ("Semua", "Belum selesai", "Mingguan", ...). KomoUI has no chip, so this is ours. */
@Composable
fun PlanduhChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Centers the label so chips given equal width (Modifier.weight(1f)) look even, e.g. the day picker. */
    centered: Boolean = false,
) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = if (selected) PlanduhColors.Primary else PlanduhColors.Surface,
        contentColor = if (selected) PlanduhColors.TextInverse else PlanduhColors.TextSecondary,
        border = if (selected) null else BorderStroke(1.dp, PlanduhColors.Border),
    ) {
        Box(
            modifier = Modifier
                .then(if (centered) Modifier.fillMaxWidth() else Modifier)
                .padding(horizontal = if (centered) 4.dp else 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
            )
        }
    }
}
