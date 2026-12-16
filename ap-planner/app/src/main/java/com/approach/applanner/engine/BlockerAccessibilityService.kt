package com.approach.applanner.engine

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.approach.applanner.domain.Enforcement
import com.approach.applanner.ui.BlockActivity
import kotlinx.coroutines.*

class BlockerAccessibilityService : AccessibilityService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile private var lastPkg: String? = null
    @Volatile private var lastBlockAt = 0L

    companion object {
        private const val TAG = "Blocker"
        @Volatile var instance: BlockerAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() {
        instance = this
        scope.launch { AlarmScheduler.reschedule(applicationContext) }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == "com.android.systemui") return // shade / overlays must not hide the real foreground app
        lastPkg = pkg
        check(pkg)
    }

    /** Called by alarms when a window opens/closes so an already-open app is handled immediately. */
    fun recheck() { lastPkg?.let { check(it) } }

    private fun check(pkg: String) {
        scope.launch {
            try {
                if (Enforcement.get(applicationContext).shouldBlock(pkg)) withContext(Dispatchers.Main) { block(pkg) }
            } catch (e: Exception) {
                Log.e(TAG, "Enforcement check failed for $pkg", e)
            }
        }
    }

    private fun block(pkg: String) {
        val now = System.currentTimeMillis()
        if (now - lastBlockAt < 1000) return // prevent duplicate/looping enforcement
        lastBlockAt = now
        performGlobalAction(GLOBAL_ACTION_HOME)
        startActivity(Intent(this, BlockActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(BlockActivity.EXTRA_PKG, pkg))
    }

    override fun onInterrupt() {}
    override fun onUnbind(intent: Intent?): Boolean { instance = null; return super.onUnbind(intent) }
    override fun onDestroy() { instance = null; scope.cancel(); super.onDestroy() }
}
