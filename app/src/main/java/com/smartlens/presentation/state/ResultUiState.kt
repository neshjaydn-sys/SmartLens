package com.smartlens.presentation.state

import com.smartlens.domain.models.ScanResult

sealed interface ResultUiState {
    data object Loading : ResultUiState
    data class Success(val scanResult: ScanResult) : ResultUiState
    data class Error(val message: String) : ResultUiState
}
