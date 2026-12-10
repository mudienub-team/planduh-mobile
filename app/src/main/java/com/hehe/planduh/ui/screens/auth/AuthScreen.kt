package com.hehe.planduh.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.atoms.PlanduhAvatar
import com.hehe.planduh.ui.components.atoms.PlanduhTextLink
import com.hehe.planduh.ui.components.molecules.PlanduhField
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.komoui.components.Button
import com.komoui.components.ButtonSize

/** Connects the account selector to its ViewModel. Signing in switches the whole app, so there is no navigation here. */
@Composable
fun AuthRoute(
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    AuthScreen(
        state = state,
        onAccountClick = viewModel::selectAccount,
        onUsernameChange = viewModel::setUsername,
        onSubmit = viewModel::submit,
        onAddAccountClick = viewModel::startAddingAccount,
        onCancelAddClick = viewModel::cancelAddingAccount,
        modifier = modifier,
    )
}

@Composable
fun AuthScreen(
    state: AuthUiState,
    onAccountClick: (userId: Int) -> Unit,
    onUsernameChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onAddAccountClick: () -> Unit,
    onCancelAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Planduh", style = MaterialTheme.typography.headlineLarge, color = PlanduhColors.Primary)
        // Nothing else until Room has answered, otherwise the username input would flash for existing accounts.
        if (!state.loaded) return@Column

        val hasAccounts = state.accounts.isNotEmpty()
        Text(
            if (hasAccounts) "Pilih akun untuk melanjutkan" else "Masukkan username untuk mulai",
            style = MaterialTheme.typography.bodyLarge,
            color = PlanduhColors.TextSecondary,
        )

        if (hasAccounts) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.accounts.forEach { account -> AccountRow(account, onClick = { onAccountClick(account.id) }) }
            }
        }

        if (state.showInput) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PlanduhField(
                    label = "Username",
                    value = state.username,
                    onValueChange = onUsernameChange,
                    placeholder = "Contoh: rina",
                )
                Button(
                    onClick = onSubmit,
                    modifier = Modifier.fillMaxWidth(),
                    size = ButtonSize.Lg,
                    enabled = state.canSubmit,
                    fullWidth = true,
                ) { Text(if (state.usernameExists) "Masuk" else if (hasAccounts) "Buat akun & masuk" else "Mulai") }
                if (hasAccounts) PlanduhTextLink("Batal", onClick = onCancelAddClick)
            }
        } else {
            PlanduhTextLink("+ Tambah akun", onClick = onAddAccountClick)
        }
    }
}

@Composable
private fun AccountRow(account: AccountUi, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlanduhAvatar(account.name)
        Text(
            account.name,
            style = MaterialTheme.typography.titleMedium,
            color = PlanduhColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 700)
@Composable
private fun AuthScreenPreview() {
    PlanduhTheme {
        AuthScreen(
            state = AuthUiState(
                loaded = true,
                accounts = listOf(AccountUi(1, "Rina"), AccountUi(2, "Budi")),
            ),
            onAccountClick = {},
            onUsernameChange = {},
            onSubmit = {},
            onAddAccountClick = {},
            onCancelAddClick = {},
        )
    }
}
