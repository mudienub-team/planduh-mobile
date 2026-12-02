package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.hehe.planduh.ui.components.atoms.planduhSwitchColors
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Switch

/** Title (+ optional primary-colored hint) on the left, KomoUI Switch on the right. */
@Composable
fun ReminderRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = PlanduhColors.TextPrimary,
            )
            if (hint != null) {
                Text(hint, style = MaterialTheme.typography.bodySmall, color = PlanduhColors.Primary)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = planduhSwitchColors())
    }
}
