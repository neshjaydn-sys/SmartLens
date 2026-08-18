package com.smartlens.presentation.state

import com.smartlens.core.common.UiState
import com.smartlens.domain.models.ScanResult

data class ScanUiState(
    val analysisState: UiState<ScanResult> = UiState.Idle,
    val content: String = "",
    val contentType: String = ""
)
