package com.atom.cuidat.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.cuidat.navigation.Routes
import com.atom.cuidat.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StartUiState(
    val isLoading: Boolean = true,
    val startDestination: String = Routes.Onboarding.route
)

@HiltViewModel
class StartViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StartUiState())
    val uiState: StateFlow<StartUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val onboardingVisto = settingsRepository.onboardingVisto.first()
            _uiState.value = StartUiState(
                isLoading = false,
                startDestination = if (onboardingVisto) Routes.Home.route else Routes.Onboarding.route
            )
        }
    }
}
