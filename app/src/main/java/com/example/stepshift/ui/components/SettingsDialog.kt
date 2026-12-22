package com.example.stepshift.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.stepshift.model.SimulationConfig
import com.example.stepshift.ui.LsposedModuleStatus

@Composable
fun SettingsDialog(
    isRootAvailable: Boolean?,
    config: SimulationConfig,
    moduleStatus: LsposedModuleStatus,
    hcWriteGranted: Boolean?,
    isLsposedChannelEnabled: Boolean,
    appVersion: String,
    onDismiss: () -> Unit,
    onGrantRootPermissions: () -> Unit,
    onRefreshSystemStatus: () -> Unit,
    onOpenLsposedManager: () -> Unit,
    onOpenHealthSettings: () -> Unit,
    onUpdateConfig: (SimulationConfig) -> Unit
) {
    var autoCadence by remember { mutableStateOf(config.autoCadence) }
    var customCadence by remember { mutableStateOf(config.customCadenceSpm.toString()) }
    var driftIntensity by remember { mutableStateOf(config.driftIntensityMeters.toFloat()) }
    var injectGps by remember { mutableStateOf(config.injectRootGps) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Settings and privileges",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider()

                // Section 1: Root & Mock Privilege
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Root (SU) status",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (isRootAvailable) {
                                    true -> "Root access granted (UID: 0)"
                                    false -> "Root access not detected"
                                    null -> "Checking root access..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isRootAvailable == true) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                            )

                            Button(
                                onClick = onGrantRootPermissions,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Grant permissions", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Section 1.5: LSPosed module self-check
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LSPosed step-sensor module",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = onRefreshSystemStatus, modifier = Modifier.size(22.dp)) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Check again",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val (statusIcon, statusTint) = when {
                                moduleStatus.active -> Icons.Default.CheckCircle to MaterialTheme.colorScheme.secondary
                                moduleStatus.installed -> Icons.Default.Warning to MaterialTheme.colorScheme.tertiary
                                else -> Icons.Default.Cancel to MaterialTheme.colorScheme.error
                            }
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = statusTint
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        moduleStatus.active ->
                                            "Active · sensor hook running" +
                                                    (moduleStatus.versionName?.let { " (v$it)" } ?: "")
                                        moduleStatus.installed ->
                                            "Installed" + (moduleStatus.versionName?.let { " v$it" } ?: "") + " · inactive"
                                        else -> "Module not installed"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusTint
                                )
                                Text(
                                    text = when {
                                        moduleStatus.active ->
                                            "The module can provide simulated sensor data to apps included in its LSPosed scope."
                                        moduleStatus.installed ->
                                            "Enable the module in LSPosed Manager, configure StepShift and an authorized test app in its scope, then force-stop and restart the test app."
                                        else ->
                                            "Install the companion module APK and enable it in LSPosed before testing sensor integration."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!moduleStatus.active && isLsposedChannelEnabled) {
                                    Text(
                                        text = "LSPosed is selected, but the module is not active. This destination is unavailable.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            if (moduleStatus.installed && !moduleStatus.active) {
                                Button(
                                    onClick = onOpenLsposedManager,
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Open manager", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // Section 1.6: Health Connect permission
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Health Connect",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val (hcIcon, hcTint) = when (hcWriteGranted) {
                                true -> Icons.Default.CheckCircle to MaterialTheme.colorScheme.secondary
                                false -> Icons.Default.Warning to MaterialTheme.colorScheme.tertiary
                                null -> Icons.Default.Sync to MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Icon(
                                imageVector = hcIcon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = hcTint
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (hcWriteGranted) {
                                        true -> "Step write permission granted"
                                        false -> "Step write permission not granted"
                                        null -> "Checking permissions..."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = hcTint
                                )
                                if (hcWriteGranted == false) {
                                    Text(
                                        text = "Step records cannot be written to Health Connect.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (hcWriteGranted == false) {
                                Button(
                                    onClick = onOpenHealthSettings,
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Grant access", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // Section 2: Location Mocking Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Inject mock GPS locations into Android",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Modify system location using TestProvider and root access",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = injectGps,
                        onCheckedChange = { injectGps = it }
                    )
                }

                // Section 3: Cadence & Physics
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Cadence settings",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Automatically adapt cadence to the selected pace",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Switch(
                            checked = autoCadence,
                            onCheckedChange = { autoCadence = it }
                        )
                    }

                    if (!autoCadence) {
                        OutlinedTextField(
                            value = customCadence,
                            onValueChange = { customCadence = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Fixed cadence (steps/min)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Section 4: GPS Drift Intensity
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "GPS micro-drift intensity (%.2f m)".format(driftIntensity),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = driftIntensity,
                        onValueChange = { driftIntensity = it },
                        valueRange = 0.2f..3.0f,
                        steps = 28
                    )
                }

                // About line
                Text(
                    text = "StepShift v$appVersion · LSPosed module " +
                            (moduleStatus.versionName?.let { "v$it" } ?: "Not installed"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                // Save Button
                Button(
                    onClick = {
                        val customCad = customCadence.toIntOrNull() ?: 115
                        onUpdateConfig(
                            config.copy(
                                autoCadence = autoCadence,
                                customCadenceSpm = customCad,
                                driftIntensityMeters = driftIntensity.toDouble(),
                                injectRootGps = injectGps
                            )
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save settings", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
