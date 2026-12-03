package com.hehe.planduh.ui.components.molecules

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant

/** "Are you sure?" dialog for destructive actions. The confirm button is red. */
@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmLabel: String = "Hapus",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlanduhColors.Surface,
        title = { Text(title, style = MaterialTheme.typography.titleMedium, color = PlanduhColors.TextPrimary) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = PlanduhColors.TextSecondary) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = PlanduhColors.Error),
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            Button(onClick = onDismiss, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) { Text("Batal") }
        },
    )
}
