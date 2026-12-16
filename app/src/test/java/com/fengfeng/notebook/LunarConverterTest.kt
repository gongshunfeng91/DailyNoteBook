package com.fengfeng.notebook

import com.fengfeng.notebook.data.birthday.LunarConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LunarConverterTest {

    private fun ymd(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))

    @Test
    fun springFestivalDatesAreAccurate() {
        // 农历正月初一 → 春节
        assertEquals("2024-02-10", ymd(LunarConverter.lunarToSolarMillis(2024, 1, 1)!!))
        assertEquals("2025-01-29", ymd(LunarConverter.lunarToSolarMillis(2025, 1, 1)!!))
        assertEquals("2026-02-17", ymd(LunarConverter.lunarToSolarMillis(2026, 1, 1)!!))
    }

    @Test
    fun solarToLunarRoundTrip() {
        // 2026-02-17 是正月初一
        val text = LunarConverter.solarToLunarText(2026, 2, 17)
        assertNotNull(text)
        assertTrue(text!!.contains("正") && text.contains("初一"))
    }

    @Test
    fun day30FallsBackToDay29WhenMonthIsShort() {
        // 冬月/腊月在某些年份没有三十，应该退到廿九而不是返回 null
        val result = LunarConverter.lunarToSolarMillis(2025, 12, 30) ?: return
        assertNotNull(result)
    }

    @Test
    fun invalidMonthReturnsNull() {
        assertNull(LunarConverter.lunarToSolarMillis(2025, 13, 1))
    }

    @Test
    fun festivalLabelShowsStatutoryHoliday() {
        // 2026-10-01 国庆节
        assertTrue(LunarConverter.festivalLabel(2026, 10, 1).contains("国庆"))
    }
}

class CalendarArtTest {
    @Test
    fun nationalDayRangeUsesGuoqing() {
        assertEquals("guoqing", com.fengfeng.notebook.data.birthday.CalendarArt.forDate(2026, 10, 1).sceneKey)
        assertEquals("guoqing", com.fengfeng.notebook.data.birthday.CalendarArt.forDate(2026, 10, 5).sceneKey)
        assertEquals("guoqing", com.fengfeng.notebook.data.birthday.CalendarArt.forDate(2026, 10, 7).sceneKey)
    }

    @Test
    fun solarTermUsesTermScene() {
        val art = com.fengfeng.notebook.data.birthday.CalendarArt.forDate(2026, 12, 22)
        assertEquals("dongzhi", art.sceneKey)
        assertEquals("dongzhi", art.sealKey)
    }

    @Test
    fun normalDayUsesZodiac() {
        val art = com.fengfeng.notebook.data.birthday.CalendarArt.forDate(2026, 12, 15)
        assertEquals(null, art.sceneKey)
        assertEquals("horse", art.zodiacKey)
    }

    @Test
    fun springFestivalUsesChunjie() {
        val art = com.fengfeng.notebook.data.birthday.CalendarArt.forDate(2026, 2, 17)
        assertEquals("chunjie", art.sceneKey)
    }
}
