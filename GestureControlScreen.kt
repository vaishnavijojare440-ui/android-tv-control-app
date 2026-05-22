package com.antigravity.os.remote.ui.screens.gesture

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.domain.model.TouchAction
import com.antigravity.os.remote.domain.model.TouchpadInput
import com.antigravity.os.remote.ui.components.*
import com.antigravity.os.remote.ui.theme.*
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Gesture Control Screen.
 *
 * Provides touchpad-based navigation, swipe gestures, and air mouse
 * mode for controlling the TV cursor/selection. Features:
 * - Multi-touch touchpad area with scanning line effect
 * - Swipe gesture detection (up/down/left/right)
 * - Pinch-to-zoom support
 * - Air mouse toggle mode
 * - Gesture trail visualization
 * - Sensitivity adjustment
 */
@Composable
fun GestureControlScreen(
    onTouchEvent: (TouchpadInput) -> Unit,
    onGestureAction: (TouchAction) -> Unit,
    onDpadCommand: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isAirMouseMode by remember { mutableStateOf(false) }
    var sensitivity by remember { mutableFloatStateOf(0.5f) }
    var showTrail by remember { mutableStateOf(true) }
    var lastGesture by remember { mutableStateOf("") }

    // Touch trail points
    val trailPoints = remember { mutableStateListOf<Offset>() }
    val maxTrailPoints = 30

    // Scanning line animation
    val scanLineY by rememberInfiniteTransition(label = "gestureScan").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanLineY"
    )

    // Background pulse
    val bgPulse by rememberInfiniteTransition(label = "gestureBg").animateFloat(
        initialValue = 0.02f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgPulse"
    )

    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackVoid)
    ) {
        // Ambient glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = bgPulse), ElectricBlue.copy(alpha = 0f)),
                    center = Offset(size.width / 2, size.height * 0.4f),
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
                    Icon(Icons.Default.ArrowBack, "Back", tint = NeonCyan)
                }
                Text(
                    "GESTURE CONTROL",
                    style = CyberTextStyles.hudDisplay.copy(fontSize = 18.sp),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                // Mode indicator
                val modeColor = if (isAirMouseMode) MagentaHighlight else ElectricBlue
                val modeText = if (isAirMouseMode) "AIR MOUSE" else "TOUCHPAD"
                Text(
                    modeText,
                    style = CyberTextStyles.statusBadge,
                    color = modeColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(modeColor.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // === Main Touch Area ===
            NeonSectionHeader(title = "TOUCH SURFACE", color = ElectricBlue)
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                // Touch area background
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GlassSurface)
                        .border(
                            1.5.dp,
                            if (isAirMouseMode) MagentaHighlight.copy(alpha = 0.4f)
                            else ElectricBlue.copy(alpha = 0.4f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    val w = size.width
                    val h = size.height

                    // Grid lines
                    val gridColor = if (isAirMouseMode)
                        MagentaHighlight.copy(alpha = 0.08f)
                    else
                        ElectricBlue.copy(alpha = 0.08f)

                    val gridSpacing = 40f
                    for (x in gridSpacing.toInt()..w.toInt() step gridSpacing.toInt()) {
                        drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), h))
                    }
                    for (y in gridSpacing.toInt()..h.toInt() step gridSpacing.toInt()) {
                        drawLine(gridColor, Offset(0f, y.toFloat()), Offset(w, y.toFloat()))
                    }

                    // Scanning line
                    drawLine(
                        color = (if (isAirMouseMode) MagentaHighlight else ElectricBlue).copy(alpha = 0.12f),
                        start = Offset(0f, h * scanLineY),
                        end = Offset(w, h * scanLineY),
                        strokeWidth = 2f
                    )

                    // Touch trail
                    if (showTrail && trailPoints.size > 1) {
                        for (i in 1 until trailPoints.size) {
                            val alpha = i.toFloat() / trailPoints.size * 0.4f
                            drawLine(
                                color = (if (isAirMouseMode) MagentaHighlight else ElectricBlue).copy(alpha = alpha),
                                start = trailPoints[i - 1],
                                end = trailPoints[i],
                                strokeWidth = 3f
                            )
                        }
                    }

                    // Crosshair for air mouse mode
                    if (isAirMouseMode && trailPoints.isNotEmpty()) {
                        val lastPoint = trailPoints.last()
                        val crossColor = MagentaHighlight.copy(alpha = 0.5f)
                        drawLine(crossColor, Offset(lastPoint.x, 0f), Offset(lastPoint.x, h), strokeWidth = 1f)
                        drawLine(crossColor, Offset(0f, lastPoint.y), Offset(w, lastPoint.y), strokeWidth = 1f)
                        drawCircle(crossColor, 6f, center = lastPoint, style = Stroke(width = 2f))
                    }
                }

                // Touch pointer input
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(isAirMouseMode, sensitivity) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: continue
                                    val pos = change.position

                                    if (change.pressed) {
                                        trailPoints.add(pos)
                                        if (trailPoints.size > maxTrailPoints) {
                                            trailPoints.removeAt(0)
                                        }

                                        val action = if (trailPoints.size <= 1) TouchAction.DOWN
                                        else TouchAction.MOVE

                                        onTouchEvent(
                                            TouchpadInput(
                                                x = pos.x,
                                                y = pos.y,
                                                action = action,
                                                pressure = change.pressure,
                                                fingerCount = event.changes.size
                                            )
                                        )
                                    } else {
                                        // Detect swipe on release
                                        if (trailPoints.size >= 2) {
                                            val start = trailPoints.first()
                                            val end = trailPoints.last()
                                            val dx = end.x - start.x
                                            val dy = end.y - start.y
                                            val distance = sqrt(dx * dx + dy * dy)
                                            val minSwipeDistance = 40f * (1f + sensitivity)

                                            if (distance > minSwipeDistance) {
                                                val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()).toDouble()).toFloat()
                                                val gesture = when {
                                                    angle in -45f..45f -> TouchAction.SWIPE_RIGHT
                                                    angle in 45f..135f -> TouchAction.SWIPE_DOWN
                                                    angle < -135f || angle > 135f -> TouchAction.SWIPE_LEFT
                                                    else -> TouchAction.SWIPE_UP
                                                }
                                                lastGesture = when (gesture) {
                                                    TouchAction.SWIPE_UP -> "▲ Swipe Up"
                                                    TouchAction.SWIPE_DOWN -> "▼ Swipe Down"
                                                    TouchAction.SWIPE_LEFT -> "◄ Swipe Left"
                                                    TouchAction.SWIPE_RIGHT -> "► Swipe Right"
                                                    else -> ""
                                                }
                                                onGestureAction(gesture)
                                            } else {
                                                // Single tap
                                                lastGesture = "● Tap"
                                                onTouchEvent(
                                                    TouchpadInput(
                                                        x = pos.x,
                                                        y = pos.y,
                                                        action = TouchAction.TAP
                                                    )
                                                )
                                            }
                                        }
                                        trailPoints.clear()
                                        onTouchEvent(
                                            TouchpadInput(
                                                x = pos.x,
                                                y = pos.y,
                                                action = TouchAction.UP
                                            )
                                        )
                                    }
                                }
                            }
                        }
                )

                // Center hint text when idle
                if (trailPoints.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = (if (isAirMouseMode) MagentaHighlight else ElectricBlue).copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (isAirMouseMode) "MOVE TO CONTROL CURSOR"
                                else "SWIPE TO NAVIGATE • TAP TO SELECT",
                                style = CyberTextStyles.terminalLabel,
                                color = TextDim,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Gesture indicator
            if (lastGesture.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lastGesture,
                    style = CyberTextStyles.hudDisplay.copy(fontSize = 14.sp),
                    color = ElectricBlue,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === Mode Toggles ===
            NeonSectionHeader(title = "CONTROLS", color = PurpleGlow)
            Spacer(modifier = Modifier.height(12.dp))

            NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Air Mouse Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Mouse,
                            contentDescription = null,
                            tint = if (isAirMouseMode) MagentaHighlight else TextDim,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "AIR MOUSE MODE",
                                style = CyberTextStyles.terminalLabel,
                                color = if (isAirMouseMode) MagentaHighlight else TextSecondary
                            )
                            Text(
                                "Use phone as a wireless air mouse",
                                style = CyberTextStyles.statusBadge,
                                color = TextDim
                            )
                        }
                        Switch(
                            checked = isAirMouseMode,
                            onCheckedChange = {
                                isAirMouseMode = it
                                trailPoints.clear()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MagentaHighlight,
                                checkedTrackColor = MagentaHighlight.copy(alpha = 0.3f),
                                uncheckedThumbColor = TextDim,
                                uncheckedTrackColor = GlassSurface
                            )
                        )
                    }

                    HorizontalDivider(
                        color = GlassBorder,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    // Show Trail Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Timeline,
                            contentDescription = null,
                            tint = if (showTrail) NeonCyan else TextDim,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "VISUALIZE TRAIL",
                                style = CyberTextStyles.terminalLabel,
                                color = if (showTrail) NeonCyan else TextSecondary
                            )
                            Text(
                                "Show touch path on the surface",
                                style = CyberTextStyles.statusBadge,
                                color = TextDim
                            )
                        }
                        Switch(
                            checked = showTrail,
                            onCheckedChange = { showTrail = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonCyan,
                                checkedTrackColor = NeonCyan.copy(alpha = 0.3f),
                                uncheckedThumbColor = TextDim,
                                uncheckedTrackColor = GlassSurface
                            )
                        )
                    }

                    HorizontalDivider(
                        color = GlassBorder,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    // Sensitivity Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "SENSITIVITY",
                                style = CyberTextStyles.terminalLabel,
                                color = TextSecondary
                            )
                            Slider(
                                value = sensitivity,
                                onValueChange = { sensitivity = it },
                                valueRange = 0.1f..1f,
                                modifier = Modifier.fillMaxWidth(),
                                colors = SliderDefaults.colors(
                                    thumbColor = ElectricBlue,
                                    activeTrackColor = ElectricBlue,
                                    inactiveTrackColor = GlassSurfaceStrong
                                )
                            )
                            Text(
                                "${(sensitivity * 100).toInt()}%",
                                style = CyberTextStyles.dataValue,
                                color = ElectricBlue
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === Quick D-Pad ===
            NeonSectionHeader(title = "D-PAD SHORTCUTS")
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ControlButton(Icons.Default.KeyboardArrowUp, "UP",
                    { onDpadCommand("up") }, color = NeonCyan)
                ControlButton(Icons.Default.KeyboardArrowDown, "DOWN",
                    { onDpadCommand("down") }, color = NeonCyan)
                ControlButton(Icons.Default.KeyboardArrowLeft, "LEFT",
                    { onDpadCommand("left") }, color = NeonCyan)
                ControlButton(Icons.Default.KeyboardArrowRight, "RIGHT",
                    { onDpadCommand("right") }, color = NeonCyan)
                ControlButton(Icons.Default.Circle, "OK",
                    { onDpadCommand("center") }, color = PurpleGlow)
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}