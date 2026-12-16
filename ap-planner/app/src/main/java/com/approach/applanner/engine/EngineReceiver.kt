package com.approach.applanner.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.*

/** Handles alarm fires, boot, time change, timezone change and app update: recheck foreground app and re-arm. */
class EngineReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                BlockerAccessibilityService.instance?.recheck()
                AlarmScheduler.reschedule(context.applicationContext)
            } catch (e: Exception) {
                Log.e("EngineReceiver", "Failed handling ${intent.action}", e)
            } finally { pending.finish() }
        }
    }
}
