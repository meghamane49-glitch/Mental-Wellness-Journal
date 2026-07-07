package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC")
    fun getAllMoodLogs(): Flow<List<MoodLog>>

    @Query("SELECT * FROM mood_logs WHERE date = :date LIMIT 1")
    suspend fun getMoodLogByDate(date: String): MoodLog?

    @Query("SELECT * FROM mood_logs WHERE timestamp >= :sinceTimestamp ORDER BY timestamp ASC")
    fun getMoodLogsSince(sinceTimestamp: Long): Flow<List<MoodLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodLog(moodLog: MoodLog)

    @Delete
    suspend fun deleteMoodLog(moodLog: MoodLog)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    fun getAllJournalEntries(): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE date = :date LIMIT 1")
    suspend fun getJournalEntryByDate(date: String): JournalEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(journalEntry: JournalEntry)

    @Delete
    suspend fun deleteJournalEntry(journalEntry: JournalEntry)
}

@Dao
interface BreathingDao {
    @Query("SELECT * FROM breathing_sessions ORDER BY timestamp DESC")
    fun getAllBreathingSessions(): Flow<List<BreathingSession>>

    @Query("SELECT * FROM breathing_sessions WHERE timestamp >= :sinceTimestamp")
    fun getBreathingSessionsSince(sinceTimestamp: Long): Flow<List<BreathingSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreathingSession(session: BreathingSession)
}

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_logs WHERE date = :date LIMIT 1")
    fun getWaterLogByDate(date: String): Flow<WaterLog?>

    @Query("SELECT * FROM water_logs WHERE date = :date LIMIT 1")
    suspend fun getWaterLogByDateSync(date: String): WaterLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(waterLog: WaterLog)
}

@Dao
interface AiReportDao {
    @Query("SELECT * FROM ai_reports ORDER BY timestamp DESC LIMIT 1")
    fun getLatestReport(): Flow<AiReport?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: AiReport)
}
