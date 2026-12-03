package com.fengfeng.notebook.ui.voice

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.sin

private val DragThreshold = 80f
private val WechatGreen = Color(0xFF95EC69)

@Composable
fun VoiceRecordOverlay(dragX: Float) {
    val cancelActive = dragX <= -DragThreshold
    val transcribeActive = dragX >= DragThreshold
    val actionText = when {
        cancelActive -> "松开 取消"
        transcribeActive -> "松开 编辑"
        else -> "松开 发送"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .clickable(enabled = true, onClick = {}),
    ) {
        WaveformBubble(modifier = Modifier.align(Alignment.Center))

        Text(
            text = actionText,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 44.dp),
        )

        ActionCard(
            cancelActive = cancelActive,
            transcribeActive = transcribeActive,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 76.dp),
        )
    }
}

@Composable
private fun WaveformBubble(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "voice_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "voice_wave_phase",
    )

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = WechatGreen,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 4.dp,
        ) {
            Canvas(modifier = Modifier.size(width = 148.dp, height = 48.dp)) {
                val centerY = size.height / 2
                for (i in -8..8) {
                    val x = size.width / 2 + i * 8.dp.toPx()
                    val height = (7 + 14 * abs(sin(phase + i * 0.55f))).dp.toPx()
                    drawLine(
                        color = Color(0xFF3B3B3B),
                        start = Offset(x, centerY - height / 2),
                        end = Offset(x, centerY + height / 2),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .offset(y = (-6).dp)
                .size(14.dp)
                .rotate(45f)
                .background(WechatGreen, RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
private fun ActionCard(
    cancelActive: Boolean,
    transcribeActive: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "按住说话中",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionOption(
                    modifier = Modifier.weight(1f),
                    label = "取消",
                    leadArrow = "←",
                    active = cancelActive,
                    activeColor = Color(0xFFE5484D),
                )
                ActionOption(
                    modifier = Modifier.weight(1f),
                    label = "编辑后发送",
                    trailArrow = "→",
                    active = transcribeActive,
                    activeColor = Color(0xFF07C160),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "左右滑动选择操作，松手生效",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ActionOption(
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    leadArrow: String = "",
    trailArrow: String = "",
) {
    val dark = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (active) activeColor else MaterialTheme.colorScheme.surfaceVariant,
        border = if (active) null else BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadArrow.isNotEmpty()) {
                Text(leadArrow, fontSize = 14.sp, color = if (active) Color.White else dark)
                Spacer(Modifier.size(6.dp))
            }
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (active) Color.White else dark,
            )
            if (trailArrow.isNotEmpty()) {
                Spacer(Modifier.size(6.dp))
                Text(trailArrow, fontSize = 14.sp, color = if (active) Color.White else dark)
            }
        }
    }
}
