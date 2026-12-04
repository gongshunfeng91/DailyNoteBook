package com.fengfeng.notebook.sync

import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DateMillisTest {

    private fun remote(value: String): Map<String, kotlinx.serialization.json.JsonElement> =
        buildJsonObject { put("出生日期", value) }

    @Test
    fun keepsNegativeMillisForPre1970() {
        val millis = Calendar.getInstance().apply {
            clear()
            set(1966, Calendar.FEBRUARY, 16)
        }.timeInMillis
        assertTrue("1966 年应当是负数毫秒：$millis", millis < 0)
        assertEquals(
            millis,
            mapOf("出生日期" to JsonPrimitive(millis)).dateMillisOrZero("出生日期"),
        )
    }

    @Test
    fun parsesTextDate() {
        val expected = SimpleDateFormat("yyyy/MM/dd", Locale.CHINA)
            .parse("1966/02/16")!!.time
        assertEquals(expected, remote("1966/02/16").dateMillisOrZero("出生日期"))
        assertEquals(expected, remote("1966-02-16").dateMillisOrZero("出生日期"))
        assertEquals(expected, remote("1966年2月16日").dateMillisOrZero("出生日期"))
    }

    @Test
    fun convertsSecondTimestamps() {
        val seconds = 1_770_000_000L
        assertEquals(seconds * 1000, remote(seconds.toString()).dateMillisOrZero("出生日期"))
    }

    @Test
    fun emptyOrZeroStaysZero() {
        assertEquals(0L, remote("").dateMillisOrZero("出生日期"))
        assertEquals(0L, remote("0").dateMillisOrZero("出生日期"))
    }
}
