package com.atom.cuidat.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.cuidat.model.HealthRecord
import com.atom.cuidat.repository.HealthRecordRepository
import com.atom.cuidat.state.RecordFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

@HiltViewModel
class RecordFormViewModel @Inject constructor(
    private val repository: HealthRecordRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RecordFormState())
    val state: StateFlow<RecordFormState> = _state.asStateFlow()

    fun onDateChange(dateMillis: Long) {
        _state.update { it.copy(timestamp = dateMillis) }
    }

    fun onSystolicChange(value: String) {
        _state.update { it.copy(systolic = value, systolicError = null) }
    }

    fun onDiastolicChange(value: String) {
        _state.update { it.copy(diastolic = value, diastolicError = null) }
    }

    fun onGlucoseChange(value: String) {
        _state.update { it.copy(glucose = value, glucoseError = null) }
    }

    fun onOxygenChange(value: String) {
        _state.update { it.copy(oxygen = value, oxygenError = null) }
    }

    // Precarga los valores de un registro existente para el modal de edición
    fun loadRecord(record: HealthRecord) {
        _state.update {
            RecordFormState(
                timestamp = record.timestamp,
                systolic = record.systolic.toString(),
                diastolic = record.diastolic.toString(),
                glucose = record.glucose.toString(),
                oxygen = record.oxygen.toString()
            )
        }
    }

    // Resetea el formulario al estado inicial vacío
    fun resetForm() {
        _state.value = RecordFormState()
    }

    // Valida rangos permitidos: sistólica 50-260, diastólica 30-160, glucosa 20-600, oxígeno 50-100
    fun validate(): Boolean {
        val current = _state.value

        val sysInt = current.systolic.toIntOrNull()
        val sysErr = when {
            current.systolic.isBlank() -> "Campo obligatorio"
            sysInt == null -> "Ingresa un número"
            sysInt !in 50..260 -> "Rango: 50 - 260 mmHg"
            else -> null
        }

        val diaInt = current.diastolic.toIntOrNull()
        val diaErr = when {
            current.diastolic.isBlank() -> "Campo obligatorio"
            diaInt == null -> "Ingresa un número"
            diaInt !in 30..160 -> "Rango: 30 - 160 mmHg"
            else -> null
        }

        val gluInt = current.glucose.toIntOrNull()
        val gluErr = when {
            current.glucose.isBlank() -> "Campo obligatorio"
            gluInt == null -> "Ingresa un número"
            gluInt !in 20..600 -> "Rango: 20 - 600 mg/dL"
            else -> null
        }

        val oxyInt = current.oxygen.toIntOrNull()
        val oxyErr = when {
            current.oxygen.isBlank() -> "Campo obligatorio"
            oxyInt == null -> "Ingresa un número"
            oxyInt !in 50..100 -> "Rango: 50 - 100 %"
            else -> null
        }

        _state.update {
            it.copy(
                systolicError = sysErr,
                diastolicError = diaErr,
                glucoseError = gluErr,
                oxygenError = oxyErr
            )
        }

        return sysErr == null && diaErr == null && gluErr == null && oxyErr == null
    }

    // Combina la fecha elegida con la hora actual al guardar
    private fun combineDateWithCurrentTime(dateMillis: Long): Long {
        val dateCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dateMillis
        }
        val currentCal = Calendar.getInstance()
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, dateCal.get(Calendar.YEAR))
            set(Calendar.MONTH, dateCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, dateCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, currentCal.get(Calendar.SECOND))
            set(Calendar.MILLISECOND, currentCal.get(Calendar.MILLISECOND))
        }.timeInMillis
    }

    fun saveRecord(existingId: Long = 0, onSuccess: () -> Unit) {
        if (!validate()) return

        val current = _state.value
        val finalTimestamp = combineDateWithCurrentTime(current.timestamp)

        val record = HealthRecord(
            id = existingId,
            timestamp = finalTimestamp,
            systolic = current.systolic.toInt(),
            diastolic = current.diastolic.toInt(),
            glucose = current.glucose.toInt(),
            oxygen = current.oxygen.toInt()
        )

        viewModelScope.launch {
            if (existingId == 0L) {
                repository.insertRecord(record)
            } else {
                repository.updateRecord(record)
            }
            onSuccess()
        }
    }
}
