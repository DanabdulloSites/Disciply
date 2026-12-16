package com.approach.applanner.domain

import android.content.Context
import android.content.Intent
import android.util.Log
import com.approach.applanner.data.db.AppDatabase
import com.approach.applanner.data.db.AppWindow
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZonedDateTime

/** Single source of truth for "should this package be blocked right now". Used by the service, alarms and UI. */
class Enforcement private constructor(private val ctx: Context) {
    private val dao = AppDatabase.get(ctx).enforcementDao()

    companion object {
        private const val TAG = "Enforcement"
        @Volatile private var inst: Enforcement? = null
        fun get(c: Context): Enforcement = inst ?: synchronized(this) {
            inst ?: Enforcement(c.applicationContext).also { inst = it }
        }
        /** Never blockable, regardless of user settings (safeguard for emergency and system functions). */
        private val HARD_ESSENTIAL = setOf(
            "com.android.systemui", "com.android.settings", "com.android.phone", "com.android.dialer",
            "com.google.android.dialer", "com.android.emergency", "com.android.server.telecom",
            "com.android.packageinstaller", "com.google.android.permissioncontroller")
    }

    private fun launcherPackages(): Set<String> =
        ctx.packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0
        ).map { it.activityInfo.packageName }.toSet()

    private suspend fun isProtected(pkg: String): Boolean =
        pkg == ctx.packageName || pkg in HARD_ESSENTIAL || pkg in launcherPackages() || pkg in dao.essential()

    private fun toWindows(rows: List<AppWindow>): List<Window> = rows.mapNotNull {
        try { Window(DayOfWeek.of(it.dayOfWeek), it.startMin, it.endMin) }
        catch (e: IllegalArgumentException) { Log.w(TAG, "Ignoring invalid stored window $it", e); null }
    }

    suspend fun shouldBlock(pkg: String, now: ZonedDateTime = ZonedDateTime.now()): Boolean {
        if (isProtected(pkg)) return false
        val nowMs = now.toInstant().toEpochMilli()
        dao.activeFocus(nowMs)?.let { if (pkg in dao.focusApps(it.id)) return true }
        if (pkg !in dao.controlled()) return false
        return ScheduleEvaluator.evaluate(toWindows(dao.activeWindows(nowMs).filter { it.packageName == pkg }), now) !is AccessState.Allowed
    }

    suspend fun nextOpen(pkg: String, now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? {
        val rows = dao.activeWindows(now.toInstant().toEpochMilli()).filter { it.packageName == pkg }
        return (ScheduleEvaluator.evaluate(toWindows(rows), now) as? AccessState.Blocked)?.nextOpen
    }

    /** Earliest moment any controlled app (or focus session) changes state. */
    suspend fun nextTransition(now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? {
        val nowMs = now.toInstant().toEpochMilli()
        val byPkg = dao.activeWindows(nowMs).groupBy { it.packageName }
        val cands = mutableListOf<ZonedDateTime>()
        for (pkg in dao.controlled()) {
            when (val s = ScheduleEvaluator.evaluate(toWindows(byPkg[pkg].orEmpty()), now)) {
                is AccessState.Allowed -> cands += s.until
                is AccessState.Blocked -> s.nextOpen?.let { cands += it }
            }
        }
        dao.activeFocus(nowMs)?.let { cands += Instant.ofEpochMilli(it.startedAt + it.plannedMs).atZone(now.zone) }
        return cands.minOrNull()
    }
}
