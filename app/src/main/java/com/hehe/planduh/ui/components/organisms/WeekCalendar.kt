package com.hehe.planduh.ui.components.organisms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.components.molecules.ScheduleBlock
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTextStyles
import com.hehe.planduh.ui.theme.SubjectColor

/** One column header of the calendar: "Sen", "Sel", ... [isToday] tints the whole column. */
data class CalendarDay(val label: String, val isToday: Boolean)

/** One block. [startMinute] / [endMinute] are minutes since midnight. */
data class CalendarBlock(
    val id: Int,
    val dayIndex: Int,
    val startMinute: Int,
    val endMinute: Int,
    val label: String,
    val color: SubjectColor,
    val hasConflict: Boolean,
)

private val HourHeight = 44.dp
private val HeaderHeight = 32.dp
private val TimeColumnWidth = 40.dp

/**
 * Weekly timetable: hour labels on the left, one column per day, colored blocks positioned by time.
 * It has no scrolling of its own; put it inside a vertically scrollable parent.
 */
@Composable
fun WeekCalendar(
    days: List<CalendarDay>,
    blocks: List<CalendarBlock>,
    startHour: Int,
    endHour: Int,
    modifier: Modifier = Modifier,
    onBlockClick: (scheduleId: Int) -> Unit = {},
) {
    val hours = endHour - startHour
    val bodyHeight = HourHeight * hours
    val gridColor = PlanduhColors.Border

    // Bottom padding leaves room for the last hour label, which is centered on the grid's bottom line.
    Row(modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(Modifier.width(TimeColumnWidth)) {
            Spacer(Modifier.height(HeaderHeight))
            Box(Modifier.fillMaxWidth().height(bodyHeight)) {
                for (i in 0..hours) {
                    Text(
                        "%02d:00".format(startHour + i),
                        style = PlanduhTextStyles.monoSmall,
                        color = PlanduhColors.TextMuted,
                        modifier = Modifier.offset(y = HourHeight * i - 8.dp),
                    )
                }
            }
        }

        days.forEachIndexed { index, day ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (day.isToday) PlanduhColors.PrimaryLight.copy(alpha = 0.6f) else Color.Transparent),
            ) {
                Box(Modifier.fillMaxWidth().height(HeaderHeight), contentAlignment = Alignment.Center) {
                    Text(
                        day.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (day.isToday) PlanduhColors.Primary else PlanduhColors.TextSecondary,
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(bodyHeight)
                        .drawBehind {
                            for (i in 0..hours) {
                                val y = HourHeight.toPx() * i
                                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                            }
                        },
                ) {
                    blocks.filter { it.dayIndex == index }.forEach { block ->
                        ScheduleBlock(
                            label = block.label,
                            color = block.color,
                            hasConflict = block.hasConflict,
                            onClick = { onBlockClick(block.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = HourHeight * ((block.startMinute - startHour * 60) / 60f))
                                .height(HourHeight * ((block.endMinute - block.startMinute) / 60f))
                                .padding(horizontal = 2.dp),
                        )
                    }
                }
            }
        }
    }
}
