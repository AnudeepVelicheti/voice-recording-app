package com.twinmind.takehome.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "summaries")
data class SummaryEntity(
    @PrimaryKey
    val sessionId: String,
    val title: String?,
    val summary: String?,
    val actionItems: String?,
    val keyPoints: String?,
    val status: String,
    val errorMessage: String?
)
