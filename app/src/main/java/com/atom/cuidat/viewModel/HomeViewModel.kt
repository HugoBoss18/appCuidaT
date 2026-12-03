package com.atom.cuidat.viewModel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class DashboardState(
    val glucosaPromedio: Int? = 105,
    val sistolicaPromedio: Int? = 118,
    val diastolicaPromedio: Int? = 78,
    val spo2Promedio: Int? = 97
) {
    val tieneRegistros: Boolean
        get() = glucosaPromedio != null ||
            (sistolicaPromedio != null && diastolicaPromedio != null) ||
            spo2Promedio != null
}

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    // Estado de ejemplo para la etapa 1; en la etapa 2 se alimentará desde Room.
    private val _uiState = MutableStateFlow(DashboardState())
    val uiState: StateFlow<DashboardState> = _uiState.asStateFlow()
}
