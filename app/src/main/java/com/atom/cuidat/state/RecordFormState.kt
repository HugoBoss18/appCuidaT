package com.atom.cuidat.state

// Estado del formulario para crear y editar registros de salud
data class RecordFormState(
    val timestamp: Long = System.currentTimeMillis(),
    val systolic: String = "",
    val diastolic: String = "",
    val glucose: String = "",
    val oxygen: String = "",
    val systolicError: String? = null,
    val diastolicError: String? = null,
    val glucoseError: String? = null,
    val oxygenError: String? = null
)
