package com.antigravity.os.remote.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.domain.model.RemoteCommand
import com.antigravity.os.remote.domain.model.TouchAction
import com.antigravity.os.remote.domain.model.TouchpadInput
import com.antigravity.os.remote.ui.theme.*

/**
 * Neon glass card container with holographic border effect.
 * Cyberpunk-styled card with animated border glow.
 */
@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color = NeonCyan,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .drawWithContent {
                // Draw glow border
                drawRoundRect(
                    color = glowColor.copy(alpha = glowAlpha),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        cornerRadius.toPx(),
                        cornerRadius.toPx()
                    ),
                    style = Stroke(width = borderWidth.toPx() * 3)
                )
                // Draw solid border
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.3f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        cornerRadius.toPx(),
                        cornerRadius.toPx()
                    ),
                    style = Stroke(width = borderWidth.toPx())
                )
                drawContent()
            }
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = GlassSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

/**
 * Neon glowing button with pulse animation.
 * Used for primary actions in the cyberpunk UI.
 */
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glowColor: Color = NeonCyan,
    textColor: Color = TextPrimary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    size: NeonButtonSize = NeonButtonSize.MEDIUM
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val buttonHeight = when (size) {
        NeonButtonSize.SMALL -> 40.dp
        NeonButtonSize.MEDIUM -> 52.dp
        NeonButtonSize.LARGE -> 64.dp
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .height(buttonHeight)
            .drawWithContent {
                // Glow background
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.15f * pulseScale),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
                )
                drawContent()
            }
            .border(
                1.dp,
                glowColor.copy(alpha = 0.4f * pulseScale),
                RoundedCornerShape(12.dp)
            ),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GlassSurfaceStrong,
            contentColor = textColor,
            disabledContainerColor = GlassSurface,
            disabledContentColor = TextDim
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = glowColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = CyberTextStyles.labelLarge,
            color = textColor
        )
    }
}

enum class NeonButtonSize { SMALL, MEDIUM, LARGE }

/**
 * D-Pad navigation control with neon styling.
 * Four directional buttons + center OK button.
 */
@Composable
fun NeonDPad(
    onDirection: (String) -> Unit,
    onCenter: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp
) {
    val buttonSize = size * 0.3f
    val centerOffset = size * 0.35f

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Glow ring background
        Canvas(modifier = Modifier.size(size)) {
            drawCircle(
                color = NeonCyan.copy(alpha = 0.1f),
                radius = size.toPx() / 2
            )
            drawCircle(
                color = NeonCyan.copy(alpha = 0.3f),
                radius = size.toPx() / 2,
                style = Stroke(width = 2f)
            )
        }

        // UP button
        DPadButton(
            icon = Icons.Default.KeyboardArrowUp,
            onClick = { onDirection("up") },
            modifier = Modifier
                .size(buttonSize)
                .align(Alignment.TopCenter)
                .offset(y = 4.dp)
        )

        // DOWN button
        DPadButton(
            icon = Icons.Default.KeyboardArrowDown,
            onClick = { onDirection("down") },
            modifier = Modifier
                .size(buttonSize)
                .align(Alignment.BottomCenter)
                .offset(y = (-4).dp)
        )

        // LEFT button
        DPadButton(
            icon = Icons.Default.KeyboardArrowLeft,
            onClick = { onDirection("left") },
            modifier = Modifier
                .size(buttonSize)
                .align(Alignment.CenterStart)
                .offset(x = 4.dp)
        )

        // RIGHT button
        DPadButton(
            icon = Icons.Default.KeyboardArrowRight,
            onClick = { onDirection("right") },
            modifier = Modifier
                .size(buttonSize)
                .align(Alignment.CenterEnd)
                .offset(x = (-4).dp)
        )

        // CENTER button
        DPadButton(
            icon = Icons.Default.Circle,
            onClick = onCenter,
            modifier = Modifier
                .size(buttonSize * 0.8f)
                .align(Alignment.Center),
            isCenter = true
        )
    }
}

@Composable
private fun DPadButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCenter: Boolean = false
) {
    val glowColor = if (isCenter) PurpleGlow else NeonCyan
    
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(GlassSurfaceStrong)
            .border(1.dp, glowColor.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = glowColor,
            modifier = Modifier.size(if (isCenter) 24.dp else 20.dp)
        )
    }
}

/**
 * Remote control action button with icon.
 * Used for Home, Back, Assistant, Power, etc.
 */
@Composable
fun ControlButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = NeonCyan,
    size: Dp = 56.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(GlassSurfaceStrong)
                .border(1.5.dp, color.copy(alpha = 0.4f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = CyberTextStyles.terminalLabel,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            fontSize = 9.sp
        )
    }
}

/**
 * Touchpad / gesture control area.
 */
@Composable
fun NeonTouchpad(
    onTouchEvent: (TouchpadInput) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanLineY"
    )

    var lastTouchPos by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .height(200.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlassSurface)
            .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .drawWithContent {
                drawContent()
                // Scanning line effect
                drawLine(
                    color = NeonCyan.copy(alpha = 0.15f),
                    start = Offset(0f, size.height * scanLineY),
                    end = Offset(size.width, size.height * scanLineY),
                    strokeWidth = 2f
                )
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val position = event.changes.firstOrNull()?.position ?: return@awaitPointerEventScope
                        
                        val action = when {
                            event.changes.firstOrNull()?.pressed == true -> {
                                if (lastTouchPos == Offset.Zero) TouchAction.DOWN
                                else TouchAction.MOVE
                            }
                            else -> TouchAction.UP
                        }
                        
                        onTouchEvent(
                            TouchpadInput(
                                x = position.x,
                                y = position.y,
                                action = action,
                                pressure = event.changes.firstOrNull()?.pressure ?: 1f
                            )
                        )
                        
                        lastTouchPos = position
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "SWIPE TO NAVIGATE",
            style = CyberTextStyles.terminalLabel,
            color = TextDim
        )
    }
}

/**
 * Connection status indicator bar.
 */
@Composable
fun ConnectionStatusBar(
    isConnected: Boolean,
    deviceName: String?,
    signalStrength: Int,
    latencyMs: Long,
    modifier: Modifier = Modifier
) {
    val statusColor = if (isConnected) StatusConnected else StatusDisconnected
    val statusText = if (isConnected) "CONNECTED" else "DISCONNECTED"
    
    val pulseAlpha by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(GlassSurface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status dot
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(
                color = statusColor.copy(alpha = pulseAlpha),
                radius = size.minDimension / 2
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Status text
        Text(
            text = statusText,
            style = CyberTextStyles.statusBadge,
            color = statusColor
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Device name
        if (deviceName != null) {
            Text(
                text = deviceName,
                style = CyberTextStyles.terminalLabel,
                color = TextSecondary,
                maxLines = 1
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Signal strength
        Text(
            text = "${signalStrength}%",
            style = CyberTextStyles.statusBadge,
            color = NeonCyan.copy(alpha = 0.7f)
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Latency
        Text(
            text = "${latencyMs}ms",
            style = CyberTextStyles.statusBadge,
            color = TextDim
        )
    }
}

/**
 * Neon section header with line decoration.
 */
@Composable
fun NeonSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = NeonCyan
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Decorative line
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(2.dp)
                .background(color.copy(alpha = 0.6f))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title.uppercase(),
            style = CyberTextStyles.terminalLabel,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
    }
}

/**
 * Volume slider with neon styling.
 */
@Composable
fun NeonVolumeSlider(
    volume: Int,
    isMuted: Boolean,
    onVolumeChange: (Int) -> Unit,
    onMuteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Mute button
        IconButton(onClick = onMuteToggle) {
            Icon(
                imageVector = if (isMuted || volume == 0) Icons.Default.VolumeOff
                else Icons.Default.VolumeUp,
                contentDescription = "Mute",
                tint = NeonCyan
            )
        }

        // Slider
        Slider(
            value = volume.toFloat(),
            onValueChange = { onVolumeChange(it.toInt()) },
            valueRange = 0f..100f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = NeonCyan,
                activeTrackColor = NeonCyan,
                inactiveTrackColor = GlassSurfaceStrong,
                activeTickColor = NeonCyan,
                inactiveTickColor = GlassSurface
            )
        )

        // Volume level
        Text(
            text = "${volume}%",
            style = CyberTextStyles.dataValue,
            color = NeonCyan,
            modifier = Modifier.width(48.dp),
            textAlign = TextAlign.End
        )
    }
}