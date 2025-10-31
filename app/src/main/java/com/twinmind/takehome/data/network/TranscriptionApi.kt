package com.twinmind.takehome.data.network

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

data class TranscriptionResponse(
    val text: String
)

interface TranscriptionApi {
    @Multipart
    @POST("transcribe")
    suspend fun uploadChunk(
        @Part audio: MultipartBody.Part
    ): Response<TranscriptionResponse>
}
