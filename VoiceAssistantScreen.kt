package com.antigravity.os.remote.ui.screens.voice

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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.domain.model.VoiceAction
import com.antigravity.os.remote.domain.model.VoiceCommand
import com.antigravity.os.remote.ui.components.*
import com.antigravity.os.remote.ui.theme.*

/**
 * Voice Assistant Screen.
 *
 * Provides voice-based TV control with real-time speech recognition
 * visualization, voice command history, and quick voice actions.
 * Features:
 * - Animated microphone button with listening state
 * - Real-time audio waveform visualization
 * - Speech-to-text result display
 * - Voice command history (recent queries)
 * - Quick voice action chips
 * - Command execution feedback
 */
@Composable
fun VoiceAssistantScreen(
    isListening: Boolean,
    transcribedText: String,
    voiceHistory: List<VoiceCommand>,
    recentCommands: List<String>,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSendCommand: (VoiceCommand) -> Unit,
    onQuickAction: (VoiceAction, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgPulse by rememberInfiniteTransition(label = "voiceBg").animateFloat(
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
        // Ambient purple glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PurpleGlow.copy(alpha = bgPulse), PurpleGlow.copy(alpha = 0f)),
                    center = Offset(size.width / 2, size.height * 0.35f),
                    radius = size.minDimension * 0.5f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = PurpleGlow)
                }
                Text(
                    "VOICE ASSISTANT",
                    style = CyberTextStyles.hudDisplay.copy(fontSize = 18.sp),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (isListening) {
                    Text(
                        "● LISTENING",
                        style = CyberTextStyles.statusBadge,
                        color = AccentRedAlert,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AccentRedAlert.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // === Main Microphone Visualizer ===
            MicVisualizer(
                isListening = isListening,
                transcribedText = transcribedText,
                onToggleListening = {
                    if (isListening) onStopListening() else onStartListening()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // === Transcribed text display ===
            AnimatedVisibility(
                visible = transcribedText.isNotEmpty() && !isListening,
                enter = fadeIn(tween(300)) + expandVertically(),
                exit = fadeOut(tween(200)) + shrinkVertically()
            ) {
                NeonGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowColor = PurpleGlow
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "RECOGNIZED",
                                style = CyberTextStyles.terminalLabel,
                                color = PurpleGlowNeon
                            )
                            NeonButton(
                                text = "SEND",
                                onClick = {
                                    onSendCommand(
                                        VoiceCommand(
                                            query = transcribedText,
                                            action = VoiceAction.SEARCH
                                        )
                                    )
                                },
                                icon = Icons.Default.Send,
                                glowColor = PurpleGlow,
                                size = NeonButtonSize.SMALL
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = transcribedText,
                            style = CyberTextStyles.hudDisplay.copy(fontSize = 16.sp),
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === Quick Voice Actions ===
            NeonSectionHeader(title = "QUICK COMMANDS", color = PurpleGlow)
            Spacer(modifier = Modifier.height(12.dp))

            VoiceQuickActions(
                onQuickAction = onQuickAction
            )

            Spacer(modifier = Modifier.height(20.dp))

            // === Recent Commands ===
            NeonSectionHeader(title = "RECENT COMMANDS", color = ElectricBlue)
            Spacer(modifier = Modifier.height(12.dp))

            if (recentCommands.isEmpty()) {
                NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No recent voice commands.\nTap the microphone to start.",
                        style = CyberTextStyles.terminalLabel,
                        color = TextDim,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(recentCommands.take(10)) { command ->
                        RecentCommandItem(command = command) {
                            onSendCommand(
                                VoiceCommand(
                                    query = command,
                                    action = VoiceAction.COMMAND
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

/**
 * Microphone visualizer with waveform animation and recording indicator.
 */
@Composable
private fun MicVisualizer(
    isListening: Boolean,
    transcribedText: String,
    onToggleListening: () -> Unit
) {
    // Waveform bars animation
    val barCount = 16
    val barAnimations = remember {
        List(barCount) { index ->
            Animatable(0.2f + (index % 4) * 0.05f)
        }
    }

    LaunchedEffect(isListening) {
        if (isListening) {
            while (isListening) {
                barAnimations.forEachIndexed { index, anim ->
                    kotlinx.coroutines.launch {
                        val target = (0.15f..1f).random()
                        anim.animateTo(
                            target,
                            animationSpec = tween(
                                (200..600).random(),
                                easing = EaseInOutCubic
                            )
                        )
                    }
                }
                kotlinx.coroutines.delay(150)
            }
        }
    }

    // Mic button pulse
    val micPulse by rememberInfiniteTransition(label = "micPulse").animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micPulse"
    )

    val micGlowRadius by rememberInfiniteTransition(label = "micGlow").animateFloat(
        initialValue = 40f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micGlowRadius"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Waveform area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isListening) {
                // Animated waveform
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val midY = h / 2
                    val spacing = w / (barCount + 1)

                    for (i in 0 until barCount) {
                        val value = if (isListening) barAnimations.getOrNull(i)?.value ?: 0.3f else 0.15f
                        val barHeight = (h * 0.8f * value).coerceAtLeast(4f)
                        val x = spacing * (i + 1)
                        val barWidth = 6f

                        // Gradient from purple to cyan
                        val colorPosition = i.toFloat() / barCount
                        val barColor = lerpColor(PurpleGlow, NeonCyan, colorPosition)

                        drawRoundRect(
                            color = barColor.copy(alpha = 0.8f),
                            topLeft = Offset(x - barWidth / 2, midY - barHeight / 2),
                            size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f)
                        )
                    }
                }
            } else {
                // Idle state: subtle line
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height / 2
                    drawLine(
                        color = PurpleGlow.copy(alpha = 0.2f),
                        start = Offset(size.width * 0.2f, midY),
                        end = Offset(size.width * 0.8f, midY),
                        strokeWidth = 1f,
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            floatArrayOf(10f, 10f), 0f
                        )
                    )
                }
            }

            // Listening text overlay
            if (isListening && transcribedText.isEmpty()) {
                Text(
                    text = "SPEAK NOW...",
                    style = CyberTextStyles.hudDisplay.copy(fontSize = 14.sp),
                    color = PurpleGlow.copy(alpha = 0.5f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Microphone Button
        Box(
            modifier = Modifier
                .size(100.dp * if (isListening) micPulse else 1f),
            contentAlignment = Alignment.Center
        ) {
            // Outer glow ring (active only when listening)
            if (isListening) {
                Canvas(modifier = Modifier.size(100.dp * micPulse)) {
                    drawCircle(
                        color = PurpleGlow.copy(alpha = 0.1f),
                        radius = micGlowRadius
                    )
                    drawCircle(
                        color = PurpleGlow.copy(alpha = 0.2f),
                        radius = micGlowRadius * 0.6f
                    )
                }
            }

            // Main mic button
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        if (isListening) AccentRedAlert.copy(alpha = 0.15f)
                        else GlassSurfaceStrong
                    )
                    .border(
                        width = 2.5.dp,
                        color = if (isListening) AccentRedAlert else PurpleGlow.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggleListening),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicNone,
                    contentDescription = if (isListening) "Stop" else "Speak",
                    tint = if (isListening) AccentRedAlert else PurpleGlow,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isListening) "TAP TO STOP" else "TAP TO SPEAK",
            style = CyberTextStyles.terminalLabel,
            color = TextDim
        )
    }
}

/**
 * Lerp between two Compose Colors.
 */
private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    return Color(
        red = start.red + (end.red - start.red) * fraction,
        green = start.green + (end.green - start.green) * fraction,
        blue = start.blue + (end.blue - start.blue) * fraction,
        alpha = start.alpha + (end.alpha - start.alpha) * fraction
    )
}

/**
 * Quick voice action chips for common commands.
 */
@Composable
private fun VoiceQuickActions(
    onQuickAction: (VoiceAction, String) -> Unit
) {
    val quickActions = listOf(
        VoiceQuickAction("Open Netflix", "Open Netflix", Icons.Default.LiveTv, VoiceAction.APP_LAUNCH, AccentRedAlert),
        VoiceQuickAction("Open YouTube", "Open YouTube", Icons.Default.PlayArrow, VoiceAction.APP_LAUNCH, AccentRedAlert),
        VoiceQuickAction("Volume Up", "Volume up", Icons.AutoMirrored.Filled.VolumeUp, VoiceAction.MEDIA_CONTROL, NeonCyan),
        VoiceQuickAction("Volume Down", "Volume down", Icons.AutoMirrored.Filled.VolumeDown, VoiceAction.MEDIA_CONTROL, NeonCyan),
        VoiceQuickAction("Mute TV", "Mute", Icons.Default.VolumeOff, VoiceAction.MEDIA_CONTROL, AccentOrange),
        VoiceQuickAction("Home Screen", "Go home", Icons.Default.Home, VoiceAction.SYSTEM, ElectricBlue),
        VoiceQuickAction("Pause", "Pause", Icons.Default.Pause, VoiceAction.MEDIA_CONTROL, PurpleGlow),
        VoiceQuickAction("Search", "Search for", Icons.Default.Search, VoiceAction.SEARCH, NeonCyan)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Display in rows of 4
        quickActions.chunked(4).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { action ->
                    VoiceActionChip(
                        action = action,
                        onClick = { onQuickAction(action.voiceAction, action.command) }
                    )
                }
            }
        }
    }
}

/**
 * Individual voice action chip.
 */
@Composable
private fun VoiceActionChip(
    action: VoiceQuickAction,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GlassSurface)
                .border(1.dp, action.color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.label,
                tint = action.color,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = action.label,
            style = CyberTextStyles.statusBadge,
            color = TextDim,
            fontSize = 9.sp,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Recent voice command item.
 */
@Composable
private fun RecentCommandItem(
    command: String,
    onTap: () -> Unit
) {
    NeonGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = ElectricBlue.copy(alpha = 0.3f),
        onClick = onTap
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Mic,
                contentDescription = null,
                tint = ElectricBlue.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = command,
                style = CyberTextStyles.terminalLabel,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            Icon(
                Icons.Default.Refresh,
                contentDescription = "Repeat",
                tint = TextDim,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Data class for quick voice actions.
 */
private data class VoiceQuickAction(
    val label: String,
    val command: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val voiceAction: VoiceAction,
    val color: Color
)