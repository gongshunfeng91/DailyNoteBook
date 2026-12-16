package com.fengfeng.notebook.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

// ──────────────────────────────────────────────
// 周期记账（房贷、房租、公积金收入等自动入账规则，仅本地）
// ──────────────────────────────────────────────

@Entity(tableName = "recurring_rule")
data class RecurringRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** 名称，作为自动生成记录的「明细」 */
    val title: String = "",
    /** 支出 / 收入 / 不计入收支 */
    val direction: String = "支出",
    val amount: Double = 0.0,
    val category: String = "其他",
    val payment: String = "",
    val note: String = "",
    /** DAY / WEEK / MONTH / YEAR */
    val period: String = "MONTH",
    /** 首次执行时间（含时分） */
    val firstRunAt: Long = 0,
    /** 下一次执行时间 */
    val nextRunAt: Long = 0,
    /** 上次自动记账时间 */
    val lastRunAt: Long? = null,
    /** 已自动记录笔数 */
    val runCount: Int = 0,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
