package com.atom.cuidat.repository

import com.atom.cuidat.model.HealthRecord
import com.atom.cuidat.room.HealthAverages
import com.atom.cuidat.room.HealthRecordDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthRecordRepository @Inject constructor(
    private val dao: HealthRecordDao
) {
    fun getRecords(): Flow<List<HealthRecord>> = dao.getRecords().flowOn(Dispatchers.IO)

    fun getRecordById(id: Long): Flow<HealthRecord?> = dao.getRecordById(id).flowOn(Dispatchers.IO)

    fun getAverages(): Flow<HealthAverages> = dao.getAverages().flowOn(Dispatchers.IO)

    suspend fun insertRecord(record: HealthRecord): Long = withContext(Dispatchers.IO) {
        dao.insertRecord(record)
    }

    suspend fun updateRecord(record: HealthRecord) = withContext(Dispatchers.IO) {
        dao.updateRecord(record)
    }

    suspend fun deleteRecord(record: HealthRecord) = withContext(Dispatchers.IO) {
        dao.deleteRecord(record)
    }
}
