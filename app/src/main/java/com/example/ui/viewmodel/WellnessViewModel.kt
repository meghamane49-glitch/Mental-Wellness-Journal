package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.database.AppDatabase
import com.example.data.database.AiReport
import com.example.data.database.BreathingSession
import com.example.data.database.JournalEntry
import com.example.data.database.MoodLog
import com.example.data.database.WaterLog
import com.example.data.repository.WellnessRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class WellnessViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WellnessRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = WellnessRepository(database)
    }

    val moodLogs: StateFlow<List<MoodLog>> = repository.allMoodLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries: StateFlow<List<JournalEntry>> = repository.allJournalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val breathingSessions: StateFlow<List<BreathingSession>> = repository.allBreathingSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestAiReport: StateFlow<AiReport?> = repository.latestAiReport
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _todayDate = MutableStateFlow(getTodayDateString())
    val todayDate: StateFlow<String> = _todayDate.asStateFlow()

    val todayWaterLog: StateFlow<WaterLog?> = _todayDate
        .flatMapLatest { date -> repository.getWaterLog(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // AI Statuses
    private val _isGeneratingInsight = MutableStateFlow(false)
    val isGeneratingInsight: StateFlow<Boolean> = _isGeneratingInsight.asStateFlow()

    private val _aiInsight = MutableStateFlow<String?>(null)
    val aiInsight: StateFlow<String?> = _aiInsight.asStateFlow()

    private val _isGeneratingReport = MutableStateFlow(false)
    val isGeneratingReport: StateFlow<Boolean> = _isGeneratingReport.asStateFlow()

    private val _isAnalyzingJournal = MutableStateFlow(false)
    val isAnalyzingJournal: StateFlow<Boolean> = _isAnalyzingJournal.asStateFlow()

    private val _journalAnalysisResult = MutableStateFlow<JournalAnalysis?>(null)
    val journalAnalysisResult: StateFlow<JournalAnalysis?> = _journalAnalysisResult.asStateFlow()

    private val _isGeneratingPrompt = MutableStateFlow(false)
    val isGeneratingPrompt: StateFlow<Boolean> = _isGeneratingPrompt.asStateFlow()

    private val _aiJournalPrompt = MutableStateFlow<String?>(null)
    val aiJournalPrompt: StateFlow<String?> = _aiJournalPrompt.asStateFlow()

    // Streaks & Stats
    val currentStreak: StateFlow<Int> = combine(moodLogs, journalEntries) { moods, journals ->
        calculateStreak(moods, journals)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun refreshTodayDate() {
        _todayDate.value = getTodayDateString()
    }

    // Database insertions
    fun logMood(
        primaryMood: String,
        intensity: Int,
        energy: Int,
        stress: Int,
        sleepQuality: Int,
        weather: String,
        notes: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val log = MoodLog(
                date = getTodayDateString(),
                primaryMood = primaryMood,
                intensity = intensity,
                energy = energy,
                stress = stress,
                sleepQuality = sleepQuality,
                weather = weather,
                notes = notes
            )
            repository.insertMoodLog(log)
            generateDailyInsight()
            onComplete()
        }
    }

    fun saveJournalEntry(
        textContent: String,
        aiSummary: String? = null,
        aiFollowUp: String? = null,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val entry = JournalEntry(
                date = getTodayDateString(),
                textContent = textContent,
                aiSummary = aiSummary,
                aiFollowUp = aiFollowUp
            )
            repository.insertJournalEntry(entry)
            generateDailyInsight()
            onComplete()
        }
    }

    fun deleteJournalEntry(entry: JournalEntry) {
        viewModelScope.launch {
            repository.deleteJournalEntry(entry)
        }
    }

    fun logBreathingSession(exerciseType: String, durationSeconds: Int) {
        viewModelScope.launch {
            val session = BreathingSession(
                exerciseType = exerciseType,
                durationSeconds = durationSeconds
            )
            repository.insertBreathingSession(session)
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWater(getTodayDateString(), amountMl)
        }
    }

    // AI Integrations
    fun generateDailyInsight() {
        viewModelScope.launch {
            _isGeneratingInsight.value = true
            val recentLogs = moodLogs.value.take(5)
            val recentJournals = journalEntries.value.take(2)

            if (recentLogs.isEmpty() && recentJournals.isEmpty()) {
                _aiInsight.value = "Welcome! Add your first mood check-in or journal entry, and I'll share personalized, compassionate daily insights with you here."
                _isGeneratingInsight.value = false
                return@launch
            }

            val dataSummary = buildString {
                append("Recent Moods: ")
                recentLogs.forEach { append("${it.primaryMood} (Intensity: ${it.intensity}, Stress: ${it.stress}), ") }
                append(". Recent journal highlights: ")
                recentJournals.forEach { append("'${it.textContent.take(150)}', ") }
            }

            val prompt = "Based on this user's recent emotional state: $dataSummary, write a comforting, highly encouraging 1-2 sentence wellness reflection. Keep it supportive, concise, and focused on self-awareness. Avoid diagnosing any conditions."
            val systemInstruction = "You are a warm, certified wellness companion and self-reflection mentor. Speak with genuine empathy and professional calmness. Keep suggestions gentle and humble."

            val result = GeminiClient.getAiResponse(prompt, systemInstruction)
            if (result == "API_KEY_MISSING") {
                _aiInsight.value = "API Key not set. Enter your Gemini API Key in the AI Studio Secrets panel to unlock tailored wellness insights! Currently in local Self-Reflection Mode."
            } else if (result.startsWith("ERROR:")) {
                _aiInsight.value = "Couldn't refresh insights right now. Focus on breathing and journaling today!"
            } else {
                _aiInsight.value = result
            }
            _isGeneratingInsight.value = false
        }
    }

    fun generateWeeklyAiReport() {
        viewModelScope.launch {
            _isGeneratingReport.value = true
            val weekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
            val weekLogs = moodLogs.value.filter { it.timestamp >= weekAgo }
            val weekJournals = journalEntries.value.filter { it.timestamp >= weekAgo }
            val weekBreathing = breathingSessions.value.filter { it.timestamp >= weekAgo }

            if (weekLogs.isEmpty()) {
                val demoReport = """
                    **This Week's Wellness Summary**
                    
                    Average Mood: N/A (Log mood for analysis)
                    Journal Entries: ${weekJournals.size}
                    Breathing Sessions: ${weekBreathing.size}
                    
                    *Insight:* Add at least a few mood check-ins this week so our AI can detect trends between your stress, sleep, and overall wellness!
                """.trimIndent()
                repository.insertAiReport(AiReport(weekStartDate = getTodayDateString(), reportText = demoReport))
                _isGeneratingReport.value = false
                return@launch
            }

            val avgIntensity = weekLogs.map { it.intensity }.average()
            val avgStress = weekLogs.map { it.stress }.average()
            val avgSleep = weekLogs.map { it.sleepQuality }.average()
            val frequentMood = weekLogs.groupBy { it.primaryMood }.maxByOrNull { it.value.size }?.key ?: "Calm"

            val prompt = """
                Compile a compassionate, structured "Weekly Wellness Summary" using this data:
                - Frequent Mood: $frequentMood
                - Average Intensity: ${"%.1f".format(avgIntensity)}/10
                - Average Stress: ${"%.1f".format(avgStress)}/10
                - Average Sleep Quality: ${"%.1f".format(avgSleep)}/10
                - Journal Entries written: ${weekJournals.size}
                - Breathing Sessions completed: ${weekBreathing.size}
                
                Also incorporate these recent daily note themes:
                ${weekLogs.joinToString("\n") { "- " + it.notes }}
                
                Please generate a structured, Markdown-formatted report containing:
                1. **Weekly Summary** (Brief summary of overall emotional climate)
                2. **Positive Observations** (Spotting correlations: e.g. how sleep/breathing correlates with lower stress, or how certain note themes show up on happy days)
                3. **Gentle Wellness Suggestions** (1-2 actionable, small habits to consider next week)
                
                Keep the tone warm, soothing, and strictly supportive. Avoid clinical diagnoses.
            """.trimIndent()

            val systemInstruction = "You are a warm, highly-supportive mental wellness AI report coach. Your purpose is to highlight healthy correlations and offer constructive, positive feedback without being pushy."

            val result = GeminiClient.getAiResponse(prompt, systemInstruction)
            val finalReportText = if (result == "API_KEY_MISSING") {
                """
                    **This Week's Wellness Summary (Self-Reflection Mode)**
                    
                    *Average Mood:* $frequentMood
                    *Stress Level:* ${"%.1f".format(avgStress)}/10
                    *Sleep Quality:* ${"%.1f".format(avgSleep)}/10
                    *Journal Entries:* ${weekJournals.size}
                    *Breathing Sessions:* ${weekBreathing.size}
                    
                    **Observation & Tip:**
                    You are building a great self-awareness habit! To unlock deep AI correlation reports, please set up your Gemini API Key in the AI Studio Secrets panel.
                """.trimIndent()
            } else if (result.startsWith("ERROR:")) {
                "Unable to connect to AI server. Please try again when online. Standard stats: Average Mood: $frequentMood, Stress level: ${"%.1f".format(avgStress)}/10."
            } else {
                result
            }

            repository.insertAiReport(AiReport(weekStartDate = getTodayDateString(), reportText = finalReportText))
            _isGeneratingReport.value = false
        }
    }

    fun generateAiJournalPrompt(category: String) {
        viewModelScope.launch {
            _isGeneratingPrompt.value = true
            val prompt = "Generate a single, unique, inspiring, deep-reflection journaling prompt for a user feeling or wanting to focus on '$category'. Keep it under 20 words, compassionate, and open-ended."
            val systemInstruction = "You are a master journal therapy facilitator. You craft short, provocative but safe prompts that help people uncover insights about themselves."

            val result = GeminiClient.getAiResponse(prompt, systemInstruction)
            if (result == "API_KEY_MISSING" || result.startsWith("ERROR:")) {
                // Fallback prompt based on category
                val fallback = when (category.lowercase()) {
                    "morning" -> "What are three things you are looking forward to today, and how do you want to feel?"
                    "evening" -> "What made you smile today, and how did you handle any challenges?"
                    "stress" -> "What is currently occupying your mind, and how can you release what you can't control?"
                    "gratitude" -> "Identify one person or tiny detail today that brought you a brief moment of comfort."
                    else -> "What is your heart trying to tell you right now?"
                }
                _aiJournalPrompt.value = fallback
            } else {
                _aiJournalPrompt.value = result.trim('"', ' ')
            }
            _isGeneratingPrompt.value = false
        }
    }

    fun analyzeJournalEntryText(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isAnalyzingJournal.value = true
            _journalAnalysisResult.value = null

            val prompt = """
                Analyze the following journal entry:
                "$text"
                
                Provide:
                1. A compassionate 1-sentence summary of the main emotion/thought.
                2. Exactly two gentle, personalized follow-up reflection questions that can help the user explore these feelings deeper.
                
                Format your response EXACTLY as:
                Summary: [your summary here]
                Question 1: [first question here]
                Question 2: [second question here]
            """.trimIndent()

            val systemInstruction = "You are a mindful journal reflection assistant. Your task is to mirror back what the user wrote with empathy and provide safe, encouraging inquiry questions."

            val result = GeminiClient.getAiResponse(prompt, systemInstruction)
            if (result == "API_KEY_MISSING" || result.startsWith("ERROR:")) {
                // Fallback analysis
                _journalAnalysisResult.value = JournalAnalysis(
                    summary = "Your journal entry has been saved. Writing is a powerful step towards mindfulness.",
                    followUpQuestion1 = "How does putting these feelings into words make you feel?",
                    followUpQuestion2 = "What is one small step you can take today to support yourself?"
                )
            } else {
                try {
                    val lines = result.split("\n")
                    var summary = "Saved."
                    var q1 = "What details can you expand on?"
                    var q2 = "What does this tell you about your emotional needs?"

                    for (line in lines) {
                        if (line.startsWith("Summary:", ignoreCase = true)) {
                            summary = line.substringAfter("Summary:").trim()
                        } else if (line.startsWith("Question 1:", ignoreCase = true)) {
                            q1 = line.substringAfter("Question 1:").trim()
                        } else if (line.startsWith("Question 2:", ignoreCase = true)) {
                            q2 = line.substringAfter("Question 2:").trim()
                        }
                    }
                    _journalAnalysisResult.value = JournalAnalysis(summary, q1, q2)
                } catch (e: Exception) {
                    _journalAnalysisResult.value = JournalAnalysis(
                        summary = "Your entry was recorded safely.",
                        followUpQuestion1 = "How are you holding up right now?",
                        followUpQuestion2 = "What support do you need most today?"
                    )
                }
            }
            _isAnalyzingJournal.value = false
        }
    }

    fun clearJournalAnalysis() {
        _journalAnalysisResult.value = null
    }

    // Helpers
    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun calculateStreak(moods: List<MoodLog>, journals: List<JournalEntry>): Int {
        val loggedDates = (moods.map { it.date } + journals.map { it.date }).toSet()
        if (loggedDates.isEmpty()) return 0

        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        var streak = 0
        var checkDate = calendar.time
        var dateStr = sdf.format(checkDate)

        // If logged today, start counting from today.
        // If not logged today but logged yesterday, start counting from yesterday.
        // Else, streak is 0.
        if (loggedDates.contains(dateStr)) {
            while (loggedDates.contains(dateStr)) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                checkDate = calendar.time
                dateStr = sdf.format(checkDate)
            }
        } else {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            checkDate = calendar.time
            dateStr = sdf.format(checkDate)
            if (loggedDates.contains(dateStr)) {
                while (loggedDates.contains(dateStr)) {
                    streak++
                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                    checkDate = calendar.time
                    dateStr = sdf.format(checkDate)
                }
            }
        }
        return streak
    }
}

data class JournalAnalysis(
    val summary: String,
    val followUpQuestion1: String,
    val followUpQuestion2: String
)
