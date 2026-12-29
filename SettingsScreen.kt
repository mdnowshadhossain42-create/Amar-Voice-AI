package com.amarvoice.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.amarvoice.ai.data.PreferencesManager
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    prefs: PreferencesManager,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val profile by prefs.userProfile.collectAsState(initial = null)

    var unlocked by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var authError by remember { mutableStateOf<String?>(null) }

    val currentProfile = profile ?: return

    LaunchedEffect(currentProfile.isPasswordEnabled) {
        if (!currentProfile.isPasswordEnabled) unlocked = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        if (!unlocked) {
            Text("Enter your settings password to continue.")
            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            authError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    scope.launch {
                        if (prefs.verifySettingsPassword(passwordInput)) {
                            unlocked = true
                            authError = null
                        } else {
                            authError = "Incorrect password"
                        }
                    }
                }) {
                    Text("Unlock")
                }
                OutlinedButton(onClick = onClose) {
                    Text("Back")
                }
            }
        } else {
            var name by remember(currentProfile.displayName) { mutableStateOf(currentProfile.displayName) }
            var lang by remember(currentProfile.preferredLanguage) { mutableStateOf(currentProfile.preferredLanguage) }
            var speed by remember(currentProfile.voiceSpeed) { mutableStateOf(currentProfile.voiceSpeed) }
            var autoListen by remember(currentProfile.autoListen) { mutableStateOf(currentProfile.autoListen) }
            var newPassword by remember { mutableStateOf("") }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Profile Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Preferred Language: $lang (auto / bn-BD / en-US)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("auto", "bn-BD", "en-US").forEach { code ->
                    FilterChip(
                        selected = lang == code,
                        onClick = { lang = code },
                        label = { Text(code) }
                    )
                }
            }
            Text("Voice Speed: ${"%.1f".format(speed)}x")
            Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.5f..2.0f)

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Auto-listen on start")
                Switch(checked = autoListen, onCheckedChange = { autoListen = it })
            }

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("Set/Change Settings Password (blank to keep)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    scope.launch {
                        prefs.saveProfile(name, lang, speed, autoListen)
                        if (newPassword.isNotEmpty()) {
                            prefs.setSettingsPassword(newPassword)
                        }
                        onClose()
                    }
                }) {
                    Text("Save Profile")
                }
                if (currentProfile.isPasswordEnabled) {
                    OutlinedButton(onClick = {
                        scope.launch { prefs.setSettingsPassword("") }
                    }) {
                        Text("Remove Lock")
                    }
                }
                OutlinedButton(onClick = onClose) {
                    Text("Back")
                }
            }
        }
    }
}
