package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.WellnessViewModel
import kotlinx.coroutines.delay

enum class BreathingPhase {
    INHALE, HOLD, EXHALE
}

enum class BreathingTechnique(
    val title: String,
    val recommendedFor: String,
    val phases: List<Pair<BreathingPhase, Int>> // Phase and duration in seconds
) {
    BOX_BREATHING(
        "Box Breathing",
        "Anxiety, Focus, and Stress",
        listOf(
            BreathingPhase.INHALE to 4,
            BreathingPhase.HOLD to 4,
            BreathingPhase.EXHALE to 4,
            BreathingPhase.HOLD to 4
        )
    ),
    BREATH_478(
        "4-7-8 Breathing",
        "Better sleep and Relaxation",
        listOf(
            BreathingPhase.INHALE to 4,
            BreathingPhase.HOLD to 7,
            BreathingPhase.EXHALE to 8
        )
    ),
    DEEP_BREATHING(
        "Deep Breathing",
        "Everyday relaxation and Emotional regulation",
        listOf(
            BreathingPhase.INHALE to 5,
            BreathingPhase.HOLD to 2,
            BreathingPhase.EXHALE to 5
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingScreen(
    viewModel: WellnessViewModel,
    onNavigateBack: () -> Unit
) {
    var selectedTechnique by remember { mutableStateOf(BreathingTechnique.BOX_BREATHING) }
    var selectedDurationMinutes by remember { mutableIntStateOf(1) } // 1, 3, 5, 10

    var isActiveSession by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var sessionCompleted by remember { mutableStateOf(false) }

    // Timing States
    var elapsedSessionSeconds by remember { mutableIntStateOf(0) }
    var currentPhaseIndex by remember { mutableIntStateOf(0) }
    var currentPhaseSecondsLeft by remember { mutableIntStateOf(0) }

    val totalSessionSeconds = selectedDurationMinutes * 60

    val currentPhase = selectedTechnique.phases[currentPhaseIndex].first
    val currentPhaseDuration = selectedTechnique.phases[currentPhaseIndex].second

    // Animated Circle Scales
    val targetScale = when (currentPhase) {
        BreathingPhase.INHALE -> 2.2f
        BreathingPhase.HOLD -> 2.2f
        BreathingPhase.EXHALE -> 1.0f
    }

    // Dynamic color corresponding to requested spec:
    // 🟢 Expand -> Inhale, 🟡 Hold, 🔵 Shrink -> Exhale
    val circleColor = when (currentPhase) {
        BreathingPhase.INHALE -> Color(0xFF6A994E) // Sage Secondary Green
        BreathingPhase.HOLD -> Color(0xFFE29578) // Terracotta Yellow-Orange
        BreathingPhase.EXHALE -> Color(0xFF4C8A9C) // Soft Blue
    }

    val animatedScale by animateFloatAsState(
        targetValue = if (isRunning) targetScale else 1.2f,
        animationSpec = tween(durationMillis = currentPhaseDuration * 1000),
        label = "Breathing Circle Scaling"
    )

    // Breath timer logic loop
    LaunchedEffect(isRunning, elapsedSessionSeconds, currentPhaseSecondsLeft) {
        if (isRunning) {
            if (elapsedSessionSeconds >= totalSessionSeconds) {
                // Done!
                isRunning = false
                isActiveSession = false
                sessionCompleted = true
                viewModel.logBreathingSession(selectedTechnique.title, totalSessionSeconds)
                return@LaunchedEffect
            }

            delay(1000)
            elapsedSessionSeconds += 1

            if (currentPhaseSecondsLeft > 1) {
                currentPhaseSecondsLeft -= 1
            } else {
                // Move to next phase
                val nextIndex = (currentPhaseIndex + 1) % selectedTechnique.phases.size
                currentPhaseIndex = nextIndex
                currentPhaseSecondsLeft = selectedTechnique.phases[nextIndex].second
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Guided Breathing", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isActiveSession) {
                                isActiveSession = false
                                isRunning = false
                            } else {
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier.testTag("breathing_back_button")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("breathing_screen_root")
        ) {
            if (sessionCompleted) {
                // Completed layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = "Success",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Beautifully Done!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "You completed a $selectedDurationMinutes-minute session of ${selectedTechnique.title}.\nTaking these moments of pause actively reduces emotional stress and realigns clarity.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Button(
                        onClick = {
                            sessionCompleted = false
                            isActiveSession = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("complete_done_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Back to Selection", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (isActiveSession) {
                // Active session UI
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Status
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text(
                            text = selectedTechnique.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val formattedTime = formatTime(totalSessionSeconds - elapsedSessionSeconds)
                        Text(
                            text = "Time Remaining: $formattedTime",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Interactive Breathing Circle
                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .testTag("breathing_animation_container"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Outer pulsating ring (animated)
                        Box(
                            modifier = Modifier
                                .scale(animatedScale)
                                .size(100.dp)
                                .background(circleColor.copy(alpha = 0.15f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .scale(animatedScale * 0.85f)
                                .size(100.dp)
                                .background(circleColor.copy(alpha = 0.35f), CircleShape)
                        )

                        // Core circle
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .background(circleColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when (currentPhase) {
                                        BreathingPhase.INHALE -> "Inhale"
                                        BreathingPhase.HOLD -> "Hold"
                                        BreathingPhase.EXHALE -> "Exhale"
                                    },
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "$currentPhaseSecondsLeft s",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Phase Guide Text Info
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val helpText = when (currentPhase) {
                            BreathingPhase.INHALE -> "🟢 Breathe in deeply through your nose..."
                            BreathingPhase.HOLD -> "🟡 Hold your breath..."
                            BreathingPhase.EXHALE -> "🔵 Exhale slowly out of your mouth..."
                        }
                        Text(
                            text = helpText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = circleColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Session Controls Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isActiveSession = false
                                isRunning = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("stop_session_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop")
                        }

                        Button(
                            onClick = { isRunning = !isRunning },
                            modifier = Modifier
                                .weight(1.5f)
                                .height(50.dp)
                                .testTag("toggle_session_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isRunning) "Pause" else "Play"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isRunning) "Pause" else "Resume")
                        }
                    }
                }
            } else {
                // Selection layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "Choose Breathing Technique",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        // Techniques list
                        BreathingTechnique.entries.forEach { tech ->
                            val isSelected = selectedTechnique == tech
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = 1.5.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTechnique = tech }
                                    .testTag("tech_card_${tech.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Spa,
                                            contentDescription = "Spa",
                                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tech.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Best for: ${tech.recommendedFor}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Select Session Length",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        // Duration chooser
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val durations = listOf(1, 3, 5, 10)
                            durations.forEach { mins ->
                                val isSelected = selectedDurationMinutes == mins
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedDurationMinutes = mins }
                                        .testTag("duration_chip_$mins")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$mins min",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Start Button
                    Button(
                        onClick = {
                            isActiveSession = true
                            isRunning = true
                            elapsedSessionSeconds = 0
                            currentPhaseIndex = 0
                            currentPhaseSecondsLeft = selectedTechnique.phases[0].second
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_breathing_session_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Breathing Session", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Helpers
fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
