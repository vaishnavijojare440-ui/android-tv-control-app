package com.antigravity.os.remote.ui.screens.remote

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.domain.model.AppCategory
import com.antigravity.os.remote.domain.model.AppLaunchCommand
import com.antigravity.os.remote.domain.model.ConnectionState
import com.antigravity.os.remote.domain.model.ConnectionStatus
import com.antigravity.os.remote.domain.model.RemoteCommand
import com.antigravity.os.remote.domain.model.SmartSuggestion
import com.antigravity.os.remote.domain.model.TvDevice
import com.antigravity.os.remote.ui.components.*
import com.antigravity.os.remote.ui.theme.*

/**
 * Main Remote Control Dashboard.
 *
 * The primary screen for controlling a connected TV device.
 * Features D-Pad navigation, media controls, quick actions,
 * volume slider, app launchers, and AI-powered suggestions.
 *
 * Layout sections (top to bottom):
 * 1. Connection status bar
 * 2. AI-powered suggestion banner (contextual)
 * 3. D-Pad navigation ring
 * 4. Quick action buttons (Home, Back, Assistant, Power, Settings)
 * 5. Media transport controls
 * 6. Volume slider
 * 7. Quick app launchers
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteDashboardScreen(
    connectedDevice: TvDevice,
    connectionState: ConnectionState,
    suggestions: List<SmartSuggestion>,
    volume: Int,
    isMuted: Boolean,
    currentApp: String?,
    onDpadDirection: (RemoteCommand) -> Unit,
    onDpadCenter: () -> Unit,
    onMediaCommand: (RemoteCommand) -> Unit,
    onActionCommand: (RemoteCommand) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onMuteToggle: () -> Unit,
    onLaunchApp: (AppLaunchCommand) -> Unit,
    onSuggestionTap: (SmartSuggestion) -> Unit,
    onDismissSuggestion: (SmartSuggestion) -> Unit,
    onNavigateToGesture: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToApps: () -> Unit,
    onDisconnect: () -> Unit,
    onReconnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isConnected = connectionState.status == ConnectionStatus.CONNECTED

    // Background pulsing effect
    val bgPulse by rememberInfiniteTransition(label = "dashBg").animateFloat(
        initialValue = 0.02f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackVoid)
    ) {
        // Animated ambient glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = bgPulse),
                        NeonCyan.copy(alpha = 0f)
                    ),
                    center = Offset(size.width / 2, size.height * 0.25f),
                    radius = size.minDimension * 0.5f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PurpleGlow.copy(alpha = bgPulse * 0.6f),
                        PurpleGlow.copy(alpha = 0f)
                    ),
                    center = Offset(size.width * 0.8f, size.height * 0.7f),
                    radius = size.minDimension * 0.35f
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

            // === SECTION 1: Connection Status Bar ===
            ConnectionStatusBar(
                isConnected = isConnected,
                deviceName = connectedDevice.customName ?: connectedDevice.name,
                signalStrength = connectionState.signalStrength,
                latencyMs = connectionState.latencyMs
            )

            // Quick controls beside status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isConnected) {
                    TextButton(onClick = onReconnect) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Reconnect",
                            tint = AccentOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("RECONNECT", style = CyberTextStyles.terminalLabel, color = AccentOrange)
                    }
                }
                TextButton(onClick = onNavigateToGesture) {
                    Icon(Icons.Default.TouchApp, contentDescription = "Gesture", tint = NeonCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("GESTURE", style = CyberTextStyles.terminalLabel, color = NeonCyan)
                }
                TextButton(onClick = onNavigateToVoice) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice", tint = PurpleGlow, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("VOICE", style = CyberTextStyles.terminalLabel, color = PurpleGlow)
                }
            }

            // Connection error banner
            AnimatedVisibility(
                visible = connectionState.status == ConnectionStatus.ERROR && connectionState.lastError != null,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                NeonGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowColor = AccentRedAlert
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, "Error", tint = AccentRedAlert, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            connectionState.lastError ?: "Connection error",
                            style = CyberTextStyles.terminalLabel,
                            color = AccentRedAlert,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onReconnect) {
                            Text("RETRY", style = CyberTextStyles.statusBadge, color = AccentOrange)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // === SECTION 2: AI Suggestion Banner ===
            AnimatedVisibility(
                visible = suggestions.isNotEmpty(),
                enter = fadeIn(tween(500)) + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut(tween(300)) + slideOutVertically(targetOffsetY = { -it })
            ) {
                SuggestionBanner(
                    suggestions = suggestions,
                    onTap = onSuggestionTap,
                    onDismiss = onDismissSuggestion
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // === SECTION 3: D-Pad Navigation ===
            NeonSectionHeader(title = "NAVIGATION")
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                NeonDPad(
                    onDirection = { direction ->
                        val cmd = when (direction) {
                            "up" -> RemoteCommand.DPAD_UP
                            "down" -> RemoteCommand.DPAD_DOWN
                            "left" -> RemoteCommand.DPAD_LEFT
                            "right" -> RemoteCommand.DPAD_RIGHT
                            else -> RemoteCommand.DPAD_CENTER
                        }
                        onDpadDirection(cmd)
                    },
                    onCenter = onDpadCenter,
                    size = 180.dp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 4: Quick Action Buttons ===
            NeonSectionHeader(title = "QUICK ACTIONS")
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ControlButton(
                    icon = Icons.Default.Home,
                    label = "HOME",
                    onClick = { onActionCommand(RemoteCommand.HOME) },
                    color = NeonCyan
                )
                ControlButton(
                    icon = Icons.Default.ArrowBack,
                    label = "BACK",
                    onClick = { onActionCommand(RemoteCommand.BACK) },
                    color = NeonCyan
                )
                ControlButton(
                    icon = Icons.Default.Mic,
                    label = "ASST",
                    onClick = { onActionCommand(RemoteCommand.ASSISTANT) },
                    color = PurpleGlow
                )
                ControlButton(
                    icon = Icons.Default.PowerSettingsNew,
                    label = "POWER",
                    onClick = { onActionCommand(RemoteCommand.POWER) },
                    color = MagentaHighlight
                )
                ControlButton(
                    icon = Icons.Default.Settings,
                    label = "MENU",
                    onClick = { onActionCommand(RemoteCommand.MENU) },
                    color = ElectricBlue
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 5: Media Controls ===
            NeonSectionHeader(title = "MEDIA CONTROLS", color = PurpleGlow)
            Spacer(modifier = Modifier.height(12.dp))

            MediaControlBar(
                onCommand = onMediaCommand,
                currentApp = currentApp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 6: Volume Slider ===
            NeonSectionHeader(title = "VOLUME")
            Spacer(modifier = Modifier.height(8.dp))

            NeonVolumeSlider(
                volume = volume,
                isMuted = isMuted,
                onVolumeChange = onVolumeChange,
                onMuteToggle = onMuteToggle
            )

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 7: Quick App Launchers ===
            NeonSectionHeader(title = "QUICK LAUNCH", color = ElectricBlue)
            Spacer(modifier = Modifier.height(12.dp))

            QuickAppLaunchers(
                currentApp = currentApp,
                onLaunchApp = onLaunchApp,
                onViewAll = onNavigateToApps
            )

            Spacer(modifier = Modifier.height(16.dp))

            // === SECTION 8: Disconnect Button ===
            NeonButton(
                text = "DISCONNECT",
                onClick = onDisconnect,
                icon = Icons.Default.Close,
                glowColor = MagentaHighlight.copy(alpha = 0.5f),
                size = NeonButtonSize.SMALL,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(90.dp)) // Bottom nav space
        }
    }
}

/**
 * AI-powered suggestion banner showing contextual recommendations.
 */
@Composable
private fun SuggestionBanner(
    suggestions: List<SmartSuggestion>,
    onTap: (SmartSuggestion) -> Unit,
    onDismiss: (SmartSuggestion) -> Unit
) {
    NeonGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = PurpleGlow
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PurpleGlow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "AI SUGGESTIONS",
                    style = CyberTextStyles.terminalLabel,
                    color = PurpleGlowNeon
                )
            }
            Spacer(Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(suggestions.take(5)) { suggestion ->
                    SuggestionChip(
                        suggestion = suggestion,
                        onTap = { onTap(suggestion) },
                        onDismiss = { onDismiss(suggestion) }
                    )
                }
            }
        }
    }
}

/**
 * Individual suggestion chip card.
 */
@Composable
private fun SuggestionChip(
    suggestion: SmartSuggestion,
    onTap: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onTap),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = GlassSurfaceStrong
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = suggestion.icon,
                    fontSize = 20.sp
                )
                if (suggestion.dismissable) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = TextDim,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = suggestion.title,
                style = CyberTextStyles.terminalLabel,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = suggestion.description,
                style = CyberTextStyles.statusBadge,
                color = TextDim,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(4.dp))
            // Confidence bar
            LinearProgressIndicator(
                progress = { suggestion.confidence.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = PurpleGlow,
                trackColor = GlassSurface
            )
        }
    }
}

/**
 * Media transport control bar with play/pause, stop, skip, rewind, fast-forward.
 */
@Composable
private fun MediaControlBar(
    onCommand: (RemoteCommand) -> Unit,
    currentApp: String?
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Currently playing context
        if (currentApp != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(GlassSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.PlayCircle,
                    contentDescription = null,
                    tint = AccentGreen,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "NOW PLAYING: $currentApp",
                    style = CyberTextStyles.statusBadge,
                    color = AccentGreen,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        // Transport buttons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MediaButton(
                icon = Icons.AutoMirrored.Filled.VolumeDown,
                label = "REW",
                onClick = { onCommand(RemoteCommand.MEDIA_REWIND) },
                size = 44.dp
            )
            MediaButton(
                icon = Icons.Default.SkipPrevious,
                label = "PREV",
                onClick = { onCommand(RemoteCommand.MEDIA_PREVIOUS) },
                size = 44.dp
            )
            // Large play/pause
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(GlassSurfaceStrong)
                    .border(2.dp, PurpleGlow.copy(alpha = 0.6f), CircleShape)
                    .clickable { onCommand(RemoteCommand.MEDIA_PLAY_PAUSE) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = PurpleGlow,
                    modifier = Modifier.size(28.dp)
                )
            }
            MediaButton(
                icon = Icons.Default.SkipNext,
                label = "NEXT",
                onClick = { onCommand(RemoteCommand.MEDIA_NEXT) },
                size = 44.dp
            )
            MediaButton(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                label = "FF",
                onClick = { onCommand(RemoteCommand.MEDIA_FAST_FORWARD) },
                size = 44.dp
            )
        }

        Spacer(Modifier.height(10.dp))

        // Stop button
        MediaButton(
            icon = Icons.Default.Stop,
            label = "STOP",
            onClick = { onCommand(RemoteCommand.MEDIA_STOP) },
            size = 40.dp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

/**
 * Individual media control button.
 */
@Composable
private fun MediaButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(GlassSurface)
                .border(1.dp, NeonCyan.copy(alpha = 0.3f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = NeonCyan.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = CyberTextStyles.statusBadge,
            color = TextDim,
            fontSize = 8.sp
        )
    }
}

/**
 * Quick app launcher row with popular streaming apps.
 */
@Composable
private fun QuickAppLaunchers(
    currentApp: String?,
    onLaunchApp: (AppLaunchCommand) -> Unit,
    onViewAll: () -> Unit
) {
    val quickApps = listOf(
        QuickApp("Netflix", "com.netflix.ninja", Icons.Default.LiveTv, AccentRedAlert),
        QuickApp("YouTube", "com.google.android.youtube.tv", Icons.Default.PlayArrow, AccentRedAlert),
        QuickApp("Prime", "com.amazon.amazonvideo", Icons.Default.ShoppingCart, ElectricBlue),
        QuickApp("Disney+", "com.disney.disneyplus", Icons.Default.Star, ElectricBlue),
        QuickApp("Spotify", "com.spotify.tv.android", Icons.Default.MusicNote, AccentGreen),
        QuickApp("More", "", Icons.Default.Apps, TextDim)
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(quickApps) { app ->
            val isActive = currentApp != null &&
                    currentApp.equals(app.name, ignoreCase = true)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(64.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isActive) GlassSurfaceStrong else GlassSurface)
                        .border(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) AccentGreen.copy(alpha = 0.6f)
                            else app.color.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            if (app.packageName.isNotEmpty()) {
                                onLaunchApp(
                                    AppLaunchCommand(
                                        packageName = app.packageName,
                                        appName = app.name,
                                        appCategory = AppCategory.STREAMING
                                    )
                                )
                            } else {
                                onViewAll()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = app.icon,
                        contentDescription = app.name,
                        tint = if (isActive) AccentGreen else app.color,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = app.name,
                    style = CyberTextStyles.statusBadge,
                    color = if (isActive) AccentGreen else TextDim,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Data class for quick app launcher entries.
 */
private data class QuickApp(
    val name: String,
    val packageName: String,
    val icon: ImageVector,
    val color: Color
)