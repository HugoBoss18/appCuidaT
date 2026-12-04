package com.atom.cuidat.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Entidad para guardar los registros de salud en Room
@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    @ColumnInfo(name = "systolic")
    val systolic: Int,

    @ColumnInfo(name = "diastolic")
    val diastolic: Int,

    @ColumnInfo(name = "glucose")
    val glucose: Int,

    @ColumnInfo(name = "oxygen")
    val oxygen: Int
)
