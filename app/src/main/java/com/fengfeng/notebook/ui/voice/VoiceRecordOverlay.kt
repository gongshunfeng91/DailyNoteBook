package com.fengfeng.notebook.ui.voice

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.border
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Send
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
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
 * 按住说话的录音 HUD，同时承担「编辑后发送」。
 *
 * 录音态：计时 + 声浪 + 动作说明 + 取消/编辑；
 * 编辑态：[editing] 为 true 时，声浪原位换成文本域，右侧「编辑」变为「发送」，
 * 并隐藏动作说明——以后接实时识别，直接把识别文字塞进同一个文本域即可。
 */
@Composable
fun VoiceRecordOverlay(
    dragX: Float,
    amplitude: Float = 0f,
    liveText: String = "",
    editing: Boolean = false,
    editText: String = "",
    onEditTextChange: (String) -> Unit = {},
    onSend: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    val cancelActive = !editing && dragX <= -DragThreshold
    val transcribeActive = !editing && dragX >= DragThreshold
    val actionText = when {
        cancelActive -> "松开手指，放弃这段录音"
        transcribeActive -> "松开手指，先编辑再发送"
        else -> "松开手指，直接发送"
    }
    val discardProgress = ((-dragX) / DragThreshold).coerceIn(0f, 1f)
    val editProgress = (dragX / DragThreshold).coerceIn(0f, 1f)
    val accent = when {
        cancelActive -> ActionRed
        transcribeActive -> ActionGreen
        else -> MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .imePadding()
            .clickable(enabled = true, onClick = {}),
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = if (editing) 40.dp else 92.dp,
                    bottom = if (editing) 16.dp else 92.dp,
                )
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
                if (editing) {
                    EditHeader(length = editText.length)
                    Spacer(Modifier.height(14.dp))
                    EditField(text = editText, onTextChange = onEditTextChange)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionChip(
                            icon = Icons.Outlined.Close,
                            label = "取消",
                            active = false,
                            activeColor = ActionRed,
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                        )
                        ActionChip(
                            icon = Icons.Outlined.Send,
                            label = "发送",
                            active = false,
                            activeColor = MaterialTheme.colorScheme.primary,
                            filled = true,
                            enabled = editText.isNotBlank(),
                            onClick = onSend,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    RecordingHeader(accent = accent)
                    Spacer(Modifier.height(16.dp))
                    RecordingArea(
                        liveText = liveText,
                        accent = accent,
                        amplitude = amplitude,
                        discardProgress = discardProgress,
                        editProgress = editProgress,
                    )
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
                            active = cancelActive,
                            activeColor = ActionRed,
                            modifier = Modifier.weight(1f),
                        )
                        ActionChip(
                            icon = Icons.Outlined.Edit,
                            label = "编辑",
                            active = transcribeActive,
                            activeColor = ActionGreen,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 录音内容区：默认是实时文字或声浪；
 * 往左拖 → 内容碎成粒子消散（表示即将丢弃）；
 * 往右拖 → 底色变成可编辑的输入框样式。
 */
@Composable
private fun RecordingArea(
    liveText: String,
    accent: Color,
    amplitude: Float,
    discardProgress: Float,
    editProgress: Float,
) {
    val editable = editProgress > 0.15f
    val highlightWave = editable && liveText.isBlank()
    val background by animateColorAsState(
        targetValue = if (highlightWave) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(160),
        label = "rec_area_bg",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .then(
                if (highlightWave) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                    )
                } else {
                    Modifier
                }
            ),
    ) {
        Box(modifier = Modifier.alpha(1f - discardProgress.coerceIn(0f, 1f))) {
            if (liveText.isNotBlank()) {
                LiveText(text = liveText, highlight = editable)
            } else {
                Waveform(color = accent, amplitude = amplitude)
            }
        }

        DissolveParticles(
            progress = discardProgress,
            color = accent,
            modifier = Modifier.matchParentSize(),
        )
    }
}

/** 粒子消散：内容碎成小点向外飘散，透明度先升后降 */
@Composable
private fun DissolveParticles(progress: Float, color: Color, modifier: Modifier = Modifier) {
    if (progress <= 0.02f) return
    // 持续相位：粒子不仅随拖动散开，还会自己飘动、闪烁
    val transition = rememberInfiniteTransition(label = "particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "particle_phase",
    )

    Canvas(modifier = modifier) {
        val random = java.util.Random(7919L)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxRadius = 2.4.dp.toPx()
        val baseAlpha = progress.coerceIn(0f, 1f)
        repeat(96) { index ->
            val x = random.nextFloat() * size.width
            val y = random.nextFloat() * size.height
            val speed = 0.6f + random.nextFloat()
            val dirX = (x - cx) / (size.width / 2f).coerceAtLeast(1f)
            val dirY = (y - cy) / (size.height / 2f).coerceAtLeast(1f)
            val distance = progress * (20f + 46f * random.nextFloat())
            val wobble = sin(phase * speed + index * 0.7f) * 4f
            val lift = kotlin.math.cos(phase * speed * 0.8f + index) * 3f
            val pulse = 0.55f + 0.45f * kotlin.math.sin(phase + index * 0.9f)
            drawCircle(
                color = color.copy(alpha = (baseAlpha * pulse * 0.9f).coerceIn(0f, 1f)),
                radius = maxRadius * (0.5f + random.nextFloat()) * (1f - progress * 0.4f),
                center = Offset(
                    x = x + dirX * distance + wobble,
                    y = y + dirY * distance - progress * 8f + lift,
                ),
            )
        }
    }
}

@Composable
private fun LiveText(text: String, highlight: Boolean = false) {
    var shown by remember { mutableIntStateOf(0) }
    LaunchedEffect(text) {
        if (shown > text.length) shown = text.length
        while (shown < text.length) {
            kotlinx.coroutines.delay(28)
            shown++
        }
    }

    val textBackground by animateColorAsState(
        targetValue = if (highlight) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(160),
        label = "live_text_bg",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(textBackground)
            .then(
                if (highlight) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text.take(if (shown == 0 && text.isNotEmpty()) 1 else shown),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 4,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EditHeader(length: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "识别结果",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "$length 字",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EditField(text: String, onTextChange: (String) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp, max = 180.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp),
    ) {
        if (text.isEmpty()) {
            Text(
                text = "识别到的文字会出现在这里，可以直接改",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        )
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

/** 声浪：对称圆头竖条，中间高两侧低，随时间与真实音量起伏 */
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
            val level = 0.35f + 0.65f * amplitude.coerceIn(0f, 1f)
            for (i in 0 until count) {
                val distance = abs(i - (count - 1) / 2f) / ((count - 1) / 2f).coerceAtLeast(1f)
                val envelope = 1f - distance * 0.65f
                val wave = 0.45f + 0.55f * abs(sin(phase + i * 0.42f))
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
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val container by animateColorAsState(
        targetValue = when {
            filled && enabled -> activeColor
            active -> activeColor
            else -> Color.Transparent
        },
        animationSpec = tween(140),
        label = "chip_container",
    )
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        filled || active -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .height(48.dp)
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(14.dp),
        color = container,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                filled -> Color.Transparent
                active -> activeColor
                else -> MaterialTheme.colorScheme.outlineVariant
            },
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
        }
    }
}
