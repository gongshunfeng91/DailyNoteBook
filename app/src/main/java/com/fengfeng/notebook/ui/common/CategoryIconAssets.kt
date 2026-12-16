package com.fengfeng.notebook.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.fengfeng.notebook.R

/**
 * 分类图标（按支出 / 入账 / 不计入收支分组）。
 * 没有对应素材、或用户新增的分类统一使用「其他」图标。
 */
@DrawableRes
fun categoryIconRes(
    name: String,
    selected: Boolean = false,
    usage: String = "",
    iconKey: String = "",
): Int {
    val group = when (usage) {
        "入账", "收入" -> "入账"
        "不计入", "不计入收支", "通用" -> "不计入收支"
        else -> "支出"
    }
    var effectiveName = iconKey.ifBlank { name }.trim().ifBlank { "其他" }
    if (CATEGORY_ICON_CANDIDATES[group]?.contains(effectiveName) != true) {
        effectiveName = suggestedPresetIcon(effectiveName, group)
    }
    return when ("$group|$effectiveName") {
        "支出|餐饮" -> if (selected) R.drawable.ic_g0_0001_on else R.drawable.ic_g0_0001_off
        "支出|买菜" -> if (selected) R.drawable.ic_g0_0002_on else R.drawable.ic_g0_0002_off
        "支出|垂钓" -> if (selected) R.drawable.ic_g0_0003_on else R.drawable.ic_g0_0003_off
        "支出|交通" -> if (selected) R.drawable.ic_g0_0004_on else R.drawable.ic_g0_0004_off
        "支出|生活缴费" -> if (selected) R.drawable.ic_g0_0005_on else R.drawable.ic_g0_0005_off
        "支出|购物" -> if (selected) R.drawable.ic_g0_0006_on else R.drawable.ic_g0_0006_off
        "支出|工作" -> if (selected) R.drawable.ic_g0_0007_on else R.drawable.ic_g0_0007_off
        "支出|水果" -> if (selected) R.drawable.ic_g0_0008_on else R.drawable.ic_g0_0008_off
        "支出|育儿" -> if (selected) R.drawable.ic_g0_0009_on else R.drawable.ic_g0_0009_off
        "支出|人情往来" -> if (selected) R.drawable.ic_g0_0010_on else R.drawable.ic_g0_0010_off
        "支出|娱乐" -> if (selected) R.drawable.ic_g0_0011_on else R.drawable.ic_g0_0011_off
        "支出|旅行" -> if (selected) R.drawable.ic_g0_0012_on else R.drawable.ic_g0_0012_off
        "支出|还款" -> if (selected) R.drawable.ic_g0_0013_on else R.drawable.ic_g0_0013_off
        "支出|医疗" -> if (selected) R.drawable.ic_g0_0014_on else R.drawable.ic_g0_0014_off
        "支出|服务" -> if (selected) R.drawable.ic_g0_0015_on else R.drawable.ic_g0_0015_off
        "支出|宠物" -> if (selected) R.drawable.ic_g0_0016_on else R.drawable.ic_g0_0016_off
        "支出|转账" -> if (selected) R.drawable.ic_g0_0017_on else R.drawable.ic_g0_0017_off
        "支出|保险" -> if (selected) R.drawable.ic_g0_0018_on else R.drawable.ic_g0_0018_off
        "支出|服饰" -> if (selected) R.drawable.ic_g0_0019_on else R.drawable.ic_g0_0019_off
        "支出|发红包" -> if (selected) R.drawable.ic_g0_0020_on else R.drawable.ic_g0_0020_off
        "支出|公益" -> if (selected) R.drawable.ic_g0_0021_on else R.drawable.ic_g0_0021_off
        "支出|教育" -> if (selected) R.drawable.ic_g0_0022_on else R.drawable.ic_g0_0022_off
        "支出|退还" -> if (selected) R.drawable.ic_g0_0023_on else R.drawable.ic_g0_0023_off
        "支出|亲属卡" -> if (selected) R.drawable.ic_g0_0024_on else R.drawable.ic_g0_0024_off
        "支出|运动" -> if (selected) R.drawable.ic_g0_0025_on else R.drawable.ic_g0_0025_off
        "支出|其他" -> if (selected) R.drawable.ic_g0_0026_on else R.drawable.ic_g0_0026_off
        "入账|工资" -> if (selected) R.drawable.ic_g1_0027_on else R.drawable.ic_g1_0027_off
        "入账|奖金" -> if (selected) R.drawable.ic_g1_0028_on else R.drawable.ic_g1_0028_off
        "入账|收转账" -> if (selected) R.drawable.ic_g1_0029_on else R.drawable.ic_g1_0029_off
        "入账|收红包" -> if (selected) R.drawable.ic_g1_0030_on else R.drawable.ic_g1_0030_off
        "入账|退款" -> if (selected) R.drawable.ic_g1_0031_on else R.drawable.ic_g1_0031_off
        "入账|商家转账" -> if (selected) R.drawable.ic_g1_0032_on else R.drawable.ic_g1_0032_off
        "入账|生意" -> if (selected) R.drawable.ic_g1_0033_on else R.drawable.ic_g1_0033_off
        "入账|还款" -> if (selected) R.drawable.ic_g1_0034_on else R.drawable.ic_g1_0034_off
        "入账|人情往来" -> if (selected) R.drawable.ic_g1_0035_on else R.drawable.ic_g1_0035_off
        "入账|其他" -> if (selected) R.drawable.ic_g1_0036_on else R.drawable.ic_g1_0036_off
        "不计入收支|转媳妇" -> if (selected) R.drawable.ic_g2_0037_on else R.drawable.ic_g2_0037_off
        "不计入收支|转老公" -> if (selected) R.drawable.ic_g2_0038_on else R.drawable.ic_g2_0038_off
        "不计入收支|借还款" -> if (selected) R.drawable.ic_g2_0039_on else R.drawable.ic_g2_0039_off
        "不计入收支|理财" -> if (selected) R.drawable.ic_g2_0040_on else R.drawable.ic_g2_0040_off
        "不计入收支|其他" -> if (selected) R.drawable.ic_g2_0041_on else R.drawable.ic_g2_0041_off
        else -> if (selected) R.drawable.ic_cat_other_on else R.drawable.ic_cat_other_off
    }
}

/** 直接绘制分类图标；tint 传 Color.Unspecified 保留 PNG 原色 */
@Composable
fun CategoryIcon(
    name: String,
    selected: Boolean = false,
    usage: String = "",
    iconKey: String = "",
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    Icon(
        painter = painterResource(categoryIconRes(name, selected, usage, iconKey)),
        contentDescription = null,
        modifier = modifier,
        tint = tint,
    )
}

/** 按名称关键词猜一个最接近的内置分类图标名，供新增分类的默认图标使用 */
fun suggestedPresetIcon(name: String, usage: String = ""): String {
    val group = when (usage) {
        "入账", "收入" -> "入账"
        "不计入", "不计入收支", "通用" -> "不计入收支"
        else -> "支出"
    }
    val candidates = CATEGORY_ICON_CANDIDATES[group].orEmpty()
    val n = name.trim()
    val guess = when {
        group == "入账" -> when {
            n.contains("工资") || n.contains("薪") -> "工资"
            n.contains("奖") || n.contains("公积") || n.contains("补贴") || n.contains("报销") -> "奖金"
            n.contains("分红") || n.contains("利息") || n.contains("理财") || n.contains("基金") || n.contains("股票") -> "生意"
            n.contains("红包") -> "收红包"
            n.contains("退") -> "退款"
            n.contains("还") || n.contains("借") -> "还款"
            n.contains("转") -> "收转账"
            else -> "其他"
        }
        group == "不计入收支" -> when {
            n.contains("理财") || n.contains("基金") || n.contains("股票") -> "理财"
            n.contains("借") || n.contains("还") -> "借还款"
            n.contains("转") -> "转媳妇"
            else -> "其他"
        }
        else -> when {
            n.contains("贷") || n.contains("还款") || n.contains("房贷") || n.contains("车贷") -> "还款"
            n.contains("房") || n.contains("租") || n.contains("水") || n.contains("电") ||
                n.contains("气") || n.contains("物业") || n.contains("缴费") -> "生活缴费"
            n.contains("餐") || n.contains("饭") || n.contains("早") || n.contains("午") ||
                n.contains("晚") || n.contains("夜宵") || n.contains("奶茶") -> "餐饮"
            n.contains("菜") || n.contains("水果") || n.contains("超市") || n.contains("购物") -> "购物"
            n.contains("车") || n.contains("油") || n.contains("交通") || n.contains("地铁") ||
                n.contains("公交") || n.contains("打车") -> "交通"
            n.contains("医") || n.contains("药") || n.contains("病") -> "医疗"
            n.contains("学") || n.contains("课") || n.contains("书") || n.contains("培训") -> "教育"
            n.contains("猫") || n.contains("狗") || n.contains("宠") -> "宠物"
            n.contains("旅") || n.contains("酒店") || n.contains("机票") -> "旅行"
            n.contains("游戏") || n.contains("玩") || n.contains("电影") || n.contains("娱乐") -> "娱乐"
            n.contains("衣") || n.contains("鞋") || n.contains("服") -> "服饰"
            n.contains("保") -> "保险"
            n.contains("红") -> "发红包"
            n.contains("转") -> "转账"
            n.contains("运动") || n.contains("健身") -> "运动"
            else -> "其他"
        }
    }
    return if (guess in candidates) guess else candidates.lastOrNull() ?: "其他"
}

/** 图标候选顺序：云表排序号优先，新增图标排在后面 */
val CATEGORY_ICON_CANDIDATES = mapOf(
    "支出" to listOf("餐饮", "买菜", "垂钓", "交通", "生活缴费", "购物", "工作", "水果", "育儿", "人情往来", "娱乐", "旅行", "还款", "医疗", "服务", "宠物", "转账", "保险", "服饰", "发红包", "公益", "教育", "退还", "亲属卡", "运动", "其他"),
    "入账" to listOf("工资", "奖金", "收转账", "收红包", "退款", "商家转账", "生意", "还款", "人情往来", "其他"),
    "不计入收支" to listOf("转媳妇", "转老公", "借还款", "理财", "其他"),
)
