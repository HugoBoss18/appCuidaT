package com.atom.cuidat.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.atom.cuidat.model.HealthRecord

@Database(
    entities = [HealthRecord::class],
    version = 1,
    exportSchema = false
)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun healthRecordDao(): HealthRecordDao
}
