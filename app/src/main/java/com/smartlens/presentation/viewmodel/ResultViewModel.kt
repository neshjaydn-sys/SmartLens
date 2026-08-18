package com.smartlens.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.domain.usecases.GetScanByIdUseCase
import com.smartlens.presentation.state.ResultUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val getScanByIdUseCase: GetScanByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    fun loadScanResult(id: Long) = viewModelScope.launch {
        _uiState.value = ResultUiState.Loading
        val result = getScanByIdUseCase(id)
        if (result != null) {
            _uiState.value = ResultUiState.Success(result)
        } else {
            _uiState.value = ResultUiState.Error("Scan result not found")
        }
    }
}
