package com.antigravity.os.remote.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Anti-Gravity OS Cyberpunk Color System
 * 
 * A futuristic holographic glassmorphism palette
 * featuring neon cyan, electric blue, purple glow,
 * and magenta highlights against deep black voids.
 */

// === Background Layers ===
val BlackVoid = Color(0xFF0A0A0A)
val BlackDeep = Color(0xFF0D1117)
val BlackSurface = Color(0xFF161B22)

// === Neon Cyan ===
val NeonCyan = Color(0xFF00F0FF)
val NeonCyanDim = Color(0x4000F0FF)
val NeonCyanGlow = Color(0x8000F0FF)
val NeonCyanBright = Color(0xFF80FFFF)

// === Electric Blue ===
val ElectricBlue = Color(0xFF0066FF)
val ElectricBlueDim = Color(0x400066FF)
val ElectricBlueGlow = Color(0x800066FF)
val ElectricBlueBright = Color(0xFF66A3FF)

// === Purple Glow ===
val PurpleGlow = Color(0xFF8B00FF)
val PurpleGlowDim = Color(0x408B00FF)
val PurpleGlowNeon = Color(0xFFB266FF)
val PurpleGlowBright = Color(0xFFD9B3FF)

// === Magenta Highlights ===
val MagentaHighlight = Color(0xFFFF007F)
val MagentaHighlightDim = Color(0x40FF007F)
val MagentaHighlightNeon = Color(0xFFFF66B3)

// === Accent ===
val AccentGreen = Color(0xFF00FF41)
val AccentGold = Color(0xFFFFD700)
val AccentRedAlert = Color(0xFFFF1744)
val AccentOrange = Color(0xFFFF6D00)

// === Glass Surfaces ===
val GlassSurface = Color(0x1AFFFFFF)
val GlassSurfaceStrong = Color(0x33FFFFFF)
val GlassBorder = Color(0x1A00F0FF)
val GlassBorderActive = Color(0x4000F0FF)

// === Text ===
val TextPrimary = Color(0xFFE0F7FA)
val TextSecondary = Color(0xB2DFE6F0)
val TextDim = Color(0x60E0F7FA)
val TextCyan = Color(0xFF00F0FF)
val TextBlue = Color(0xFF66A3FF)
val TextPurple = Color(0xFFB266FF)

// === Status ===
val StatusConnected = Color(0xFF00FF41)
val StatusDisconnected = Color(0xFFFF1744)
val StatusPairing = Color(0xFFFFD700)
val StatusSearching = Color(0xFF00F0FF)

// === Glow Gradients ===
val GradientCyanPurple = listOf(NeonCyan, PurpleGlow)
val GradientBlueMagenta = listOf(ElectricBlue, MagentaHighlight)
val GradientCyberpunk = listOf(NeonCyan, ElectricBlue, PurpleGlow, MagentaHighlight)
val GradientDarkScan = listOf(BlackDeep, BlackVoid)
val GradientGlassOverlay = listOf(GlassSurface, GlassSurface.copy(alpha = 0.0f))