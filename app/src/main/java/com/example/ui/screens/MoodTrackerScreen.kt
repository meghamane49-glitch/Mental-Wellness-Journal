package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.WellnessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodTrackerScreen(
    viewModel: WellnessViewModel,
    onNavigateBack: () -> Unit
) {
    var selectedMood by remember { mutableStateOf("Calm") }
    var intensity by remember { mutableFloatStateOf(6f) }
    var energy by remember { mutableFloatStateOf(6f) }
    var stress by remember { mutableFloatStateOf(4f) }
    var sleepQuality by remember { mutableFloatStateOf(7f) }
    var selectedWeather by remember { mutableStateOf("Sunny") }
    var notes by remember { mutableStateOf("") }

    val moods = listOf(
        "Happy" to "😀",
        "Calm" to "😊",
        "Neutral" to "😐",
        "Sad" to "😔",
        "Angry" to "😡",
        "Anxious" to "😰",
        "Tired" to "😴",
        "Excited" to "😍",
        "Grateful" to "❤️",
        "Lonely" to "😞"
    )

    val weathers = listOf(
        "Sunny" to "☀️",
        "Rainy" to "🌧️",
        "Cloudy" to "☁️",
        "Snowy" to "❄️"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Check-in", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("mood_back_button")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Mood Choice
            Text(
                text = "How are you feeling right now?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .height(130.dp)
                    .testTag("mood_grid"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(moods) { (name, emoji) ->
                    val isSelected = selectedMood == name
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clickable { selectedMood = name }
                            .testTag("mood_option_$name")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = name,
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Divider()

            // Section 2: Metrics Sliders
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Intensity
                MetricSlider(
                    label = "Mood Intensity",
                    value = intensity,
                    rangeLabel = "Mild" to "Intense",
                    onValueChange = { intensity = it },
                    testTag = "slider_intensity"
                )

                // Energy
                MetricSlider(
                    label = "Energy Level",
                    value = energy,
                    rangeLabel = "Low" to "High",
                    onValueChange = { energy = it },
                    testTag = "slider_energy"
                )

                // Stress
                MetricSlider(
                    label = "Stress Level",
                    value = stress,
                    rangeLabel = "Relaxed" to "High Stress",
                    onValueChange = { stress = it },
                    testTag = "slider_stress"
                )

                // Sleep
                MetricSlider(
                    label = "Sleep Quality",
                    value = sleepQuality,
                    rangeLabel = "Poor" to "Excellent",
                    onValueChange = { sleepQuality = it },
                    testTag = "slider_sleep"
                )
            }

            Divider()

            // Section 3: Weather
            Text(
                text = "Today's Weather",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                weathers.forEach { (name, emoji) ->
                    val isSelected = selectedWeather == name
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedWeather = name }
                            .testTag("weather_option_$name")
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = name,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Divider()

            // Section 4: Daily Notes
            Text(
                text = "Personal Reflection Notes (Optional)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("What made you feel this way? Finished a big task? Had a fight? Didn't drink enough water?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .testTag("notes_input_field"),
                shape = RoundedCornerShape(12.dp)
            )

            // Submit Button
            Button(
                onClick = {
                    viewModel.logMood(
                        primaryMood = selectedMood,
                        intensity = intensity.toInt(),
                        energy = energy.toInt(),
                        stress = stress.toInt(),
                        sleepQuality = sleepQuality.toInt(),
                        weather = selectedWeather,
                        notes = notes,
                        onComplete = onNavigateBack
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_mood_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Default.Done, contentDescription = "Save")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Check-In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MetricSlider(
    label: String,
    value: Float,
    rangeLabel: Pair<String, String>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${value.toInt()}/10",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 1f..10f,
            steps = 8,
            modifier = Modifier.testTag(testTag)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = rangeLabel.first, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(text = rangeLabel.second, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}
