package com.fengfeng.notebook.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import com.fengfeng.notebook.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fengfeng.notebook.ui.theme.StatusFailed
import com.fengfeng.notebook.ui.theme.StatusPending
import com.fengfeng.notebook.ui.theme.StatusSynced
import com.fengfeng.notebook.ui.theme.StatusSyncing

/** 页面左右边距统一 16 */
private val PagePadding = 16.dp

/** 分组标题：13 号灰字，上留白 24、下留白 8 */
@Composable
fun GroupHeader(
    text: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = PagePadding + 4.dp, end = PagePadding, top = 24.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (trailing != null) {
            Spacer(Modifier.weight(1f))
            trailing()
        }
    }
}

/** 骨架占位条：和真实内容同尺寸，数据到达后原位替换 */
@Composable
fun SkeletonBar(
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width, height)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

/** 骨架行：左右两块灰条，高度对齐 InfoRow */
@Composable
fun SkeletonRow(labelWidth: androidx.compose.ui.unit.Dp = 64.dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonBar(labelWidth)
        Spacer(Modifier.weight(1f))
        SkeletonBar(56.dp)
    }
}

/** 吸顶用分组头：加一层页面底色，滚动时内容不会从字缝里透出来 */
@Composable
fun StickyGroupHeader(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
    ) {
        GroupHeader(text)
    }
}

/** 长按删除的小弹层：白色底、40dp 高，只放一个「删除」 */
@Composable
fun DeletePopup(onDismiss: () -> Unit, onDelete: () -> Unit) {
    androidx.compose.ui.window.Popup(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.PopupProperties(focusable = true),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 8.dp,
        ) {
            Text(
                text = "删除",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .widthIn(min = 112.dp)
                    .clickable { onDelete() }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            )
        }
    }
}

/** 分组容器：白底、圆角 12、无阴影、无边框 */
@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column { content() }
    }
}

/** 钓鱼种类图标：有素材按素材显示，否则用底部菜单的钓鱼图标 */
@Composable
fun FishSpeciesIcon(
    name: String = "",
    iconKey: String = "",
    modifier: Modifier = Modifier,
) {
    FishIcon(
        name = name,
        selected = true,
        iconKey = iconKey,
        modifier = modifier,
    )
}

/**
 * 标准列表行：图标 20 + 主文本 15 + 辅助 13 + 右侧内容。
 * 高度至少 56，满足 44 的点击下限。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListRow(
    title: String,
    titleBadge: String? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleStyle: androidx.compose.ui.text.TextStyle? = null,
    subtitleColor: Color? = null,
    icon: ImageVector? = null,
    categoryName: String? = null,
    categoryUsage: String = "",
    sportName: String? = null,
    sportIconKey: String = "",
    fishSpecies: String? = null,
    fishIconKey: String = "",
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailing: @Composable (() -> Unit)? = null,
    showDivider: Boolean = false,
    onClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var pressPoint by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    Box(modifier = modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressFeedback(interactionSource)
            .indication(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
            )
            .pointerInput(onClick, onDelete) {
                detectTapGestures(
                    onPress = { offset ->
                        interactionSource.emit(PressInteraction.Press(offset))
                        tryAwaitRelease()
                        interactionSource.emit(PressInteraction.Release(PressInteraction.Press(offset)))
                    },
                    onTap = { onClick?.invoke() },
                    onLongPress = { offset ->
                        if (onDelete != null) {
                            pressPoint = offset
                            menuOpen = true
                        }
                    },
                )
            }
            .heightIn(min = 56.dp)
            .padding(start = PagePadding, end = PagePadding, top = 10.dp, bottom = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (categoryName != null) {
                CategoryIcon(
                    name = categoryName,
                    selected = true,
                    usage = categoryUsage,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(Modifier.width(12.dp))
            } else if (sportName != null) {
                SportIcon(
                    name = sportName,
                    selected = true,
                    iconKey = sportIconKey,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(Modifier.width(12.dp))
            } else if (fishSpecies != null) {
                FishSpeciesIcon(
                    name = fishSpecies,
                    iconKey = fishIconKey,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(Modifier.width(12.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = iconTint,
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (titleBadge != null) {
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(
                                width = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Text(
                                text = titleBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 3.dp),
                            )
                        }
                    }
                }
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = subtitleStyle ?: MaterialTheme.typography.bodySmall,
                        color = subtitleColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        }
        if (showDivider) {
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }

    if (onDelete != null) {
        Box(
            modifier = Modifier.offset(
                x = with(density) { pressPoint.x.toDp() },
                y = with(density) { pressPoint.y.toDp() },
            ),
        ) {
            if (menuOpen) {
                DeletePopup(
                    onDismiss = { menuOpen = false },
                    onDelete = {
                        menuOpen = false
                        onDelete()
                    },
                )
            }
        }
    }
    }
}

/** 兼容旧调用：设置卡片（视觉与 GroupCard 一致） */
@Composable
fun SectionCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            if (trailing == null) {
                GroupHeader(title)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    trailing()
                }
            }
        }
        GroupCard { content() }
    }
}

/** 一行「标签 — 值」，高度 44+ */
@Composable
fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(horizontal = PagePadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            maxLines = 1,
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun RowDivider(startPadding: Int = 16) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startPadding.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** 状态圆点 + 文案（13 号） */
@Composable
fun StatusDot(status: String) {
    val (color, text) = when (status) {
        "DONE" -> StatusSynced to "已同步"
        "UPLOADING", "UPLOADED" -> StatusSyncing to "同步中"
        "FAILED" -> StatusFailed to "上传失败"
        "MISSING" -> StatusFailed to "文件已丢失"
        "DELETED" -> StatusPending to "已删除"
        else -> StatusPending to "未同步"
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, RoundedCornerShape(3.dp))
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

/** 空状态：48 图标 + 17 标题 + 13 说明 */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (description != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 居中的加载态 */
@Composable
fun LoadingState(text: String = "加载中…") {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** 页面底部唯一的实心主按钮 */
@Composable
fun PrimaryActionBar(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = PagePadding, vertical = 8.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        contentPadding = PaddingValues(vertical = 12.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** 页面级水平边距 */
val ContentPadding = PaddingValues(horizontal = PagePadding, vertical = 12.dp)

/** 数字展示：22 号等宽感 */
@Composable
fun BigNumber(
    value: String,
    label: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
    valueFontSize: androidx.compose.ui.unit.TextUnit? = null,
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFeatureSettings = "tnum",
                fontSize = valueFontSize ?: MaterialTheme.typography.headlineSmall.fontSize,
                lineHeight = valueFontSize?.let { it * 1.25f } ?: MaterialTheme.typography.headlineSmall.lineHeight,
            ),
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
