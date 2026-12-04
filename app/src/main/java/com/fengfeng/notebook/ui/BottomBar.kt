package com.fengfeng.notebook.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.res.painterResource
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
 * 悬浮式底部导航：
 * - 选中项展开显示图标 + 文字，其余收缩为纯图标；
 * - 选中背景是一块独立的圆角「滑块」，切换时沿轨道平滑滑动；
 * - 上滑隐藏、下滑恢复（由外部的 nestedScroll 驱动 [hidden]）；
 * - 半透明 + 细描边，悬浮在内容之上。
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
    val selectedIndex = tabs.indexOfFirst { it.route == selectedRoute }
        .takeIf { it >= 0 } ?: 0

    // 导航收起时连占位一起让出来，页面底部不会留白
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val barHeight = 64.dp
    val totalHeight = barHeight + 8.dp + navBottom
    val collapse by animateDpAsState(
        targetValue = if (hidden) 0.dp else totalHeight,
        animationSpec = spring(stiffness = Motion.springStiffness),
        label = "bar_collapse",
    )
    val progress = if (totalHeight.value <= 0f) {
        1f
    } else {
        (collapse.value / totalHeight.value).coerceIn(0f, 1f)
    }

    Box(modifier = modifier.fillMaxWidth().height(collapse)) {
    Box(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
            .height(barHeight)
            .offset(y = barHeight * (1f - progress))
            .alpha(progress),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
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
                val selectedWidth = 92.dp
                val normalWidth = ((maxWidth - selectedWidth) / (tabs.size - 1).coerceAtLeast(1))
                    .coerceAtLeast(38.dp)

                val widths = tabs.indices.map { index ->
                    animateDpAsState(
                        targetValue = if (index == selectedIndex) selectedWidth else normalWidth,
                        animationSpec = spring(stiffness = Motion.springStiffness),
                        label = "tab_w_$index",
                    )
                }
                val indicatorX = widths.take(selectedIndex)
                    .fold(0.dp) { acc, animated -> acc + animated.value }
                val indicatorWidth = widths[selectedIndex].value

                // 滑动选中指示器
                Box(
                    modifier = Modifier
                        .offset(x = indicatorX)
                        .width(indicatorWidth)
                        .fillMaxHeight()
                        .padding(vertical = 7.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = index == selectedIndex
                        Row(
                            modifier = Modifier
                                .width(widths[index].value)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { if (!selected) onSelect(tab) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (selected) tab.onIcon else tab.offIcon,
                                ),
                                contentDescription = tab.label,
                                modifier = Modifier.size(if (selected) 22.dp else 24.dp),
                                tint = Color.Unspecified,
                            )
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn() + expandHorizontally(),
                                exit = fadeOut() + shrinkHorizontally(),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 2.dp),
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
}
