package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hehe.planduh.ui.format.toMediumDateText
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.Input
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Read-only KomoUI Input that opens a Material 3 date picker when tapped (KomoUI has no date picker).
 * Same look as [PlanduhTimeField].
 *
 * @param pickerDefault date the picker starts on while [date] is still empty.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanduhDateField(
    label: String,
    date: LocalDate?,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih tanggal",
    pickerDefault: LocalDate = LocalDate.now(),
    isError: Boolean = false,
) {
    var showPicker by remember { mutableStateOf(false) }

    LabeledField(label, modifier) {
        Box {
            Input(
                value = date?.toMediumDateText().orEmpty(),
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                placeholder = placeholder,
                readOnly = true,
                isError = isError,
                singleLine = true,
            )
            // Catches the tap, so the whole field opens the picker (a read-only Input would just take focus).
            Box(Modifier
                .matchParentSize()
                .clickable { showPicker = true })
        }
    }

    if (showPicker) {
        // The Material date picker works in UTC midnight milliseconds.
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (date ?: pickerDefault).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onDateChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showPicker = false
                    },
                    size = ButtonSize.Sm,
                ) { Text("OK") }
            },
            dismissButton = {
                Button(
                    onClick = { showPicker = false },
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.Sm,
                ) { Text("Batal") }
            },
            colors = DatePickerDefaults.colors(containerColor = PlanduhColors.Surface),
        ) {
            DatePicker(state = state)
        }
    }
}
