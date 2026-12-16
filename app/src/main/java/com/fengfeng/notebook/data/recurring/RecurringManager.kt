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
        const val MAX_CATCH_UP = 3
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

    /** 把到期的规则各记一笔（最多补 3 期），并提醒 */
    suspend fun runDue(now: Long = System.currentTimeMillis()): List<Run> {
        val runs = mutableListOf<Run>()
        for (rule in ruleDao.all()) {
            if (!rule.enabled || rule.nextRunAt <= 0L) continue
            var next = rule.nextRunAt
            var generated = 0
            var lastRun = rule.lastRunAt
            var count = rule.runCount

            while (next <= now && generated < MAX_CATCH_UP) {
                val dayStart = Calendar.getInstance().apply {
                    timeInMillis = next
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
                runs += Run(rule.title, rule.amount, rule.direction, next)
                lastRun = next
                count += 1
                generated += 1
                next = advance(next, rule.period)
            }
            // 错过太多期：跳到未来最近的执行时间，不无限补
            while (next <= now) next = advance(next, rule.period)

            if (generated > 0 || next != rule.nextRunAt) {
                ruleDao.upsert(
                    rule.copy(
                        nextRunAt = next,
                        lastRunAt = lastRun,
                        runCount = count,
                        updatedAt = System.currentTimeMillis(),
                    )
                )
            }
        }
        if (runs.isNotEmpty()) notifyRuns(runs)
        return runs
    }

    /** 保存新规则/修改规则后重算下一次执行时间；改时间后立即检查一次（不再补历史） */
    fun computeNext(rule: RecurringRule, now: Long = System.currentTimeMillis()): RecurringRule =
        rule.copy(nextRunAt = initialNextRun(rule.firstRunAt, rule.period, now))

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
            val sign = if (run.direction == "收入") "+" else if (run.direction == "支出") "-" else ""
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
