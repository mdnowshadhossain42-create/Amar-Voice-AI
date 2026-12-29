package com.amarvoice.ai

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.amarvoice.ai.data.PreferencesManager
import com.amarvoice.ai.service.FloatingBubbleService
import com.amarvoice.ai.ui.SettingsScreen
import com.amarvoice.ai.utils.LanguageDetector

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(applicationContext)

        val permissions = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(permissions.toTypedArray())

        setContent {
            MaterialTheme {
                var showSettings by remember { mutableStateOf(false) }
                var sampleInput by remember { mutableStateOf("") }
                val profile by prefs.userProfile.collectAsState(initial = null)
                val detected = remember(sampleInput) { LanguageDetector.detect(sampleInput) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    if (showSettings) {
                        SettingsScreen(prefs = prefs, onClose = { showSettings = false })
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Amar Voice AI", style = MaterialTheme.typography.headlineMedium)
                            Text("Welcome, ${profile?.displayName ?: "User"}")

                            OutlinedTextField(
                                value = sampleInput,
                                onValueChange = { sampleInput = it },
                                label = { Text("Test bilingual detection (Bangla / English)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Detected Language: ${detected.displayName} (${detected.bcp47})")

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { startBubbleService() }) {
                                    Text("Start Floating Bubble")
                                }
                                OutlinedButton(onClick = { stopBubbleService() }) {
                                    Text("Stop Bubble")
                                }
                            }

                            OutlinedButton(onClick = { showSettings = true }) {
                                Text("Open Settings")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun startBubbleService() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }
        val serviceIntent = Intent(this, FloatingBubbleService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }

    private fun stopBubbleService() {
        stopService(Intent(this, FloatingBubbleService::class.java))
    }
}
