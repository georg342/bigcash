package com.bigcash.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bigcash.app.ui.components.GlassKeywordField
import com.bigcash.app.ui.components.GlassSurface
import com.bigcash.app.ui.components.GlassTag
import com.bigcash.app.ui.components.GlassTextField
import com.bigcash.core.model.MonitoredPackage

/** Monitored package CRUD, fully user managed. */
@Composable
fun PackageSection(
    packages: List<MonitoredPackage>,
    packageExcludeKeywords: Map<String, List<String>>,
    onSave: (MonitoredPackage, List<String>) -> Unit,
    onDelete: (MonitoredPackage) -> Unit,
) {
    var editing by remember { mutableStateOf<MonitoredPackage?>(null) }
    var creating by remember { mutableStateOf(false) }

    GlassSurface(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row {
            Text(
                text = "Monitored packages",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            GlassTag(text = "Add", onClick = { creating = true })
        }
        packages.forEach { pkg ->
            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(pkg.displayName, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${pkg.packageName} \u2022 ${pkg.bankKey}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val ignored = packageExcludeKeywords[pkg.packageName].orEmpty()
                    if (ignored.isNotEmpty()) {
                        Text(
                            text = "Ignora: ${ignored.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                GlassTag(
                    text = if (pkg.isEnabled) "On" else "Off",
                    selected = pkg.isEnabled,
                    onClick = {
                        onSave(
                            pkg.copy(isEnabled = !pkg.isEnabled),
                            packageExcludeKeywords[pkg.packageName].orEmpty(),
                        )
                    },
                )
                GlassTag(
                    text = "Edit",
                    onClick = { editing = pkg },
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        if (packages.isEmpty()) {
            Text(
                text = "No packages yet. Add the bank apps you want to monitor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }

    if (creating) {
        PackageEditorDialog(
            pkg = MonitoredPackage(packageName = "", bankKey = "", displayName = ""),
            excludeKeywords = emptyList(),
            onDismiss = { creating = false },
            onSave = { pkg, keywords ->
                onSave(pkg, keywords)
                creating = false
            },
            onDelete = {},
        )
    }

    editing?.let { pkg ->
        PackageEditorDialog(
            pkg = pkg,
            excludeKeywords = packageExcludeKeywords[pkg.packageName].orEmpty(),
            onDismiss = { editing = null },
            onSave = { updated, keywords ->
                onSave(updated, keywords)
                editing = null
            },
            onDelete = {
                onDelete(pkg)
                editing = null
            },
        )
    }
}

@Composable
private fun PackageEditorDialog(
    pkg: MonitoredPackage,
    excludeKeywords: List<String>,
    onDismiss: () -> Unit,
    onSave: (MonitoredPackage, List<String>) -> Unit,
    onDelete: () -> Unit,
) {
    var packageName by remember { mutableStateOf(pkg.packageName) }
    var bankKey by remember { mutableStateOf(pkg.bankKey) }
    var displayName by remember { mutableStateOf(pkg.displayName) }
    var ignored by remember { mutableStateOf(excludeKeywords) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (pkg.id == 0L) "Add package" else "Edit package") },
        confirmButton = {
            TextButton(
                onClick = {
                    if (packageName.isNotBlank() && bankKey.isNotBlank()) {
                        onSave(
                            pkg.copy(
                                packageName = packageName.trim(),
                                bankKey = bankKey.trim().lowercase(),
                                displayName = displayName.ifBlank { bankKey.trim() },
                            ),
                            ignored,
                        )
                    }
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                GlassTextField(displayName, { displayName = it }, "Display name")
                GlassTextField(packageName, { packageName = it }, "Package name")
                GlassTextField(bankKey, { bankKey = it }, "Bank key (rules match on this)")
                GlassKeywordField(
                    label = "Palavras ignoradas neste app",
                    keywords = ignored,
                    onKeywordsChange = { ignored = it },
                )
                if (pkg.id != 0L) {
                    TextButton(onClick = onDelete) { Text("Remove package") }
                }
            }
        },
    )
}
