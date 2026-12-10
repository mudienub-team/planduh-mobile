package com.hehe.planduh.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.reminder.notification.NotificationStatus
import com.hehe.planduh.domain.settings.model.MAX_REMINDER_AMOUNT
import com.hehe.planduh.domain.settings.model.MIN_REMINDER_AMOUNT
import com.hehe.planduh.domain.settings.model.RING_OPTIONS_MINUTES
import com.hehe.planduh.domain.settings.model.SNOOZE_OPTIONS_MINUTES
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.molecules.ChoiceChipField
import com.hehe.planduh.ui.components.molecules.ReminderOffsetField
import com.hehe.planduh.ui.components.molecules.ReminderRow
import com.hehe.planduh.ui.components.molecules.SettingsValueRow
import com.hehe.planduh.ui.components.organisms.PlanduhTopBar
import com.hehe.planduh.ui.components.organisms.SettingsPanel
import com.hehe.planduh.ui.format.displayName
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.notifications.NotificationStatusBanner
import com.hehe.planduh.ui.notifications.rememberNotificationStatus
import com.hehe.planduh.ui.theme.PlanduhTheme

/** Connects "Pengaturan" to its ViewModel and the system sound picker. The screen itself is stateless. */
@Composable
fun SettingsRoute(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current
    val notificationStatus = rememberNotificationStatus()

    val pickTaskSound =
        rememberAlarmSoundPicker { viewModel.setAlarmSound(ReminderSource.TASK, it) }
    val pickScheduleSound =
        rememberAlarmSoundPicker { viewModel.setAlarmSound(ReminderSource.SCHEDULE, it) }

    SettingsScreen(
        state = state,
        notificationStatus = notificationStatus,
        onBack = { nav?.navBack() },
        onTaskSoundClick = { pickTaskSound(state.taskAlarmSound, "Suara alarm tugas") },
        onScheduleSoundClick = {
            pickScheduleSound(
                state.scheduleAlarmSound,
                "Suara alarm jadwal"
            )
        },
        onVibrationChange = viewModel::setAlarmVibrationEnabled,
        onRingMinutesChange = viewModel::setAlarmRingMinutes,
        onSnoozeMinutesChange = viewModel::setSnoozeMinutes,
        onDefaultRemindersChange = viewModel::setDefaultReminders,
        modifier = modifier,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    notificationStatus: NotificationStatus,
    onBack: () -> Unit,
    onTaskSoundClick: () -> Unit,
    onScheduleSoundClick: () -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onRingMinutesChange: (Int) -> Unit,
    onSnoozeMinutesChange: (Int) -> Unit,
    onDefaultRemindersChange: (deadline: ReminderOffset, plan: ReminderOffset) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The amount fields keep their own text, so a half-typed or empty value is not overwritten by the saved one.
    // A value is saved as soon as both fields hold a valid number.
    var deadlineAmount by rememberSaveable { mutableStateOf(state.defaultDeadlineReminder.amount.toString()) }
    var deadlineUnit by rememberSaveable { mutableStateOf(state.defaultDeadlineReminder.unit) }
    var planAmount by rememberSaveable { mutableStateOf(state.defaultPlanReminder.amount.toString()) }
    var planUnit by rememberSaveable { mutableStateOf(state.defaultPlanReminder.unit) }

    val deadlineValue =
        deadlineAmount.toIntOrNull()?.takeIf { it in MIN_REMINDER_AMOUNT..MAX_REMINDER_AMOUNT }
    val planValue =
        planAmount.toIntOrNull()?.takeIf { it in MIN_REMINDER_AMOUNT..MAX_REMINDER_AMOUNT }

    LaunchedEffect(deadlineValue, deadlineUnit, planValue, planUnit) {
        if (deadlineValue == null || planValue == null) return@LaunchedEffect
        val deadline = ReminderOffset(deadlineValue, deadlineUnit)
        val plan = ReminderOffset(planValue, planUnit)
        if (deadline != state.defaultDeadlineReminder || plan != state.defaultPlanReminder) {
            onDefaultRemindersChange(deadline, plan)
        }
    }

    Column(modifier.fillMaxSize()) {
        PlanduhTopBar(title = "Pengaturan", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            NotificationStatusBanner(notificationStatus)

            // Alarms need notifications. Without them these settings would do nothing, so they are not shown.
            if (notificationStatus.alarmsAvailable) {
                SettingsPanel(
                    title = "Suara Alarm",
                    description = "Alarm tugas dan alarm jadwal bisa punya suara yang berbeda.",
                ) {
                    SettingsValueRow(
                        title = "Alarm tugas",
                        value = state.taskAlarmSound.displayName(),
                        onClick = onTaskSoundClick,
                    )
                    SettingsValueRow(
                        title = "Alarm jadwal",
                        value = state.scheduleAlarmSound.displayName(),
                        onClick = onScheduleSoundClick,
                    )
                    ReminderRow(
                        title = "Getar",
                        hint = "Getar saat alarm berbunyi",
                        checked = state.alarmVibrationEnabled,
                        onCheckedChange = onVibrationChange,
                    )
                }

                SettingsPanel(title = "Perilaku Alarm") {
                    ChoiceChipField(
                        label = "Lama berbunyi",
                        options = RING_OPTIONS_MINUTES,
                        selected = state.alarmRingMinutes,
                        optionLabel = { "$it menit" },
                        onSelect = onRingMinutesChange,
                        hint = "Setelah itu alarm berubah jadi notifikasi biasa.",
                    )
                    ChoiceChipField(
                        label = "Durasi tunda",
                        options = SNOOZE_OPTIONS_MINUTES,
                        selected = state.snoozeMinutes,
                        optionLabel = { "$it menit" },
                        onSelect = onSnoozeMinutesChange,
                    )
                }

                SettingsPanel(
                    title = "Pengingat Tugas Baru",
                    description = "Nilai awal saat menambah tugas baru.",
                ) {
                    ReminderOffsetField(
                        label = "Pengingat deadline",
                        amount = deadlineAmount,
                        onAmountChange = { deadlineAmount = it },
                        unit = deadlineUnit,
                        onUnitChange = { deadlineUnit = it },
                        isError = deadlineValue == null,
                    )
                    ReminderOffsetField(
                        label = "Pengingat rencana",
                        amount = planAmount,
                        onAmountChange = { planAmount = it },
                        unit = planUnit,
                        onUnitChange = { planUnit = it },
                        isError = planValue == null,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 900)
@Composable
private fun SettingsScreenPreview() {
    PlanduhTheme {
        SettingsScreen(
            state = SettingsUiState(),
            notificationStatus = NotificationStatus.Enabled,
            onBack = {},
            onTaskSoundClick = {},
            onScheduleSoundClick = {},
            onVibrationChange = {},
            onRingMinutesChange = {},
            onSnoozeMinutesChange = {},
            onDefaultRemindersChange = { _, _ -> },
        )
    }
}
