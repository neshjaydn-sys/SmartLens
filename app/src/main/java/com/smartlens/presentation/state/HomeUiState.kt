package com.smartlens.presentation.state

import com.smartlens.domain.models.ScanResult

data class HomeUiState(
    val recentScans: List<ScanResult> = emptyList(),
    val isSmsShieldEnabled: Boolean = false,
    val isCallShieldEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)
