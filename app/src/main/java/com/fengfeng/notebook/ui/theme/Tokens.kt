package com.fengfeng.notebook.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 设计基线：间距、圆角、动效时长。
 *
 * 与 docs/APP UI开发要求.md 对齐——所有页面只用这几档，
 * 避免各处出现 11dp / 13dp 这类随手写的数值。
 */
object Space {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp

    /** 页面左右边距 */
    val page: Dp = 16.dp
}

object Radius {
    val xs: Dp = 6.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val pill: Dp = 999.dp
}

object Motion {
    /** 按下/抬起等即时反馈 */
    const val press: Int = 90

    /** 常规过渡：指示器、展开收起 */
    const val normal: Int = 220

    /** 页面级过渡 */
    const val page: Int = 320

    /** 选中指示器弹簧刚度：偏硬，跟手不拖沓 */
    const val springStiffness: Float = 520f
}

/** 悬浮导航/玻璃材质的透明度 */
object Glass {
    const val barAlpha: Float = 0.94f
    const val borderAlpha: Float = 0.55f
}
