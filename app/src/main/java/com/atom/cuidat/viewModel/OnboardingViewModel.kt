package com.atom.cuidat.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.cuidat.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    fun finalizarOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.marcarOnboardingVisto()
            onComplete()
        }
    }
}
