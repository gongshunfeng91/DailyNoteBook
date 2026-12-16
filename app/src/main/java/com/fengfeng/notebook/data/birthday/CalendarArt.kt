package com.fengfeng.notebook.data.birthday

import com.nlf.calendar.Solar
import com.nlf.calendar.util.HolidayUtil

/**
 * 日历卡片底纹/朱印的素材解析：
 * - 节假日（元旦/春节/元宵/端午/中秋/国庆）整段显示节日插画 + 椭圆朱印；
 * - 节气当日显示节气插画 + 节气朱印；
 * - 其余为普通日，用当年生肖线描做底纹、无印。
 */
object CalendarArt {
    data class Art(
        /** 场景插画 key（对应 drawable scene_<key>） */
        val sceneKey: String? = null,
        /** 椭圆朱印 key（对应 drawable seal_<key>） */
        val sealKey: String? = null,
        /** 生肖 key（对应 drawable ic_zodiac_<key>） */
        val zodiacKey: String? = null,
    )

    private val termKeys = mapOf(
        "立春" to "lichun", "雨水" to "yushui", "惊蛰" to "jingzhe", "春分" to "chunfen",
        "清明" to "qingming", "谷雨" to "guyu", "立夏" to "lixia", "小满" to "xiaoman",
        "芒种" to "mangzhong", "夏至" to "xiazhi", "小暑" to "xiaoshu", "大暑" to "dashu",
        "立秋" to "liqiu", "处暑" to "chushu", "白露" to "bailu", "秋分" to "qiufen",
        "寒露" to "hanlu", "霜降" to "shuangjiang", "立冬" to "lidong", "小雪" to "xiaoxue",
        "大雪" to "daxue", "冬至" to "dongzhi", "小寒" to "xiaohan", "大寒" to "dahan",
    )

    private val zodiacKeys = mapOf(
        "鼠" to "rat", "牛" to "ox", "虎" to "tiger", "兔" to "rabbit",
        "龙" to "dragon", "蛇" to "snake", "马" to "horse", "羊" to "goat",
        "猴" to "monkey", "鸡" to "rooster", "狗" to "dog", "猪" to "pig",
    )

    fun forDate(year: Int, month: Int, day: Int): Art {
        val solar = runCatching { Solar.fromYmd(year, month, day) }.getOrNull()
        val lunar = solar?.lunar
        val holiday = runCatching { HolidayUtil.getHoliday(year, month, day) }.getOrNull()

        // 1) 节假日（含放假整段）
        val holidayKey = resolveHolidayKey(
            holidayName = holiday?.takeIf { !it.isWork }?.name.orEmpty(),
            year = year,
            month = month,
            day = day,
            lunarMonth = lunar?.month?.let { kotlin.math.abs(it) } ?: 0,
            lunarDay = lunar?.day ?: 0,
            lunarFestivals = lunar?.festivals.orEmpty(),
            solarFestivals = solar?.festivals.orEmpty(),
        )
        if (holidayKey != null) {
            return Art(sceneKey = holidayKey, sealKey = holidayKey, zodiacKey = null)
        }

        // 2) 节气
        val jieQi = lunar?.jieQi.orEmpty()
        val termKey = termKeys[jieQi]
        if (termKey != null) {
            return Art(sceneKey = termKey, sealKey = termKey, zodiacKey = null)
        }

        // 3) 普通日：当年生肖（按农历年）
        val shengXiao = lunar?.yearShengXiao.orEmpty()
        return Art(zodiacKey = zodiacKeys[shengXiao])
    }

    private fun resolveHolidayKey(
        holidayName: String,
        year: Int,
        month: Int,
        day: Int,
        lunarMonth: Int,
        lunarDay: Int,
        lunarFestivals: List<String>,
        solarFestivals: List<String>,
    ): String? {
        if (holidayName.isNotBlank()) {
            when {
                holidayName.contains("元旦") -> return "yuandan"
                holidayName.contains("春节") || holidayName.contains("除夕") -> return "chunjie"
                holidayName.contains("端午") -> return "duanwu"
                holidayName.contains("中秋") -> return "zhongqiu"
                holidayName.contains("国庆") -> return "guoqing"
            }
        }
        // 官方 holiday 数据缺失时按固定日期兜底
        if (month == 10 && day in 1..7) return "guoqing"
        if (month == 1 && day in 1..3) return "yuandan"
        if (month == 1 && day == 1 && solarFestivals.any { it.contains("元旦") }) return "yuandan"
        if (lunarMonth == 1 && lunarDay == 15) return "yuanxiao"
        if (lunarMonth == 1 && lunarDay in 1..3) return "chunjie"
        if (lunarMonth == 5 && lunarDay == 5) return "duanwu"
        if (lunarMonth == 8 && lunarDay == 15) return "zhongqiu"
        if (lunarFestivals.any { it.contains("元宵") }) return "yuanxiao"
        return null
    }
}
