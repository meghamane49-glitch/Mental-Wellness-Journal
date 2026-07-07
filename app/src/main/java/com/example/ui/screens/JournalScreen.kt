package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.WellnessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: WellnessViewModel,
    onNavigateBack: () -> Unit
) {
    var textContent by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Gratitude") }
    val aiJournalPrompt by viewModel.aiJournalPrompt.collectAsStateWithLifecycle()
    val isGeneratingPrompt by viewModel.isGeneratingPrompt.collectAsStateWithLifecycle()
    val isAnalyzingJournal by viewModel.isAnalyzingJournal.collectAsStateWithLifecycle()
    val journalAnalysisResult by viewModel.journalAnalysisResult.collectAsStateWithLifecycle()
    
    val focusManager = LocalFocusManager.current
    val categories = listOf("Morning", "Evening", "Stress", "Gratitude")

    // Initially generate prompt
    LaunchedEffect(selectedCategory) {
        viewModel.generateAiJournalPrompt(selectedCategory)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mindful Journal", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = {
                            textContent = ""
                            viewModel.clearJournalAnalysis()
                        }
                    ) {
                        Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear all text")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category selectors
            Text(
                text = "Select Reflection Category",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prompt_chip_$cat")
                    )
                }
            }

            // Prompt Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prompt_display_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI Suggested Reflection Prompt",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        IconButton(
                            onClick = { viewModel.generateAiJournalPrompt(selectedCategory) },
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("generate_new_prompt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Generate new prompt",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (isGeneratingPrompt) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    } else {
                        Text(
                            text = aiJournalPrompt ?: "What are you holding onto that you can let go of?",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable {
                                // Paste prompt as guide
                                if (textContent.isBlank()) {
                                    textContent = "> \"${aiJournalPrompt}\"\n\n"
                                }
                            }
                        )
                    }
                }
            }

            // Writing text area
            Text(
                text = "Write Your Reflection",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                OutlinedTextField(
                    value = textContent,
                    onValueChange = { textContent = it },
                    placeholder = { Text("Take standard notes or reflect deeply on the prompt here. Writing down your experiences clears mental baggage...") },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("journal_input_field"),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                // Simulated Voice Note button
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    FilledIconButton(
                        onClick = {
                            val simulatedVoiceText = "Today has been a busy but grounding day. I took some deep breaths, appreciated the beautiful weather, and finished my important goals. It made me realize that taking things step by step makes everything much easier."
                            textContent = if (textContent.isBlank()) simulatedVoiceText else "$textContent $simulatedVoiceText"
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("voice_dictation_button"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Simulate voice note dictation",
                            tint = Color.White
                        )
                    }
                }
            }

            // AI analysis triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.analyzeJournalEntryText(textContent)
                    },
                    enabled = textContent.isNotBlank() && !isAnalyzingJournal,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_analyze_journal_button")
                ) {
                    Icon(imageVector = Icons.Default.Psychology, contentDescription = "AI")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Emotion Guide")
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.saveJournalEntry(
                            textContent = textContent,
                            aiSummary = journalAnalysisResult?.summary,
                            aiFollowUp = journalAnalysisResult?.let { "${it.followUpQuestion1} | ${it.followUpQuestion2}" },
                            onComplete = {
                                textContent = ""
                                viewModel.clearJournalAnalysis()
                                onNavigateBack()
                            }
                        )
                    },
                    enabled = textContent.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_journal_entry_button")
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Save")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Entry")
                }
            }

            // AI Reflection output
            AnimatedVisibility(
                visible = isAnalyzingJournal || journalAnalysisResult != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_journal_analysis_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Mirror",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "Mindful AI Mirror",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }

                        if (isAnalyzingJournal) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.tertiary)
                            }
                        } else if (journalAnalysisResult != null) {
                            Text(
                                text = "Analysis: ${journalAnalysisResult!!.summary}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Deepen your reflection (Tap question to respond):",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )

                            // Clickable follow-ups
                            FollowUpQuestionBox(
                                text = journalAnalysisResult!!.followUpQuestion1,
                                testTag = "follow_up_q1",
                                onClick = {
                                    textContent = "$textContent\n\nReflection Q: ${journalAnalysisResult!!.followUpQuestion1}\n"
                                }
                            )

                            FollowUpQuestionBox(
                                text = journalAnalysisResult!!.followUpQuestion2,
                                testTag = "follow_up_q2",
                                onClick = {
                                    textContent = "$textContent\n\nReflection Q: ${journalAnalysisResult!!.followUpQuestion2}\n"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FollowUpQuestionBox(
    text: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            .clickable { onClick() }
            .padding(12.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = "Help",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
