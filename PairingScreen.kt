package com.antigravity.os.remote.ui.screens.pairing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.data.network.pairing.PairingState
import com.antigravity.os.remote.data.network.pairing.PairingStatus
import com.antigravity.os.remote.domain.model.DeviceType
import com.antigravity.os.remote.domain.model.TvDevice
import com.antigravity.os.remote.ui.components.NeonButton
import com.antigravity.os.remote.ui.components.NeonButtonSize
import com.antigravity.os.remote.ui.components.NeonGlassCard
import com.antigravity.os.remote.ui.theme.*

/**
 * TV Pairing Screen.
 *
 * Displays the pairing code entry interface with numeric keypad,
 * pairing status animations, and success/failure states.
 * Communicates with [PairingManager] via state callback parameters.
 */
@Composable
fun PairingScreen(
    tvDevice: TvDevice,
    pairingState: PairingState,
    onPairingCodeEntered: (String) -> Unit,
    onCancelPairing: () -> Unit,
    onRetryPairing: () -> Unit,
    onPairingSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pairingBg")

    val bgPulse by infiniteTransition.animateFloat(
        initialValue = 0.03f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgPulse"
    )

    var pairingCode by remember { mutableStateOf("") }
    val maxCodeLength = 6

    val isCodeEntryActive = pairingState.status == PairingStatus.AWAITING_CODE_INPUT
    val isVerifying = pairingState.status == PairingStatus.VERIFYING
    val isSuccess = pairingState.status == PairingStatus.SUCCESS
    val isFailed = pairingState.status == PairingStatus.FAILED
    val isTimeout = pairingState.status == PairingStatus.TIMEOUT
    val isInitiating = pairingState.status == PairingStatus.INITIATING ||
            pairingState.status == PairingStatus.WAITING_FOR_CODE

    // Auto-navigate on success
    LaunchedEffect(pairingState.status) {
        if (isSuccess) {
            kotlinx.coroutines.delay(1500)
            onPairingSuccess()
        }
    }

    // Auto-submit when code is complete
    LaunchedEffect(pairingCode) {
        if (pairingCode.length == maxCodeLength && isCodeEntryActive) {
            kotlinx.coroutines.delay(300)
            onPairingCodeEntered(pairingCode)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackVoid)
    ) {
        // Animated background gradient
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height * 0.35f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = bgPulse),
                        NeonCyan.copy(alpha = 0f)
                    ),
                    center = Offset(centerX, centerY),
                    radius = size.minDimension * 0.6f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PurpleGlow.copy(alpha = bgPulse * 0.7f),
                        PurpleGlow.copy(alpha = 0f)
                    ),
                    center = Offset(centerX * 0.3f, centerY * 0.8f),
                    radius = size.minDimension * 0.4f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Header
            PairingHeader(
                tvDevice = tvDevice,
                pairingState = pairingState
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Pairing animation or code display
            AnimatedContent(
                targetState = pairingState.status,
                transitionSpec = {
                    fadeIn(tween(400)) + scaleIn(initialScale = 0.9f, animationSpec = tween(400)) togetherWith
                            fadeOut(tween(300))
                },
                label = "pairingContent"
            ) { status ->
                when (status) {
                    PairingStatus.IDLE,
                    PairingStatus.INITIATING,
                    PairingStatus.WAITING_FOR_CODE -> {
                        PairingInitiatingView()
                    }
                    PairingStatus.AWAITING_CODE_INPUT -> {
                        PairingCodeDisplay(
                            code = pairingCode,
                            maxLength = maxCodeLength
                        )
                    }
                    PairingStatus.VERIFYING -> {
                        PairingVerifyingView()
                    }
                    PairingStatus.SUCCESS -> {
                        PairingSuccessView(deviceName = tvDevice.name)
                    }
                    PairingStatus.FAILED,
                    PairingStatus.TIMEOUT -> {
                        PairingFailedView(
                            isTimeout = status == PairingStatus.TIMEOUT,
                            message = pairingState.message
                        )
                    }
                    PairingStatus.CANCELLED -> {
                        PairingCancelledView()
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Status message
            if (pairingState.message.isNotEmpty() && !isFailed && !isTimeout && !isSuccess) {
                NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = pairingState.message,
                        style = CyberTextStyles.terminalLabel,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Numeric keypad for code entry
            AnimatedVisibility(
                visible = isCodeEntryActive,
                enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.8f, animationSpec = tween(400)),
                exit = fadeOut(tween(200))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    NumericKeypad(
                        onDigit = { digit ->
                            if (pairingCode.length < maxCodeLength) {
                                pairingCode += digit
                            }
                        },
                        onDelete = {
                            if (pairingCode.isNotEmpty()) {
                                pairingCode = pairingCode.dropLast(1)
                            }
                        },
                        enabled = isCodeEntryActive
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isFailed || isTimeout) {
                    NeonButton(
                        text = "RETRY",
                        onClick = {
                            pairingCode = ""
                            onRetryPairing()
                        },
                        icon = Icons.Default.Refresh,
                        glowColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                    NeonButton(
                        text = "CANCEL",
                        onClick = {
                            pairingCode = ""
                            onCancelPairing()
                        },
                        icon = Icons.Default.Close,
                        glowColor = MagentaHighlight,
                        modifier = Modifier.weight(1f)
                    )
                } else if (isCodeEntryActive) {
                    NeonButton(
                        text = "CANCEL",
                        onClick = {
                            pairingCode = ""
                            onCancelPairing()
                        },
                        icon = Icons.Default.Close,
                        glowColor = MagentaHighlight,
                        size = NeonButtonSize.LARGE,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

/**
 * Header showing device icon, name, and pairing progress indicator.
 */
@Composable
private fun PairingHeader(
    tvDevice: TvDevice,
    pairingState: PairingState
) {
    val deviceIcon = getDeviceIcon(tvDevice.deviceType)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Device icon with animated glow
        val iconGlow by rememberInfiniteTransition(label = "iconGlow").animateFloat(
            initialValue = 0.3f,
            targetValue = 0.7f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = EaseInOutCubic),
                repeatMode = RepeatMode.Reverse
            ),
            label = "iconGlow"
        )

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(GlassSurface)
                .border(2.dp, NeonCyan.copy(alpha = iconGlow), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = deviceIcon,
                contentDescription = tvDevice.deviceType.displayName,
                tint = NeonCyan,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Device name
        Text(
            text = tvDevice.name,
            style = CyberTextStyles.hudDisplay.copy(fontSize = 20.sp),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        if (tvDevice.model != "Unknown") {
            Text(
                text = "${tvDevice.manufacturer} ${tvDevice.model}",
                style = CyberTextStyles.terminalLabel,
                color = TextDim,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Device IP
        Text(
            text = tvDevice.ipAddress,
            style = CyberTextStyles.dataValue,
            color = NeonCyan.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )

        // Progress indicator during initiation
        if (pairingState.status == PairingStatus.INITIATING ||
            pairingState.status == PairingStatus.WAITING_FOR_CODE
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(120.dp)
                    .height(2.dp),
                color = NeonCyan,
                trackColor = GlassSurface,
            )
        }
    }
}

/**
 * Code digits display with neon-styled boxes.
 */
@Composable
private fun PairingCodeDisplay(
    code: String,
    maxLength: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until maxLength) {
            val digit = code.getOrNull(i)
            val isActive = i == code.length

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GlassSurface)
                    .border(
                        width = if (digit != null) 1.5.dp else 1.dp,
                        color = if (isActive) NeonCyan.copy(alpha = 0.8f)
                        else if (digit != null) NeonCyan.copy(alpha = 0.5f)
                        else GlassBorder,
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (digit != null) {
                    Text(
                        text = digit.toString(),
                        style = CyberTextStyles.hudDisplay.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = NeonCyan
                    )
                } else if (isActive) {
                    // Blinking cursor
                    val cursorAlpha by rememberInfiniteTransition(label = "cursor").animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "cursorAlpha"
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(24.dp)
                            .background(NeonCyan.copy(alpha = cursorAlpha))
                    )
                }
            }
        }
    }
}

/**
 * Numeric keypad for entering the pairing code.
 */
@Composable
private fun NumericKeypad(
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    enabled: Boolean
) {
    val keypadLayout = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "⌫")
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        keypadLayout.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    when {
                        key.isEmpty() -> {
                            Spacer(modifier = Modifier.size(64.dp))
                        }
                        key == "⌫" -> {
                            KeypadButton(
                                text = key,
                                onClick = onDelete,
                                enabled = enabled,
                                isSpecial = true
                            )
                        }
                        else -> {
                            KeypadButton(
                                text = key,
                                onClick = { onDigit(key) },
                                enabled = enabled
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual keypad button with neon styling.
 */
@Composable
private fun KeypadButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    isSpecial: Boolean = false
) {
    val buttonColor = if (isSpecial) MagentaHighlight.copy(alpha = 0.6f) else NeonCyan

    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(GlassSurface)
            .border(
                width = 1.dp,
                color = buttonColor.copy(alpha = if (enabled) 0.5f else 0.15f),
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = CyberTextStyles.hudDisplay.copy(fontSize = if (isSpecial) 18.sp else 22.sp),
            color = if (enabled) buttonColor else TextDim
        )
    }
}

/**
 * Initiating/connecting animation view.
 */
@Composable
private fun PairingInitiatingView() {
    val rotation by rememberInfiniteTransition(label = "initRotate").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "initRotate"
    )

    val ringScale by rememberInfiniteTransition(label = "ringScale").animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )

    Box(
        modifier = Modifier
            .size(120.dp)
            .graphicsLayer {
                rotationZ = rotation
            },
        contentAlignment = Alignment.Center
    ) {
        // Outer ring
        Canvas(modifier = Modifier.size(120.dp * ringScale)) {
            drawCircle(
                color = NeonCyan.copy(alpha = 0.3f),
                radius = size.minDimension / 2,
                style = Stroke(width = 2f)
            )
        }
        // Inner ring
        Canvas(modifier = Modifier.size(80.dp * ringScale)) {
            drawCircle(
                color = PurpleGlow.copy(alpha = 0.2f),
                radius = size.minDimension / 2,
                style = Stroke(width = 1.5f)
            )
        }
        // Center dot
        Icon(
            imageVector = Icons.Default.Tv,
            contentDescription = "Pairing",
            tint = NeonCyan.copy(alpha = 0.8f),
            modifier = Modifier.size(32.dp)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "ESTABLISHING CONNECTION...",
        style = CyberTextStyles.terminalLabel,
        color = NeonCyan.copy(alpha = 0.7f)
    )
}

/**
 * Verifying code animation view.
 */
@Composable
private fun PairingVerifyingView() {
    val dotCount = 3
    val dotStates = remember { mutableStateListOf(false, false, false) }

    LaunchedEffect(Unit) {
        for (i in 0 until dotCount) {
            kotlinx.coroutines.delay(400)
            dotStates[i] = true
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until dotCount) {
            val alpha by animateFloatAsState(
                targetValue = if (dotStates[i]) 1f else 0.2f,
                animationSpec = tween(600),
                label = "dotAlpha$i"
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(PurpleGlow.copy(alpha = alpha))
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "VERIFYING CODE...",
        style = CyberTextStyles.terminalLabel,
        color = PurpleGlow.copy(alpha = 0.8f)
    )
}

/**
 * Success animation view.
 */
@Composable
private fun PairingSuccessView(deviceName: String) {
    val scale by rememberInfiniteTransition(label = "successScale").animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "successScale"
    )

    val checkAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(800),
        label = "checkAlpha"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Success ring
        Canvas(modifier = Modifier.size(100.dp * scale)) {
            drawCircle(
                color = AccentGreen.copy(alpha = 0.3f),
                radius = size.minDimension / 2
            )
            drawCircle(
                color = AccentGreen.copy(alpha = 0.6f),
                radius = size.minDimension / 2,
                style = Stroke(width = 3f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Success",
            tint = AccentGreen.copy(alpha = checkAlpha),
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "PAIRED SUCCESSFULLY",
            style = CyberTextStyles.hudDisplay.copy(fontSize = 18.sp),
            color = AccentGreen
        )

        Text(
            text = deviceName,
            style = CyberTextStyles.terminalLabel,
            color = TextSecondary
        )
    }
}

/**
 * Failed/timeout view.
 */
@Composable
private fun PairingFailedView(
    isTimeout: Boolean,
    message: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = if (isTimeout) Icons.Default.Timer else Icons.Default.Error,
            contentDescription = "Failed",
            tint = AccentRedAlert,
            modifier = Modifier.size(56.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isTimeout) "PAIRING TIMED OUT" else "PAIRING FAILED",
            style = CyberTextStyles.hudDisplay.copy(fontSize = 16.sp),
            color = AccentRedAlert
        )

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = CyberTextStyles.terminalLabel,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Cancelled view.
 */
@Composable
private fun PairingCancelledView() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Cancel,
            contentDescription = "Cancelled",
            tint = AccentOrange,
            modifier = Modifier.size(56.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "PAIRING CANCELLED",
            style = CyberTextStyles.hudDisplay.copy(fontSize = 16.sp),
            color = AccentOrange
        )
    }
}

/**
 * Map device type to appropriate Material Design icon.
 */
private fun getDeviceIcon(deviceType: DeviceType) = when (deviceType) {
    DeviceType.ANDROID_TV,
    DeviceType.GOOGLE_TV,
    DeviceType.NVIDIA_SHIELD -> Icons.Default.Tv
    DeviceType.CHROMECAST -> Icons.Default.Cast
    DeviceType.AMAZON_FIRE_TV -> Icons.Default.DevicesOther
    DeviceType.ROKU -> Icons.Default.Sensors
    DeviceType.LG_WEBOS -> Icons.Default.DesktopWindows
    DeviceType.SAMSUNG_TIZEN -> Icons.Default.SmartScreen
    DeviceType.UNKNOWN -> Icons.Default.Devices
}