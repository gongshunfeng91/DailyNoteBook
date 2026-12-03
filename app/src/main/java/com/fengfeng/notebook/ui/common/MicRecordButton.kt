package com.fengfeng.notebook.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fengfeng.notebook.R
import com.fengfeng.notebook.ui.theme.HeaderGreen
import com.fengfeng.notebook.ui.voice.ReleaseAction
import com.fengfeng.notebook.ui.voice.resolveReleaseAction

/**
 * 麦克风按钮三态：
 * - [IDLE]      可以：绿色静态话筒
 * - [ACTIVE]    按住 / 录音中：绿色话筒 + 外圈光圈扩散循环动画
 * - [DISABLED] 不可用：浅灰话筒 + 禁用斜杠
 */
enum class MicButtonState { IDLE, ACTIVE, DISABLED }

@Composable
fun MicRecordButton(
    state: MicButtonState,
    modifier: Modifier = Modifier,
    ringColor: Color = HeaderGreen,
    /** 外区域自己接管手势时置 false，避免同一按触发两次录音 */
    gestureEnabled: Boolean = true,
    /** 录音光圈画布尺寸；比图标大时允许光圈溢出图标范围 */
    ringSize: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    onPressStart: (() -> Unit)? = null,
    onDrag: ((Float) -> Unit)? = null,
    onRelease: ((ReleaseAction) -> Unit)? = null,
) {
    val iconRes = when (state) {
        MicButtonState.IDLE -> R.drawable.ic_mic_idle
        MicButtonState.ACTIVE -> R.drawable.ic_mic_active
        MicButtonState.DISABLED -> R.drawable.ic_mic_disabled
    }

    Box(
        modifier = modifier
            .then(
                if (gestureEnabled) {
                    Modifier.voicePressGesture(
                        enabled = state != MicButtonState.DISABLED,
                        onPressStart = onPressStart,
                        onDrag = onDrag,
                        onRelease = onRelease,
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (state == MicButtonState.ACTIVE) {
            if (ringSize > 0.dp) {
                RadarRings(
                    color = ringColor,
                    modifier = Modifier
                        .requiredSize(ringSize)
                        .align(Alignment.Center),
                )
            } else {
                RadarRings(color = ringColor, modifier = Modifier.matchParentSize())
            }
        }
        Icon(
            painter = painterResource(iconRes),
            contentDescription = "麦克风",
            modifier = Modifier.matchParentSize(),
            tint = Color.Unspecified,
        )
    }
}

/**
 * 按住说话的触摸手势。
 *
 * 抽成 Modifier 是为了让「图标 + 提示文字」整块区域都能触发录音，
 * 用户按在空白处也有反应，不必精确点到话筒。
 */
fun Modifier.voicePressGesture(
    enabled: Boolean = true,
    onPressStart: (() -> Unit)? = null,
    onDrag: ((Float) -> Unit)? = null,
    onRelease: ((ReleaseAction) -> Unit)? = null,
): Modifier = this.pointerInput(enabled, onPressStart, onDrag, onRelease) {
    if (!enabled) return@pointerInput
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        onPressStart?.invoke()
        var dragX = 0f
        do {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id }
            if (change != null) {
                dragX = change.position.x - down.position.x
                onDrag?.invoke(dragX)
            }
        } while (event.changes.any { it.pressed })
        onRelease?.invoke(resolveReleaseAction(dragX, 80f))
    }
}

/** 话筒外圈两圈错相扩散光圈：半径由内向外扩，透明度同步淡出，无限循环。 */
@Composable
private fun RadarRings(color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "mic_radar")
    val progress1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mic_ring_1",
    )
    val progress2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(offsetMillis = 900),
        ),
        label = "mic_ring_2",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.20f
        val spread = size.minDimension * 0.22f
        val stroke = Stroke(width = 1.5.dp.toPx())

        listOf(progress1, progress2).forEach { p ->
            drawCircle(
                color = color.copy(alpha = 0.35f * (1f - p)),
                radius = baseRadius + spread * p,
                center = center,
                style = stroke,
            )
        }
    }
}
