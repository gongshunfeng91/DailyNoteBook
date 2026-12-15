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

    /** 首页日历卡需要的当天信息 */
    data class DayInfo(
        val year: Int,
        val month: Int,
        val day: Int,
        val weekday: String,
        /** 如「冬月初七」 */
        val lunarText: String,
        /** 法定节假日 / 传统节日 / 节气，可能为空 */
        val festival: String,
        /** 节气（当天有才非空） */
        val jieQi: String,
        /** 法定节假日名，没有为空 */
        val holidayName: String = "",
        /** 调休上班 */
        val workday: Boolean = false,
    )

    /** 月视图格子 */
    data class CalendarCell(
        val year: Int,
        val month: Int,
        val day: Int,
        val inCurrentMonth: Boolean,
        /** 格子里的小字：节气 > 农历节日 > 公历节日 > 农历日名 */
        val label: String,
        /** 节日/节气标签（详情用，可能为空） */
        val festival: String,
        /** 法定节假日名（休），没有为空 */
        val holidayName: String,
        /** 调休上班 */
        val workday: Boolean,
    )

    /** 某月从周一开始的 42 格（6 行 × 7 列） */
    fun monthCells(year: Int, month: Int): List<CalendarCell> {
        val first = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1)
        }
        // Calendar.DAY_OF_WEEK: 周日=1 ... 周六=7；转成周一=0 ... 周日=6
        val offset = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val startMillis = first.timeInMillis - offset * 24L * 60 * 60 * 1000
        val startCal = Calendar.getInstance().apply { timeInMillis = startMillis }

        return (0 until 42).map { index ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = startMillis
                add(Calendar.DAY_OF_MONTH, index)
            }
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val solar = runCatching { Solar.fromYmd(y, m, d) }.getOrNull()
            val lunar = solar?.lunar
            val jieQi = lunar?.jieQi.orEmpty()
            val lunarFestival = lunar?.festivals?.firstOrNull().orEmpty()
            val solarFestival = solar?.festivals?.firstOrNull().orEmpty()
            val holiday = runCatching { HolidayUtil.getHoliday(y, m, d) }.getOrNull()
            val label = when {
                jieQi.isNotBlank() -> jieQi
                lunarFestival.isNotBlank() -> lunarFestival
                solarFestival.isNotBlank() -> solarFestival
                else -> lunar?.dayInChinese.orEmpty()
            }
            val festival = when {
                holiday != null && !holiday.isWork -> holiday.name
                lunarFestival.isNotBlank() -> lunarFestival
                solarFestival.isNotBlank() -> solarFestival
                else -> jieQi
            }
            CalendarCell(
                year = y,
                month = m,
                day = d,
                inCurrentMonth = y == year && m == month,
                label = label,
                festival = festival,
                holidayName = holiday?.takeIf { !it.isWork }?.name.orEmpty(),
                workday = holiday?.isWork == true,
            )
        }
    }

    fun dayInfo(year: Int, month: Int, day: Int): DayInfo {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day)
        }
        val weekdays = arrayOf("星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六")
        val weekday = weekdays[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val lunarText = runCatching {
            val lunar = Solar.fromYmd(year, month, day).lunar
            val monthIndex = kotlin.math.abs(lunar.month)
            val monthName = com.nlf.calendar.util.LunarUtil.MONTH.getOrNull(monthIndex) ?: ""
            "${if (lunar.month < 0) "闰" else ""}${monthName}月${lunar.dayInChinese}"
        }.getOrDefault("")
        val jieQi = runCatching {
            Solar.fromYmd(year, month, day).lunar.jieQi.orEmpty()
        }.getOrDefault("")
        val festival = festivalLabel(year, month, day)
        val holiday = runCatching { HolidayUtil.getHoliday(year, month, day) }.getOrNull()
        return DayInfo(
            year = year,
            month = month,
            day = day,
            weekday = weekday,
            lunarText = lunarText,
            festival = festival,
            jieQi = jieQi,
            holidayName = holiday?.takeIf { !it.isWork }?.name.orEmpty(),
            workday = holiday?.isWork == true,
        )
    }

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
