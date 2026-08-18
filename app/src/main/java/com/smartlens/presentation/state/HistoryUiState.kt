package com.smartlens.presentation.state

import com.smartlens.domain.models.ScanResult

data class HistoryUiState(
    val scans: List<ScanResult> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
