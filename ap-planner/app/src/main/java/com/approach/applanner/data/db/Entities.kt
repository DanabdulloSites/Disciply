package com.approach.applanner.data.db

import androidx.room.*

@Entity(tableName = "controlled_app")
data class ControlledApp(@PrimaryKey val packageName: String, val enabled: Boolean = true, val addedAt: Long)

@Entity(tableName = "schedule",
    foreignKeys = [ForeignKey(ControlledApp::class, ["packageName"], ["packageName"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("packageName")])
data class ScheduleEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val packageName: String,
    val label: String = "", val tempUntil: Long? = null)

@Entity(tableName = "schedule_window",
    foreignKeys = [ForeignKey(ScheduleEntity::class, ["id"], ["scheduleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("scheduleId")])
data class ScheduleWindowEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val scheduleId: Long,
    val dayOfWeek: Int, val startMin: Int, val endMin: Int)

@Entity(tableName = "focus_session")
data class FocusSession(@PrimaryKey(autoGenerate = true) val id: Long = 0, val startedAt: Long,
    val plannedMs: Long, val endedAt: Long? = null, val completed: Boolean = false)

@Entity(tableName = "focus_session_app", primaryKeys = ["sessionId", "packageName"])
data class FocusSessionApp(val sessionId: Long, val packageName: String)

@Entity(tableName = "essential_app")
data class EssentialApp(@PrimaryKey val packageName: String)

@Entity(tableName = "usage_summary", primaryKeys = ["epochDay", "packageName"])
data class UsageSummary(val epochDay: Long, val packageName: String, val foregroundMs: Long)
