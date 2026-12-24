package com.hrrobiul.calcxse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hrrobiul.calcxse.data.PocketPhoneApp
import com.hrrobiul.calcxse.data.VaultCategory
import com.hrrobiul.calcxse.data.VaultItem

@Composable
fun PrivateSpaceScreen(
    isDecoySpace: Boolean,
    items: List<VaultItem>,
    pocketApps: List<PocketPhoneApp>,
    onMoveToTrash: (String) -> Unit,
    onRestoreItem: (String) -> Unit,
    onExportToGallery: (String) -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenTelegram: () -> Unit,
    onPanicExitToCalculator: () -> Unit
) {
    var mode by remember { mutableStateOf("POCKET_PHONE") }
    var selectedCategory by remember { mutableStateOf(VaultCategory.PHOTOS) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isDecoySpace) "CalcX-SE Space (Lite)" else "CalcX-SE Private Space",
                style = MaterialTheme.typography.titleLarge
            )
            Button(onClick = onPanicExitToCalculator) {
                Text("Calc")
            }
        }
        Text("create by HR Robiul", style = MaterialTheme.typography.labelMedium)

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == "POCKET_PHONE",
                onClick = { mode = "POCKET_PHONE" },
                label = { Text("Pocket Phone") }
            )
            FilterChip(
                selected = mode == "FILES",
                onClick = { mode = "FILES" },
                label = { Text("Private Files") }
            )
            FilterChip(
                selected = mode == "TRASH",
                onClick = { mode = "TRASH" },
                label = { Text("90-Day Trash") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (mode) {
            "POCKET_PHONE" -> {
                Text("Mini private workspace: browser downloads, locked app shortcuts, notes & backup.")
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(pocketApps, key = { it.packageName }) { app ->
                        ListItem(
                            headlineContent = { Text(app.label) },
                            supportingContent = { Text(if (app.isLocked) "Locked in CalcX-SE" else "Open") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onOpenTutorial) { Text("YouTube Tutorial") }
                    OutlinedButton(onClick = onOpenTelegram) { Text("Telegram") }
                }
            }
            "FILES" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VaultCategory.entries.take(4).forEach { cat ->
                        AssistChip(
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                val visible = items.filter {
                    it.category == selectedCategory && it.deletedAtEpochMs == null && it.isDecoyItem == isDecoySpace
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(visible, key = { it.id }) { item ->
                        ListItem(
                            headlineContent = { Text(item.name) },
                            supportingContent = { Text(item.category.folderName) },
                            trailingContent = {
                                Row {
                                    TextButton(onClick = { onExportToGallery(item.id) }) { Text("Gallery") }
                                    TextButton(onClick = { onMoveToTrash(item.id) }) { Text("Delete") }
                                }
                            }
                        )
                    }
                }
            }
            else -> {
                val trashed = items.filter { it.deletedAtEpochMs != null }
                Text("Deleted files stay for 90 days before auto-delete.")
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(trashed, key = { it.id }) { item ->
                        ListItem(
                            headlineContent = { Text(item.name) },
                            trailingContent = {
                                TextButton(onClick = { onRestoreItem(item.id) }) { Text("Restore") }
                            }
                        )
                    }
                }
            }
        }
    }
}
