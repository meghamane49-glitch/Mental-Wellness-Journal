package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow

class WellnessRepository(private val database: AppDatabase) {
    private val moodDao = database.moodDao()
    private val journalDao = database.journalDao()
    private val breathingDao = database.breathingDao()
    private val waterDao = database.waterDao()
    private val aiReportDao = database.aiReportDao()

    val allMoodLogs: Flow<List<MoodLog>> = moodDao.getAllMoodLogs()
    val allJournalEntries: Flow<List<JournalEntry>> = journalDao.getAllJournalEntries()
    val allBreathingSessions: Flow<List<BreathingSession>> = breathingDao.getAllBreathingSessions()
    val latestAiReport: Flow<AiReport?> = aiReportDao.getLatestReport()

    fun getMoodLogsSince(sinceTimestamp: Long): Flow<List<MoodLog>> {
        return moodDao.getMoodLogsSince(sinceTimestamp)
    }

    fun getBreathingSessionsSince(sinceTimestamp: Long): Flow<List<BreathingSession>> {
        return breathingDao.getBreathingSessionsSince(sinceTimestamp)
    }

    suspend fun getMoodLogByDate(date: String): MoodLog? {
        return moodDao.getMoodLogByDate(date)
    }

    suspend fun getJournalEntryByDate(date: String): JournalEntry? {
        return journalDao.getJournalEntryByDate(date)
    }

    fun getWaterLog(date: String): Flow<WaterLog?> {
        return waterDao.getWaterLogByDate(date)
    }

    suspend fun insertMoodLog(moodLog: MoodLog) {
        moodDao.insertMoodLog(moodLog)
    }

    suspend fun insertJournalEntry(journalEntry: JournalEntry) {
        journalDao.insertJournalEntry(journalEntry)
    }

    suspend fun deleteJournalEntry(journalEntry: JournalEntry) {
        journalDao.deleteJournalEntry(journalEntry)
    }

    suspend fun insertBreathingSession(session: BreathingSession) {
        breathingDao.insertBreathingSession(session)
    }

    suspend fun addWater(date: String, amountMl: Int) {
        val currentLog = waterDao.getWaterLogByDateSync(date)
        if (currentLog != null) {
            val updatedLog = currentLog.copy(amountMl = currentLog.amountMl + amountMl)
            waterDao.insertWaterLog(updatedLog)
        } else {
            val newLog = WaterLog(date = date, amountMl = amountMl)
            waterDao.insertWaterLog(newLog)
        }
    }

    suspend fun insertAiReport(report: AiReport) {
        aiReportDao.insertReport(report)
    }
}
