package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.ui.components.atoms.PlanduhChip
import com.hehe.planduh.ui.format.label
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Input

/** A label with "[ 30 ] Menit | Jam | Hari" under it. The amount is kept as text so it can be empty while typing. */
@Composable
fun ReminderOffsetField(
    label: String,
    amount: String,
    onAmountChange: (String) -> Unit,
    unit: ReminderUnit,
    onUnitChange: (ReminderUnit) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = PlanduhColors.TextPrimary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            // KomoUI's Input is always full width, so a fixed-width Box keeps it compact.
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
                PlanduhChip(label = option.label(), selected = option == unit, onClick = { onUnitChange(option) })
            }
        }
    }
}
