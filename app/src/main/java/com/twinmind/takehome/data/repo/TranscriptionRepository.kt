package com.twinmind.takehome.data.repo

import com.twinmind.takehome.data.local.RecordingDao
import com.twinmind.takehome.data.local.entity.TranscriptEntity
import com.twinmind.takehome.data.network.TranscriptionApi
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranscriptionRepository @Inject constructor(
    private val recordingDao: RecordingDao,
    private val transcriptionApi: TranscriptionApi
) {

    suspend fun transcribeChunk(
        sessionId: String,
        chunkIndex: Int,
        filePath: String
    ) {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                throw IOException("Audio chunk file not found at path: $filePath")
            }

            val requestFile = file.asRequestBody("audio/*".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("audio", file.name, requestFile)

            val response = transcriptionApi.uploadChunk(body)

            if (response.isSuccessful) {
                val transcriptionResponse = response.body()
                if (transcriptionResponse != null) {
                    val transcript = TranscriptEntity(
                        sessionId = sessionId,
                        orderIndex = chunkIndex,
                        text = transcriptionResponse.text
                    )
                    recordingDao.insertTranscript(transcript)
                } else {
                    throw IOException("Transcription API returned successful but empty response.")
                }
            } else {
                val errorBody = response.errorBody()?.string()
                throw IOException("Transcription API error: ${response.code()} - $errorBody")
            }
        } catch (e: Exception) {
            println("Transcription failed for chunk $chunkIndex in session $sessionId: ${e.message}")
            throw e
        }
    }
}
