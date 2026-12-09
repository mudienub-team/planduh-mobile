package com.hehe.planduh.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hehe.planduh.domain.logic.SEMESTER_OPTIONS
import com.hehe.planduh.domain.logic.academicYearOf
import com.hehe.planduh.domain.logic.currentAcademicStartYear
import com.hehe.planduh.domain.logic.currentSemester
import com.hehe.planduh.domain.logic.isValidStartYear
import com.hehe.planduh.domain.logic.periodName
import com.hehe.planduh.domain.model.ReminderOffset
import com.hehe.planduh.domain.model.ReminderUnit
import com.hehe.planduh.ui.components.atoms.PlanduhChip
import com.hehe.planduh.ui.components.molecules.ConfirmDeleteDialog
import com.hehe.planduh.ui.components.molecules.ReminderRow
import com.hehe.planduh.ui.format.label
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.util.deviceNow
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.Input

private const val MAX_REMINDER_AMOUNT = 999

/** "Buat baru": semester + the year the school year starts, and whether to switch to it right away. */
@Composable
fun CreatePeriodDialog(
    existingNames: Set<String>,
    onConfirm: (startYear: Int?, semester: String, makeActive: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val now = remember { deviceNow() }
    var yearText by rememberSaveable { mutableStateOf(currentAcademicStartYear(now.year, now.monthValue).toString()) }
    var semester by rememberSaveable { mutableStateOf(currentSemester(now.monthValue)) }
    var makeActive by rememberSaveable { mutableStateOf(true) }

    val year = yearText.toIntOrNull()
    val yearValid = isValidStartYear(year)
    val name = if (yearValid) periodName(semester, academicYearOf(year!!)) else null
    val duplicate = name != null && name in existingNames

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlanduhColors.Surface,
        title = { Text("Buat periode baru", style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FieldLabel("Semester")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SEMESTER_OPTIONS.forEach { option ->
                        PlanduhChip(label = option, selected = option == semester, onClick = { semester = option })
                    }
                }
                FieldLabel("Tahun ajaran mulai")
                // KomoUI's Input is always full width, so a fixed-width Box keeps it compact.
                Box(Modifier.width(120.dp)) {
                    Input(
                        value = yearText,
                        onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                        isError = yearText.isNotEmpty() && !yearValid || duplicate,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                Text(
                    text = when {
                        duplicate -> "Periode ini sudah ada"
                        name != null -> name
                        else -> "Isi tahun antara 2000 dan 2100"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (duplicate || name == null) PlanduhColors.Error else PlanduhColors.TextSecondary,
                )
                ReminderRow(title = "Jadikan periode aktif", checked = makeActive, onCheckedChange = { makeActive = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(year, semester, makeActive) },
                enabled = yearValid && !duplicate,
            ) { Text("Simpan") }
        },
        dismissButton = {
            Button(onClick = onDismiss, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) { Text("Batal") }
        },
    )
}

/** Tap on a period card: make it active, or delete it (not allowed for the active one). */
@Composable
fun PeriodActionsDialog(
    period: PeriodUi,
    onActivate: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlanduhColors.Surface,
        title = { Text(period.name, style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary) },
        text = {
            Column {
                Text(period.summary, style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
                if (period.isActive) {
                    Text(
                        "Ini periode aktif. Aktifkan periode lain dulu kalau ingin menghapusnya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlanduhColors.TextSecondary,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                } else {
                    ActionRow("Jadikan periode aktif", PlanduhColors.Primary, onActivate)
                    ActionRow("Hapus periode", PlanduhColors.Error, onDelete)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            Button(onClick = onDismiss, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) { Text("Tutup") }
        },
    )
}

/** Which period dialog is open. Shared by Profil and "Semua Periode" so both behave the same. */
@Stable
class PeriodDialogState(showCreate: Boolean = false, actionsPeriodId: Int? = null, deletingPeriodId: Int? = null) {
    var showCreate by mutableStateOf(showCreate)
    var actionsPeriodId by mutableStateOf(actionsPeriodId)
    var deletingPeriodId by mutableStateOf(deletingPeriodId)

    companion object {
        val Saver = listSaver<PeriodDialogState, Any?>(
            save = { listOf(it.showCreate, it.actionsPeriodId, it.deletingPeriodId) },
            restore = { PeriodDialogState(it[0] as Boolean, it[1] as Int?, it[2] as Int?) },
        )
    }
}

@Composable
fun rememberPeriodDialogState(): PeriodDialogState =
    rememberSaveable(saver = PeriodDialogState.Saver) { PeriodDialogState() }

/** Create, "tap a card" actions and delete confirmation for study periods. */
@Composable
fun PeriodDialogs(
    state: PeriodDialogState,
    periods: List<PeriodUi>,
    onCreate: (startYear: Int?, semester: String, makeActive: Boolean) -> Unit,
    onActivate: (periodId: Int) -> Unit,
    onDelete: (periodId: Int) -> Unit,
) {
    if (state.showCreate) {
        CreatePeriodDialog(
            existingNames = periods.map { it.name }.toSet(),
            onConfirm = { startYear, semester, makeActive ->
                onCreate(startYear, semester, makeActive)
                state.showCreate = false
            },
            onDismiss = { state.showCreate = false },
        )
    }

    state.actionsPeriodId?.let { id ->
        periods.firstOrNull { it.id == id }?.let { period ->
            PeriodActionsDialog(
                period = period,
                onActivate = {
                    onActivate(id)
                    state.actionsPeriodId = null
                },
                onDelete = {
                    state.deletingPeriodId = id
                    state.actionsPeriodId = null
                },
                onDismiss = { state.actionsPeriodId = null },
            )
        }
    }

    state.deletingPeriodId?.let { id ->
        periods.firstOrNull { it.id == id }?.let { period ->
            ConfirmDeleteDialog(
                title = "Hapus periode?",
                message = "${period.name} beserta mapel, jadwal, dan tugasnya akan dihapus. Ini tidak bisa dibatalkan.",
                onConfirm = {
                    onDelete(id)
                    state.deletingPeriodId = null
                },
                onDismiss = { state.deletingPeriodId = null },
            )
        }
    }
}

/** "Pengingat & Alarm": default offsets that new tasks start with. */
@Composable
fun ReminderDefaultsDialog(
    deadline: ReminderOffset,
    plan: ReminderOffset,
    onSave: (deadline: ReminderOffset, plan: ReminderOffset) -> Unit,
    onDismiss: () -> Unit,
) {
    var deadlineAmount by rememberSaveable { mutableStateOf(deadline.amount.toString()) }
    var deadlineUnit by rememberSaveable { mutableStateOf(deadline.unit) }
    var planAmount by rememberSaveable { mutableStateOf(plan.amount.toString()) }
    var planUnit by rememberSaveable { mutableStateOf(plan.unit) }

    val deadlineValue = deadlineAmount.toIntOrNull()?.takeIf { it in 1..MAX_REMINDER_AMOUNT }
    val planValue = planAmount.toIntOrNull()?.takeIf { it in 1..MAX_REMINDER_AMOUNT }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlanduhColors.Surface,
        title = { Text("Pengingat & Alarm", style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "Nilai awal saat menambah tugas baru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PlanduhColors.TextSecondary,
                )
                OffsetEditor(
                    label = "Pengingat deadline",
                    amount = deadlineAmount,
                    onAmountChange = { deadlineAmount = it },
                    unit = deadlineUnit,
                    onUnitChange = { deadlineUnit = it },
                    isError = deadlineValue == null,
                )
                OffsetEditor(
                    label = "Pengingat rencana",
                    amount = planAmount,
                    onAmountChange = { planAmount = it },
                    unit = planUnit,
                    onUnitChange = { planUnit = it },
                    isError = planValue == null,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(ReminderOffset(deadlineValue!!, deadlineUnit), ReminderOffset(planValue!!, planUnit)) },
                enabled = deadlineValue != null && planValue != null,
            ) { Text("Simpan") }
        },
        dismissButton = {
            Button(onClick = onDismiss, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) { Text("Batal") }
        },
    )
}

/** "Backup & Pemulihan": save everything to one file, or restore from such a file. */
@Composable
fun BackupDialog(
    onExport: () -> Unit,
    onRestore: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlanduhColors.Surface,
        title = { Text("Backup & Pemulihan", style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary) },
        text = {
            Text(
                "Simpan periode, mapel, jadwal, tugas, dan catatan ke satu file, atau pulihkan dari file backup. " +
                    "Pengaturan aplikasi tidak ikut dicadangkan.",
                style = MaterialTheme.typography.bodyMedium,
                color = PlanduhColors.TextSecondary,
            )
        },
        confirmButton = { TextButton(onClick = onExport) { Text("Simpan backup") } },
        dismissButton = { TextButton(onClick = onRestore) { Text("Pulihkan dari file") } },
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = PlanduhColors.TextSecondary)
}

@Composable
private fun ActionRow(text: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(top = 16.dp),
    )
}

/** "[ 30 ] Menit | Jam | Hari" under a label. */
@Composable
private fun OffsetEditor(
    label: String,
    amount: String,
    onAmountChange: (String) -> Unit,
    unit: ReminderUnit,
    onUnitChange: (ReminderUnit) -> Unit,
    isError: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel(label)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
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
