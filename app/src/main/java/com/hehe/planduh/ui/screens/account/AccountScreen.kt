package com.hehe.planduh.ui.screens.account

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.molecules.SettingsValueRow
import com.hehe.planduh.ui.components.organisms.PlanduhTopBar
import com.hehe.planduh.ui.components.organisms.SettingsPanel
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.theme.PlanduhTheme

/** "Pengaturan Akun": opened from the name card in Profil. */
@Composable
fun AccountRoute(
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val nav = LocalNavController.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    AccountScreen(
        state = state,
        onBack = { nav?.navBack() },
        onRenameUsername = viewModel::renameUsername,
        modifier = modifier,
    )
}

@Composable
fun AccountScreen(
    state: AccountUiState,
    onBack: () -> Unit,
    onRenameUsername: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRename by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxSize()) {
        PlanduhTopBar(title = "Pengaturan Akun", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsPanel(title = "Akun") {
                SettingsValueRow(
                    title = "Username",
                    value = state.username.ifEmpty { "-" },
                    onClick = { showRename = true },
                )
            }
        }
    }

    if (showRename) {
        RenameUsernameDialog(
            currentName = state.username,
            otherNames = state.otherUsernames,
            onConfirm = { name ->
                onRenameUsername(name)
                showRename = false
            },
            onDismiss = { showRename = false },
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 400)
@Composable
private fun AccountScreenPreview() {
    PlanduhTheme {
        AccountScreen(state = AccountUiState(username = "Rina Anggraeni"), onBack = {}, onRenameUsername = {})
    }
}
