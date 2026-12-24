package com.hrrobiul.calcxse

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hrrobiul.calcxse.data.*
import com.hrrobiul.calcxse.security.PocketSpaceController
import com.hrrobiul.calcxse.ui.screens.MinimalCalculatorScreen
import com.hrrobiul.calcxse.ui.screens.PrivateSpaceScreen
import com.hrrobiul.calcxse.ui.screens.SecretBrowserScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Screenshot & screen recording protection
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContent {
            MaterialTheme {
                CalcXApp(
                    onOpenExternalUrl = { url ->
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                )
            }
        }
    }
}

@Composable
private fun CalcXApp(
    onOpenExternalUrl: (String) -> Unit
) {
    var route by remember { mutableStateOf("CALC") } // CALC, REAL_SPACE, DECOY_SPACE, BROWSER
    var showLeftMenu by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var config by remember { mutableStateOf(SecurityConfig()) }
    val history = remember { mutableStateListOf<CalcHistoryEntry>() }
    val items = remember {
        mutableStateListOf(
            VaultItem("1", "Welcome_Note.txt", VaultCategory.NOTES, createdAtEpochMs = System.currentTimeMillis())
        )
    }
    val pocketApps = remember {
        listOf(
            PocketPhoneApp("com.android.chrome", "Secret Google Browser", true),
            PocketPhoneApp("com.hrrobiul.calcxse.notes", "Private Notes", true),
            PocketPhoneApp("com.hrrobiul.calcxse.applock", "App Lock Center", true)
        )
    }
    val controller = remember { PocketSpaceController(items, pocketApps.toMutableList()) }

    when (route) {
        "CALC" -> MinimalCalculatorScreen(
            config = config,
            history = history,
            onUnlockRealVault = { route = "REAL_SPACE" },
            onUnlockDecoyVault = { route = "DECOY_SPACE" },
            onOpenResetDialog = { showResetDialog = true },
            onOpenLeftMenu = { showLeftMenu = true },
            onRecordHistory = { history.add(0, it) }
        )
        "REAL_SPACE", "DECOY_SPACE" -> PrivateSpaceScreen(
            isDecoySpace = route == "DECOY_SPACE",
            items = items,
            pocketApps = pocketApps,
            onMoveToTrash = { id -> controller.softDelete(id, System.currentTimeMillis()) },
            onRestoreItem = { id -> controller.restoreFromTrash(id) },
            onExportToGallery = { /* Export hook via MediaStore */ },
            onOpenTutorial = { onOpenExternalUrl("https://youtube.com/@robiulofficialtech?si=azRoTLcO1pG6UX6f") },
            onOpenTelegram = { onOpenExternalUrl("https://t.me/RobiulOfficialTech") },
            onPanicExitToCalculator = { route = "CALC" }
        )
        "BROWSER" -> SecretBrowserScreen(
            onBack = { route = "REAL_SPACE" }
        )
    }

    if (showLeftMenu) {
        AlertDialog(
            onDismissRequest = { showLeftMenu = false },
            title = { Text("CalcX-SE Menu & History") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("History count: ${history.size}")
                    Text("Utilities: Timer • Alarm • Weather • Notepad • Web Search • AI Chat • Flashlight")
                    TextButton(onClick = {
                        showLeftMenu = false
                        route = "BROWSER"
                    }) { Text("Open Google Browser") }
                    TextButton(onClick = {
                        onOpenExternalUrl("https://youtube.com/@robiulofficialtech?si=azRoTLcO1pG6UX6f")
                    }) { Text("YouTube Tutorial") }
                    TextButton(onClick = {
                        onOpenExternalUrl("https://t.me/RobiulOfficialTech")
                    }) { Text("Telegram Channel") }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLeftMenu = false }) { Text("Close") }
            }
        )
    }

    if (showResetDialog) {
        var inputValue by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Password (CalcX-SE)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter Email, Mobile, or Birth Year to verify:")
                    OutlinedTextField(
                        value = inputValue,
                        onValueChange = { inputValue = it },
                        label = { Text("Email / Mobile / Birth Year") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it },
                        label = { Text("New PIN (4/6/8 digits)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val ok = config.recoveryEmail.isBlank() && config.recoveryPhone.isBlank() && config.birthYear.isBlank()
                        || controller.verifyResetChallenge(config, inputValue, inputValue, inputValue)
                    if (ok && newPin.length in listOf(4, 6, 8)) {
                        config = config.copy(pin = newPin, pinLength = newPin.length)
                    }
                    showResetDialog = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}
