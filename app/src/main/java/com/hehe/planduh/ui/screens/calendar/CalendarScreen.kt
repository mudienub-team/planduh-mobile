package com.hehe.planduh.ui.screens.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hehe.planduh.ui.PlanduhViewModelFactory
import com.hehe.planduh.ui.components.atoms.PlanduhTextLink
import com.hehe.planduh.ui.components.atoms.StatusBadge
import com.hehe.planduh.ui.components.organisms.PlanduhTopBar
import com.hehe.planduh.ui.format.shortName
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.navBack
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme
import com.hehe.planduh.ui.theme.StatusTone
import com.hehe.planduh.ui.theme.SubjectPalette
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarRoute(
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = viewModel(factory = PlanduhViewModelFactory.Instance),
) {
    val state by viewModel.uiState.collectAsState()
    val nav = LocalNavController.current
    CalendarScreen(
        state = state,
        onBack = { nav?.navBack() },
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onSelectDate = viewModel::selectDate,
        onTodayClick = viewModel::goToToday,
        modifier = modifier,
    )
}

@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        PlanduhTopBar(title = "Kalender Aktivitas", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MonthCard(state, onPreviousMonth, onNextMonth, onSelectDate)

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(state.selectedDateText, style = MaterialTheme.typography.titleSmall, color = PlanduhColors.TextPrimary)
                if (!state.isTodaySelected) PlanduhTextLink("Hari ini", onTodayClick)
            }

            if (state.events.isEmpty()) {
                Text("Tidak ada kegiatan", style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
            }
            state.events.forEach { EventRow(it) }
        }
    }
}

@Composable
private fun MonthCard(
    state: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPreviousMonth, variant = ButtonVariant.Ghost) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Bulan sebelumnya")
            }
            Text(
                state.monthLabel,
                style = MaterialTheme.typography.titleSmall,
                color = PlanduhColors.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onNextMonth, variant = ButtonVariant.Ghost) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "Bulan berikutnya")
            }
        }

        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { day ->
                Text(
                    day.shortName(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PlanduhColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        state.weeks.forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (day != null) DayCell(day, onClick = { onSelectDate(day.date) })
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 4.dp)) {
            LegendItem("Jadwal", PlanduhColors.Primary)
            LegendItem("Tugas & pengingat", PlanduhColors.Warning)
        }
    }
}

@Composable
private fun DayCell(day: CalendarDayUi, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .then(
                    when {
                        day.isSelected -> Modifier.background(PlanduhColors.Primary)
                        day.isToday -> Modifier.background(PlanduhColors.PrimaryLight)
                        else -> Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                day.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (day.isSelected || day.isToday) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = when {
                    day.isSelected -> PlanduhColors.TextInverse
                    day.isToday -> PlanduhColors.Primary
                    else -> PlanduhColors.TextPrimary
                },
            )
        }
        // Fixed height so rows stay aligned whether or not a day has dots.
        Row(Modifier.height(8.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            if (day.hasSchedule) Dot(PlanduhColors.Primary)
            if (day.hasTask) Dot(PlanduhColors.Warning)
        }
    }
}

@Composable
private fun Dot(color: androidx.compose.ui.graphics.Color) {
    Box(Modifier.size(5.dp).clip(CircleShape).background(color))
}

@Composable
private fun LegendItem(text: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Dot(color)
        Text(text, style = MaterialTheme.typography.labelSmall, color = PlanduhColors.TextSecondary)
    }
}

@Composable
private fun EventRow(event: CalendarEventUi) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PlanduhColors.Surface)
            .border(BorderStroke(1.dp, PlanduhColors.Border), shape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(4.dp).height(36.dp).clip(CircleShape).background(event.color.solid))
        Column(Modifier.weight(1f)) {
            Text(
                event.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (event.isDone) TextDecoration.LineThrough else null,
                ),
                color = PlanduhColors.TextPrimary,
            )
            Text(event.detail, style = MaterialTheme.typography.bodySmall, color = PlanduhColors.TextSecondary)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(event.timeText, style = MaterialTheme.typography.labelMedium, color = PlanduhColors.TextSecondary)
            StatusBadge(event.kind.label(), tone = event.kind.tone())
        }
    }
}

private fun CalendarEventKind.label() = when (this) {
    CalendarEventKind.Schedule -> "Kelas"
    CalendarEventKind.Deadline -> "Deadline"
    CalendarEventKind.Plan -> "Rencana"
    CalendarEventKind.Reminder -> "Pengingat"
}

private fun CalendarEventKind.tone() = when (this) {
    CalendarEventKind.Schedule -> StatusTone.Primary
    CalendarEventKind.Deadline -> StatusTone.Error
    CalendarEventKind.Plan -> StatusTone.Info
    CalendarEventKind.Reminder -> StatusTone.Warning
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F6FB, heightDp = 900)
@Composable
private fun CalendarScreenPreview() {
    val month = YearMonth.of(2026, 12)
    val today = LocalDate.of(2026, 12, 9)
    val cells = List(month.atDay(1).dayOfWeek.value - 1) { null } + (1..month.lengthOfMonth()).map {
        val date = month.atDay(it)
        CalendarDayUi(date, date == today, date == today, hasSchedule = date.dayOfWeek.value <= 5, hasTask = it % 6 == 0)
    }
    PlanduhTheme {
        CalendarScreen(
            state = CalendarUiState(
                monthLabel = "Desember 2026",
                weeks = cells.chunked(7).map { it + List(7 - it.size) { null } },
                selectedDateText = "Rabu, 9 Desember 2026",
                events = listOf(
                    CalendarEventUi("1", CalendarEventKind.Schedule, "Matematika", "Kelas · R. 12", "07:00–08:30", SubjectPalette.Blue),
                    CalendarEventUi("2", CalendarEventKind.Deadline, "Laporan IPA", "IPA", "23:59", SubjectPalette.Green),
                ),
                isTodaySelected = true,
            ),
            onBack = {}, onPreviousMonth = {}, onNextMonth = {}, onSelectDate = {}, onTodayClick = {},
        )
    }
}
