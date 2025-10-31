package com.twinmind.takehome.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recording_sessions")
data class RecordingSessionEntity(
    @PrimaryKey
    val sessionId: String,
    val startedAt: Long,
    val endedAt: Long?,
    val status: String,
    val title: String?
)
