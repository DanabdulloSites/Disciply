package com.approach.applanner.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.approach.applanner.domain.Enforcement
import java.time.format.DateTimeFormatter

class BlockActivity : ComponentActivity() {
    companion object { const val EXTRA_PKG = "pkg" }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra(EXTRA_PKG).orEmpty()
        val label = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }
                    catch (e: Exception) { pkg }
        setContent {
            var next by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(pkg) {
                next = Enforcement.get(applicationContext).nextOpen(pkg)
                    ?.format(DateTimeFormatter.ofPattern("EEE h:mm a"))
            }
            MaterialTheme(colorScheme = darkColorScheme(background = androidx.compose.ui.graphics.Color(0xFF0B1220))) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(32.dp).fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                        Text("$label is unavailable", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text(next?.let { "Next access: $it" } ?: "No upcoming access window")
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = { finish() }) { Text("Close") }
                    }
                }
            }
        }
    }
}
