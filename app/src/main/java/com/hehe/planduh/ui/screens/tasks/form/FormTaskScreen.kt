package com.hehe.planduh.ui.screens.tasks.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.data.dummy.DummyData
import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.domain.reminder.notification.NotificationStatus
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.molecules.ConfirmDeleteDialog
import com.hehe.planduh.ui.components.molecules.LabeledField
import com.hehe.planduh.ui.components.molecules.PlanduhDateField
import com.hehe.planduh.ui.components.molecules.PlanduhField
import com.hehe.planduh.ui.components.molecules.PlanduhTimeField
import com.hehe.planduh.ui.components.organisms.PlanduhTopBar
import com.hehe.planduh.ui.components.organisms.ReminderOffsetCard
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.notifications.NotificationStatusBanner
import com.hehe.planduh.ui.notifications.rememberNotificationStatus
import com.hehe.planduh.ui.screens.schedule.form.SubjectOption
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.Input
import com.komoui.components.Select
import java.time.LocalDate
import java.time.LocalTime

/** Everything the form can do, so the screen takes one parameter instead of a dozen lambdas. */
class FormTaskActions(
    val onBack: () -> Unit = {},
    val onTitleChange: (String) -> Unit = {},
    val onSubjectSelect: (Int) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onDeadlineDateChange: (LocalDate) -> Unit = {},
    val onDeadlineTimeChange: (LocalTime?) -> Unit = {},
    val onDeadlineReminderEnabledChange: (Boolean) -> Unit = {},
    val onDeadlineReminderAmountChange: (String) -> Unit = {},
    val onDeadlineReminderUnitChange: (ReminderUnit) -> Unit = {},
    val onPlanDateChange: (LocalDate) -> Unit = {},
    val onPlanTimeChange: (LocalTime?) -> Unit = {},
    val onPlanReminderEnabledChange: (Boolean) -> Unit = {},
    val onPlanReminderAmountChange: (String) -> Unit = {},
    val onPlanReminderUnitChange: (ReminderUnit) -> Unit = {},
    val onSave: () -> Unit = {},
    val onDelete: () -> Unit = {},
)

/** Connects the ViewModel to the screen. The screen itself (FormTaskScreen) is stateless. */
@Composable
fun FormTaskRoute(
    modifier: Modifier = Modifier,
    viewModel: FormTaskViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current
    // Edit mode only: the task was deleted while this screen was open, so there is nothing left to edit.
    LaunchedEffect(state.notFound) { if (state.notFound) nav?.navBack() }
    val actions = FormTaskActions(
        onBack = { nav?.navBack() },
        onTitleChange = viewModel::setTitle,
        onSubjectSelect = viewModel::selectSubject,
        onDescriptionChange = viewModel::setDescription,
        onDeadlineDateChange = viewModel::setDeadlineDate,
        onDeadlineTimeChange = viewModel::setDeadlineTime,
        onDeadlineReminderEnabledChange = viewModel::setDeadlineReminderEnabled,
        onDeadlineReminderAmountChange = viewModel::setDeadlineReminderAmount,
        onDeadlineReminderUnitChange = viewModel::setDeadlineReminderUnit,
        onPlanDateChange = viewModel::setPlanDate,
        onPlanTimeChange = viewModel::setPlanTime,
        onPlanReminderEnabledChange = viewModel::setPlanReminderEnabled,
        onPlanReminderAmountChange = viewModel::setPlanReminderAmount,
        onPlanReminderUnitChange = viewModel::setPlanReminderUnit,
        onSave = { viewModel.save { nav?.navBack() } },
        onDelete = { viewModel.delete { nav?.navBack() } },
    )
    FormTaskScreen(state, actions, modifier, notificationStatus = rememberNotificationStatus())
}

@Composable
fun FormTaskScreen(
    state: FormTaskUiState,
    actions: FormTaskActions,
    modifier: Modifier = Modifier,
    notificationStatus: NotificationStatus = NotificationStatus.Enabled,
) {
    var confirmingDelete by remember { mutableStateOf(false) }

    Column(
        modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        PlanduhTopBar(
            if (state.isEditing) "Edit Tugas" else "Tambah Tugas",
            Modifier.padding(horizontal = 16.dp),
            onBack = actions.onBack
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Alarms need notifications, so the two reminder cards below are hidden while they are off.
            if (!notificationStatus.alarmsAvailable) NotificationStatusBanner(notificationStatus)

            PlanduhField(
                label = "Judul tugas",
                value = state.title,
                onValueChange = actions.onTitleChange,
                placeholder = "Mis. Latihan Soal Bab 4",
            )

            LabeledField("Mata pelajaran") {
                Select(
                    options = state.subjects,
                    selectedOption = state.subjects.firstOrNull { it.id == state.subjectId },
                    onOptionSelected = { actions.onSubjectSelect(it.id) },
                    label = { it.name },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Pilih mata pelajaran",
                )
            }

            LabeledField("Deskripsi (opsional)") {
                Input(
                    value = state.description,
                    onValueChange = actions.onDescriptionChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Mis. Kerjakan soal nomor 1–10 di buku latihan.",
                    minLines = 3,
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PlanduhDateField(
                    label = "Tanggal deadline",
                    date = state.deadlineDate,
                    onDateChange = actions.onDeadlineDateChange,
                    modifier = Modifier.weight(1f),
                )
                PlanduhTimeField(
                    label = "Jam",
                    time = state.deadlineTime,
                    onTimeChange = actions.onDeadlineTimeChange,
                    modifier = Modifier.weight(1f),
                    pickerDefault = LocalTime.of(23, 59),
                )
            }

            // The reminder only makes sense once the deadline has a date and a time.
            if (notificationStatus.alarmsAvailable && state.deadlineDate != null && state.deadlineTime != null) {
                ReminderOffsetCard(
                    title = "Pengingat deadline",
                    enabled = state.deadlineReminderEnabled,
                    onEnabledChange = actions.onDeadlineReminderEnabledChange,
                    amount = state.deadlineReminderAmount,
                    onAmountChange = actions.onDeadlineReminderAmountChange,
                    unit = state.deadlineReminderUnit,
                    onUnitChange = actions.onDeadlineReminderUnitChange,
                    hint = "Sebelum batas waktu pengumpulan.",
                    isError = state.deadlineReminderInvalid,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    PlanduhDateField(
                        label = "Rencana pengerjaan (opsional)",
                        date = state.planDate,
                        onDateChange = actions.onPlanDateChange,
                        modifier = Modifier.weight(1f),
                        pickerDefault = state.deadlineDate ?: LocalDate.now(),
                    )
                    PlanduhTimeField(
                        label = "Jam",
                        time = state.planTime,
                        onTimeChange = actions.onPlanTimeChange,
                        modifier = Modifier.weight(1f),
                        pickerDefault = LocalTime.of(16, 0),
                        clearable = true,
                    )
                }
                state.planError?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = PlanduhColors.Error
                    )
                }
            }

            // Same for the plan: the reminder appears once the plan has a date and a time.
            if (notificationStatus.alarmsAvailable && state.planDate != null && state.planTime != null) {
                ReminderOffsetCard(
                    title = "Pengingat rencana",
                    enabled = state.planReminderEnabled,
                    onEnabledChange = actions.onPlanReminderEnabledChange,
                    amount = state.planReminderAmount,
                    onAmountChange = actions.onPlanReminderAmountChange,
                    unit = state.planReminderUnit,
                    onUnitChange = actions.onPlanReminderUnitChange,
                    hint = "Sebelum rencana pengerjaan dimulai.",
                    isError = state.planReminderInvalid,
                )
            }
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = actions.onSave,
                modifier = Modifier.fillMaxWidth(),
                size = ButtonSize.Lg,
                enabled = state.canSave,
                fullWidth = true,
            ) { Text(if (state.isEditing) "Simpan Perubahan" else "Simpan Tugas") }
            if (state.isEditing) {
                Button(
                    onClick = { confirmingDelete = true },
                    modifier = Modifier.fillMaxWidth(),
                    variant = ButtonVariant.Destructive,
                    size = ButtonSize.Lg,
                    enabled = !state.isLoading,
                    fullWidth = true,
                ) { Text("Hapus Tugas") }
            }
        }
    }

    if (confirmingDelete) {
        ConfirmDeleteDialog(
            title = "Hapus tugas?",
            message = "Tugas ini akan dihapus. Tindakan ini tidak bisa dibatalkan.",
            onConfirm = {
                confirmingDelete = false
                actions.onDelete()
            },
            onDismiss = { confirmingDelete = false },
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 1000)
@Composable
private fun FormTaskScreenPreview() {
    PlanduhTheme {
        FormTaskScreen(
            state = FormTaskUiState(
                title = "Latihan Soal Bab 4",
                subjectId = 1,
                description = "Kerjakan soal nomor 1–10 di buku latihan.",
                deadlineDate = LocalDate.of(2026, 11, 20),
                deadlineTime = LocalTime.of(19, 0),
                deadlineReminderEnabled = true,
                planDate = LocalDate.of(2026, 11, 19),
                planTime = LocalTime.of(16, 0),
                planReminderEnabled = true,
                subjects = DummyData.subjects.map { SubjectOption(it.id, it.name) },
                canSave = true,
                isEditing = true,
            ),
            actions = FormTaskActions(),
        )
    }
}
