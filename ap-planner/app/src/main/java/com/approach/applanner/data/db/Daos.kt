package com.approach.applanner.data.db

import android.content.Context
import androidx.room.*

data class AppWindow(val packageName: String, val dayOfWeek: Int, val startMin: Int, val endMin: Int)

@Dao
interface EnforcementDao {
    @Query("""SELECT s.packageName AS packageName, w.dayOfWeek AS dayOfWeek, w.startMin AS startMin, w.endMin AS endMin
        FROM schedule s JOIN schedule_window w ON w.scheduleId = s.id
        JOIN controlled_app a ON a.packageName = s.packageName
        WHERE a.enabled = 1 AND (s.tempUntil IS NULL OR s.tempUntil > :now)""")
    suspend fun activeWindows(now: Long): List<AppWindow>
    @Query("SELECT packageName FROM controlled_app WHERE enabled = 1") suspend fun controlled(): List<String>
    @Query("SELECT packageName FROM essential_app") suspend fun essential(): List<String>
    @Query("SELECT * FROM focus_session WHERE endedAt IS NULL AND startedAt + plannedMs > :now LIMIT 1")
    suspend fun activeFocus(now: Long): FocusSession?
    @Query("SELECT packageName FROM focus_session_app WHERE sessionId = :id") suspend fun focusApps(id: Long): List<String>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertApp(a: ControlledApp)
    @Insert suspend fun insertSchedule(s: ScheduleEntity): Long
    @Insert suspend fun insertWindows(w: List<ScheduleWindowEntity>)
}

@Database(
    entities = [ControlledApp::class, ScheduleEntity::class, ScheduleWindowEntity::class, FocusSession::class,
        FocusSessionApp::class, EssentialApp::class, UsageSummary::class],
    version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun enforcementDao(): EnforcementDao
    companion object {
        @Volatile private var inst: AppDatabase? = null
        fun get(c: Context): AppDatabase = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(c.applicationContext, AppDatabase::class.java, "applanner.db").build().also { inst = it }
        }
    }
}
