package com.fengfeng.notebook.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.fengfeng.notebook.R

/** 鱼种图标。没有素材时使用底部菜单的钓鱼图标。 */
@DrawableRes
fun fishIconRes(
    name: String,
    selected: Boolean = false,
    iconKey: String = "",
): Int {
    val key = iconKey.ifBlank { name }
    return when (key) {
        "鲤鱼" -> if (selected) R.drawable.ic_fish_00_on else R.drawable.ic_fish_00_off
        "青鱼" -> if (selected) R.drawable.ic_fish_01_on else R.drawable.ic_fish_01_off
        "草鱼" -> if (selected) R.drawable.ic_fish_02_on else R.drawable.ic_fish_02_off
        "土凤" -> if (selected) R.drawable.ic_fish_03_on else R.drawable.ic_fish_03_off
        "鲫鱼" -> if (selected) R.drawable.ic_fish_04_on else R.drawable.ic_fish_04_off
        "小鱼" -> if (selected) R.drawable.ic_fish_05_on else R.drawable.ic_fish_05_off
        "三角峰" -> if (selected) R.drawable.ic_fish_06_on else R.drawable.ic_fish_06_off
        "大口鲶" -> if (selected) R.drawable.ic_fish_07_on else R.drawable.ic_fish_07_off
        "钳鱼" -> if (selected) R.drawable.ic_fish_08_on else R.drawable.ic_fish_08_off
        "船丁鱼" -> if (selected) R.drawable.ic_fish_09_on else R.drawable.ic_fish_09_off
        "白条" -> if (selected) R.drawable.ic_fish_10_on else R.drawable.ic_fish_10_off
        "麻杆" -> if (selected) R.drawable.ic_fish_11_on else R.drawable.ic_fish_11_off
        "太阳鱼" -> if (selected) R.drawable.ic_fish_12_on else R.drawable.ic_fish_12_off
        "螃蟹" -> if (selected) R.drawable.ic_fish_13_on else R.drawable.ic_fish_13_off
        "泥鳅" -> if (selected) R.drawable.ic_fish_14_on else R.drawable.ic_fish_14_off
        "裸斑" -> if (selected) R.drawable.ic_fish_15_on else R.drawable.ic_fish_15_off
        "鲶鱼" -> if (selected) R.drawable.ic_fish_16_on else R.drawable.ic_fish_16_off
        "黄辣丁" -> if (selected) R.drawable.ic_fish_17_on else R.drawable.ic_fish_17_off
        "川丁鱼" -> if (selected) R.drawable.ic_fish_18_on else R.drawable.ic_fish_18_off
        "茶鲤" -> if (selected) R.drawable.ic_fish_19_on else R.drawable.ic_fish_19_off
        "串子" -> if (selected) R.drawable.ic_fish_20_on else R.drawable.ic_fish_20_off
        "鲢鱼" -> if (selected) R.drawable.ic_fish_21_on else R.drawable.ic_fish_21_off
        "白鲢" -> if (selected) R.drawable.ic_fish_22_on else R.drawable.ic_fish_22_off
        "金鱼" -> if (selected) R.drawable.ic_fish_23_on else R.drawable.ic_fish_23_off
        "桃花" -> if (selected) R.drawable.ic_fish_24_on else R.drawable.ic_fish_24_off
        "翘嘴" -> if (selected) R.drawable.ic_fish_25_on else R.drawable.ic_fish_25_off
        "鲈鱼" -> if (selected) R.drawable.ic_fish_26_on else R.drawable.ic_fish_26_off
        "鳊鱼" -> if (selected) R.drawable.ic_fish_27_on else R.drawable.ic_fish_27_off
        "鳙鱼" -> if (selected) R.drawable.ic_fish_28_on else R.drawable.ic_fish_28_off
        "鳜鱼" -> if (selected) R.drawable.ic_fish_29_on else R.drawable.ic_fish_29_off
        "黄颡鱼" -> if (selected) R.drawable.ic_fish_30_on else R.drawable.ic_fish_30_off
        "黑鱼" -> if (selected) R.drawable.ic_fish_31_on else R.drawable.ic_fish_31_off
        "其他" -> if (selected) R.drawable.ic_fish_00_on else R.drawable.ic_fish_00_off
        "空军" -> if (selected) R.drawable.ic_fish_00_on else R.drawable.ic_fish_00_off
        // 没匹配到专用素材时也用鲤鱼，保持整套图标风格一致
        else -> if (selected) R.drawable.ic_fish_00_on else R.drawable.ic_fish_00_off
    }
}

/** 可选鱼种图标名称（按云表排序号，没有素材的使用默认图标） */
val FISH_ICON_NAMES: List<String> = listOf(
    "默认",
    "鲤鱼",
    "青鱼",
    "草鱼",
    "土凤",
    "鲫鱼",
    "小鱼",
    "三角峰",
    "大口鲶",
    "钳鱼",
    "船丁鱼",
    "白条",
    "麻杆",
    "太阳鱼",
    "螃蟹",
    "泥鳅",
    "裸斑",
    "鲶鱼",
    "黄辣丁",
    "川丁鱼",
    "茶鲤",
    "串子",
    "鲢鱼",
    "白鲢",
    "金鱼",
    "桃花",
    "其他",
    "空军",
    "翘嘴",
    "鲈鱼",
    "鳊鱼",
    "鳙鱼",
    "鳜鱼",
    "黄颡鱼",
    "黑鱼",
)

/** 直接绘制鱼种图标，保留 PNG 原色 */
@Composable
fun FishIcon(
    name: String = "",
    selected: Boolean = false,
    iconKey: String = "",
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(fishIconRes(name, selected, iconKey)),
        contentDescription = null,
        modifier = modifier,
        tint = Color.Unspecified,
    )
}
