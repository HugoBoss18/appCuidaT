package com.atom.cuidat.room

// Modelo para recibir el resultado de la consulta de promedios de Room
data class HealthAverages(
    val avgGlucose: Double? = null,
    val avgSystolic: Double? = null,
    val avgDiastolic: Double? = null,
    val avgOxygen: Double? = null
)
