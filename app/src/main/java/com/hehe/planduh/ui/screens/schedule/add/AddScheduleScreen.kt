package com.hehe.planduh.ui.screens.schedule.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.data.dummy.DummyData
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.atoms.PlanduhChip
import com.hehe.planduh.ui.components.molecules.ConflictBanner
import com.hehe.planduh.ui.components.molecules.LabeledField
import com.hehe.planduh.ui.components.molecules.PlanduhDateField
import com.hehe.planduh.ui.components.molecules.PlanduhField
import com.hehe.planduh.ui.components.molecules.PlanduhTimeField
import com.hehe.planduh.ui.components.organisms.PlanduhTopBar
import com.hehe.planduh.ui.components.organisms.ReminderCard
import com.hehe.planduh.ui.format.shortName
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.screens.schedule.ConflictBannerUi
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.Select
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** Everything the form can do, so the screen takes one parameter instead of ten lambdas. */
class AddScheduleActions(
    val onBack: () -> Unit = {},
    val onSubjectSelect: (Int) -> Unit = {},
    val onStartAddSubject: () -> Unit = {},
    val onNewSubjectNameChange: (String) -> Unit = {},
    val onAddSubject: () -> Unit = {},
    val onDaySelect: (DayOfWeek) -> Unit = {},
    val onStartChange: (LocalTime?) -> Unit = {},
    val onEndChange: (LocalTime?) -> Unit = {},
    val onRoomChange: (String) -> Unit = {},
    val onReminderBeforeStartChange: (Boolean) -> Unit = {},
    val onReminderAtEndChange: (Boolean) -> Unit = {},
    val onFrequencySelect: (ReminderFrequency) -> Unit = {},
    val onRangeStartChange: (LocalDate) -> Unit = {},
    val onRangeEndChange: (LocalDate) -> Unit = {},
    val onSave: () -> Unit = {},
)

/** Connects the ViewModel to the screen. The screen itself (AddScheduleScreen) is stateless. */
@Composable
fun AddScheduleRoute(
    modifier: Modifier = Modifier,
    viewModel: AddScheduleViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current
    val actions = AddScheduleActions(
        onBack = { nav?.navBack() },
        onSubjectSelect = viewModel::selectSubject,
        onStartAddSubject = viewModel::startAddSubject,
        onNewSubjectNameChange = viewModel::setNewSubjectName,
        onAddSubject = viewModel::addSubject,
        onDaySelect = viewModel::selectDay,
        onStartChange = viewModel::setStart,
        onEndChange = viewModel::setEnd,
        onRoomChange = viewModel::setRoom,
        onReminderBeforeStartChange = viewModel::setReminderBeforeStart,
        onReminderAtEndChange = viewModel::setReminderAtEnd,
        onFrequencySelect = viewModel::selectFrequency,
        onRangeStartChange = viewModel::setRangeStart,
        onRangeEndChange = viewModel::setRangeEnd,
        onSave = { viewModel.save { nav?.navBack() } },
    )
    AddScheduleScreen(state, actions, modifier)
}

// The form offers Monday to Saturday.
private val FormDays = DayOfWeek.entries.take(6)

// First entry of the subject dropdown (the list is height-limited and scrolls); picking it reveals the name input.
private val NewSubjectOption = SubjectOption(NEW_SUBJECT_OPTION_ID, "+ Tambah mata pelajaran baru")

@Composable
fun AddScheduleScreen(
    state: AddScheduleUiState,
    actions: AddScheduleActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().imePadding()) {
        PlanduhTopBar("Tambah Jadwal", Modifier.padding(horizontal = 16.dp), onBack = actions.onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LabeledField("Mata pelajaran") {
                Select(
                    options = listOf(NewSubjectOption) + state.subjects, // first entry: the list scrolls after ~4 rows
                    selectedOption = if (state.addingSubject) {
                        NewSubjectOption
                    } else {
                        state.subjects.firstOrNull { it.id == state.subjectId }
                    },
                    onOptionSelected = {
                        if (it.id == NEW_SUBJECT_OPTION_ID) actions.onStartAddSubject() else actions.onSubjectSelect(it.id)
                    },
                    label = { it.name },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Pilih mata pelajaran",
                )
            }

            // Shown after "+ Tambah mata pelajaran baru" is picked. Same PlanduhField used by "Ruang / catatan".
            if (state.addingSubject) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlanduhField(
                        label = "Nama mata pelajaran baru",
                        value = state.newSubjectName,
                        onValueChange = actions.onNewSubjectNameChange,
                        placeholder = "Mis. Prakarya",
                    )
                    Button(
                        onClick = actions.onAddSubject,
                        modifier = Modifier.fillMaxWidth(),
                        size = ButtonSize.Sm,
                        enabled = state.canAddSubject,
                        fullWidth = true,
                    ) { Text("Tambah mata pelajaran") }
                }
            }

            LabeledField("Hari") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FormDays.forEach { day ->
                        PlanduhChip(
                            label = day.shortName(),
                            selected = day == state.day,
                            onClick = { actions.onDaySelect(day) },
                            modifier = Modifier.weight(1f),
                            centered = true,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PlanduhTimeField(
                        label = "Jam mulai",
                        time = state.start,
                        onTimeChange = actions.onStartChange,
                        modifier = Modifier.weight(1f),
                    )
                    PlanduhTimeField(
                        label = "Jam selesai (opsional)",
                        time = state.end,
                        onTimeChange = actions.onEndChange,
                        modifier = Modifier.weight(1f),
                        pickerDefault = (state.start ?: LocalTime.of(7, 0)).plusHours(1),
                        clearable = true,
                        isError = state.endBeforeStart,
                    )
                }
                if (state.endBeforeStart) {
                    Text(
                        "Jam selesai harus setelah jam mulai",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlanduhColors.Error,
                    )
                }
            }

            state.conflict?.let { ConflictBanner(it.title, it.description) }

            PlanduhField(
                label = "Ruang / catatan",
                value = state.room,
                onValueChange = actions.onRoomChange,
                placeholder = "Mis. Ruang 12",
            )

            ReminderCard(
                beforeStartEnabled = state.reminderBeforeStart,
                beforeStartHint = "10 menit sebelumnya",
                onBeforeStartChange = actions.onReminderBeforeStartChange,
                atEndEnabled = state.reminderAtEnd,
                onAtEndChange = actions.onReminderAtEndChange,
                frequencies = ReminderFrequency.entries.map { it.label },
                selectedFrequency = state.frequency.ordinal,
                onFrequencySelect = { actions.onFrequencySelect(ReminderFrequency.entries[it]) },
            ) {
                if (state.frequency == ReminderFrequency.Range) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PlanduhDateField(
                                label = "Dari tanggal",
                                date = state.rangeStart,
                                onDateChange = actions.onRangeStartChange,
                                modifier = Modifier.weight(1f),
                            )
                            PlanduhDateField(
                                label = "Sampai tanggal",
                                date = state.rangeEnd,
                                onDateChange = actions.onRangeEndChange,
                                modifier = Modifier.weight(1f),
                                pickerDefault = state.rangeStart ?: LocalDate.now(),
                                isError = state.rangeInvalid,
                            )
                        }
                        Text(
                            if (state.rangeInvalid) "Tanggal selesai tidak boleh sebelum tanggal mulai"
                            else "Jadwal hanya berlaku pada rentang tanggal ini",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.rangeInvalid) PlanduhColors.Error else PlanduhColors.TextSecondary,
                        )
                    }
                }
            }
        }

        Box(Modifier.padding(16.dp)) {
            Button(
                onClick = actions.onSave,
                modifier = Modifier.fillMaxWidth(),
                size = ButtonSize.Lg,
                enabled = state.canSave,
                fullWidth = true,
            ) {
                Text("Simpan Jadwal")
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 900)
@Composable
private fun AddScheduleScreenPreview() {
    PlanduhTheme {
        AddScheduleScreen(
            state = AddScheduleUiState(
                subjects = DummyData.subjects.map { SubjectOption(it.id, it.name) },
                subjectId = 1,
                day = DayOfWeek.THURSDAY,
                start = LocalTime.of(9, 30),
                end = LocalTime.of(11, 0),
                room = "Ruang 12",
                reminderBeforeStart = true,
                reminderAtEnd = false,
                frequency = ReminderFrequency.Weekly,
                conflict = ConflictBannerUi("1 jadwal bentrok pada hari Kamis", "MTK dan MTK berimpitan 09:30–11:00"),
                endBeforeStart = false,
                canSave = true,
            ),
            actions = AddScheduleActions(),
        )
    }
}
