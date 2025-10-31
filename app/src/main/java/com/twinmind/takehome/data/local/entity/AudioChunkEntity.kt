package com.twinmind.takehome.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_chunks")
data class AudioChunkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: String,
    val chunkIndex: Int,
    val filePath: String,
    val durationSec: Int,
    val uploadStatus: String
)
