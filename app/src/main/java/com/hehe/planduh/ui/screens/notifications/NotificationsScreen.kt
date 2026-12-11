package com.hehe.planduh.ui.screens.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.molecules.EmptyState
import com.hehe.planduh.ui.components.molecules.NotificationItem
import com.hehe.planduh.ui.components.molecules.SectionHeader
import com.hehe.planduh.ui.components.organisms.PlanduhTopBar
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.PlanduhRoutes
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.navigation.navTo
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.hehe.planduh.ui.theme.StatusTone

/** Connects the ViewModel to the screen. The screen itself (NotificationsScreen) is stateless. */
@Composable
fun NotificationsRoute(
    modifier: Modifier = Modifier,
    viewModel: NotificationsViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current

    fun open(target: NotificationTarget) = nav?.navTo(
        when (target) {
            is NotificationTarget.Task -> PlanduhRoutes.editTask(target.id)
            is NotificationTarget.Schedule -> PlanduhRoutes.editSchedule(target.id)
        },
    )

    NotificationsScreen(
        state = state,
        onBack = { nav?.navBack() },
        onMarkAllRead = viewModel::markAllRead,
        onAttentionClick = { open(it.target) },
        onHistoryClick = { item ->
            if (!item.isRead) viewModel.markRead(item.id)
            item.target?.let(::open)
        },
        modifier = modifier,
    )
}

/** Bell screen: "Perlu Perhatian" (what needs action now) on top, "Riwayat Pengingat" (what already fired) below. */
@Composable
fun NotificationsScreen(
    state: NotificationsUiState,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onAttentionClick: (AttentionUi) -> Unit,
    onHistoryClick: (ReminderHistoryUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        PlanduhTopBar(title = "Notifikasi", onBack = onBack)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "attention-header") {
                SectionHeader(
                    title = if (state.attention.isEmpty()) "Perlu Perhatian" else "Perlu Perhatian (${state.attention.size})",
                )
            }
            if (state.attention.isEmpty()) {
                item(key = "attention-empty") {
                    Text(
                        "Semua aman, tidak ada tugas terlambat atau jadwal yang bentrok.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlanduhColors.TextSecondary,
                    )
                }
            } else {
                items(state.attention, key = { "attention:${it.key}" }) { item ->
                    NotificationItem(
                        icon = item.kind.icon(),
                        tone = item.kind.tone(),
                        title = item.title,
                        detail = item.detail,
                        onClick = { onAttentionClick(item) },
                    )
                }
            }

            item(key = "history-header") {
                SectionHeader(
                    title = "Riwayat Pengingat",
                    modifier = Modifier.padding(top = 10.dp),
                    actionLabel = if (state.unreadCount > 0) "Tandai baca semua" else null,
                    onActionClick = onMarkAllRead,
                )
            }
            if (state.history.isEmpty()) {
                item(key = "history-empty") {
                    EmptyState(
                        icon = Icons.Outlined.NotificationsNone,
                        title = "Belum ada pengingat",
                        message = "Pengingat tugas dan jadwal yang sudah berbunyi akan muncul di sini.",
                    )
                }
            } else {
                items(state.history, key = { "history:${it.id}" }) { item ->
                    NotificationItem(
                        icon = if (item.source == ReminderSource.TASK) Icons.Outlined.TaskAlt else Icons.Outlined.Schedule,
                        tone = if (item.source == ReminderSource.TASK) StatusTone.Primary else StatusTone.Info,
                        title = item.title,
                        detail = item.detail,
                        meta = item.timeText + if (item.isAlarm) " · Alarm" else "",
                        unread = !item.isRead,
                        onClick = if (item.target != null || !item.isRead) ({ onHistoryClick(item) }) else null,
                    )
                }
            }
        }
    }
}

private fun AttentionKind.icon() = when (this) {
    AttentionKind.Overdue -> Icons.Outlined.Warning
    AttentionKind.MissedPlan -> Icons.Outlined.Schedule
    AttentionKind.Clash -> Icons.Outlined.EventBusy
}

private fun AttentionKind.tone() = when (this) {
    AttentionKind.Overdue -> StatusTone.Error
    AttentionKind.MissedPlan, AttentionKind.Clash -> StatusTone.Warning
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 800)
@Composable
private fun NotificationsScreenPreview() {
    PlanduhTheme {
        NotificationsScreen(
            state = NotificationsUiState(
                attention = listOf(
                    AttentionUi(
                        "1",
                        AttentionKind.Overdue,
                        "Latihan Soal Bab 4",
                        "Lewat 2 hari · Matematika",
                        NotificationTarget.Task(1)
                    ),
                    AttentionUi(
                        "2",
                        AttentionKind.MissedPlan,
                        "Laporan Praktikum",
                        "Rencana pengerjaan Kam 16:00 terlewat · IPA",
                        NotificationTarget.Task(2)
                    ),
                    AttentionUi(
                        "3",
                        AttentionKind.Clash,
                        "Matematika bentrok dengan IPA",
                        "Rabu, 09:30–10:00",
                        NotificationTarget.Schedule(3)
                    ),
                ),
                history = listOf(
                    ReminderHistoryUi(
                        1,
                        "Deadline 5 menit lagi",
                        "Latihan Soal Bab 4 · Matematika",
                        "Hari ini 18:55",
                        ReminderSource.TASK,
                        false,
                        false,
                        NotificationTarget.Task(1)
                    ),
                    ReminderHistoryUi(
                        2,
                        "IPA mulai 10 menit lagi",
                        "07:00 · Lab",
                        "Kemarin 06:50",
                        ReminderSource.SCHEDULE,
                        true,
                        true,
                        NotificationTarget.Schedule(3)
                    ),
                ),
            ),
            onBack = {},
            onMarkAllRead = {},
            onAttentionClick = {},
            onHistoryClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 600)
@Composable
private fun NotificationsScreenEmptyPreview() {
    PlanduhTheme {
        NotificationsScreen(
            state = NotificationsUiState(),
            onBack = {},
            onMarkAllRead = {},
            onAttentionClick = {},
            onHistoryClick = {},
        )
    }
}