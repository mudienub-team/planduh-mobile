package com.hehe.planduh.ui.screens.schedule

import com.hehe.planduh.domain.schedule.logic.ScheduleConflict
import com.hehe.planduh.ui.format.displayName
import com.hehe.planduh.ui.format.timeSpanText

/** Text of the orange clash banner, shared by the weekly view and the add form. */
data class ConflictBannerUi(val title: String, val description: String)

/** "1 jadwal bentrok pada hari Rabu" / "MTK dan IPA berimpitan 09:30–10:00". Null when there is no clash. */
fun List<ScheduleConflict>.toBannerUi(subjectLabel: (subjectId: Int) -> String): ConflictBannerUi? {
    if (isEmpty()) return null
    val days = map { it.day }.distinct()
    val where = if (days.size == 1) "pada hari ${days.single().displayName()}" else "pada ${days.size} hari"
    val head = first()
    val detail = "${subjectLabel(head.first.subjectId)} dan ${subjectLabel(head.second.subjectId)} " +
        "berimpitan ${timeSpanText(head.overlapStart, head.overlapEnd)}"
    val others = size - 1
    return ConflictBannerUi(
        title = "$size jadwal bentrok $where",
        description = if (others > 0) "$detail, +$others lainnya" else detail,
    )
}
