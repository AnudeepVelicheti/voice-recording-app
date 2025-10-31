package com.twinmind.takehome.data.repo

import com.twinmind.takehome.data.local.RecordingDao
import com.twinmind.takehome.data.local.entity.SummaryEntity
import com.twinmind.takehome.data.network.SummaryApi
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepository @Inject constructor(
    private val recordingDao: RecordingDao,
    private val summaryApi: SummaryApi
) {

    suspend fun generateSummary(sessionId: String) {
        recordingDao.upsertSummary(
            SummaryEntity(
                sessionId = sessionId,
                title = null,
                summary = null,
                actionItems = null,
                keyPoints = null,
                status = "IN_PROGRESS",
                errorMessage = null
            )
        )

        try {
            val transcripts = recordingDao.getTranscriptsForSession(sessionId).first()
            if (transcripts.isEmpty()) {
                throw IllegalStateException("No transcripts found for session $sessionId")
            }
            val fullTranscript = transcripts.sortedBy { it.orderIndex }.joinToString("\n") { it.text }
            val response = summaryApi.getSummary(fullTranscript)
            recordingDao.upsertSummary(
                SummaryEntity(
                    sessionId = sessionId,
                    title = response.title,
                    summary = response.summary,
                    actionItems = response.actionItems,
                    keyPoints = response.keyPoints,
                    status = "DONE",
                    errorMessage = null
                )
            )
        } catch (e: Exception) {
            recordingDao.upsertSummary(
                SummaryEntity(
                    sessionId = sessionId,
                    title = null,
                    summary = null,
                    actionItems = null,
                    keyPoints = null,
                    status = "ERROR",
                    errorMessage = e.message ?: "Unknown error"
                )
            )
        }
    }
}
