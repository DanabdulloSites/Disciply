package com.approach.applanner.engine

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.approach.applanner.domain.Enforcement

object AlarmScheduler {
    const val ACTION_TRANSITION = "com.approach.applanner.TRANSITION"
    private const val TAG = "AlarmScheduler"

    fun canScheduleExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()

    /** Recomputes the next state change from persisted data and (re)arms a single alarm. Idempotent. */
    suspend fun reschedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(ctx, 0,
            Intent(ctx, EngineReceiver::class.java).setAction(ACTION_TRANSITION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.cancel(pi)
        val next = Enforcement.get(ctx).nextTransition() ?: return
        val t = next.toInstant().toEpochMilli()
        if (canScheduleExact(ctx)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi)
        else {
            Log.w(TAG, "Exact alarm permission missing; using inexact alarm (may be late). ReconcileWorker is the fallback.")
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi)
        }
    }
}
