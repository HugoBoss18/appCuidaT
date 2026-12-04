package com.atom.cuidat.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.cuidat.model.HealthRecord
import com.atom.cuidat.navigation.Routes
import com.atom.cuidat.repository.HealthRecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordDetailViewModel @Inject constructor(
    private val repository: HealthRecordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordId: Long = savedStateHandle.get<Long>(Routes.Detail.ARG_ID) ?: 0L

    val record: StateFlow<HealthRecord?> = repository.getRecordById(recordId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun updateRecord(updatedRecord: HealthRecord) {
        viewModelScope.launch {
            repository.updateRecord(updatedRecord)
        }
    }

    fun deleteRecord(onDeleted: () -> Unit) {
        val currentRecord = record.value
        if (currentRecord != null) {
            viewModelScope.launch {
                repository.deleteRecord(currentRecord)
                onDeleted()
            }
        }
    }
}
