package com.hehe.planduh.ui.components.organisms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.PlanduhChip
import com.hehe.planduh.ui.components.molecules.LabeledField
import com.hehe.planduh.ui.components.molecules.ReminderRow
import com.hehe.planduh.ui.theme.PlanduhColors

/** "Pengingat" card of the Add Schedule form: two switches, a frequency chip row and optional extra content. */
@Composable
fun ReminderCard(
    beforeStartEnabled: Boolean,
    beforeStartHint: String,
    onBeforeStartChange: (Boolean) -> Unit,
    atEndEnabled: Boolean,
    onAtEndChange: (Boolean) -> Unit,
    frequencies: List<String>,
    selectedFrequency: Int,
    onFrequencySelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** False when notifications are off: the two alarm switches are replaced by a short note. */
    alarmsAvailable: Boolean = true,
    /** Extra controls under the frequency chips, e.g. the from/until dates of "Rentang". */
    extraContent: @Composable () -> Unit = {},
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text("Pengingat", style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary)
            Text(
                "Nonaktif secara default",
                style = MaterialTheme.typography.bodySmall,
                color = PlanduhColors.TextSecondary,
            )
        }
        if (alarmsAvailable) {
            ReminderRow(
                title = "Sebelum pelajaran mulai",
                hint = beforeStartHint,
                checked = beforeStartEnabled,
                onCheckedChange = onBeforeStartChange,
            )
            HorizontalDivider(color = PlanduhColors.Border)
            ReminderRow(
                title = "Saat pelajaran berakhir",
                checked = atEndEnabled,
                onCheckedChange = onAtEndChange,
            )
        } else {
            Text(
                "Alarm tidak tersedia karena notifikasi nonaktif.",
                style = MaterialTheme.typography.bodySmall,
                color = PlanduhColors.TextSecondary,
            )
        }
        Spacer(Modifier.height(2.dp))
        LabeledField("Frekuensi") {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                frequencies.forEachIndexed { index, label ->
                    PlanduhChip(label, selected = index == selectedFrequency, onClick = { onFrequencySelect(index) })
                }
            }
        }
        extraContent()
    }
}
