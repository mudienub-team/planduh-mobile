package com.hehe.planduh.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.molecules.PeriodCard
import com.hehe.planduh.ui.components.molecules.SectionHeader
import com.hehe.planduh.ui.components.organisms.PlanduhTopBar
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme

/** "Semua Periode": every study period (active first). Opened from Profil > "Lihat semua periode". */
@Composable
fun PeriodsRoute(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val nav = LocalNavController.current
    val dialogs = rememberPeriodDialogState()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is ProfileEvent.Message) Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
        }
    }

    PeriodsScreen(
        periods = state.periods,
        onBack = { nav?.navBack() },
        onCreatePeriodClick = { dialogs.showCreate = true },
        onPeriodClick = { dialogs.actionsPeriodId = it },
        onOpenPeriodClick = viewModel::setActivePeriod,
        modifier = modifier,
    )

    PeriodDialogs(
        state = dialogs,
        periods = state.periods,
        onCreate = viewModel::createPeriod,
        onActivate = viewModel::setActivePeriod,
        onDelete = viewModel::deletePeriod,
    )
}

@Composable
fun PeriodsScreen(
    periods: List<PeriodUi>,
    onBack: () -> Unit,
    onCreatePeriodClick: () -> Unit,
    onPeriodClick: (periodId: Int) -> Unit,
    onOpenPeriodClick: (periodId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        PlanduhTopBar(title = "Periode Belajar", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(title = "Semua Periode", actionLabel = "+ Buat baru", onActionClick = onCreatePeriodClick)
            if (periods.isEmpty()) {
                Text("Belum ada periode belajar", style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
            }
            periods.forEach { period ->
                PeriodCard(
                    name = period.name,
                    summary = period.summary,
                    isActive = period.isActive,
                    onClick = { onPeriodClick(period.id) },
                    onOpenClick = { onOpenPeriodClick(period.id) },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 700)
@Composable
private fun PeriodsScreenPreview() {
    PlanduhTheme {
        PeriodsScreen(
            periods = ProfilePlaceholder.state.periods,
            onBack = {},
            onCreatePeriodClick = {},
            onPeriodClick = {},
            onOpenPeriodClick = {},
        )
    }
}
