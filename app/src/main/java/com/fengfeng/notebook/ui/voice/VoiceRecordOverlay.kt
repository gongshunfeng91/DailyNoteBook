package com.fengfeng.notebook.ui.voice

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

private const val DragThreshold = 80f
private val ActionRed = Color(0xFFE5484D)
private val ActionGreen = Color(0xFF07C160)

/**
 * 按住说话的录音 HUD。
 *
 * 设计要点：
 * - 从底部升起一块卡片，视线集中在一个地方，不再用悬浮圆圈；
 * - 卡片里依次是：录音计时、声浪、当前动作说明、两个可拖选的动作；
 * - 左右拖动时卡片轻微跟手位移，对应按钮填充高亮，松手生效；
 * - 计时用等宽数字，声浪是对称圆头竖条。
 */
@Composable
fun VoiceRecordOverlay(dragX: Float, amplitude: Float = 0f) {
    val cancelActive = dragX <= -DragThreshold
    val transcribeActive = dragX >= DragThreshold
    val actionText = when {
        cancelActive -> "松开手指，放弃这段录音"
        transcribeActive -> "松开手指，先编辑再发送"
        else -> "松开手指，直接发送"
    }
    val accent = when {
        cancelActive -> ActionRed
        transcribeActive -> ActionGreen
        else -> MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(enabled = true, onClick = {}),
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 92.dp)
                .fillMaxWidth()
                .offset(x = (dragX * 0.12f).dp.coerceIn((-14).dp, 14.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp,
            border = BorderStroke(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                RecordingHeader(accent = accent)
                Spacer(Modifier.height(16.dp))
                Waveform(color = accent, amplitude = amplitude)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionChip(
                        icon = Icons.Outlined.Close,
                        label = "取消",
                        trailing = "←",
                        active = cancelActive,
                        activeColor = ActionRed,
                        modifier = Modifier.weight(1f),
                    )
                    ActionChip(
                        icon = Icons.Outlined.Edit,
                        label = "编辑",
                        trailing = "→",
                        active = transcribeActive,
                        activeColor = ActionGreen,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordingHeader(accent: Color) {
    var seconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            seconds += 1
        }
    }

    val transition = rememberInfiniteTransition(label = "rec_dot")
    val dotScale by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "rec_dot_scale",
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .scale(dotScale)
                .background(accent, CircleShape),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "正在录音",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "%02d:%02d".format(seconds / 60, seconds % 60),
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            color = accent,
        )
    }
}

/** 声浪：对称圆头竖条，中间高两侧低，随时间轻微起伏 */
@Composable
private fun Waveform(color: Color, amplitude: Float) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerY = size.height / 2
            val barWidth = 3.dp.toPx()
            val gap = 7.dp.toPx()
            val count = (size.width / gap).toInt().coerceAtMost(33)
            val startX = (size.width - (count - 1) * gap) / 2
            for (i in 0 until count) {
                val distance = abs(i - (count - 1) / 2f) / ((count - 1) / 2f).coerceAtLeast(1f)
                val envelope = 1f - distance * 0.65f
                val wave = 0.45f + 0.55f * abs(sin(phase + i * 0.42f))
                val level = 0.35f + 0.65f * amplitude.coerceIn(0f, 1f)
                val h = (8 + 40 * envelope * wave * level).dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(startX + i * gap, centerY - h / 2),
                    end = Offset(startX + i * gap, centerY + h / 2),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun ActionChip(
    icon: ImageVector,
    label: String,
    trailing: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
) {
    val container by animateColorAsState(
        targetValue = if (active) activeColor else Color.Transparent,
        animationSpec = tween(140),
        label = "chip_container",
    )
    val contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = container,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) activeColor else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = contentColor,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = trailing,
                fontSize = 13.sp,
                color = contentColor.copy(alpha = 0.7f),
            )
        }
    }
}
