package com.fengfeng.notebook.ui.common

import android.content.Context

/**
 * 5 个模块的筛选条件落本地缓存。
 *
 * 存在 SharedPreferences 里，切页面、杀进程都保留；只有用户手动改回
 * （选「全部时间」/「全部类型」）才会覆盖。
 */
class FilterPrefs(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("module_filters", Context.MODE_PRIVATE)

    private fun monthKey(module: String) = "$module.month"
    private fun startKey(module: String) = "$module.customStart"
    private fun endKey(module: String) = "$module.customEnd"
    private fun typeKey(module: String) = "$module.type"
    private fun categoryKey(module: String) = "$module.category"

    /**
     * 读取日期筛选。
     * @return null 表示从没存过（各模块用自己的默认值）；三元组里的 null 表示「全部」
     */
    fun date(module: String): Triple<Long?, Long?, Long?>? {
        if (!sp.contains(monthKey(module))) return null
        return Triple(
            sp.getLong(monthKey(module), 0L).takeIf { it != 0L },
            sp.getLong(startKey(module), 0L).takeIf { it != 0L },
            sp.getLong(endKey(module), 0L).takeIf { it != 0L },
        )
    }

    fun saveDate(module: String, monthStart: Long?, customStart: Long?, customEnd: Long?) {
        sp.edit()
            .putLong(monthKey(module), monthStart ?: 0L)
            .putLong(startKey(module), customStart ?: 0L)
            .putLong(endKey(module), customEnd ?: 0L)
            .apply()
    }

    fun type(module: String): String? =
        if (sp.contains(typeKey(module))) {
            sp.getString(typeKey(module), "")?.takeIf { it.isNotBlank() }
        } else {
            null
        }

    fun saveType(module: String, value: String?) {
        sp.edit().putString(typeKey(module), value.orEmpty()).apply()
    }

    /** 记账的分类筛选 */
    fun category(module: String): String? =
        if (sp.contains(categoryKey(module))) {
            sp.getString(categoryKey(module), "")?.takeIf { it.isNotBlank() }
        } else {
            null
        }

    fun saveCategory(module: String, value: String?) {
        sp.edit().putString(categoryKey(module), value.orEmpty()).apply()
    }

    /** 手动清空某个模块的全部筛选条件 */
    fun reset(module: String) {
        sp.edit()
            .remove(monthKey(module))
            .remove(startKey(module))
            .remove(endKey(module))
            .remove(typeKey(module))
            .remove(categoryKey(module))
            .apply()
    }

    companion object {
        const val LEDGER = "ledger"
        const val EXERCISE = "exercise"
        const val SOCIAL = "social"
        const val FISHING = "fishing"
        const val BIRTHDAY = "birthday"
    }
}
