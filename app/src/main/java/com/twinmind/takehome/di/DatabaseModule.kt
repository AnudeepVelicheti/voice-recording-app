package com.twinmind.takehome.di

import android.content.Context
import androidx.room.Room
import com.twinmind.takehome.data.local.AppDatabase
import com.twinmind.takehome.data.local.RecordingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "voice_meet.db"
        ).build()
    }

    @Provides
    fun provideRecordingDao(appDatabase: AppDatabase): RecordingDao {
        return appDatabase.recordingDao()
    }
}
