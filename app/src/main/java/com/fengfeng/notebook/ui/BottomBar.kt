package com.fengfeng.notebook.ui

import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fengfeng.notebook.ui.theme.Glass
import com.fengfeng.notebook.ui.theme.Motion

/** 底部导航的一个 Tab */
data class Tab(
    val route: String,
    val label: String,
    val offIcon: ImageVector,
    val onIcon: ImageVector,
)

/**
 * 悬浮式底部导航。
 *
 * 参照 Apple HIG 的 tab bar：
 * - 每个 Tab 都显示文字标签；图标统一为 Material 单色矢量，选中用实心；
 * - 选中背景是独立圆角滑块，切换时沿轨道滑动；
 * - 条数多时整条可横向滑动，选中项自动滚进视野；
 * - 上滑收起后留一条 22dp 高的把手，点一下恢复；
 * - 系统关闭动画时直接跳变。
 */
@Composable
fun FengfengBottomBar(
    tabs: List<Tab>,
    selectedRoute: String?,
    hidden: Boolean,
    onSelect: (Tab) -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (tabs.isEmpty()) return
    val selectedIndex = tabs.indexOfFirst { it.route == selectedRoute }.takeIf { it >= 0 } ?: 0

    val context = LocalContext.current
    val animatorScale = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }
    val animationSpec: AnimationSpec<Dp> = if (animatorScale > 0f) {
        spring(stiffness = Motion.springStiffness)
    } else {
        snap()
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val barHeight = 64.dp
    val fullHeight = barHeight + 8.dp + navBottom
    val handleHeight = 22.dp + navBottom
    val collapse by animateDpAsState(
        targetValue = if (hidden) handleHeight else fullHeight,
        animationSpec = animationSpec,
        label = "bar_collapse",
    )
    val progress = ((collapse.value - handleHeight.value) /
        (fullHeight.value - handleHeight.value).coerceAtLeast(1f)).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxWidth().height(collapse)) {
        // 收起后的把手：留一条细条，点一下把导航叫回来
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(22.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onRestore,
                )
                .alpha(1f - progress),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(4.dp)
                    .background(
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        RoundedCornerShape(2.dp),
                    ),
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
                .height(barHeight)
                .offset(y = barHeight * (1f - progress))
                .alpha(progress),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = Glass.barAlpha),
            border = BorderStroke(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = Glass.borderAlpha),
            ),
            shadowElevation = 10.dp,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
            ) {
                // 顶部高光：一点点玻璃质感，成本只有一层渐变
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f),
                                    androidx.compose.ui.graphics.Color.Transparent,
                                )
                            ),
                            androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
                        ),
                )
                val density = LocalDensity.current
                val barWidth = maxWidth
                // 正常情况下 6 个 Tab 全部铺满；屏幕太窄时才退化成横向滑动
                val itemWidth = (barWidth / tabs.size).coerceAtLeast(58.dp)
                val totalWidth = itemWidth * tabs.size
                val indicatorWidth = itemWidth
                val indicatorX by animateDpAsState(
                    targetValue = itemWidth * selectedIndex,
                    animationSpec = animationSpec,
                    label = "indicator_x",
                )

                val scrollState = rememberScrollState()
                val viewportPx = with(density) { barWidth.toPx() }

                // 选中项滚进视野中间
                LaunchedEffect(selectedIndex, barWidth, scrollState.maxValue) {
                    val startPx = with(density) { indicatorX.toPx() }
                    val widthPx = with(density) { indicatorWidth.toPx() }
                    val target = (startPx - (viewportPx - widthPx) / 2f)
                        .coerceIn(0f, scrollState.maxValue.toFloat())
                    scrollState.animateScrollTo(target.toInt())
                }

                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .horizontalScroll(scrollState),
                ) {
                    Box(
                        modifier = Modifier
                            .width(totalWidth.coerceAtLeast(barWidth))
                            .fillMaxHeight(),
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorX)
                                .width(indicatorWidth)
                                .fillMaxHeight()
                                .padding(horizontal = 4.dp, vertical = 9.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        )

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val haptics = LocalHapticFeedback.current
                            tabs.forEachIndexed { index, tab ->
                                val selected = index == selectedIndex
                                Column(
                                    modifier = Modifier
                                        .width(itemWidth)
                                        .fillMaxHeight()
                                        .selectable(
                                            selected = selected,
                                            role = Role.Tab,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                        ) {
                                            if (!selected) {
                                                haptics.performHapticFeedback(
                                                    HapticFeedbackType.TextHandleMove
                                                )
                                                onSelect(tab)
                                            }
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.onIcon else tab.offIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(if (selected) 23.dp else 22.dp),
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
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
