package com.fengfeng.notebook.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fengfeng.notebook.data.birthday.LunarConverter
import java.util.Calendar

/**
 * 月视图日历：顶部切月，格子显示公历日 + 农历/节气/节日，底部显示所选日期的详情。
 */
@Composable
fun CalendarDialog(onDismiss: () -> Unit) {
    val today = remember {
        val cal = Calendar.getInstance()
        Triple(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }
    var year by remember { mutableIntStateOf(today.first) }
    var month by remember { mutableIntStateOf(today.second) }
    var selectedDay by remember { mutableIntStateOf(today.third) }
    var selectedYear by remember { mutableIntStateOf(today.first) }
    var selectedMonth by remember { mutableIntStateOf(today.second) }

    val cells = remember(year, month) { LunarConverter.monthCells(year, month) }
    val detail = remember(selectedYear, selectedMonth, selectedDay) {
        LunarConverter.dayInfo(selectedYear, selectedMonth, selectedDay)
    }

    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val accent = if (dark) Color(0xFF6EDBA4) else Color(0xFF1F7A52)
    val onAccent = if (dark) Color(0xFF0B1F16) else Color.White
    val ink = MaterialTheme.colorScheme.onSurface
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant

    fun shiftMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1)
            add(Calendar.MONTH, delta)
        }
        year = cal.get(Calendar.YEAR)
        month = cal.get(Calendar.MONTH) + 1
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 16.dp,
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp)) {
                    // 月份切换
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { shiftMonth(-1) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "上个月", tint = secondary)
                        }
                        Text(
                            text = "${year}年${month}月",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ink,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                        )
                        IconButton(onClick = { shiftMonth(1) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "下个月", tint = secondary)
                        }
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "关闭", tint = secondary)
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // 周一 .. 周日
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("一", "二", "三", "四", "五", "六", "日").forEachIndexed { index, label ->
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                color = if (index >= 5) accent.copy(alpha = 0.75f) else secondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // 6 × 7 网格
                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { cell ->
                                val isToday = cell.year == today.first &&
                                    cell.month == today.second && cell.day == today.third
                                val selected = cell.year == selectedYear &&
                                    cell.month == selectedMonth && cell.day == selectedDay
                                val labelColor = when {
                                    cell.workday -> secondary
                                    cell.holidayName.isNotBlank() || cell.festival.isNotBlank() -> {
                                        if (cell.festival == cell.holidayName && cell.holidayName.isNotBlank()) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            accent
                                        }
                                    }
                                    else -> secondary
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clickable {
                                            selectedYear = cell.year
                                            selectedMonth = cell.month
                                            selectedDay = cell.day
                                            if (!cell.inCurrentMonth) {
                                                year = cell.year
                                                month = cell.month
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        selected -> accent
                                                        isToday -> accent.copy(alpha = 0.14f)
                                                        else -> Color.Transparent
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = cell.day.toString(),
                                                fontSize = 14.sp,
                                                fontWeight = if (isToday || selected) {
                                                    FontWeight.SemiBold
                                                } else {
                                                    FontWeight.Normal
                                                },
                                                color = when {
                                                    selected -> onAccent
                                                    isToday -> accent
                                                    cell.inCurrentMonth -> ink
                                                    else -> secondary.copy(alpha = 0.45f)
                                                },
                                            )
                                        }
                                        Text(
                                            text = if (cell.workday) "班" else cell.label,
                                            fontSize = 10.sp,
                                            color = if (cell.inCurrentMonth) {
                                                labelColor
                                            } else {
                                                secondary.copy(alpha = 0.5f)
                                            },
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // 选中日期详情
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = detail.day.toString(),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accent,
                                modifier = Modifier.width(48.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${detail.year}年${detail.month}月${detail.day}日 ${detail.weekday}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ink,
                                )
                                Spacer(Modifier.height(2.dp))
                                val tags = buildList {
                                    if (detail.lunarText.isNotBlank()) add("农历${detail.lunarText}")
                                    if (detail.festival.isNotBlank()) add(detail.festival)
                                    if (detail.jieQi.isNotBlank() && detail.jieQi != detail.festival) {
                                        add(detail.jieQi)
                                    }
                                }.joinToString(" · ")
                                Text(
                                    text = tags,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = secondary,
                                )
                            }
                            if (selectedYear == today.first &&
                                selectedMonth == today.second &&
                                selectedDay == today.third
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = "今天",
                                        fontSize = 11.sp,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
