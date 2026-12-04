package com.fengfeng.notebook.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * 对勾描边：完成时从左下到右上把勾画出来，而不是突然出现。
 */
@Composable
fun AnimatedCheck(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    strokeWidth: Float = 2f,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.26f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.70f)
            lineTo(w * 0.76f, h * 0.32f)
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val partial = Path()
        measure.getSegment(0f, measure.length * progress.value, partial, true)
        drawPath(
            path = partial,
            color = tint,
            style = Stroke(width = strokeWidth.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

/**
 * 拉伸开关：按下时圆点先被拉成胶囊，松手回圆。
 *
 * Material3 的 Switch 没有这段形变，单独做一个；轨道与圆形都跟主题色走。
 */
@Composable
fun StretchySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val trackWidth = 52.dp
    val trackHeight = 32.dp
    val thumbSize = 26.dp
    val stretchSize = 38.dp
    val padding = 3.dp

    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) stretchSize else thumbSize,
        animationSpec = spring(stiffness = 700f, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "switch_thumb_width",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) {
            trackWidth - padding * 2 - thumbWidth
        } else {
            0.dp
        },
        animationSpec = spring(stiffness = 700f, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "switch_thumb_offset",
    )

    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .clip(CircleShape)
            .background(
                androidx.compose.animation.animateColorAsState(
                    targetValue = if (checked && enabled) {
                        androidx.compose.material3.MaterialTheme.colorScheme.primary
                    } else {
                        androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                    },
                    animationSpec = androidx.compose.animation.core.tween(180),
                    label = "switch_track",
                ).value
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(start = padding)
                .offset(x = thumbOffset)
                .size(thumbWidth, thumbSize)
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    if (enabled) {
                        Color.White
                    } else {
                        Color.White.copy(alpha = 0.7f)
                    }
                ),
        )
    }
}
