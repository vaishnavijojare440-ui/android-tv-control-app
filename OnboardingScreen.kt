package com.antigravity.os.remote.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.ui.components.NeonButton
import com.antigravity.os.remote.ui.components.NeonButtonSize
import com.antigravity.os.remote.ui.theme.*

data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val gradientColors: List<Color>
)

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            icon = Icons.Default.RocketLaunch,
            title = "WELCOME TO\nANTI-GRAVITY OS",
            description = "The next generation TV remote experience. Control your entire entertainment universe with futuristic precision and holographic elegance.",
            gradientColors = GradientCyanPurple
        ),
        OnboardingPage(
            icon = Icons.Default.Radar,
            title = "DISCOVER &\nCONNECT",
            description = "Automatically detect Android TVs, Chromecast, Fire TV, and more on your WiFi network. One-tap pairing with military-grade encryption.",
            gradientColors = GradientBlueMagenta
        ),
        OnboardingPage(
            icon = Icons.Default.AutoAwesome,
            title = "AI-POWERED\nCONTROL",
            description = "Smart voice assistant with natural language processing. Gesture controls, air mouse mode, and predictive actions that learn your viewing habits.",
            gradientColors = listOf(PurpleGlow, MagentaHighlight)
        )
    )
    
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val currentPage = pagerState.currentPage
    
    val animatedProgress by animateFloatAsState(
        targetValue = currentPage.toFloat() / (pages.size - 1),
        animationSpec = tween(600, easing = EaseInOutCubic),
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackVoid)
    ) {
        // Animated gradient background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height * 0.35f
            
            pages[currentPage].gradientColors.forEachIndexed { index, color ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.15f),
                            Color.Transparent
                        ),
                        center = androidx.compose.ui.geometry.Offset(
                            centerX + (index - 1) * 200f,
                            centerY + (index - 1) * 100f
                        ),
                        radius = 400f
                    ),
                    radius = 400f + index * 50f,
                    center = androidx.compose.ui.geometry.Offset(
                        centerX + (index - 1) * 200f,
                        centerY + (index - 1) * 100f
                    )
                )
            }
        }
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onGetStarted) {
                    Text(
                        "SKIP",
                        style = CyberTextStyles.terminalLabel,
                        color = TextDim
                    )
                }
            }
            
            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                OnboardingPageContent(
                    page = pages[page],
                    isVisible = page == currentPage
                )
            }
            
            // Bottom section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pages.forEachIndexed { index, _ ->
                        val isSelected = index == currentPage
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 24.dp else 8.dp,
                            animationSpec = tween(400),
                            label = "indicatorWidth"
                        )
                        Box(
                            modifier = Modifier
                                .size(width = width, height = 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) NeonCyan
                                    else GlassBorder
                                )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Get Started button
                NeonButton(
                    text = "INITIALIZE SYSTEM",
                    onClick = onGetStarted,
                    icon = Icons.Default.PlayArrow,
                    glowColor = NeonCyan,
                    size = NeonButtonSize.LARGE,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    isVisible: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.8f,
        animationSpec = tween(600, easing = EaseOutBack),
        label = "pageScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.3f,
        animationSpec = tween(600),
        label = "pageAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon with glow background
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(140.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = page.gradientColors.map { it.copy(alpha = 0.2f) } + Color.Transparent
                    ),
                    radius = 70f
                )
            }
            Card(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = GlassSurfaceStrong
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = page.icon,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Title
        Text(
            text = page.title,
            style = CyberTextStyles.hudDisplay.copy(
                fontSize = 28.sp,
                letterSpacing = 2.sp
            ),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Description
        Text(
            text = page.description,
            style = CyberTextStyles.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}