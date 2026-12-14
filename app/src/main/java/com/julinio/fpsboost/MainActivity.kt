package com.julinio.fpsboost

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) { FpsScreen() }
            }
        }
    }
}

@Composable
fun FpsScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var ready by remember { mutableStateOf(ShellRunner.isReady()) }
    var selected by remember { mutableStateOf<String?>(null) }
    var log by remember { mutableStateOf("") }

    val apps = remember {
        val pm = context.packageManager
        pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .map { pm.getApplicationLabel(it).toString() to it.packageName }
            .sortedBy { it.first.lowercase() }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("FPS Boost", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(if (ready) "Shizuku: connected" else "Shizuku: not connected")

        if (!ready) {
            Button(onClick = {
                try {
                    if (Shizuku.pingBinder()) {
                        Shizuku.requestPermission(100)
                    }
                } catch (e: Throwable) { }
                ready = ShellRunner.isReady()
            }) { Text("Grant Shizuku permission") }
        }

        Spacer(Modifier.height(8.dp))
        Text("Selected: ${selected ?: "none"}")

        LazyColumn(Modifier.weight(1f)) {
            items(apps) { (label, pkg) ->
                Text(
                    text = "$label",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selected = pkg }
                        .padding(vertical = 10.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = ready && selected != null,
                onClick = { log = Booster.boost(selected!!).joinToString("\n\n") }
            ) { Text("Boost") }
            OutlinedButton(
                enabled = ready && selected != null,
                onClick = { log = Booster.reset(selected!!).joinToString("\n\n") }
            ) { Text("Reset") }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = log,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.height(150.dp).verticalScroll(rememberScrollState())
        )
    }
}
