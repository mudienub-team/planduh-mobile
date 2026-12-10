package com.hehe.planduh.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.hehe.planduh.domain.user.logic.MAX_USERNAME_LENGTH
import com.hehe.planduh.domain.user.logic.cleanUsername
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.Input

/**
 * "Ganti username": the new name must not be empty and must not belong to another account on this device
 * (upper/lower case does not count, so "rina" and "Rina" clash). Changing only the case of the own name is allowed.
 */
@Composable
fun RenameUsernameDialog(
    currentName: String,
    /** Lower-cased usernames of the other accounts. */
    otherNames: Set<String>,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(currentName) }
    val clean = cleanUsername(text)
    val taken = clean.lowercase() in otherNames
    val canSave = clean.isNotEmpty() && !taken && clean != currentName

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlanduhColors.Surface,
        title = { Text("Ganti username", style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Input(
                    value = text,
                    onValueChange = { text = it.take(MAX_USERNAME_LENGTH) },
                    isError = taken || clean.isEmpty(),
                    singleLine = true,
                )
                Text(
                    text = if (taken) "Username sudah dipakai" else "Data kamu tidak berubah, hanya namanya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (taken) PlanduhColors.Error else PlanduhColors.TextSecondary,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(clean) }, enabled = canSave) { Text("Simpan") }
        },
        dismissButton = {
            Button(onClick = onDismiss, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) { Text("Batal") }
        },
    )
}
