package com.twinmind.takehome.data.repo

import com.twinmind.takehome.data.local.RecordingDao
import com.twinmind.takehome.data.local.entity.AudioChunkEntity
import com.twinmind.takehome.data.local.entity.RecordingSessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordingRepository @Inject constructor(
    private val recordingDao: RecordingDao
) {

    suspend fun startSession(title: String? = null): String {
        val sessionId = UUID.randomUUID().toString()
        val session = RecordingSessionEntity(
            sessionId = sessionId,
            startedAt = System.currentTimeMillis(),
            endedAt = null,
            status = "RECORDING",
            title = title
        )
        recordingDao.insertOrUpdateSession(session)
        return sessionId
    }

    suspend fun endSession(sessionId: String) {
        val session = recordingDao.getAllSessions().first().find { it.sessionId == sessionId }
        session?.let {
            val updatedSession = it.copy(
                endedAt = System.currentTimeMillis(),
                status = "TRANSCRIBING"
            )
            recordingDao.insertOrUpdateSession(updatedSession)
        }
    }

    suspend fun insertChunk(sessionId: String, chunkIndex: Int, filePath: String, durationSec: Int) {
        val chunk = AudioChunkEntity(
            sessionId = sessionId,
            chunkIndex = chunkIndex,
            filePath = filePath,
            durationSec = durationSec,
            uploadStatus = "PENDING"
        )
        recordingDao.insertAudioChunk(chunk)
    }

    fun getAllSessions(): Flow<List<RecordingSessionEntity>> {
        return recordingDao.getAllSessions()
    }
}
