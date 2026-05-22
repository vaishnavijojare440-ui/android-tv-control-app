package com.antigravity.os.remote.ui.screens.settings

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.domain.model.DeviceType
import com.antigravity.os.remote.domain.model.SmartRoutine
import com.antigravity.os.remote.domain.model.TvDevice
import com.antigravity.os.remote.ui.components.*
import com.antigravity.os.remote.ui.theme.*

/**
 * Settings & Device Management Screen.
 *
 * Combines application settings (theme, connectivity, security, AI)
 * with device management (paired devices list, device details, unpair).
 *
 * Sections:
 * 1. Paired Devices Management
 * 2. Appearance Settings
 * 3. Connectivity Settings
 * 4. Voice & AI Settings
 * 5. Security Settings
 * 6. About & Info
 */
@Composable
fun SettingsScreen(
    pairedDevices: List<TvDevice>,
    activeRoutines: List<SmartRoutine>,
    appVersion: String,
    hapticEnabled: Boolean,
    biometricEnabled: Boolean,
    autoConnect: Boolean,
    keepAliveService: Boolean,
    voiceWakeEnabled: Boolean,
    aiSuggestionsEnabled: Boolean,
    onHapticToggle: (Boolean) -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onAutoConnectToggle: (Boolean) -> Unit,
    onKeepAliveToggle: (Boolean) -> Unit,
    onVoiceWakeToggle: (Boolean) -> Unit,
    onAiSuggestionsToggle: (Boolean) -> Unit,
    onDeviceSelected: (TvDevice) -> Unit,
    onUnpairDevice: (TvDevice) -> Unit,
    onRenameDevice: (TvDevice, String) -> Unit,
    onToggleFavorite: (TvDevice) -> Unit,
    onClearVoiceHistory: () -> Unit,
    onClearBehaviorData: () -> Unit,
    onNavigateToRoutines: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val bgPulse by rememberInfiniteTransition(label = "settingsBg").animateFloat(
        initialValue = 0.02f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "settingsBg"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackVoid)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = bgPulse), ElectricBlue.copy(alpha = 0f)),
                    center = Offset(size.width * 0.5f, size.height * 0.3f),
                    radius = size.minDimension * 0.5f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = ElectricBlue)
                }
                Text(
                    "SETTINGS",
                    style = CyberTextStyles.hudDisplay.copy(fontSize = 18.sp),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // === SECTION 1: Paired Devices ===
            NeonSectionHeader(title = "PAIRED DEVICES", color = NeonCyan)
            Spacer(modifier = Modifier.height(8.dp))

            if (pairedDevices.isEmpty()) {
                NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No paired devices. Discover and pair a TV to get started.",
                        style = CyberTextStyles.terminalLabel,
                        color = TextDim,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                pairedDevices.forEach { device ->
                    PairedDeviceCard(
                        device = device,
                        onSelect = { onDeviceSelected(device) },
                        onUnpair = { onUnpairDevice(device) },
                        onToggleFavorite = { onToggleFavorite(device) },
                        onRename = { newName -> onRenameDevice(device, newName) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 2: Appearance ===
            SettingsSection(
                title = "APPEARANCE",
                icon = Icons.Default.Palette,
                color = NeonCyan
            ) {
                SettingsToggleItem(
                    icon = Icons.Default.Vibration,
                    label = "Haptic Feedback",
                    description = "Vibrate on button press",
                    checked = hapticEnabled,
                    onToggle = onHapticToggle,
                    color = NeonCyan
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // === SECTION 3: Connectivity ===
            SettingsSection(
                title = "CONNECTIVITY",
                icon = Icons.Default.Wifi,
                color = ElectricBlue
            ) {
                SettingsToggleItem(
                    icon = Icons.Default.Link,
                    label = "Auto-Connect",
                    description = "Automatically connect to last device",
                    checked = autoConnect,
                    onToggle = onAutoConnectToggle,
                    color = ElectricBlue
                )
                HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleItem(
                    icon = Icons.Default.Sync,
                    label = "Keep Alive Service",
                    description = "Maintain connection in background",
                    checked = keepAliveService,
                    onToggle = onKeepAliveToggle,
                    color = ElectricBlue
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // === SECTION 4: Voice & AI ===
            SettingsSection(
                title = "VOICE & AI",
                icon = Icons.Default.AutoAwesome,
                color = PurpleGlow
            ) {
                SettingsToggleItem(
                    icon = Icons.Default.Mic,
                    label = "Voice Wake",
                    description = "Activate voice from remote screen",
                    checked = voiceWakeEnabled,
                    onToggle = onVoiceWakeToggle,
                    color = PurpleGlow
                )
                HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleItem(
                    icon = Icons.Default.Psychology,
                    label = "AI Suggestions",
                    description = "Show smart usage suggestions",
                    checked = aiSuggestionsEnabled,
                    onToggle = onAiSuggestionsToggle,
                    color = PurpleGlow
                )
                HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsActionItem(
                    icon = Icons.Default.Route,
                    label = "Smart Routines",
                    description = "${activeRoutines.size} active routines",
                    onClick = onNavigateToRoutines,
                    color = PurpleGlow
                )
                HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsActionItemDanger(
                    icon = Icons.Default.Delete,
                    label = "Clear Voice History",
                    description = "Delete all saved voice commands",
                    onClick = onClearVoiceHistory
                )
                HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsActionItemDanger(
                    icon = Icons.Default.CleaningServices,
                    label = "Clear Behavior Data",
                    description = "Reset AI learning data",
                    onClick = onClearBehaviorData
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // === SECTION 5: Security ===
            SettingsSection(
                title = "SECURITY",
                icon = Icons.Default.Security,
                color = AccentGreen
            ) {
                SettingsToggleItem(
                    icon = Icons.Default.Fingerprint,
                    label = "Biometric Lock",
                    description = "Require fingerprint to open app",
                    checked = biometricEnabled,
                    onToggle = onBiometricToggle,
                    color = AccentGreen
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // === SECTION 6: About ===
            SettingsSection(
                title = "ABOUT",
                icon = Icons.Default.Info,
                color = TextDim
            ) {
                SettingsInfoItem(
                    icon = Icons.Default.Android,
                    label = "App Version",
                    value = appVersion,
                    color = TextDim
                )
                HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsInfoItem(
                    icon = Icons.Default.Code,
                    label = "Protocol",
                    value = "Android TV Remote v2.0",
                    color = TextDim
                )
                HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsInfoItem(
                    icon = Icons.Default.Security,
                    label = "Encryption",
                    value = "AES-256 / TLS 1.3",
                    color = TextDim
                )
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

/**
 * Paired device card with actions.
 */
@Composable
private fun PairedDeviceCard(
    device: TvDevice,
    onSelect: () -> Unit,
    onUnpair: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: (String) -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf(device.customName ?: device.name) }

    NeonGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = if (device.isFavorite) AccentGold else NeonCyan.copy(alpha = 0.3f),
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Device type icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GlassSurfaceStrong)
                    .border(1.dp, NeonCyan.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (device.deviceType) {
                        DeviceType.ANDROID_TV, DeviceType.GOOGLE_TV, DeviceType.NVIDIA_SHIELD -> Icons.Default.Tv
                        DeviceType.CHROMECAST -> Icons.Default.Cast
                        DeviceType.AMAZON_FIRE_TV -> Icons.Default.DevicesOther
                        DeviceType.ROKU -> Icons.Default.Sensors
                        DeviceType.LG_WEBOS -> Icons.Default.DesktopWindows
                        DeviceType.SAMSUNG_TIZEN -> Icons.Default.SmartScreen
                        DeviceType.UNKNOWN -> Icons.Default.Devices
                    },
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        device.customName ?: device.name,
                        style = CyberTextStyles.terminalLabel,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (device.isFavorite) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Favorite",
                            tint = AccentGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    "${device.manufacturer} ${device.model} • ${device.ipAddress}",
                    style = CyberTextStyles.statusBadge,
                    color = TextDim,
                    maxLines = 1
                )
            }

            // Action buttons
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                Icon(
                    if (device.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    "Toggle Favorite",
                    tint = if (device.isFavorite) AccentGold else TextDim,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = { showRenameDialog = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Edit, "Rename", tint = ElectricBlue, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onUnpair, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.LinkOff, "Unpair", tint = AccentRedAlert, modifier = Modifier.size(18.dp))
            }
        }
    }

    // Rename dialog
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = {
                Text(
                    "Rename Device",
                    style = CyberTextStyles.hudDisplay.copy(fontSize = 16.sp),
                    color = TextPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Device Name", color = TextDim) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        cursorColor = NeonCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRename(renameText)
                    showRenameDialog = false
                }) {
                    Text("RENAME", color = NeonCyan, style = CyberTextStyles.terminalLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("CANCEL", color = TextDim, style = CyberTextStyles.terminalLabel)
                }
            },
            containerColor = BlackSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

/**
 * Settings section container with header.
 */
@Composable
private fun SettingsSection(
    title: String,
    icon: ImageVector,
    color: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, style = CyberTextStyles.terminalLabel, color = color)
    }
    Spacer(Modifier.height(4.dp))

    NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp)) {
            content()
        }
    }
}

/**
 * Toggle settings item.
 */
@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    label: String,
    description: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = CyberTextStyles.terminalLabel, color = TextPrimary)
            Text(description, style = CyberTextStyles.statusBadge, color = TextDim)
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = color,
                checkedTrackColor = color.copy(alpha = 0.3f),
                uncheckedThumbColor = TextDim,
                uncheckedTrackColor = GlassSurface
            )
        )
    }
}

/**
 * Action settings item.
 */
@Composable
private fun SettingsActionItem(
    icon: ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = CyberTextStyles.terminalLabel, color = TextPrimary)
            Text(description, style = CyberTextStyles.statusBadge, color = TextDim)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextDim, modifier = Modifier.size(18.dp))
    }
}

/**
 * Dangerous action settings item (red-tinted).
 */
@Composable
private fun SettingsActionItemDanger(
    icon: ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showConfirm = true }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AccentRedAlert.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = CyberTextStyles.terminalLabel, color = AccentRedAlert.copy(alpha = 0.8f))
            Text(description, style = CyberTextStyles.statusBadge, color = TextDim)
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = {
                Text("Confirm", style = CyberTextStyles.hudDisplay.copy(fontSize = 16.sp), color = TextPrimary)
            },
            text = {
                Text(
                    "Are you sure you want to $description.lowercase()?",
                    style = CyberTextStyles.terminalLabel,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onClick()
                }) {
                    Text("CONFIRM", color = AccentRedAlert, style = CyberTextStyles.terminalLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text("CANCEL", color = TextDim, style = CyberTextStyles.terminalLabel)
                }
            },
            containerColor = BlackSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

/**
 * Info display item.
 */
@Composable
private fun SettingsInfoItem(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = CyberTextStyles.terminalLabel, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(value, style = CyberTextStyles.dataValue, color = color.copy(alpha = 0.6f))
    }
}