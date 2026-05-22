package com.antigravity.os.remote.ui.screens.ai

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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.os.remote.data.local.dao.ActionFrequency
import com.antigravity.os.remote.data.local.dao.TimeFrequency
import com.antigravity.os.remote.domain.model.SmartRoutine
import com.antigravity.os.remote.domain.model.SmartSuggestion
import com.antigravity.os.remote.domain.model.TriggerType
import com.antigravity.os.remote.domain.model.UserBehaviorData
import com.antigravity.os.remote.ui.components.*
import com.antigravity.os.remote.ui.theme.*

/**
 * AI Automation & Insights Screen.
 *
 * Provides AI-powered smart automations, behavior analytics,
 * and routine management for the TV remote experience.
 *
 * Sections:
 * 1. Usage Insights Dashboard
 * 2. Active Smart Routines
 * 3. Behavior Analytics
 * 4. Quick Routine Templates
 */
@Composable
fun AiAutomationScreen(
    suggestions: List<SmartSuggestion>,
    activeRoutines: List<SmartRoutine>,
    topActions: List<ActionFrequency>,
    peakHours: List<TimeFrequency>,
    connectedDeviceName: String?,
    onSuggestionTap: (SmartSuggestion) -> Unit,
    onDismissSuggestion: (SmartSuggestion) -> Unit,
    onToggleRoutine: (SmartRoutine, Boolean) -> Unit,
    onDeleteRoutine: (SmartRoutine) -> Unit,
    onEditRoutine: (SmartRoutine) -> Unit,
    onCreateRoutine: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val bgPulse by rememberInfiniteTransition(label = "aiBg").animateFloat(
        initialValue = 0.02f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aiBg"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackVoid)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PurpleGlow.copy(alpha = bgPulse), PurpleGlow.copy(alpha = 0f)),
                    center = Offset(size.width * 0.2f, size.height * 0.25f),
                    radius = size.minDimension * 0.5f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MagentaHighlight.copy(alpha = bgPulse * 0.5f), MagentaHighlight.copy(alpha = 0f)),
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

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = PurpleGlow)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "AI AUTOMATION",
                        style = CyberTextStyles.hudDisplay.copy(fontSize = 18.sp),
                        color = TextPrimary
                    )
                    if (connectedDeviceName != null) {
                        Text(
                            "Learning from: $connectedDeviceName",
                            style = CyberTextStyles.statusBadge,
                            color = PurpleGlow.copy(alpha = 0.6f),
                            fontSize = 10.sp
                        )
                    }
                }
                IconButton(onClick = onCreateRoutine) {
                    Icon(
                        Icons.Default.AddCircle,
                        contentDescription = "New Routine",
                        tint = PurpleGlow,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // === SECTION 1: Usage Insights Dashboard ===
            NeonSectionHeader(title = "USAGE INSIGHTS", color = PurpleGlow)
            Spacer(modifier = Modifier.height(8.dp))

            InsightsDashboard(
                topActions = topActions,
                peakHours = peakHours
            )

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 2: AI Suggestions ===
            NeonSectionHeader(title = "AI SUGGESTIONS", color = MagentaHighlight)
            Spacer(modifier = Modifier.height(8.dp))

            if (suggestions.isEmpty()) {
                NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Use your remote more to get personalized AI suggestions.",
                        style = CyberTextStyles.terminalLabel,
                        color = TextDim,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 250.dp)
                ) {
                    items(suggestions.take(5)) { suggestion ->
                        AiSuggestionCard(
                            suggestion = suggestion,
                            onTap = { onSuggestionTap(suggestion) },
                            onDismiss = { onDismissSuggestion(suggestion) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 3: Smart Routines ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeonSectionHeader(title = "SMART ROUTINES", color = NeonCyan)
                TextButton(onClick = onCreateRoutine) {
                    Text("+ NEW", style = CyberTextStyles.terminalLabel, color = NeonCyan)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (activeRoutines.isEmpty()) {
                NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Route,
                            contentDescription = null,
                            tint = TextDim,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "No routines configured yet",
                            style = CyberTextStyles.terminalLabel,
                            color = TextDim,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Automate actions based on time, device events, or voice commands",
                            style = CyberTextStyles.statusBadge,
                            color = TextDim.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            fontSize = 10.sp
                        )
                    }
                }
            } else {
                activeRoutines.forEach { routine ->
                    RoutineCard(
                        routine = routine,
                        onToggle = { enabled -> onToggleRoutine(routine, enabled) },
                        onEdit = { onEditRoutine(routine) },
                        onDelete = { onDeleteRoutine(routine) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === SECTION 4: Routine Templates ===
            NeonSectionHeader(title = "QUICK TEMPLATES", color = ElectricBlue)
            Spacer(modifier = Modifier.height(8.dp))

            RoutineTemplates(onCreateRoutine)

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

/**
 * Usage insights dashboard with top actions and peak hours.
 */
@Composable
private fun InsightsDashboard(
    topActions: List<ActionFrequency>,
    peakHours: List<TimeFrequency>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top actions card
        NeonGlassCard(
            modifier = Modifier.weight(1f),
            glowColor = PurpleGlow.copy(alpha = 0.3f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    "TOP ACTIONS",
                    style = CyberTextStyles.terminalLabel,
                    color = PurpleGlowNeon
                )
                Spacer(Modifier.height(8.dp))
                if (topActions.isEmpty()) {
                    Text(
                        "No data yet",
                        style = CyberTextStyles.dataValue,
                        color = TextDim
                    )
                } else {
                    topActions.take(4).forEachIndexed { index, action ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${index + 1}.",
                                style = CyberTextStyles.dataValue,
                                color = TextDim,
                                modifier = Modifier.width(20.dp)
                            )
                            Text(
                                action.actionType.replace("_", " ").lowercase()
                                    .replaceFirstChar { it.uppercase() },
                                style = CyberTextStyles.terminalLabel,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${action.count}x",
                                style = CyberTextStyles.dataValue,
                                color = PurpleGlow
                            )
                        }
                    }
                }
            }
        }

        // Peak hours card
        NeonGlassCard(
            modifier = Modifier.weight(1f),
            glowColor = ElectricBlue.copy(alpha = 0.3f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    "PEAK HOURS",
                    style = CyberTextStyles.terminalLabel,
                    color = ElectricBlueBright
                )
                Spacer(Modifier.height(8.dp))

                if (peakHours.isEmpty()) {
                    Text("No data yet", style = CyberTextStyles.dataValue, color = TextDim)
                } else {
                    // Mini bar chart
                    val maxCount = peakHours.maxOfOrNull { it.count } ?: 1
                    peakHours.take(8).forEach { hour ->
                        val barFraction = hour.count.toFloat() / maxCount
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${hour.hourOfDay}:00",
                                style = CyberTextStyles.statusBadge,
                                color = TextDim,
                                fontSize = 9.sp,
                                modifier = Modifier.width(36.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(GlassSurface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(barFraction)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(ElectricBlue, NeonCyan)
                                            )
                                        )
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${hour.count}",
                                style = CyberTextStyles.statusBadge,
                                color = TextDim,
                                fontSize = 9.sp,
                                modifier = Modifier.width(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * AI suggestion card with confidence indicator.
 */
@Composable
private fun AiSuggestionCard(
    suggestion: SmartSuggestion,
    onTap: () -> Unit,
    onDismiss: () -> Unit
) {
    NeonGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = MagentaHighlight.copy(alpha = 0.3f),
        onClick = onTap
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MagentaHighlight.copy(alpha = 0.1f))
                    .border(1.dp, MagentaHighlight.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(suggestion.icon, fontSize = 20.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    suggestion.title,
                    style = CyberTextStyles.terminalLabel,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    suggestion.description,
                    style = CyberTextStyles.statusBadge,
                    color = TextDim,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                // Confidence meter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "CONFIDENCE",
                        style = CyberTextStyles.statusBadge,
                        color = TextDim,
                        fontSize = 8.sp
                    )
                    Spacer(Modifier.width(6.dp))
                    LinearProgressIndicator(
                        progress = { suggestion.confidence.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp),
                        color = MagentaHighlight,
                        trackColor = GlassSurface
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${(suggestion.confidence * 100).toInt()}%",
                        style = CyberTextStyles.dataValue,
                        color = MagentaHighlight,
                        fontSize = 10.sp
                    )
                }
            }

            if (suggestion.dismissable) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, "Dismiss", tint = TextDim, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

/**
 * Smart routine card with toggle and actions.
 */
@Composable
private fun RoutineCard(
    routine: SmartRoutine,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    NeonGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = if (routine.isEnabled) NeonCyan.copy(alpha = 0.3f) else GlassBorder
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon
                Text(routine.icon, fontSize = 24.sp)

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        routine.name,
                        style = CyberTextStyles.terminalLabel,
                        color = if (routine.isEnabled) TextPrimary else TextDim
                    )
                    if (routine.description.isNotEmpty()) {
                        Text(
                            routine.description,
                            style = CyberTextStyles.statusBadge,
                            color = TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Switch(
                    checked = routine.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonCyan,
                        checkedTrackColor = NeonCyan.copy(alpha = 0.3f),
                        uncheckedThumbColor = TextDim,
                        uncheckedTrackColor = GlassSurface
                    )
                )
            }

            // Trigger details
            if (routine.triggers.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Bolt,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        routine.triggers.joinToString(", ") { trigger ->
                            when (trigger.type) {
                                TriggerType.TIME -> "⏰ ${trigger.value}"
                                TriggerType.DEVICE_CONNECTED -> "📡 On Connect"
                                TriggerType.DEVICE_DISCONNECTED -> "📡 On Disconnect"
                                TriggerType.APP_LAUNCHED -> "📱 ${trigger.value}"
                                TriggerType.VOICE_COMMAND -> "🎤 \"${trigger.value}\""
                                TriggerType.LOCATION -> "📍 ${trigger.value}"
                                TriggerType.BATTERY_LOW -> "🔋 Low Battery"
                                TriggerType.WIFI_NETWORK -> "📶 ${trigger.value}"
                            }
                        },
                        style = CyberTextStyles.statusBadge,
                        color = AccentGold,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Stats
            if (routine.timesExecuted > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Executed ${routine.timesExecuted}× • " +
                            (routine.lastExecuted?.let {
                                val hoursAgo = (System.currentTimeMillis() - it) / 3600000
                                if (hoursAgo < 1) "Just now"
                                else if (hoursAgo < 24) "${hoursAgo}h ago"
                                else "${hoursAgo / 24}d ago"
                            } ?: "Never"),
                    style = CyberTextStyles.statusBadge,
                    color = TextDim,
                    fontSize = 9.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Edit", tint = ElectricBlue, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("EDIT", style = CyberTextStyles.statusBadge, color = ElectricBlue)
                }
                TextButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Default.Delete, "Delete", tint = AccentRedAlert, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("DELETE", style = CyberTextStyles.statusBadge, color = AccentRedAlert)
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text("Delete Routine", style = CyberTextStyles.hudDisplay.copy(fontSize = 16.sp), color = TextPrimary)
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${routine.name}\"?",
                    style = CyberTextStyles.terminalLabel,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text("DELETE", color = AccentRedAlert, style = CyberTextStyles.terminalLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("CANCEL", color = TextDim, style = CyberTextStyles.terminalLabel)
                }
            },
            containerColor = BlackSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

/**
 * Quick routine templates that can be created with one tap.
 */
@Composable
private fun RoutineTemplates(
    onCreateRoutine: () -> Unit
) {
    data class Template(
        val icon: String,
        val name: String,
        val description: String,
        val color: Color
    )

    val templates = listOf(
        Template("🌅", "Morning TV", "Turn on TV & open news at 7 AM", AccentGold),
        Template("🎬", "Movie Night", "Dim lights & open Netflix at sunset", MagentaHighlight),
        Template("🔊", "Auto Volume", "Adjust volume based on time of day", NeonCyan),
        Template("💤", "Sleep Timer", "Auto-off TV after 2 hours idle", PurpleGlow),
        Template("🏠", "Welcome Home", "Turn on TV when connecting to home WiFi", ElectricBlue),
        Template("🎮", "Game Mode", "Switch to game input & mute notifications", AccentGreen)
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(templates) { template ->
            NeonGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = template.color.copy(alpha = 0.3f),
                onClick = onCreateRoutine
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(template.icon, fontSize = 24.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            template.name,
                            style = CyberTextStyles.terminalLabel,
                            color = TextPrimary
                        )
                        Text(
                            template.description,
                            style = CyberTextStyles.statusBadge,
                            color = TextDim,
                            fontSize = 10.sp
                        )
                    }
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add",
                        tint = template.color,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}