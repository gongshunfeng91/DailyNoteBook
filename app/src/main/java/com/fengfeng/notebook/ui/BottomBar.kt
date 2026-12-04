package com.fengfeng.notebook.ui

import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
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
    @DrawableRes val offIcon: Int,
    @DrawableRes val onIcon: Int,
)

/**
 * 悬浮式底部导航。
 *
 * 按 Apple HIG 的 tab bar 调整：
 * - 每个 Tab 都保留文字标签（自绘图标不够眼熟，只留图标会丢可发现性）；
 * - 选中项略宽，图标保持原色，标签用墨色保证 4.5:1 对比度；
 * - 选中背景是独立圆角滑块，切换时沿轨道滑动；
 * - 上滑收起、下滑恢复；
 * - 系统关闭动画时长时直接跳变，尊重减弱动效设置。
 */
@Composable
fun FengfengBottomBar(
    tabs: List<Tab>,
    selectedRoute: String?,
    hidden: Boolean,
    onSelect: (Tab) -> Unit,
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
    val totalHeight = barHeight + 8.dp + navBottom
    val collapse by animateDpAsState(
        targetValue = if (hidden) 0.dp else totalHeight,
        animationSpec = animationSpec,
        label = "bar_collapse",
    )
    val progress = if (totalHeight.value <= 0f) {
        1f
    } else {
        (collapse.value / totalHeight.value).coerceIn(0f, 1f)
    }

    Box(modifier = modifier.fillMaxWidth().height(collapse)) {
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
                val selectedWidth = 84.dp
                val normalWidth = ((maxWidth - selectedWidth) / (tabs.size - 1).coerceAtLeast(1))
                    .coerceAtLeast(40.dp)

                val widths = tabs.indices.map { index ->
                    animateDpAsState(
                        targetValue = if (index == selectedIndex) selectedWidth else normalWidth,
                        animationSpec = animationSpec,
                        label = "tab_w_$index",
                    )
                }
                val indicatorX = widths.take(selectedIndex)
                    .fold(0.dp) { acc, animated -> acc + animated.value }
                val indicatorWidth = widths[selectedIndex].value

                Box(
                    modifier = Modifier
                        .offset(x = indicatorX)
                        .width(indicatorWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 3.dp, vertical = 9.dp)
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
                                .width(widths[index].value)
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
                                painter = painterResource(
                                    if (selected) tab.onIcon else tab.offIcon,
                                ),
                                contentDescription = tab.label,
                                modifier = Modifier.size(if (selected) 23.dp else 22.dp),
                                tint = Color.Unspecified,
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
