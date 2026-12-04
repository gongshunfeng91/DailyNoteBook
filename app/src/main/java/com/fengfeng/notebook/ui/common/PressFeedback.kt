package com.fengfeng.notebook.ui.common

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * 按压回弹：按下时轻微缩小，松手弹回。
 *
 * 只对「整行/整块可点」的元素使用（列表行、胶囊按钮），
 * 缩到 0.97，弹簧刚度高一点，跟手但不过分。
 */
@Composable
fun Modifier.pressFeedback(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            stiffness = 900f,
            dampingRatio = Spring.DampingRatioMediumBouncy,
        ),
        label = "press_scale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * 滚动渐显：首次进入组合时淡入并轻微上浮。
 *
 * 只动 alpha 和 translationY，不改布局尺寸，列表不会因为动画抖一下。
 */
@Composable
fun Modifier.revealOnFirstComposition(): Modifier {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(240),
        label = "reveal_alpha",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (shown) 0f else 18f,
        animationSpec = tween(240),
        label = "reveal_offset",
    )
    return this.graphicsLayer {
        this.alpha = alpha
        translationY = offsetY
    }
}
