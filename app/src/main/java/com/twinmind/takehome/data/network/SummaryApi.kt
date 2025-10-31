package com.twinmind.takehome.data.network

data class SummaryResponse(
    val title: String,
    val summary: String,
    val actionItems: String,
    val keyPoints: String
)

interface SummaryApi {
    suspend fun getSummary(fullTranscript: String): SummaryResponse
}
