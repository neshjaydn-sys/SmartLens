package com.smartlens.presentation.state

import com.smartlens.domain.models.CallerResult

data class CallUiState(
    val callHistory: List<CallerResult> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
