package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_logs")
data class MoodLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // yyyy-MM-dd
    val timestamp: Long = System.currentTimeMillis(),
    val primaryMood: String, // Happy, Calm, Neutral, Sad, Angry, Anxious, Tired, Excited, Grateful, Lonely
    val intensity: Int, // 1 to 10
    val energy: Int, // 1 to 10
    val stress: Int, // 1 to 10
    val sleepQuality: Int, // 1 to 10
    val weather: String, // e.g. Sunny, Rainy, Cloudy, Snowy
    val notes: String
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // yyyy-MM-dd
    val timestamp: Long = System.currentTimeMillis(),
    val textContent: String,
    val voiceNotePath: String? = null,
    val photoPath: String? = null,
    val aiSummary: String? = null,
    val aiFollowUp: String? = null
)

@Entity(tableName = "breathing_sessions")
data class BreathingSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val exerciseType: String, // Box, 4-7-8, Deep
    val durationSeconds: Int
)

@Entity(tableName = "water_logs")
data class WaterLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // yyyy-MM-dd
    val amountMl: Int
)

@Entity(tableName = "ai_reports")
data class AiReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weekStartDate: String, // yyyy-MM-dd
    val reportText: String,
    val timestamp: Long = System.currentTimeMillis()
)
