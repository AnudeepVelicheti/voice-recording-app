package com.twinmind.takehome.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.twinmind.takehome.data.local.entity.AudioChunkEntity
import com.twinmind.takehome.data.local.entity.RecordingSessionEntity
import com.twinmind.takehome.data.local.entity.SummaryEntity
import com.twinmind.takehome.data.local.entity.TranscriptEntity

@Database(
    entities = [
        RecordingSessionEntity::class,
        AudioChunkEntity::class,
        TranscriptEntity::class,
        SummaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordingDao(): RecordingDao
}
