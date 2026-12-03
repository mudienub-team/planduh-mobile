package com.hehe.planduh.ui.screens.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.data.dummy.DummyData
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.atoms.PlanduhFab
import com.hehe.planduh.ui.components.molecules.ConflictBanner
import com.hehe.planduh.ui.components.organisms.WeekCalendar
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.PlanduhRoutes
import com.hehe.planduh.ui.navigation.navTo
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton

/** Connects the ViewModel to the screen. The screen itself (ScheduleScreen) is stateless. */
@Composable
fun ScheduleRoute(
    modifier: Modifier = Modifier,
    viewModel: ScheduleViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current
    ScheduleScreen(
        state = state,
        onPreviousWeek = viewModel::previousWeek,
        onNextWeek = viewModel::nextWeek,
        onAddClick = { nav?.navTo(PlanduhRoutes.AddSchedule) },
        // Tapping a block goes straight to the edit form (it has Simpan Perubahan and Hapus Jadwal).
        onBlockClick = { id -> nav?.navTo(PlanduhRoutes.editSchedule(id)) },
        modifier = modifier,
    )
}

@Composable
fun ScheduleScreen(
    state: ScheduleUiState,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBlockClick: (scheduleId: Int) -> Unit = {},
) {
    Box(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "Jadwal Pelajaran",
                style = MaterialTheme.typography.headlineMedium,
                color = PlanduhColors.TextPrimary,
            )

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    state.weekRangeText,
                    style = MaterialTheme.typography.titleSmall,
                    color = PlanduhColors.TextPrimary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onPreviousWeek,
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.IconSm,
                        shape = CircleShape,
                    ) { Icon(Icons.Outlined.ChevronLeft, contentDescription = "Minggu sebelumnya") }
                    IconButton(
                        onClick = onNextWeek,
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.IconSm,
                        shape = CircleShape,
                    ) { Icon(Icons.Outlined.ChevronRight, contentDescription = "Minggu berikutnya") }
                }
            }

            state.conflict?.let { ConflictBanner(it.title, it.description) }

            WeekCalendar(
                days = state.days,
                blocks = state.blocks,
                startHour = state.startHour,
                endHour = state.endHour,
                onBlockClick = onBlockClick,
            )

            Spacer(Modifier.height(72.dp)) // keeps the last hour clear of the FAB
        }

        PlanduhFab(
            icon = Icons.Outlined.Add,
            contentDescription = "Tambah jadwal",
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 800)
@Composable
private fun ScheduleScreenPreview() {
    PlanduhTheme {
        ScheduleScreen(
            state = buildScheduleUiState(DummyData.now, 0, DummyData.subjects, DummyData.schedules),
            onPreviousWeek = {},
            onNextWeek = {},
            onAddClick = {},
        )
    }
}
