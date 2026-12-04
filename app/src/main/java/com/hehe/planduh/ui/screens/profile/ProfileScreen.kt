package com.hehe.planduh.ui.screens.profile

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.atoms.PlanduhSoftButton
import com.hehe.planduh.ui.components.molecules.PeriodCard
import com.hehe.planduh.ui.components.molecules.ProfileUserCard
import com.hehe.planduh.ui.components.molecules.SectionHeader
import com.hehe.planduh.ui.components.molecules.SettingRow
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme

/**
 * Connects the screen to its data. UI only for now: the state is the sample content and every action
 * is a TODO. The screen itself (ProfileScreen) is stateless.
 */
@Composable
fun ProfileRoute(modifier: Modifier = Modifier) {
    // TODO(data): replace with a ProfileViewModel (+ add it to PlanduhViewModelFactory) that combines:
    //   - UserRepository.observeName(userId)  -> user.name
    //   - PeriodRepository                    -> periods (active first, then archived)
    //   - counts per active period            -> "6 mapel · 24 jadwal · 5 tugas" (subject / schedule / task count)
    //   - settings values                     -> subtitle of "Deteksi Bentrok Jadwal" ("Aktif" / "Nonaktif")
    // TODO(data): the user has no email / login status yet (UserEntity only has `name`).
    ProfileScreen(
        state = ProfilePlaceholder.state,
        onCreatePeriodClick = {
            // TODO(feature): open the "Buat periode" form (name, academic year, semester) and save it.
            //   Decide first: is the new period set active right away, and what happens to the old active one?
        },
        onPeriodClick = {
            // TODO(feature): open period detail / manage period (rename, archive, delete).
        },
        onOpenPeriodClick = {
            // TODO(feature): make this period the active one (PeriodRepository), then refresh Beranda, Jadwal, Tugas
            //   and Catatan, because they all follow the active period.
        },
        onSettingClick = { setting ->
            when (setting) {
                // TODO(feature): screen to set the default reminder offsets + permission for notifications / exact alarms.
                ProfileSetting.Reminder -> Unit
                // TODO(feature): toggle (or screen) for schedule conflict detection; ScheduleConflicts.kt already has the logic.
                ProfileSetting.ConflictDetection -> Unit
                // TODO(feature): export / import the local Room database (backup file), with a confirm dialog before restore.
                ProfileSetting.Backup -> Unit
                // TODO(feature): calendar view of schedules, tasks and reminders (can reuse WeekCalendar).
                ProfileSetting.Calendar -> Unit
            }
        },
        onLogoutClick = {
            // TODO(auth): show a ConfirmDeleteDialog-style confirmation, clear the session, then navigate to the login screen.
            //   Not possible yet: there is no login screen or session storage.
        },
        modifier = modifier,
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onCreatePeriodClick: () -> Unit,
    onOpenPeriodClick: (periodId: Int) -> Unit,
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

        ProfileUserCard(name = state.user.name, subtitle = state.user.subtitle)

        Spacer(Modifier.height(4.dp))
        SectionHeader(title = "Periode Belajar", actionLabel = "+ Buat baru", onActionClick = onCreatePeriodClick)
        state.periods.forEach { period ->
            PeriodCard(
                name = period.name,
                summary = period.summary,
                isActive = period.isActive,
                onClick = { onPeriodClick(period.id) },
                onOpenClick = { onOpenPeriodClick(period.id) },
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
            onSettingClick = {},
            onLogoutClick = {},
        )
    }
}
