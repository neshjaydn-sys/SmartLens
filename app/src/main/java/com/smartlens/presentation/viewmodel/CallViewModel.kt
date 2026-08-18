package com.smartlens.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.domain.models.CallerResult
import com.smartlens.domain.usecases.ScreenCallUseCase
import com.smartlens.domain.repository.CallRepository
import com.smartlens.presentation.state.CallUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CallViewModel @Inject constructor(
    private val callRepository: CallRepository,
    private val screenCallUseCase: ScreenCallUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallUiState())
    val uiState: StateFlow<CallUiState> = _uiState.asStateFlow()

    init {
        loadCallHistory()
    }

    private fun loadCallHistory() {
        callRepository.getCallHistory()
            .onStart { _uiState.update { it.copy(isLoading = true) } }
            .onEach { history ->
                _uiState.update { it.copy(callHistory = history, isLoading = false) }
            }
            .catch { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun screenCall(phoneNumber: String) = viewModelScope.launch {
        screenCallUseCase(phoneNumber)
    }

    fun deleteCallRecord(call: CallerResult) = viewModelScope.launch {
        callRepository.deleteCallRecord(call)
    }
}
