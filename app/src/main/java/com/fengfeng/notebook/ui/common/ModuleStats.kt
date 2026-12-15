package com.fengfeng.notebook.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fengfeng.notebook.ui.theme.HeaderGreen
import com.fengfeng.notebook.ui.theme.moduleHeaderColor
import java.lang.Math.expm1
import java.lang.Math.log1p
import kotlin.math.abs
import kotlin.math.roundToInt

/** 四个模块共用的「明细/统计」绿色头部 */
@Composable
fun ModuleHeader(
    title: String,
    summary: String,
    tab: Int,
    onTabChange: (Int) -> Unit,
    monthLabel: String = "",
    onMonthClick: (() -> Unit)? = null,
    headerColor: Color? = null,
    filterLabel: String? = null,
    onFilterClick: (() -> Unit)? = null,
    showFilter: Boolean = false,
    summaryContent: (@Composable () -> Unit)? = null,
) {
    val barColor = headerColor ?: moduleHeaderColor()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barColor),
    ) {
        val warmLine = androidx.compose.runtime.remember(title) { ModuleWarmLines.randomFor(title) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                modifier = Modifier.alignByBaseline(),
            )
            if (warmLine.isNotBlank()) {
                Spacer(Modifier.width(10.dp))
                Text(
                    text = warmLine,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .alignByBaseline()
                        .weight(1f),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showFilter && filterLabel != null && onFilterClick != null) {
                Surface(
                    onClick = onFilterClick,
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .widthIn(min = 96.dp)
                        .height(36.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        Text(
                            text = filterLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Apps,
                            contentDescription = "筛选类型",
                            modifier = Modifier.size(18.dp),
                            tint = Color.White,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
            }

            if (onMonthClick != null) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onMonthClick() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 2,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "选择月份",
                        modifier = Modifier.size(18.dp),
                        tint = Color.White,
                    )
                }
            }
        }

        if (summaryContent != null || summary.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (summaryContent != null) {
                    summaryContent()
                } else {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("明细", "统计").forEachIndexed { index, label ->
                val selected = tab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabChange(index) }
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier.width(IntrinsicSize.Max),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when {
                                    index == 0 && selected -> Icons.Filled.Description
                                    index == 0 -> Icons.Outlined.Description
                                    selected -> Icons.Filled.PieChart
                                    else -> Icons.Outlined.PieChart
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(if (selected) Color.White else Color.Transparent),
                        )
                    }
                }
            }
        }
    }
}

/** 通用环形图：只画环，排行在下面单独列 */
@Composable
fun StatsDonutChart(
    data: List<Pair<String, Double>>,
    accent: Color,
    centerText: String,
) {
    val total = data.sumOf { it.second }
    val palette = listOf(
        accent,
        accent.copy(alpha = 0.78f),
        accent.copy(alpha = 0.58f),
        accent.copy(alpha = 0.42f),
        accent.copy(alpha = 0.28f),
        Color(0xFFD9DEE5),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(150.dp)) {
            val stroke = 20.dp.toPx()
            val radius = 55.dp.toPx()
            val topLeft = Offset(center.x - radius, center.y - radius)
            val size = Size(radius * 2, radius * 2)
            var start = -90f

            if (total <= 0) {
                drawArc(
                    color = Color(0xFFE5E7EB),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = size,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                )
            } else {
                data.take(6).forEachIndexed { index, (_, value) ->
                    val sweep = (value / total * 360).toFloat()
                    drawArc(
                        color = palette[index % palette.size],
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = size,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                    )
                    start += sweep
                }
            }
        }
        Text(
            text = centerText,
            style = if (centerText.length > 8) {
                MaterialTheme.typography.labelSmall
            } else {
                MaterialTheme.typography.titleSmall
            },
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(88.dp),
        )
    }
}

/**
 * 图表 X 轴标签行。
 *
 * [rotate] 为 true 时标签逆时针转 45°（自左下往右上）并缩小字号，
 * 避免 “2026-01-01” 这类长日期挤在一起。
 *
 * 用 Canvas 自己量文字、自己画，不走 Text 的宽度约束，
 * 否则标签会被三四十 dp 的槽位宽度截断甚至看不见。
 */
@Composable
fun StatsXAxisLabels(
    labels: List<String>,
    width: Dp,
    rotate: Boolean = true,
    inset: Dp = 0.dp,
) {
    if (labels.isEmpty()) return
    val measurer = rememberTextMeasurer()
    val textStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = if (rotate) 9.sp else 13.sp,
        lineHeight = if (rotate) 12.sp else 18.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Canvas(
        modifier = Modifier
            .width(width)
            .height(if (rotate) 48.dp else 18.dp),
    ) {
        val insetPx = inset.toPx()
        val slot = (size.width - insetPx * 2) / labels.size
        labels.forEachIndexed { index, text ->
            if (text.isBlank()) return@forEachIndexed
            val layout = measurer.measure(
                text = AnnotatedString(text),
                style = textStyle,
                maxLines = 1,
                softWrap = false,
            )
            if (rotate) {
                // 45° 旋转后文字会伸出槽位，首尾两个刻度往里收一点，避免被裁掉
                val halfExtent = (layout.size.width + layout.size.height) * 0.354f
                val cx = (insetPx + slot * (index + 0.5f)).coerceIn(
                    halfExtent,
                    (size.width - halfExtent).coerceAtLeast(halfExtent),
                )
                val cy = size.height / 2f
                rotate(degrees = -45f, pivot = Offset(cx, cy)) {
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            cx - layout.size.width / 2f,
                            cy - layout.size.height / 2f,
                        ),
                    )
                }
            } else {
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        insetPx + slot * index + (slot - layout.size.width) / 2f,
                        (size.height - layout.size.height) / 2f,
                    ),
                )
            }
        }
    }
}

/**
 * Y 轴换算。
 *
 * [nonLinear] 为 true 时用 log(1 + v) 压缩量级：
 * 某天突然还贷十万也不会把几十块的柱子压成一条线。
 * 刻度固定 6 个，线性时等距、对数时在 log 空间等距。
 */
private class YScale(
    values: List<Double>,
    private val nonLinear: Boolean,
    startAtMin: Boolean = false,
) {
    private val rawMin = values.minOrNull() ?: 0.0
    private val rawMax = values.maxOrNull() ?: 0.0
    private val min = if (startAtMin) rawMin else 0.0
    private val max = rawMax.takeIf { it > min } ?: (min + 1.0)
    private val span = max - min
    private val logSpan = log1p(span).coerceAtLeast(0.001)

    fun ratio(value: Double): Float = if (nonLinear) {
        (log1p((value - min).coerceAtLeast(0.0)) / logSpan).toFloat()
    } else {
        ((value - min) / span).toFloat()
    }.coerceIn(0f, 1f)

    fun ticks(count: Int = 6): List<Double> = (count - 1 downTo 0).map { i ->
        val fraction = i.toDouble() / (count - 1)
        min + if (nonLinear) expm1(fraction * logSpan) else span * fraction
    }

    fun tickLabel(value: Double, decimals: Int = 0): String = when {
        value == 0.0 -> "0"
        decimals == 0 -> "%.0f".format(value)
        else -> "%.${decimals}f".format(value)
    }
}

/** 通用柱状图：带 X/Y 轴；柱数超过 5 时不显示柱顶数值 */
@Composable
fun StatsBarChart(
    values: List<Double>,
    accent: Color,
    label: (Int) -> String,
    valueText: (Double) -> String,
    showValuesAlways: Boolean = false,
    rotateLabels: Boolean = true,
    showYAxis: Boolean = true,
    fitWidth: Boolean = false,
    maxXTicks: Int = 0,
    nonLinearY: Boolean = false,
    startYAtMin: Boolean = false,
    yTickCount: Int = 6,
    horizontalPadding: Dp = 16.dp,
) {
    if (values.isEmpty()) {
        Text(
            text = "暂无数据",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
        return
    }

    val scale = YScale(values, nonLinearY, startYAtMin)
    // 首次进入视口时从 0 长出来，数字同步缓动
    val growth = remember { Animatable(0f) }
    LaunchedEffect(values) {
        growth.snapTo(0f)
        growth.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    }
    val measurer = rememberTextMeasurer()
    val valueStyle = TextStyle(fontSize = 9.sp, color = accent, fontFeatureSettings = "tnum")
    val axisColor = MaterialTheme.colorScheme.outlineVariant
    val showBarValue = showValuesAlways || values.size <= 5
    val chartHeight = 150.dp
    val yTicks = scale.ticks(yTickCount.coerceIn(2, 12))
    // 按相邻刻度的间隔决定小数位，避免体重这类小幅变化被四舍五入成重复的 60、59
    val yGap = if (yTicks.size > 1) abs(yTicks[0] - yTicks[1]) else 1.0
    val yDecimals = when {
        yGap >= 1.0 -> 0
        yGap >= 0.1 -> 1
        else -> 2
    }
    // 刻度均匀落在首尾之间：最后一格和前一格间距与其它格一致
    val tickIndices: Set<Int> = if (maxXTicks > 0 && values.size > maxXTicks) {
        // 至少隔一个数据点画一个刻度，避免相邻两个标签挤在一起
        val count = minOf(maxXTicks, (values.size + 1) / 2).coerceAtLeast(2).coerceAtMost(values.size)
        (0 until count).map { i ->
            (i * (values.size - 1).toFloat() / (count - 1).coerceAtLeast(1)).roundToInt()
        }.toSet()
    } else {
        values.indices.toSet()
    }
    val onlyPeakLabel = values.size > 31
    val peakIndex = values.indices.maxByOrNull { values[it] } ?: -1
    val plotInset = if (rotateLabels) 26.dp else 0.dp
    fun showValueAt(index: Int): Boolean =
        if (onlyPeakLabel) index == peakIndex else index in tickIndices

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 12.dp),
    ) {
        val yAxisWidth = if (showYAxis) 30.dp else 0.dp
        val available = (maxWidth - yAxisWidth).coerceAtLeast(120.dp)
        // fitWidth：固定条数的分类统计不横向滚动，一屏显示全部
        val chartWidth = if (fitWidth) available else maxOf(available, (values.size * 34).dp)
        Row(modifier = Modifier.fillMaxWidth()) {
            if (showYAxis) {
                Column(
                    modifier = Modifier
                        .width(yAxisWidth)
                        .height(chartHeight),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    yTicks.forEach { tick ->
                        Text(scale.tickLabel(tick, yDecimals), fontSize = 8.sp, maxLines = 1)
                    }
                }
            }

            val scrollState = rememberScrollState()
            // 默认滚到最右，先看到最新日期
            LaunchedEffect(scrollState.maxValue) {
                scrollState.scrollTo(scrollState.maxValue)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
            ) {
                Canvas(
                    modifier = Modifier
                        .width(chartWidth)
                        .height(chartHeight),
                ) {
                    val top = 14.dp.toPx()
                    val baseline = size.height - 24.dp.toPx()
                    val inset = plotInset.toPx()
                    val step = (size.width - inset * 2) / values.size
                    val barWidth = (step * 0.55f)
                        .coerceAtMost(if (values.size > 12) 12.dp.toPx() else 28.dp.toPx())
                        .coerceAtLeast(1.dp.toPx())

                    if (showYAxis) {
                        yTicks.forEachIndexed { i, _ ->
                            val y = top + (baseline - top) * i / (yTicks.size - 1).toFloat()
                            drawLine(
                                color = axisColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.5.dp.toPx(),
                            )
                        }
                        drawLine(
                            color = axisColor,
                            start = Offset(0f, top),
                            end = Offset(0f, baseline),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                    drawLine(
                        color = axisColor,
                        start = Offset(0f, baseline),
                        end = Offset(size.width, baseline),
                        strokeWidth = 1.dp.toPx(),
                    )

                    values.forEachIndexed { index, value ->
                        val h = (scale.ratio(value) * growth.value * (baseline - top)).coerceAtLeast(1f)
                        val x = inset + index * step + (step - barWidth) / 2
                        drawRect(
                            color = if (index == values.lastIndex) {
                                accent
                            } else {
                                accent.copy(alpha = 0.65f)
                            },
                            topLeft = Offset(x, baseline - h),
                            size = Size(barWidth, h),
                        )
                        if (showBarValue && showValueAt(index)) {
                            val text = measurer.measure(
                                AnnotatedString(valueText(value * growth.value.toDouble())),
                                style = valueStyle,
                            )
                            drawText(
                                textLayoutResult = text,
                                topLeft = Offset(
                                    x = (x + (barWidth - text.size.width) / 2)
                                        .coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f)),
                                    y = (baseline - h - text.size.height - 2.dp.toPx())
                                        .coerceAtLeast(0f),
                                ),
                            )
                        }
                    }
                }

                StatsXAxisLabels(
                    labels = List(values.size) { index ->
                        if (index in tickIndices) label(index) else ""
                    },
                    width = chartWidth,
                    rotate = rotateLabels,
                    inset = plotInset,
                )
            }
        }
    }
}

/** 通用折线图：带 X/Y 轴，点位上方显示数值 */
@Composable
fun StatsLineChart(
    values: List<Pair<Long, Double>>,
    accent: Color,
    label: (Int) -> String,
    valueText: (Double) -> String,
    rotateLabels: Boolean = true,
    fitWidth: Boolean = false,
    maxXTicks: Int = 0,
    nonLinearY: Boolean = false,
    startYAtMin: Boolean = false,
    yTickCount: Int = 6,
    showPoints: Boolean = true,
    horizontalPadding: Dp = 16.dp,
) {
    if (values.isEmpty()) {
        Text(
            text = "暂无数据",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
        return
    }

    val scale = YScale(values.map { it.second }, nonLinearY, startYAtMin)
    // 首次进入视口时从 0 长出来，数字同步缓动
    val growth = remember { Animatable(0f) }
    LaunchedEffect(values) {
        growth.snapTo(0f)
        growth.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    }
    val measurer = rememberTextMeasurer()
    val valueStyle = TextStyle(fontSize = 8.sp, color = accent, fontFeatureSettings = "tnum")
    val axisColor = MaterialTheme.colorScheme.outlineVariant
    val chartHeight = 160.dp
    val yTicks = scale.ticks(yTickCount.coerceIn(2, 12))
    // 按相邻刻度的间隔决定小数位，避免体重这类小幅变化被四舍五入成重复的 60、59
    val yGap = if (yTicks.size > 1) abs(yTicks[0] - yTicks[1]) else 1.0
    val yDecimals = when {
        yGap >= 1.0 -> 0
        yGap >= 0.1 -> 1
        else -> 2
    }
    // 刻度均匀落在首尾之间：最后一格和前一格间距与其它格一致
    val tickIndices: Set<Int> = if (maxXTicks > 0 && values.size > maxXTicks) {
        // 至少隔一个数据点画一个刻度，避免相邻两个标签挤在一起
        val count = minOf(maxXTicks, (values.size + 1) / 2).coerceAtLeast(2).coerceAtMost(values.size)
        (0 until count).map { i ->
            (i * (values.size - 1).toFloat() / (count - 1).coerceAtLeast(1)).roundToInt()
        }.toSet()
    } else {
        values.indices.toSet()
    }
    val onlyPeakLabel = values.size > 31
    val peakIndex = values.indices.maxByOrNull { values[it].second } ?: -1
    val plotInset = if (rotateLabels) 26.dp else 0.dp
    fun showValueAt(index: Int): Boolean =
        if (onlyPeakLabel) index == peakIndex else index in tickIndices

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 12.dp),
    ) {
        val yAxisWidth = 30.dp
        val available = (maxWidth - yAxisWidth).coerceAtLeast(120.dp)
        val chartWidth = if (fitWidth) available else maxOf(available, (values.size * 42).dp)
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(yAxisWidth)
                    .height(chartHeight),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                yTicks.forEach { tick ->
                    Text(scale.tickLabel(tick, yDecimals), fontSize = 8.sp, maxLines = 1)
                }
            }

            val scrollState = rememberScrollState()
            // 默认滚到最右，先看到最新日期
            LaunchedEffect(scrollState.maxValue) {
                scrollState.scrollTo(scrollState.maxValue)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
            ) {
                Canvas(
                    modifier = Modifier
                        .width(chartWidth)
                        .height(chartHeight),
                ) {
                    val top = 14.dp.toPx()
                    val baseline = size.height - 24.dp.toPx()
                    val inset = plotInset.toPx()
                    val step = (size.width - inset * 2) / values.size

                    yTicks.forEachIndexed { index, _ ->
                        val y = top + (baseline - top) * index / (yTicks.size - 1).toFloat()
                        drawLine(
                            color = axisColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 0.5.dp.toPx(),
                        )
                    }
                    drawLine(
                        color = axisColor,
                        start = Offset(0f, top),
                        end = Offset(0f, baseline),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        color = axisColor,
                        start = Offset(0f, baseline),
                        end = Offset(size.width, baseline),
                        strokeWidth = 1.dp.toPx(),
                    )

                    val points = values.mapIndexed { index, (_, value) ->
                        Offset(
                            x = inset + step * (index + 0.5f),
                            y = baseline - scale.ratio(value) * growth.value * (baseline - top),
                        )
                    }
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path = path, color = accent, style = Stroke(width = 2.dp.toPx()))
                    }
                    if (showPoints) {
                        points.forEach { point ->
                            drawCircle(color = accent, radius = 3.dp.toPx(), center = point)
                        }
                    }
                    values.forEachIndexed { index, (_, value) ->
                        if (!showValueAt(index)) return@forEachIndexed
                        val text = measurer.measure(
                            AnnotatedString(valueText(value * growth.value.toDouble())),
                            style = valueStyle,
                        )
                        val point = points[index]
                        drawText(
                            textLayoutResult = text,
                            topLeft = Offset(
                                x = (point.x - text.size.width / 2)
                                    .coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f)),
                                y = (point.y - text.size.height - 6.dp.toPx()).coerceAtLeast(0f),
                            ),
                        )
                    }
                }

                StatsXAxisLabels(
                    labels = List(values.size) { index ->
                        if (index in tickIndices) label(index) else ""
                    },
                    width = chartWidth,
                    rotate = rotateLabels,
                    inset = plotInset,
                )
            }
        }
    }
}

/** 通用排行行 */
@Composable
fun StatsRankRow(
    name: String,
    value: String,
    ratio: Float,
    accent: Color,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    Column(modifier = rowModifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(8.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio.coerceIn(0.02f, 1f))
                        .height(8.dp)
                        .background(accent, CircleShape),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = accent,
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

/** 通用统计空态 */
fun LazyListScope.statsEmpty(text: String = "本月还没有记录") {
    item(key = "stats_empty") {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            textAlign = TextAlign.Center,
        )
    }
}

/** 通用统计块容器 */
@Composable
fun StatsCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column { content() }
    }
}
