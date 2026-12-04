package com.fengfeng.notebook.ui.voice

import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider


/**
 * 语音识别后的文字编辑页。
 *
 * 上方白灰气泡，下方左右两个圆形按钮（取消 / 发送），
 * 图标与「我的」页面保持一致：取消用 Close，发送用 Send。
 */
@Composable
fun VoiceTextDialog(
    initial: String,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit,
) {
    var text by remember(initial) { mutableStateOf(initial) }
    val bubbleColor = MaterialTheme.colorScheme.surfaceVariant
    val bubbleText = MaterialTheme.colorScheme.onSurface

    // 键盘弹出时让内容上移，取消/发送才点得到
    val view = LocalView.current
    LaunchedEffect(Unit) {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@LaunchedEffect
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .imePadding()
                .clickable(enabled = true, onClick = {}),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = bubbleColor,
                    shadowElevation = 6.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 128.dp, max = 260.dp)
                            .padding(20.dp),
                        textStyle = TextStyle(color = bubbleText, fontSize = 18.sp),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    )
                }

                // 气泡下方的小尾巴：加宽加高，尖端带圆角
                Canvas(
                    modifier = Modifier
                        .size(width = 42.dp, height = 20.dp)
                        .offset(y = (-10).dp),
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
                    drawPath(path = tail, color = bubbleColor)
                }

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    DialogAction(
                        icon = Icons.Outlined.Close,
                        label = "取消",
                        enabled = true,
                    ) { onDismiss() }
                    DialogAction(
                        icon = Icons.Outlined.Send,
                        label = "发送",
                        enabled = text.isNotBlank(),
                    ) { onSend(text) }
                }
            }
        }
    }
}

/** 和长按浮层同款：圆形边框 + 图标 + 下方文字 */
@Composable
private fun DialogAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    }
    Column(
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .border(1.5.dp, accent.copy(alpha = 0.35f), CircleShape),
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
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.4f),
            fontSize = 13.sp,
        )
    }
}
