package com.twinmind.takehome.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.twinmind.takehome.data.repo.TranscriptionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException

@HiltWorker
class TranscribeChunkWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val transcriptionRepository: TranscriptionRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val sessionId = inputData.getString(KEY_SESSION_ID)
        val chunkIndex = inputData.getInt(KEY_CHUNK_INDEX, -1)
        val filePath = inputData.getString(KEY_FILE_PATH)

        if (sessionId.isNullOrBlank() || chunkIndex == -1 || filePath.isNullOrBlank()) {
            return Result.failure()
        }

        return try {
            transcriptionRepository.transcribeChunk(sessionId, chunkIndex, filePath)
            Result.success()
        } catch (e: IOException) {
            // Network or I/O error, worth retrying
            Result.retry()
        } catch (e: Exception) {
            // Other errors, don't retry
            Result.failure()
        }
    }

    companion object {
        const val KEY_SESSION_ID = "KEY_SESSION_ID"
        const val KEY_CHUNK_INDEX = "KEY_CHUNK_INDEX"
        const val KEY_FILE_PATH = "KEY_FILE_PATH"
    }
}
