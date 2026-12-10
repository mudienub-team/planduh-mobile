package com.hehe.planduh.ui.screens.notes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.hehe.planduh.ui.components.molecules.NoteCard
import com.hehe.planduh.ui.components.molecules.PlanduhSearchField
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.PlanduhRoutes
import com.hehe.planduh.ui.navigation.navTo
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme

/** Connects the ViewModel to the screen. The screen itself (NotesScreen) is stateless. */
@Composable
fun NotesRoute(
    modifier: Modifier = Modifier,
    viewModel: NotesViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val nav = LocalNavController.current
    val state by viewModel.uiState.collectAsState()

    // The search text stays a local state so typing is never delayed by the ViewModel round trip;
    // the ViewModel gets a copy to filter the list.
    var query by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.setQuery(query) } // restore after a configuration change

    NotesScreen(
        state = state.copy(query = query),
        onQueryChange = {
            query = it
            viewModel.setQuery(it)
        },
        onFilterSelect = viewModel::selectFilter,
        onAddClick = { nav?.navTo(PlanduhRoutes.AddNote) },
        // The edit form has the delete action in its settings sheet.
        onNoteClick = { noteId -> nav?.navTo(PlanduhRoutes.editNote(noteId)) },
        modifier = modifier,
    )
}

@Composable
fun NotesScreen(
    state: NotesUiState,
    onQueryChange: (String) -> Unit,
    onFilterSelect: (NoteFilter) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    onNoteClick: (noteId: Int) -> Unit = {},
) {
    Box(modifier.fillMaxSize()) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp, // bottom keeps the last card clear of the FAB
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalItemSpacing = 12.dp,
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                Text("Catatan", style = MaterialTheme.typography.headlineMedium, color = PlanduhColors.TextPrimary)
            }

            item(span = StaggeredGridItemSpan.FullLine) {
                PlanduhSearchField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    placeholder = "Cari catatan...",
                )
            }

            item(span = StaggeredGridItemSpan.FullLine) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.filters.forEach { chip ->
                        PlanduhChip(
                            label = chip.label,
                            selected = chip.filter == state.selectedFilter,
                            onClick = { onFilterSelect(chip.filter) },
                        )
                    }
                }
            }

            if (state.notes.isEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    if (state.query.isBlank()) {
                        EmptyState(
                            title = "Belum ada catatan",
                            message = "Catat materi kuliah, ide, atau hal penting lainnya di sini.",
                            icon = Icons.Outlined.Edit,
                            actionLabel = "Buat catatan pertama",
                            onActionClick = onAddClick,
                            modifier = Modifier.padding(top = 16.dp),
                        )
                    } else {
                        EmptyState(
                            title = "Catatan tidak ditemukan",
                            message = "Tidak ada hasil untuk \"${state.query}\". Coba kata kunci lain.",
                            icon = Icons.Outlined.Search,
                            modifier = Modifier.padding(top = 16.dp),
                        )
                    }
                }
            } else {
                items(state.notes, key = { it.id }) { note ->
                    NoteCard(
                        title = note.title,
                        preview = note.preview,
                        subjectName = note.subjectName,
                        subjectColor = note.color,
                        footerText = note.footerText,
                        onClick = { onNoteClick(note.id) },
                    )
                }
            }
        }

        PlanduhFab(
            icon = Icons.Outlined.Add,
            contentDescription = "Tambah catatan",
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 800)
@Composable
private fun NotesScreenPreview() {
    PlanduhTheme {
        NotesScreen(
            state = NotesUiState(notes = NotesPlaceholder.notes, filters = NotesPlaceholder.filters),
            onQueryChange = {},
            onFilterSelect = {},
            onAddClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 400)
@Composable
private fun NotesScreenEmptyPreview() {
    PlanduhTheme {
        NotesScreen(
            state = NotesUiState(filters = NotesPlaceholder.filters),
            onQueryChange = {},
            onFilterSelect = {},
            onAddClick = {},
        )
    }
}
