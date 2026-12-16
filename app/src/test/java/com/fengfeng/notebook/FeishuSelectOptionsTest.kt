package com.fengfeng.notebook

import com.fengfeng.notebook.network.mergeSelectOptions
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Test

class FeishuSelectOptionsTest {
    @Test
    fun existingOptionsKeepIdAndColor() {
        val existing = listOf(
            buildJsonObject {
                put("id", "opt1")
                put("name", "跑步")
                put("color", 0)
            },
            buildJsonObject {
                put("id", "opt2")
                put("name", "跳绳")
                put("color", 1)
            },
        )
        val merged = mergeSelectOptions(existing, listOf("游泳", "力量"))

        assertEquals(4, merged.size)
        // 已有选项对象必须原样保留（含 id/color），不能被重建
        assertEquals(existing[0], merged[0] as JsonObject)
        assertEquals(existing[1], merged[1] as JsonObject)
        assertEquals("游泳", (merged[2] as JsonObject)["name"].toString().trim('"'))
        assertEquals("力量", (merged[3] as JsonObject)["name"].toString().trim('"'))
        // 新选项不带 id，由飞书自动生成
        assertEquals(null, (merged[2] as JsonObject)["id"])
    }
}
