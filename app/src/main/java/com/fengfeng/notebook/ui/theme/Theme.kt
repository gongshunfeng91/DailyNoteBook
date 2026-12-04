package com.fengfeng.notebook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 设计系统（iOS 极简工具风，参考 Linear / Apple Health）
 *
 * 颜色：
 *   主色 #2563EB · 背景 #F7F8FA · 卡片 #FFFFFF
 *   文字主色 #111827 · 次色 #6B7280 · 分隔线 #E5E7EB
 * 字号：22 / 17 / 15 / 13，四级别再细分
 * 间距：4 / 8 / 12 / 16 / 24 / 32，页面左右边距 16
 * 圆角：卡片 12 · 按钮 10 · 输入框 10
 */
/** 微信记账簿同款绿 */
val BrandBlue = Color(0xFF07C160)
val BrandBlueDark = Color(0xFF059A4C)

/** 头部绿色区（比主色浅一档） */
val HeaderGreen = Color(0xFF3EB575)

/** 深色模式下的头部绿：压暗、降饱和，避免整块荧光绿抢眼 */
val HeaderGreenDeep = Color(0xFF1E5238)

/** 深色模式下「入账」的琥珀头部 */
val HeaderAmber = Color(0xFFD59A22)
val HeaderAmberDeep = Color(0xFF6E4E12)

val InkPrimary = Color(0xFF111827)
val InkSecondary = Color(0xFF6B7280)
val LineColor = Color(0xFFEDEFF2)
val PageBackground = Color(0xFFF7F8FA)

/** 状态色（语义固定，不随主色变） */
val StatusSynced = Color(0xFF07C160)
val StatusSyncing = Color(0xFF3EB575)
val StatusPending = Color(0xFF9CA3AF)
val StatusFailed = Color(0xFFDC2626)

/**
 * 金额语义色：
 * 支出 #63B37B（柔绿）· 入账 #F0B73C（琥珀）· 不计入收支 #7888AA（灰蓝）
 */
val AmountExpense = Color(0xFF63B37B)
val AmountIncome = Color(0xFFF0B73C)
val AmountNeutral = Color(0xFF7888AA)

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EFFE),
    onPrimaryContainer = BrandBlueDark,
    secondary = InkPrimary,
    onSecondary = Color.White,
    background = PageBackground,
    onBackground = InkPrimary,
    surface = Color.White,
    onSurface = InkPrimary,
    surfaceVariant = PageBackground,
    onSurfaceVariant = InkSecondary,
    outline = LineColor,
    outlineVariant = LineColor,
    error = StatusFailed,
)

/**
 * 深色不做纯黑：背景 #121316，卡片比背景亮约 2%，弹层再亮一档，
 * 层级靠明度差 + 细描边，而不是大黑影。
 */
private val DarkColors = darkColorScheme(
    primary = Color(0xFF5BD08A),
    onPrimary = Color(0xFF06240F),
    primaryContainer = Color(0xFF123A21),
    onPrimaryContainer = Color(0xFFD7F5E3),
    secondary = Color(0xFFC9CED6),
    onSecondary = Color(0xFF14161A),
    background = Color(0xFF121316),
    onBackground = Color(0xFFE7E9EC),
    surface = Color(0xFF191C20),
    onSurface = Color(0xFFE7E9EC),
    surfaceVariant = Color(0xFF23272D),
    onSurfaceVariant = Color(0xFF9AA1AA),
    outline = Color(0xFF3A4048),
    outlineVariant = Color(0xFF2B3037),
    error = Color(0xFFF87171),
)

/** 只有四档字号：22 大标题 / 17 标题 / 15 正文 / 13 辅助 */
private val AppTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
)

/**
 * 深色模式字重整体降一档：亮色背景上的白字更「重」，
 * 深色背景若沿用原字重会显得糊、发胖。
 */
private val AppTypographyDark = AppTypography.copy(
    headlineSmall = AppTypography.headlineSmall.copy(fontWeight = FontWeight.Medium),
    titleLarge = AppTypography.titleLarge.copy(fontWeight = FontWeight.Medium),
    titleMedium = AppTypography.titleMedium.copy(fontWeight = FontWeight.Normal),
    titleSmall = AppTypography.titleSmall.copy(fontWeight = FontWeight.Normal),
    labelLarge = AppTypography.labelLarge.copy(fontWeight = FontWeight.Normal),
    labelMedium = AppTypography.labelMedium.copy(fontWeight = FontWeight.Normal),
)

/** 统一圆角档位，卡片 12 / 弹层 20 / 胶囊走全圆 */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.xs),
    small = RoundedCornerShape(Radius.sm),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.lg),
    extraLarge = RoundedCornerShape(Radius.xl),
)

/** 模块头部配色：深色模式统一压暗一档，避免整块荧光绿 */
@Composable
fun moduleHeaderColor(amber: Boolean = false): Color {
    val dark = isSystemInDarkTheme()
    return when {
        amber && dark -> HeaderAmberDeep
        amber -> HeaderAmber
        dark -> HeaderGreenDeep
        else -> HeaderGreen
    }
}

@Composable
fun FengfengTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = if (darkTheme) AppTypographyDark else AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
