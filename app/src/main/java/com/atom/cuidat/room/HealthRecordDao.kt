package com.atom.cuidat.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.atom.cuidat.model.HealthRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthRecordDao {

    @Query("SELECT * FROM health_records ORDER BY timestamp DESC")
    fun getRecords(): Flow<List<HealthRecord>>

    @Query("SELECT * FROM health_records WHERE id = :id LIMIT 1")
    fun getRecordById(id: Long): Flow<HealthRecord?>

    @Query("SELECT AVG(glucose) AS avgGlucose, AVG(systolic) AS avgSystolic, AVG(diastolic) AS avgDiastolic, AVG(oxygen) AS avgOxygen FROM health_records")
    fun getAverages(): Flow<HealthAverages>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HealthRecord): Long

    @Update
    suspend fun updateRecord(record: HealthRecord)

    @Delete
    suspend fun deleteRecord(record: HealthRecord)
}
