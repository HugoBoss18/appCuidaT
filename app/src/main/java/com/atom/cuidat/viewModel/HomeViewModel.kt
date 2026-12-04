package com.atom.cuidat.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.cuidat.repository.HealthRecordRepository
import com.atom.cuidat.state.DashboardState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: HealthRecordRepository
) : ViewModel() {

    // Obtiene el estado del dashboard directamente desde la base de datos Room
    val uiState: StateFlow<DashboardState> = repository.getAverages()
        .map { avg ->
            val tieneDatos = avg.avgGlucose != null || avg.avgSystolic != null || avg.avgDiastolic != null || avg.avgOxygen != null
            DashboardState(
                glucosaPromedio = avg.avgGlucose?.roundToInt(),
                sistolicaPromedio = avg.avgSystolic?.roundToInt(),
                diastolicaPromedio = avg.avgDiastolic?.roundToInt(),
                spo2Promedio = avg.avgOxygen?.roundToInt(),
                hayDatos = tieneDatos
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardState()
        )
}
