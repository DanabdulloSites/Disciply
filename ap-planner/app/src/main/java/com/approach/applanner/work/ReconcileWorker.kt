package com.approach.applanner.work

import android.content.Context
import androidx.work.*
import com.approach.applanner.engine.AlarmScheduler
import com.approach.applanner.engine.BlockerAccessibilityService
import java.util.concurrent.TimeUnit

/** Safety net only. Exact-time enforcement comes from AlarmManager, never from this worker. */
class ReconcileWorker(ctx: Context, p: WorkerParameters) : CoroutineWorker(ctx, p) {
    override suspend fun doWork(): Result {
        BlockerAccessibilityService.instance?.recheck()
        AlarmScheduler.reschedule(applicationContext)
        return Result.success()
    }
    companion object {
        fun enqueue(ctx: Context) = WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
            "reconcile", ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<ReconcileWorker>(15, TimeUnit.MINUTES).build())
    }
}
