package com.dualframe.pro.di

import android.content.Context
import androidx.room.Room
import com.dualframe.pro.data.database.AppDatabase
import com.dualframe.pro.data.database.RecordingDao
import com.dualframe.pro.data.repository.RecordingRepositoryImpl
import com.dualframe.pro.data.repository.SettingsRepositoryImpl
import com.dualframe.pro.domain.repository.BillingRepository
import com.dualframe.pro.domain.repository.RecordingRepository
import com.dualframe.pro.domain.repository.SettingsRepository
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "dualframe.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideRecordingDao(db: AppDatabase): RecordingDao = db.recordingDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindRecordingRepository(impl: RecordingRepositoryImpl): RecordingRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
