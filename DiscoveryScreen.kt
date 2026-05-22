package com.antigravity.os.remote.ui.screens.discovery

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.domain.model.DeviceType
import com.antigravity.os.remote.domain.model.TvDevice
import com.antigravity.os.remote.ui.components.NeonButton
import com.antigravity.os.remote.ui.components.NeonButtonSize
import com.antigravity.os.remote.ui.components.NeonGlassCard
import com.antigravity.os.remote.ui.components.NeonSectionHeader
import com.antigravity.os.remote.ui.theme.*

@Composable
fun DiscoveryScreen(
    devices: List<TvDevice>,
    isScanning: Boolean,
    onScan: () -> Unit,
    onDeviceSelected: (TvDevice) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")

    val scanRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanRotation"
    )

    val scanPulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanPulse"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BlackVoid)
            .padding(top = 48.dp)
    ) {
        // Header
        Text(
            text = "DEVICE DISCOVERY",
            style = CyberTextStyles.hudDisplay.copy(fontSize = 24.sp),
            modifier = Modifier.padding(horizontal = 24.dp),
            color = NeonCyan
        )
        Text(
            text = if (isScanning) "SCANNING NETWORK…" 
                   else if (devices.isNotEmpty()) "${devices.size} DEVICES DETECTED"
                   else "NO DEVICES FOUND",
            style = CyberTextStyles.terminalLabel,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            color = if (isScanning) StatusSearching else TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Scanning radar animation
        if (isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                // Radar rings
                repeat(3) { index ->
                    Canvas(modifier = Modifier.size((80 - index * 20).dp)) {
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.15f * (3 - index)),
                            radius = size.minDimension / 2,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                        )
                    }
                }
                // Scanning line
                Icon(
                    imageVector = Icons.Default.Radar,
                    contentDescription = "Scanning",
                    tint = NeonCyan.copy(alpha = scanPulse),
                    modifier = Modifier
                        .size(48.dp)
                        .rotate(scanRotation)
                )
            }
            
            // Scanning text with dots
            val dots by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "dots"
            )
            Text(
                text = "SEARCHING${".".repeat(dots.toInt())}",
                style = CyberTextStyles.terminalLabel,
                color = NeonCyan.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scan button
        NeonButton(
            text = if (isScanning) "SCANNING..." else "SCAN NETWORK",
            onClick = onScan,
            icon = Icons.Default.Radar,
            glowColor = NeonCyan,
            enabled = !isScanning,
            size = NeonButtonSize.MEDIUM,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        NeonSectionHeader(title = "DISCOVERED DEVICES", modifier = Modifier.padding(horizontal = 24.dp))

        Spacer(modifier = Modifier.height(12.dp))

        // Device list
        if (devices.isEmpty() && !isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.TvOff,
                        contentDescription = null,
                        tint = TextDim,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No devices found on the network.\nEnsure your TV is on the same WiFi.",
                        style = CyberTextStyles.terminalLabel, color = TextDim,
                        textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(devices) { device ->
                    DeviceCard(device = device, onClick = { onDeviceSelected(device) })
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(device: TvDevice, onClick: () -> Unit) {
    val deviceIcon = when (device.deviceType) {
        DeviceType.ANDROID_TV, DeviceType.GOOGLE_TV -> Icons.Default.Tv
        DeviceType.CHROMECAST -> Icons.Default.Cast
        DeviceType.NVIDIA_SHIELD -> Icons.Default.Gamepad
        DeviceType.AMAZON_FIRE_TV -> Icons.Default.Devices
        DeviceType.ROKU -> Icons.Default.Stream
        else -> Icons.Default.DevicesOther
    }

    NeonGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = if (device.isPaired) AccentGreen else NeonCyan,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Device icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GlassSurfaceStrong),
                contentAlignment = Alignment.Center
            ) {
                Icon(deviceIcon, null, tint = NeonCyan, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    device.customName ?: device.name,
                    style = CyberTextStyles.dataValue,
                    color = TextPrimary
                )
                Text(
                    "${device.deviceType.displayName} • ${device.ipAddress}",
                    style = CyberTextStyles.terminalLabel,
                    color = TextSecondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (device.isPaired) {
                        Icon(Icons.Default.CheckCircle, null,
                            tint = AccentGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PAIRED", style = CyberTextStyles.statusBadge, color = AccentGreen)
                    }
                }
            }

            // Signal indicator
            SignalStrengthIndicator(device.signalStrength)

            Spacer(modifier = Modifier.width(8.dp))

            Icon(Icons.Default.ChevronRight, null, tint = NeonCyan.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun SignalStrengthIndicator(strength: Int) {
    Row(verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(4) { index ->
            val barHeight = when {
                strength > (index + 1) * 25 -> (12 + index * 3).dp
                else -> 3.dp
            }
            val barColor = when {
                strength > 50 -> AccentGreen
                strength > 25 -> AccentOrange
                else -> AccentRedAlert
            }
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(barHeight)
                    .background(barColor.copy(alpha = if (strength > index * 25) 1f else 0.2f),
                        RoundedCornerShape(2.dp))
            )
        }
    }
}