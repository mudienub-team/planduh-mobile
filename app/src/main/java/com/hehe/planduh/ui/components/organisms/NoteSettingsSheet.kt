package com.hehe.planduh.ui.components.organisms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.StatusBadge
import com.hehe.planduh.ui.components.atoms.planduhSwitchColors
import com.hehe.planduh.ui.components.molecules.LabeledField
import com.hehe.planduh.ui.components.molecules.PlanduhField
import com.hehe.planduh.ui.screens.schedule.form.SubjectOption
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.StatusTone
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.Select
import com.komoui.components.Switch

/** "Pengaturan Catatan" bottom sheet: title, subject, general-note switch, delete (edit only) and "Selesai". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteSettingsSheet(
    title: String,
    onTitleChange: (String) -> Unit,
    subjects: List<SubjectOption>,
    subjectId: Int?,
    onSubjectSelect: (Int) -> Unit,
    isGeneral: Boolean,
    onGeneralChange: (Boolean) -> Unit,
    showDelete: Boolean,
    onDeleteClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PlanduhColors.Surface,
    ) {
        NoteSettingsContent(
            title = title,
            onTitleChange = onTitleChange,
            subjects = subjects,
            subjectId = subjectId,
            onSubjectSelect = onSubjectSelect,
            isGeneral = isGeneral,
            onGeneralChange = onGeneralChange,
            showDelete = showDelete,
            onDeleteClick = onDeleteClick,
            onDone = onDismiss,
        )
    }
}

/** Sheet body, separate from the sheet so it can be previewed. */
@Composable
fun NoteSettingsContent(
    title: String,
    onTitleChange: (String) -> Unit,
    subjects: List<SubjectOption>,
    subjectId: Int?,
    onSubjectSelect: (Int) -> Unit,
    isGeneral: Boolean,
    onGeneralChange: (Boolean) -> Unit,
    showDelete: Boolean,
    onDeleteClick: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Pengaturan Catatan", style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary)

        PlanduhField(
            label = "Judul",
            value = title,
            onValueChange = onTitleChange,
            placeholder = "Mis. Normalisasi Database",
        )

        // A general note has no subject, so the picker is hidden while the switch is on.
        if (!isGeneral) {
            LabeledField("Mata pelajaran") {
                Select(
                    options = subjects,
                    selectedOption = subjects.firstOrNull { it.id == subjectId },
                    onOptionSelected = { onSubjectSelect(it.id) },
                    label = { it.name },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Pilih mata pelajaran",
                )
            }
        }

        val shape = RoundedCornerShape(16.dp)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(PlanduhColors.Surface)
                .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Catatan umum",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = PlanduhColors.TextPrimary,
            )
            StatusBadge(
                text = if (isGeneral) "Aktif" else "Nonaktif",
                tone = if (isGeneral) StatusTone.Primary else StatusTone.Neutral,
            )
            Spacer(Modifier.width(12.dp))
            Switch(checked = isGeneral, onCheckedChange = onGeneralChange, colors = planduhSwitchColors())
        }

        // Delete lives here, and only for an existing note (not while adding).
        if (showDelete) {
            Button(
                onClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth(),
                variant = ButtonVariant.Destructive,
                size = ButtonSize.Lg,
                fullWidth = true,
            ) { Text("Hapus Catatan") }
        }

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            size = ButtonSize.Lg,
            fullWidth = true,
        ) { Text("Selesai") }
    }
}
