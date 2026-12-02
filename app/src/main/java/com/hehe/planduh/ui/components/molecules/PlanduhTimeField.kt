package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hehe.planduh.ui.format.toClockText
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.Input
import java.time.LocalTime

/**
 * Read-only KomoUI Input that opens a 24-hour time picker when tapped. KomoUI has no time picker,
 * so the dialog is Material 3's TimePicker.
 *
 * @param pickerDefault time the picker starts on while [time] is still empty.
 * @param clearable adds a "Kosongkan" button to the dialog (for optional fields such as end time).
 */
@Composable
fun PlanduhTimeField(
    label: String,
    time: LocalTime?,
    onTimeChange: (LocalTime?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "--:--",
    pickerDefault: LocalTime = LocalTime.of(7, 0),
    clearable: Boolean = false,
    isError: Boolean = false,
) {
    var showPicker by remember { mutableStateOf(false) }

    LabeledField(label, modifier) {
        Box {
            Input(
                value = time?.toClockText().orEmpty(),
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
        TimeSelectDialog(
            initial = time ?: pickerDefault,
            clearable = clearable && time != null,
            onDismiss = { showPicker = false },
            onConfirm = { onTimeChange(it); showPicker = false },
            onClear = { onTimeChange(null); showPicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeSelectDialog(
    initial: LocalTime,
    clearable: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
    onClear: () -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlanduhColors.Surface,
        text = { TimePicker(state = state) },
        confirmButton = {
            Button(
                onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) },
                size = ButtonSize.Sm
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            Row {
                if (clearable) {
                    Button(
                        onClick = onClear,
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.Sm
                    ) { Text("Kosongkan") }
                }
                Button(
                    onClick = onDismiss,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.Sm
                ) { Text("Batal") }
            }
        },
    )
}
