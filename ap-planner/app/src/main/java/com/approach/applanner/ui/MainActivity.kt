package com.approach.applanner.ui

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.approach.applanner.engine.AlarmScheduler
import com.approach.applanner.engine.BlockerAccessibilityService

/** Placeholder shell: real permission status only. Full Compose screens come in the next phase. */
class MainActivity : ComponentActivity() {
    private var tick by mutableIntStateOf(0)
    override fun onResume() { super.onResume(); tick++ }

    private fun a11yEnabled(): Boolean {
        val flat = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val me = ComponentName(this, BlockerAccessibilityService::class.java).flattenToString()
        return flat.split(':').any { it.equals(me, ignoreCase = true) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val t = tick // re-read status on resume
            val a11y = remember(t) { a11yEnabled() }
            val exact = remember(t) { AlarmScheduler.canScheduleExact(this) }
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("AP Planner", style = MaterialTheme.typography.headlineMedium)
                        Text("Accessibility blocker: ${if (a11y) "ON" else "OFF (required for blocking)"}")
                        Button(onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("Open Accessibility settings") }
                        Text("Exact alarms: ${if (exact) "allowed" else "not allowed (timing may be late)"}")
                        Button(onClick = { startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)) }) { Text("Open Alarms settings") }
                    }
                }
            }
        }
    }
}
