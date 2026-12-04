package com.atom.cuidat.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.cuidat.model.HealthRecord
import com.atom.cuidat.repository.HealthRecordRepository
import com.atom.cuidat.state.DashboardState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class RecordsViewModel @Inject constructor(
    private val repository: HealthRecordRepository
) : ViewModel() {

    // Lista de todos los registros en tiempo real
    val records: StateFlow<List<HealthRecord>> = repository.getRecords()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Estado del Dashboard con promedios reales calculados en Room
    val dashboardState: StateFlow<DashboardState> = repository.getAverages()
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

    // Guardar el último registro eliminado para la opción "Deshacer"
    private var deletedRecord: HealthRecord? = null

    fun deleteRecord(record: HealthRecord) {
        deletedRecord = record
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }

    fun undoDelete() {
        val recordToRestore = deletedRecord
        if (recordToRestore != null) {
            viewModelScope.launch {
                repository.insertRecord(recordToRestore)
                deletedRecord = null
            }
        }
    }
}
