package com.atom.cuidat.state

// Estado para el Dashboard de la vista principal con los promedios reales
data class DashboardState(
    val glucosaPromedio: Int? = null,
    val sistolicaPromedio: Int? = null,
    val diastolicaPromedio: Int? = null,
    val spo2Promedio: Int? = null,
    val hayDatos: Boolean = false
)
