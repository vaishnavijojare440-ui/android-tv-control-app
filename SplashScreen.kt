package com.antigravity.os.remote.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Anti-Gravity OS Splash Screen.
 * 
 * Displays a cinematic holographic splash animation
 * with rotating geometric rings, particle effects,
 * and glowing logo text before navigating to onboarding.
 */
@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit
) {
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    
    // Ring rotation
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRotation"
    )
    
    // Counter rotation for inner ring
    val innerRingRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "innerRingRotation"
    )
    
    // Text glow pulse
    val textGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "textGlowAlpha"
    )
    
    // Particle animation
    val particleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "particleAlpha"
    )
    
    // Auto-navigate after splash duration
    LaunchedEffect(Unit) {
        delay(3000)
        onSplashComplete()
    }

    val textMeasurer = rememberTextMeasurer()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricBlue.copy(alpha = 0.3f),
                        PurpleGlow.copy(alpha = 0.15f),
                        BlackVoid
                    ),
                    center = Offset(0.5f, 0.3f),
                    radius = 800f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Background particle dots
        Canvas(modifier = Modifier.fillMaxSize()) {
            val particles = listOf(
                Offset(size.width * 0.2f, size.height * 0.15f),
                Offset(size.width * 0.75f, size.height * 0.25f),
                Offset(size.width * 0.85f, size.height * 0.7f),
                Offset(size.width * 0.15f, size.height * 0.8f),
                Offset(size.width * 0.5f, size.height * 0.85f),
                Offset(size.width * 0.3f, size.height * 0.45f),
                Offset(size.width * 0.65f, size.height * 0.6f),
                Offset(size.width * 0.9f, size.height * 0.45f),
            )
            
            particles.forEachIndexed { index, pos ->
                val alpha = particleAlpha * (0.5f + (index % 3) * 0.25f)
                drawCircle(
                    color = NeonCyan.copy(alpha = alpha),
                    radius = 2f + (index % 3),
                    center = pos
                )
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Rotating holographic rings
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer ring
                Canvas(modifier = Modifier.size(180.dp)) {
                    rotate(ringRotation, center) {
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.4f),
                            radius = size.minDimension / 2,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                        )
                    }
                    // Ring gaps
                    for (i in 0..3) {
                        rotate(ringRotation + i * 90f, center) {
                            drawArc(
                                color = BlackVoid,
                                startAngle = -10f,
                                sweepAngle = 20f,
                                useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                            )
                        }
                    }
                }
                
                // Middle ring
                Canvas(modifier = Modifier.size(130.dp)) {
                    rotate(innerRingRotation, center) {
                        drawCircle(
                            color = ElectricBlue.copy(alpha = 0.5f),
                            radius = size.minDimension / 2,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                        )
                    }
                }
                
                // Inner ring
                Canvas(modifier = Modifier.size(80.dp)) {
                    rotate(ringRotation * 0.5f, center) {
                        drawCircle(
                            color = PurpleGlow.copy(alpha = 0.6f),
                            radius = size.minDimension / 2,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                        )
                    }
                }
                
                // Center dot
                Canvas(modifier = Modifier.size(12.dp)) {
                    drawCircle(
                        color = NeonCyan.copy(alpha = textGlowAlpha),
                        radius = size.minDimension / 2
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // App title with glow
            val title = "ANTI-GRAVITY"
            val subtitle = "OS REMOTE"
            
            Canvas(modifier = Modifier.size(300.dp, 120.dp)) {
                // Glow behind text
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.05f * textGlowAlpha),
                    radius = 80f,
                    center = Offset(size.width / 2, size.height / 2 - 20)
                )
                
                // Draw text manually for glow effect
                val titleResult = textMeasurer.measure(
                    text = "ANTI-GRAVITY",
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 36.sp,
                        fontWeight = FontWeight.W900,
                        letterSpacing = 8.sp
                    )
                )
                drawText(
                    textLayoutResult = titleResult,
                    color = NeonCyan.copy(alpha = textGlowAlpha),
                    topLeft = Offset(
                        (size.width - titleResult.size.width) / 2f,
                        0f
                    )
                )
                
                val subtitleResult = textMeasurer.measure(
                    text = "OS REMOTE",
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.W600,
                        letterSpacing = 12.sp
                    )
                )
                drawText(
                    textLayoutResult = subtitleResult,
                    color = ElectricBlueBright.copy(alpha = textGlowAlpha * 0.7f),
                    topLeft = Offset(
                        (size.width - subtitleResult.size.width) / 2f,
                        50f
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Loading indicator
            val dots = "•••"
            Canvas(modifier = Modifier.size(60.dp, 8.dp)) {
                drawCircle(
                    color = NeonCyan.copy(alpha = textGlowAlpha),
                    radius = 3f,
                    center = Offset(15f, 4f)
                )
                drawCircle(
                    color = ElectricBlue.copy(alpha = textGlowAlpha * 0.7f),
                    radius = 3f,
                    center = Offset(30f, 4f)
                )
                drawCircle(
                    color = PurpleGlow.copy(alpha = textGlowAlpha * 0.5f),
                    radius = 3f,
                    center = Offset(45f, 4f)
                )
            }
        }
    }
}