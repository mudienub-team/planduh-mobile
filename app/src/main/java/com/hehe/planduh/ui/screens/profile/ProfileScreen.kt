package com.hehe.planduh.ui.screens.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.atoms.PlanduhSoftButton
import com.hehe.planduh.ui.components.atoms.PlanduhTextLink
import com.hehe.planduh.ui.components.molecules.ConfirmDeleteDialog
import com.hehe.planduh.ui.components.molecules.PeriodCard
import com.hehe.planduh.ui.components.molecules.ProfileUserCard
import com.hehe.planduh.ui.components.molecules.SectionHeader
import com.hehe.planduh.ui.components.molecules.SettingRow
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.PlanduhRoutes
import com.hehe.planduh.ui.navigation.navTo
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.hehe.planduh.util.deviceNow
import java.time.format.DateTimeFormatter

/**
 * Connects the screen to its data and owns the dialogs. The screen itself (ProfileScreen) is stateless.
 * "Keluar" signs out and the app root shows the account selector.
 */
@Composable
fun ProfileRoute(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val nav = LocalNavController.current

    val periodDialogs = rememberPeriodDialogState()
    var showBackup by rememberSaveable { mutableStateOf(false) }
    var pendingRestore by rememberSaveable { mutableStateOf<Uri?>(null) }
    var confirmingLogout by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri -> if (uri != null) viewModel.exportBackup(uri) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) pendingRestore = uri }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ProfileEvent.Message -> Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
                ProfileEvent.RestartRequired -> restartApp(context)
            }
        }
    }

    ProfileScreen(
        state = state,
        onCreatePeriodClick = { periodDialogs.showCreate = true },
        onPeriodClick = { periodDialogs.actionsPeriodId = it },
        onOpenPeriodClick = viewModel::setActivePeriod,
        onViewAllPeriodsClick = { nav?.navTo(PlanduhRoutes.Periods) },
        onAccountClick = { nav?.navTo(PlanduhRoutes.Account) },
        onSettingClick = { setting ->
            when (setting) {
                ProfileSetting.Reminder -> nav?.navTo(PlanduhRoutes.Settings)
                ProfileSetting.ConflictDetection -> viewModel.toggleConflictDetection()
                ProfileSetting.Backup -> showBackup = true
                ProfileSetting.Calendar -> nav?.navTo(PlanduhRoutes.Calendar)
            }
        },
        onLogoutClick = { confirmingLogout = true },
        modifier = modifier,
    )

    PeriodDialogs(
        state = periodDialogs,
        periods = state.periods,
        onCreate = viewModel::createPeriod,
        onActivate = viewModel::setActivePeriod,
        onDelete = viewModel::deletePeriod,
    )

    if (showBackup) {
        BackupDialog(
            onExport = {
                showBackup = false
                val day = deviceNow().toLocalDate().format(DateTimeFormatter.BASIC_ISO_DATE)
                exportLauncher.launch("planduh-backup-$day.db")
            },
            onRestore = {
                showBackup = false
                importLauncher.launch(arrayOf("*/*"))
            },
            onDismiss = { showBackup = false },
        )
    }

    if (confirmingLogout) {
        ConfirmDeleteDialog(
            title = "Keluar dari akun?",
            message = "Kamu akan kembali ke pilihan akun. Data tetap tersimpan di perangkat, " +
                "tapi pengingat dan alarm akun ini berhenti sampai kamu masuk lagi.",
            confirmLabel = "Keluar",
            onConfirm = {
                confirmingLogout = false
                viewModel.signOut()
            },
            onDismiss = { confirmingLogout = false },
        )
    }

    pendingRestore?.let { uri ->
        ConfirmDeleteDialog(
            title = "Pulihkan data?",
            message = "Semua data saat ini akan diganti dengan isi file backup, lalu aplikasi dimulai ulang.",
            confirmLabel = "Pulihkan",
            onConfirm = {
                viewModel.restoreBackup(uri)
                pendingRestore = null
            },
            onDismiss = { pendingRestore = null },
        )
    }
}

/** Starts the launcher activity in a fresh task and ends this process, so Room reopens the restored file. */
private fun restartApp(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    context.startActivity(intent)
    Runtime.getRuntime().exit(0)
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onCreatePeriodClick: () -> Unit,
    onOpenPeriodClick: (periodId: Int) -> Unit,
    onViewAllPeriodsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSettingClick: (ProfileSetting) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPeriodClick: (periodId: Int) -> Unit = {},
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Profil & Periode", style = MaterialTheme.typography.headlineMedium, color = PlanduhColors.TextPrimary)

        // The name is empty only for the first frame, before Room answers.
        ProfileUserCard(name = state.user.name, subtitle = state.user.subtitle, onClick = onAccountClick)

        Spacer(Modifier.height(4.dp))
        SectionHeader(title = "Periode Belajar", actionLabel = "+ Buat baru", onActionClick = onCreatePeriodClick)
        // Only the active period is shown here; the rest (archived) lives behind "Lihat semua periode".
        val activePeriods = state.periods.filter { it.isActive }
        if (state.periods.isEmpty()) {
            Text("Belum ada periode belajar", style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
        } else if (activePeriods.isEmpty()) {
            Text("Belum ada periode aktif", style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
        }
        activePeriods.forEach { period ->
            PeriodCard(
                name = period.name,
                summary = period.summary,
                isActive = period.isActive,
                onClick = { onPeriodClick(period.id) },
                onOpenClick = { onOpenPeriodClick(period.id) },
            )
        }
        if (state.periods.isNotEmpty()) {
            PlanduhTextLink(
                text = "Lihat semua periode",
                onClick = onViewAllPeriodsClick,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        Spacer(Modifier.height(4.dp))
        SectionHeader(title = "Pengaturan")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.settings.forEach { item ->
                SettingRow(
                    title = item.title,
                    subtitle = item.subtitle,
                    onClick = { onSettingClick(item.setting) },
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        PlanduhSoftButton(text = "Keluar", onClick = onLogoutClick)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 900)
@Composable
private fun ProfileScreenPreview() {
    PlanduhTheme {
        ProfileScreen(
            state = ProfilePlaceholder.state,
            onCreatePeriodClick = {},
            onOpenPeriodClick = {},
            onViewAllPeriodsClick = {},
            onAccountClick = {},
            onSettingClick = {},
            onLogoutClick = {},
        )
    }
}
