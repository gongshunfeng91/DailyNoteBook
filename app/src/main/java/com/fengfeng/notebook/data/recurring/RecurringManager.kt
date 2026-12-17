package com.fengfeng.notebook.data.recurring

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.fengfeng.notebook.MainActivity
import com.fengfeng.notebook.R
import com.fengfeng.notebook.data.db.LedgerDao
import com.fengfeng.notebook.data.db.LedgerEntry
import com.fengfeng.notebook.data.db.RecurringDao
import com.fengfeng.notebook.data.db.RecurringRule
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/** 周期记账：到期自动生成记账记录 + 发一条系统提醒 */
@Singleton
class RecurringManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ruleDao: RecurringDao,
    private val ledgerDao: LedgerDao,
) {
    data class Run(
        val title: String,
        val amount: Double,
        val direction: String,
        val at: Long,
    )

    companion object {
        private const val CHANNEL_ID = "recurring_ledger"
        private const val NOTIFICATION_ID = 2101
        private const val SAFETY_LIMIT = 2000
    }

    /** 按周期顺延一次，保留时分 */
    fun advance(from: Long, period: String): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = from }
        when (period) {
            "DAY" -> cal.add(Calendar.DAY_OF_MONTH, 1)
            "WEEK" -> cal.add(Calendar.DAY_OF_MONTH, 7)
            "YEAR" -> cal.add(Calendar.YEAR, 1)
            else -> cal.add(Calendar.MONTH, 1)
        }
        return cal.timeInMillis
    }

    /** 首次执行时间：选了今天但时间已过，就顺延到下一个周期 */
    fun initialNextRun(firstRunAt: Long, period: String, now: Long = System.currentTimeMillis()): Long {
        var next = firstRunAt
        while (next <= now) next = advance(next, period)
        return next
    }

    /** 从 [first] 起、到 [now] 为止应执行的各次时间（含 [now] 当次） */
    fun dueOccurrences(first: Long, period: String, now: Long): List<Long> {
        val list = mutableListOf<Long>()
        var t = first
        var guard = 0
        while (t <= now && guard < SAFETY_LIMIT) {
            list += t
            t = advance(t, period)
            guard++
        }
        return list
    }

    /** 严格晚于 [now] 的下一次执行时间 */
    fun nextFuture(first: Long, period: String, now: Long): Long {
        var t = first
        var guard = 0
        while (t <= now && guard < SAFETY_LIMIT) {
            t = advance(t, period)
            guard++
        }
        return t
    }

    /** 把到期的规则都记上（含历史补记），并提醒 */
    suspend fun runDue(now: Long = System.currentTimeMillis()): List<Run> {
        val runs = mutableListOf<Run>()
        for (rule in ruleDao.all()) {
            if (!rule.enabled || rule.nextRunAt <= 0L) continue
            val occurrences = dueOccurrences(rule.nextRunAt, rule.period, now)
            val next = nextFuture(rule.nextRunAt, rule.period, now)
            occurrences.forEach { at ->
                insertEntry(rule, at)
                runs += Run(rule.title, rule.amount, rule.direction, at)
            }
            if (occurrences.isNotEmpty() || next != rule.nextRunAt) {
                ruleDao.upsert(
                    rule.copy(
                        nextRunAt = next,
                        lastRunAt = occurrences.lastOrNull() ?: rule.lastRunAt,
                        runCount = rule.runCount + occurrences.size,
                        updatedAt = System.currentTimeMillis(),
                    )
                )
            }
        }
        if (runs.isNotEmpty()) notifyRuns(runs)
        reschedule()
        return runs
    }

    /** 按所有启用规则里最早的下次执行时间，重排后台任务 */
    suspend fun reschedule() {
        val next = ruleDao.all()
            .filter { it.enabled && it.nextRunAt > 0L }
            .minOfOrNull { it.nextRunAt }
        RecurringScheduler.scheduleNext(context, next)
    }

    /**
     * 保存规则：先算出 [startFrom] 到 [now] 之间所有应补的记录，全部写入后再更新规则。
     * 返回补记的 Run 列表，调用方用它展示确认文案 / 实际执行。
     */
    suspend fun saveRuleWithBackfill(rule: RecurringRule, startFrom: Long, now: Long = System.currentTimeMillis()): List<Run> {
        val occurrences = dueOccurrences(startFrom, rule.period, now)
        val runs = occurrences.map { at ->
            insertEntry(rule, at)
            Run(rule.title, rule.amount, rule.direction, at)
        }
        val next = nextFuture(startFrom, rule.period, now)
        ruleDao.upsert(
            rule.copy(
                nextRunAt = next,
                lastRunAt = occurrences.lastOrNull() ?: rule.lastRunAt,
                runCount = rule.runCount + occurrences.size,
                updatedAt = now,
                createdAt = if (rule.id == 0L) now else rule.createdAt,
            )
        )
        if (runs.isNotEmpty()) notifyRuns(runs)
        reschedule()
        return runs
    }

    private suspend fun insertEntry(rule: RecurringRule, at: Long) {
        val dayStart = Calendar.getInstance().apply {
            timeInMillis = at
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        ledgerDao.upsert(
            LedgerEntry(
                date = dayStart,
                direction = rule.direction,
                amount = rule.amount,
                category = rule.category,
                detail = rule.title,
                payment = rule.payment,
                note = rule.note,
            )
        )
    }

    private fun notifyRuns(runs: List<Run>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "周期记账",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = "周期记账自动入账后的提醒" }
            )
        }
        val body = runs.joinToString("\n") { run ->
            val sign = when (run.direction) {
                "入账" -> "+"
                "支出" -> "-"
                else -> ""
            }
            "${run.title}  $sign¥%.2f".format(run.amount)
        }
        val intent = Intent(context, MainActivity::class.java)
        val pending = android.app.PendingIntent.getActivity(
            context,
            0,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("周期记账已自动记录 ${runs.size} 笔")
            .setContentText(body.replace("\n", "，"))
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
    }
}
