package com.hehe.planduh.ui.screens.tasks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.atoms.PlanduhChip
import com.hehe.planduh.ui.components.atoms.PlanduhFab
import com.hehe.planduh.ui.components.molecules.EmptyState
import com.hehe.planduh.ui.components.molecules.TaskCard
import com.hehe.planduh.ui.components.molecules.TaskStatCard
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.PlanduhRoutes
import com.hehe.planduh.ui.navigation.navTo
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton

/** Connects the ViewModel to the screen. The screen itself (TasksScreen) is stateless. */
@Composable
fun TasksRoute(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current
    TasksScreen(
        state = state,
        onFilterSelect = viewModel::selectFilter,
        onToggleDone = viewModel::toggleDone,
        onAddClick = { nav?.navTo(PlanduhRoutes.AddTask) },
        // Tapping a card opens the edit form (it has Simpan Perubahan and Hapus Tugas).
        onTaskClick = { id -> nav?.navTo(PlanduhRoutes.editTask(id)) },
        onSearchClick = {
            // TODO(feature): search tasks by title / subject (search field + a query in TaskDao). Not part of this step.
        },
        modifier = modifier,
    )
}

@Composable
fun TasksScreen(
    state: TasksUiState,
    onFilterSelect: (TaskFilter) -> Unit,
    onToggleDone: (taskId: Int) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTaskClick: (taskId: Int) -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    Box(modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp, // bottom keeps the last card clear of the FAB
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tugas", style = MaterialTheme.typography.headlineMedium, color = PlanduhColors.TextPrimary)
                    IconButton(
                        onClick = onSearchClick,
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.IconSm,
                        shape = CircleShape,
                    ) { Icon(Icons.Outlined.Search, contentDescription = "Cari tugas") }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TaskStatCard(state.activeCount, "Aktif", PlanduhColors.Primary, Modifier.weight(1f))
                    TaskStatCard(state.todayCount, "Hari ini", PlanduhColors.Warning, Modifier.weight(1f))
                    TaskStatCard(state.doneCount, "Selesai", PlanduhColors.Success, Modifier.weight(1f))
                }
            }

            item {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TaskFilter.entries.forEach { filter ->
                        PlanduhChip(
                            label = filter.label,
                            selected = filter == state.filter,
                            onClick = { onFilterSelect(filter) },
                        )
                    }
                }
            }

            if (state.visibleTasks.isEmpty()) {
                item {
                    if (state.filter == TaskFilter.entries.first()) {
                        EmptyState(
                            icon = Icons.Outlined.TaskAlt,
                            title = "Belum ada tugas",
                            message = "Catat tugas kuliahmu supaya tidak ada deadline yang terlewat.",
                            actionLabel = "Tambah tugas",
                            onActionClick = onAddClick,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    } else {
                        EmptyState(
                            icon = Icons.Outlined.FilterList,
                            title = "Tidak ada tugas di \"${state.filter.label}\"",
                            message = "Coba pilih filter lain untuk melihat tugas lainnya.",
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            } else {
                items(state.visibleTasks, key = { it.id }) { task ->
                    TaskCard(
                        title = task.title,
                        subjectName = task.subjectName,
                        subjectColor = task.color,
                        deadlineText = task.deadlineText,
                        planText = task.planText,
                        isDone = task.isDone,
                        hasReminder = task.hasReminder,
                        onToggleDone = { onToggleDone(task.id) },
                        onClick = { onTaskClick(task.id) },
                    )
                }
            }
        }

        PlanduhFab(
            icon = Icons.Outlined.Add,
            contentDescription = "Tambah tugas",
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 800)
@Composable
private fun TasksScreenPreview() {
    PlanduhTheme {
        TasksScreen(
            state = TasksUiState(TasksPlaceholder.tasks),
            onFilterSelect = {},
            onToggleDone = {},
            onAddClick = {},
        )
    }
}
