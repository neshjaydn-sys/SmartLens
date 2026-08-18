package com.smartlens.presentation.state

import com.smartlens.domain.models.User

data class ProfileUiState(
    val user: User? = null,
    val totalScans: Int = 0,
    val threatsDetected: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)
