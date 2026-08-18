package com.smartlens.core.common

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    
    // SmartLens Intelligence Pipeline (5 Stages)
    data object Preparing : UiState<Nothing>
    data object Extracting : UiState<Nothing>
    data object Analyzing : UiState<Nothing>
    data object Verifying : UiState<Nothing>
    data object Calculating : UiState<Nothing>

    // Scanner specific states
    data object Scanning : UiState<Nothing>
    data object Detected : UiState<Nothing>
    data object Processing : UiState<Nothing>

    // Termination States
    data class Success<T>(val data: T) : UiState<T>
    data object InsufficientEvidence : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data object Cancelled : UiState<Nothing>
}
