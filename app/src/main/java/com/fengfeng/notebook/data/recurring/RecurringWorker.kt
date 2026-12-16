package com.fengfeng.notebook.data.recurring

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/** 后台定时：到下一次周期记账时间就自动入账并发提醒，然后预约下一次 */
@HiltWorker
class RecurringWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val manager: RecurringManager,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            manager.runDue()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}

object RecurringScheduler {
    private const val WORK_NAME = "recurring_rule_next"

    /** 按最早的启用规则的下次执行时间预约后台任务；没有启用的规则就取消 */
    fun scheduleNext(context: Context, nextRunAt: Long?) {
        val workManager = WorkManager.getInstance(context)
        if (nextRunAt == null || nextRunAt <= 0L) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val delay = (nextRunAt - System.currentTimeMillis()).coerceAtLeast(1_000L)
        val request = OneTimeWorkRequestBuilder<RecurringWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }
}
