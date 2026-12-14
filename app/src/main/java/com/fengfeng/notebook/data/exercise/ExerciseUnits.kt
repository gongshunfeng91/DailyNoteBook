package com.fengfeng.notebook.data.exercise

/** 运动「数量」的单位：默认按类型推断，用户可改 */
object ExerciseUnits {
    val options = listOf("个", "次", "组", "趟", "公里", "场", "分钟")

    fun defaultFor(type: String): String = when (type) {
        "跑步", "健走", "骑行", "游泳" -> "公里"
        "跳绳", "俯卧撑", "仰卧起坐" -> "个"
        "力量" -> "组"
        "球类" -> "场"
        else -> ""
    }
}
