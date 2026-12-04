package com.fengfeng.notebook.sync

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.serialization.json.longOrNull

/**
 * 多维表格字段的读取工具。
 *
 * 飞书返回的字段值形状不统一，同一个「文本」字段可能是：
 *  - `"abc"`（普通文本）
 *  - `[{"text":"abc","type":"text"}]`（富文本分段）
 * 所以统一在这里兜住，业务代码只调 `.textOrEmpty()`。
 */

fun Map<String, JsonElement>.textOrEmpty(key: String): String {
    val v = this[key] ?: return ""
    return when (v) {
        is JsonPrimitive -> v.content
        is JsonArray -> v.joinToString("") { seg ->
            when (seg) {
                is JsonObject -> seg["text"]?.jsonPrimitive?.content ?: ""
                is JsonPrimitive -> seg.content
                else -> ""
            }
        }
        is JsonObject -> v["text"]?.jsonPrimitive?.content ?: ""
        else -> ""
    }
}

fun Map<String, JsonElement>.doubleOrZero(key: String): Double =
    (this[key] as? JsonPrimitive)?.doubleOrNull ?: 0.0

fun Map<String, JsonElement>.longOrZero(key: String): Long =
    (this[key] as? JsonPrimitive)?.longOrNull ?: 0L

fun Map<String, JsonElement>.boolOrFalse(key: String): Boolean =
    (this[key] as? JsonPrimitive)?.booleanOrNull ?: false

fun Map<String, JsonElement>.intOrZero(key: String): Int =
    (this[key] as? JsonPrimitive)?.longOrNull?.toInt() ?: 0

/** 附件字段：`[{"file_token":"boxcnXXX"}]` → token 列表 */
fun Map<String, JsonElement>.attachTokens(key: String): List<String> {
    val arr = this[key] as? JsonArray ?: return emptyList()
    return arr.mapNotNull { seg ->
        (seg as? JsonObject)?.get("file_token")?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
    }
}

private val DATE_PATTERNS = listOf(
    "yyyy/MM/dd HH:mm:ss",
    "yyyy-MM-dd HH:mm:ss",
    "yyyy/MM/dd",
    "yyyy-MM-dd",
    "yyyy.MM.dd",
    "yyyy年M月d日",
)

/**
 * 日期字段 → 毫秒时间戳。
 *
 * 飞书日期字段通常返回毫秒数字，但历史/手工填写的数据可能是
 * `"1966/02/16"` 这类文本（甚至秒级时间戳），统一在这里兼容，
 * 解析不出来返回 0，避免上游拿「今天」兜底把生日全部写成当前日期。
 */
fun Map<String, JsonElement>.dateMillisOrZero(key: String): Long {
    val element = this[key]
    val raw = textOrEmpty(key).trim().ifEmpty {
        // 少数接口把日期包成 {"value": 1234567890000} 或 [{...}]
        when (element) {
            is JsonObject -> element["value"]?.jsonPrimitive?.content.orEmpty()
            is JsonArray -> element.firstOrNull()
                ?.let { (it as? JsonObject)?.get("value")?.jsonPrimitive?.content }
                .orEmpty()
            else -> ""
        }.trim()
    }
    if (raw.isEmpty()) return 0L

    raw.toLongOrNull()?.let { value ->
        // 1970 年前的生日是负数毫秒，不能当成无效值；只有 0 表示没填
        if (value == 0L) return 0L
        // 10 位以内按秒级时间戳处理，13 位毫秒直接使用
        return if (kotlin.math.abs(value) < 10_000_000_000L) value * 1000L else value
    }

    val head = raw.take(19)
    for (pattern in DATE_PATTERNS) {
        val millis = runCatching {
            SimpleDateFormat(pattern, Locale.CHINA).apply { isLenient = false }.parse(head)?.time
        }.getOrNull()
        if (millis != null && millis != 0L) {
            return Calendar.getInstance().apply { timeInMillis = millis }.timeInMillis
        }
    }
    return 0L
}
