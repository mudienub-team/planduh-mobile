package com.hehe.planduh.ui.components.organisms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.ui.components.atoms.PlanduhChip
import com.hehe.planduh.ui.components.molecules.ReminderRow
import com.hehe.planduh.ui.format.label
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Input

/**
 * Reminder card with one switch. When on, shows "[ N ] Menit | Jam | Hari" and a hint line.
 * Used by "Pengingat deadline" and "Pengingat rencana" in the Tambah Tugas form.
 */
@Composable
fun ReminderOffsetCard(
    title: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    unit: ReminderUnit,
    onUnitChange: (ReminderUnit) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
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
        ReminderRow(title = title, checked = enabled, onCheckedChange = onEnabledChange)
        if (enabled) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // KomoUI's Input applies fillMaxWidth() before the caller's modifier, so width() on the Input
                // itself is ignored and it would push the chips off screen. A fixed-width Box limits it.
                Box(Modifier.width(72.dp)) {
                    Input(
                        value = amount,
                        onValueChange = { onAmountChange(it.filter(Char::isDigit).take(3)) },
                        isError = isError,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                ReminderUnit.entries.forEach { option ->
                    PlanduhChip(
                        label = option.label(),
                        selected = option == unit,
                        onClick = { onUnitChange(option) },
                    )
                }
            }
            Text(hint, style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
        }
    }
}
