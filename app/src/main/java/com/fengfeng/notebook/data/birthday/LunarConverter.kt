package com.fengfeng.notebook.data.birthday

import com.nlf.calendar.Holiday
import com.nlf.calendar.Lunar
import com.nlf.calendar.LunarMonth
import com.nlf.calendar.Solar
import com.nlf.calendar.util.HolidayUtil
import java.util.Calendar
import java.util.Date

/**
 * 农历/公历互转与节日信息，纯本地计算（lunar-java），不依赖网络。
 *
 * 口径约定：
 * - 闰月生日按「普通月」过（如闰四月初五 → 每年四月初五）；
 * - 某年该农历月只有 29 天时，三十的生日按廿九过。
 */
object LunarConverter {

    /** 农历 [year] 年 [month] 月 [day] 日 → 当天 00:00 的毫秒；算不出返回 null */
    fun lunarToSolarMillis(year: Int, month: Int, day: Int): Long? {
        if (month !in 1..12 || day !in 1..30) return null
        return runCatching {
            val yearMonth = LunarMonth.fromYm(year, month) ?: return null
            val safeDay = day.coerceAtMost(yearMonth.dayCount)
            val solar = Lunar.fromYmd(year, month, safeDay).solar
            startOfDay(solar.year, solar.month, solar.day)
        }.getOrNull()
    }

    /** 公历 [year]-[month]-[day] 的农历文本，如「农历二月初三」；失败返回 null */
    fun solarToLunarText(year: Int, month: Int, day: Int): String? = runCatching {
        val lunar = Solar.fromYmd(year, month, day).lunar
        val leap = if (lunar.month < 0) "闰" else ""
        "农历${leap}${lunar.monthInChinese}月${lunar.dayInChinese}"
    }.getOrNull()

    /**
     * 某一天的节日/节气标签，优先法定节假日（调休上班标「班」），其次传统/公历节日、节气。
     */
    fun festivalLabel(year: Int, month: Int, day: Int): String {
        val holiday: Holiday? = runCatching {
            HolidayUtil.getHoliday(year, month, day)
        }.getOrNull()
        if (holiday != null) {
            return if (holiday.isWork) "${holiday.name}调休上班" else holiday.name
        }
        val solarFestivals = runCatching { Solar.fromYmd(year, month, day).festivals }.getOrNull()
        if (!solarFestivals.isNullOrEmpty()) return solarFestivals.first()
        val lunar = runCatching { Solar.fromYmd(year, month, day).lunar }.getOrNull()
            ?: return ""
        val jieQi = lunar.jieQi
        if (jieQi.isNotBlank()) return jieQi
        val lunarFestivals = lunar.festivals
        return lunarFestivals.firstOrNull().orEmpty()
    }

    private fun startOfDay(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day)
        }.timeInMillis
}
