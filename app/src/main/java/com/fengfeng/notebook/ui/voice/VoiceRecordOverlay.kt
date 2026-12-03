package com.fengfeng.notebook.ui.voice

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Path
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
            .background(Color.Black.copy(alpha = 0.66f))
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
                .padding(start = 40.dp, end = 40.dp, bottom = 84.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            OverlayAction(
                icon = Icons.Outlined.Close,
                label = "取消",
                active = cancelActive,
                activeColor = ActionRed,
            )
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
    val accent = if (active) activeColor else MaterialTheme.colorScheme.primary
    val borderColor = if (active) activeColor else Color.White.copy(alpha = 0.32f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .border(width = 1.5.dp, color = borderColor, shape = CircleShape)
                .background(Color.Black.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) activeColor else Color.White,
            fontSize = 13.sp,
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
        // 小尾巴：和编辑页同款的平滑水滴形，尖端带圆角
        Canvas(
            modifier = Modifier
                .size(width = 34.dp, height = 16.dp)
                .offset(y = (-8).dp),
        ) {
            val w = size.width
            val h = size.height
            val tail = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                cubicTo(w * 0.70f, h * 0.10f, w * 0.62f, h * 0.58f, w * 0.55f, h * 0.94f)
                quadraticBezierTo(w * 0.52f, h, w * 0.47f, h * 0.92f)
                cubicTo(w * 0.36f, h * 0.55f, w * 0.26f, h * 0.10f, 0f, 0f)
                close()
            }
            drawPath(path = tail, color = WechatGreen)
        }
    }
}
