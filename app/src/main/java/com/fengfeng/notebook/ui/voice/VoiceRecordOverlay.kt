package com.fengfeng.notebook.ui.voice

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.sin

private val DragThreshold = 80f
private val WechatGreen = Color(0xFF95EC69)
private val ActionRed = Color(0xFFE5484D)
private val ActionGreen = Color(0xFF07C160)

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
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(enabled = true, onClick = {}),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-72).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WaveformBubble()
            Spacer(Modifier.height(14.dp))
            Text(
                text = actionText,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 30.dp, end = 30.dp, bottom = 46.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OverlayAction(
                icon = Icons.Outlined.Close,
                label = "取消",
                active = cancelActive,
                activeColor = ActionRed,
            )
            Spacer(Modifier.weight(1f))
            SendOrb(active = !cancelActive && !transcribeActive)
            Spacer(Modifier.weight(1f))
            OverlayAction(
                icon = Icons.Outlined.Edit,
                label = "编辑",
                active = transcribeActive,
                activeColor = ActionGreen,
            )
        }
    }
}

@Composable
private fun OverlayAction(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
) {
    val tint = if (active) activeColor else Color.White
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(26.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(text = label, color = tint, fontSize = 13.sp)
    }
}

/** 中间的大圆：默认松手就是发送 */
@Composable
private fun SendOrb(active: Boolean) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .background(
                color = if (active) Color(0xFFF3F0E9) else Color.White.copy(alpha = 0.28f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Check,
            contentDescription = "发送",
            tint = if (active) ActionGreen else Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(36.dp),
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
