package com.twinmind.takehome.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.twinmind.takehome.data.local.entity.AudioChunkEntity
import com.twinmind.takehome.data.local.entity.RecordingSessionEntity
import com.twinmind.takehome.data.local.entity.SummaryEntity
import com.twinmind.takehome.data.local.entity.TranscriptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSession(session: RecordingSessionEntity)

    @Insert
    suspend fun insertAudioChunk(chunk: AudioChunkEntity)

    @Query("SELECT * FROM audio_chunks WHERE sessionId = :sessionId AND chunkIndex = :chunkIndex")
    suspend fun getAudioChunk(sessionId: String, chunkIndex: Int): AudioChunkEntity?

    @Update
    suspend fun updateAudioChunk(chunk: AudioChunkEntity)

    @Insert
    suspend fun insertTranscript(transcript: TranscriptEntity)

    @Upsert
    suspend fun upsertSummary(summary: SummaryEntity)

    @Query("SELECT * FROM recording_sessions ORDER BY startedAt DESC")
    fun getAllSessions(): Flow<List<RecordingSessionEntity>>

    @Query("SELECT * FROM transcripts WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    fun getTranscriptsForSession(sessionId: String): Flow<List<TranscriptEntity>>

    @Query("SELECT * FROM summaries WHERE sessionId = :sessionId")
    fun getSummaryForSession(sessionId: String): Flow<SummaryEntity?>
}
