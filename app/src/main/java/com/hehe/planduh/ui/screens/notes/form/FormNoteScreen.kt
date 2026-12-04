package com.hehe.planduh.ui.screens.notes.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.data.dummy.DummyData
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.atoms.StatusBadge
import com.hehe.planduh.ui.components.atoms.SubjectBadge
import com.hehe.planduh.ui.components.molecules.ConfirmDeleteDialog
import com.hehe.planduh.ui.components.molecules.MarkdownText
import com.hehe.planduh.ui.components.organisms.NoteFormatToolbar
import com.hehe.planduh.ui.components.organisms.NoteSettingsContent
import com.hehe.planduh.ui.components.organisms.NoteSettingsSheet
import com.hehe.planduh.ui.format.toggleBulletList
import com.hehe.planduh.ui.format.toggleCode
import com.hehe.planduh.ui.format.toggleHeading
import com.hehe.planduh.ui.format.toggleInline
import com.hehe.planduh.ui.format.toggleQuote
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.screens.schedule.form.SubjectOption
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.hehe.planduh.ui.theme.StatusTone
import com.hehe.planduh.ui.theme.SubjectPalette
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton

/** Everything the editor can do, so the screen takes one parameter instead of a dozen lambdas. */
class FormNoteActions(
    val onBack: () -> Unit = {},
    val onTitleChange: (String) -> Unit = {},
    val onSubjectSelect: (Int) -> Unit = {},
    val onGeneralChange: (Boolean) -> Unit = {},
    val onContentChange: (String) -> Unit = {},
    val onSave: () -> Unit = {},
    val onDelete: () -> Unit = {},
)

/** Connects the ViewModel to the editor. The screen itself (FormNoteScreen) is stateless. */
@Composable
fun FormNoteRoute(
    modifier: Modifier = Modifier,
    viewModel: FormNoteViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current
    // Edit mode only: the note was deleted while this screen was open, so there is nothing left to edit.
    LaunchedEffect(state.notFound) { if (state.notFound) nav?.navBack() }

    // Both the back button and the system back gesture store pending changes first.
    val goBack = { viewModel.exit { nav?.navBack() } }
    BackHandler(onBack = goBack)

    val actions = FormNoteActions(
        onBack = goBack,
        onTitleChange = viewModel::setTitle,
        onSubjectSelect = viewModel::selectSubject,
        onGeneralChange = viewModel::setGeneral,
        onContentChange = viewModel::setContent,
        onSave = { viewModel.save { nav?.navBack() } },
        onDelete = { viewModel.delete { nav?.navBack() } },
    )
    FormNoteScreen(state, actions, modifier)
}

@Composable
fun FormNoteScreen(
    state: FormNoteUiState,
    actions: FormNoteActions,
    modifier: Modifier = Modifier,
    // A new note opens the settings sheet right away, so the user sets the title and subject first.
    startWithSettings: Boolean = !state.isEditing,
) {
    var showSettings by rememberSaveable { mutableStateOf(startWithSettings) }
    var confirmingDelete by remember { mutableStateOf(false) }
    var isPreview by remember { mutableStateOf(false) }

    // The editor needs the selection to place markdown markers, so it keeps a TextFieldValue.
    // The markdown text itself stays in the state (state.content).
    var textValue by remember { mutableStateOf(TextFieldValue(state.content)) }
    LaunchedEffect(state.isLoading) {
        // The note finished loading in edit mode. Only then is the text taken from the state: while the user
        // types, the state can lag one frame behind the field, and syncing then would drop characters.
        if (!state.isLoading && textValue.text != state.content) textValue = TextFieldValue(state.content)
    }
    fun format(transform: (TextFieldValue) -> TextFieldValue) {
        textValue = transform(textValue)
        actions.onContentChange(textValue.text)
    }

    Column(
        modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        EditorTopBar(
            canSave = state.canSave,
            onBack = actions.onBack,
            onSettings = { showSettings = true },
            onSave = actions.onSave,
        )

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val subjectName = state.subjects.firstOrNull { it.id == state.subjectId }?.name
            val openSettings = Modifier.clickable { showSettings = true }
            when {
                state.isGeneral -> SubjectBadge("Umum", SubjectPalette.Orange, openSettings)
                subjectName != null && state.subjectId != null ->
                    SubjectBadge(subjectName, SubjectPalette.forId(state.subjectId), openSettings)
                else -> StatusBadge("Pilih mata pelajaran", openSettings, StatusTone.Neutral)
            }
            Text(
                state.saveStatus.label,
                style = MaterialTheme.typography.labelMedium,
                color = PlanduhColors.TextSecondary,
            )
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Tapping the title opens the settings sheet, where it is edited.
            Text(
                state.title.ifBlank { "Tanpa judul" },
                modifier = Modifier.clickable { showSettings = true },
                style = MaterialTheme.typography.headlineSmall,
                color = if (state.title.isBlank()) PlanduhColors.TextMuted else PlanduhColors.TextPrimary,
            )

            if (isPreview) {
                if (state.content.isBlank()) {
                    Text("Belum ada isi", style = MaterialTheme.typography.bodyMedium, color = PlanduhColors.TextMuted)
                } else {
                    MarkdownText(state.content)
                }
            } else {
                BasicTextField(
                    value = textValue,
                    onValueChange = {
                        val textChanged = it.text != textValue.text
                        textValue = it
                        // Selection-only changes (moving the cursor) are not edits.
                        if (textChanged) actions.onContentChange(it.text)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = PlanduhColors.TextPrimary),
                    cursorBrush = SolidColor(PlanduhColors.Primary),
                    decorationBox = { inner ->
                        Box {
                            if (textValue.text.isEmpty()) {
                                Text(
                                    "Mulai menulis...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlanduhColors.TextMuted,
                                )
                            }
                            inner()
                        }
                    },
                )
            }
        }

        NoteFormatToolbar(
            isPreview = isPreview,
            onTogglePreview = { isPreview = !isPreview },
            onBold = { format { it.toggleInline("**") } },
            onItalic = { format { it.toggleInline("*") } },
            onHeading = { format { it.toggleHeading() } },
            onBulletList = { format { it.toggleBulletList() } },
            onCode = { format { it.toggleCode() } },
            onQuote = { format { it.toggleQuote() } },
        )
    }

    if (showSettings) {
        NoteSettingsSheet(
            title = state.title,
            onTitleChange = actions.onTitleChange,
            subjects = state.subjects,
            subjectId = state.subjectId,
            onSubjectSelect = actions.onSubjectSelect,
            isGeneral = state.isGeneral,
            onGeneralChange = actions.onGeneralChange,
            showDelete = state.isEditing,
            onDeleteClick = { confirmingDelete = true },
            onDismiss = { showSettings = false },
        )
    }

    if (confirmingDelete) {
        ConfirmDeleteDialog(
            title = "Hapus catatan?",
            message = "Catatan ini akan dihapus. Tindakan ini tidak bisa dibatalkan.",
            onConfirm = {
                confirmingDelete = false
                showSettings = false
                actions.onDelete()
            },
            onDismiss = { confirmingDelete = false },
        )
    }
}

/** Back on the left; settings and save (check) on the right. */
@Composable
private fun EditorTopBar(
    canSave: Boolean,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onSave: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, variant = ButtonVariant.Ghost) {
            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Kembali")
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onSettings, variant = ButtonVariant.Ghost) {
            Icon(Icons.Outlined.Tune, contentDescription = "Pengaturan catatan")
        }
        IconButton(onClick = { if (canSave) onSave() }, variant = ButtonVariant.Ghost) {
            Icon(
                Icons.Outlined.Check,
                contentDescription = "Simpan",
                tint = if (canSave) PlanduhColors.Primary else PlanduhColors.TextMuted,
            )
        }
    }
}

private val previewState = FormNoteUiState(
    title = "Normalisasi Database",
    subjectId = 1,
    content = "## Normalisasi Database\n\nNormalisasi merupakan proses pengorganisasian struktur database untuk " +
        "mengurangi **redundansi** data.\n\n- First Normal Form\n- Second Normal Form\n\n> Setiap kolom bernilai atomik.",
    subjects = DummyData.subjects.map { SubjectOption(it.id, it.name) },
    saveStatus = NoteSaveStatus.Saved,
    canSave = true,
    isEditing = true,
)

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 700)
@Composable
private fun FormNoteScreenPreview() {
    PlanduhTheme {
        FormNoteScreen(previewState, FormNoteActions(), startWithSettings = false)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun NoteSettingsAddPreview() {
    PlanduhTheme {
        NoteSettingsContent(
            title = "", onTitleChange = {},
            subjects = previewState.subjects, subjectId = null, onSubjectSelect = {},
            isGeneral = false, onGeneralChange = {},
            showDelete = false, onDeleteClick = {}, onDone = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun NoteSettingsEditPreview() {
    PlanduhTheme {
        NoteSettingsContent(
            title = "Normalisasi Database", onTitleChange = {},
            subjects = previewState.subjects, subjectId = 1, onSubjectSelect = {},
            isGeneral = false, onGeneralChange = {},
            showDelete = true, onDeleteClick = {}, onDone = {},
        )
    }
}
