package com.dualframe.pro.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dualframe.pro.data.database.entities.RecordingEntity

@Database(
    entities = [RecordingEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordingDao(): RecordingDao
}
