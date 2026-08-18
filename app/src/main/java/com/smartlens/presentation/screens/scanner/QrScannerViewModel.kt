package com.smartlens.presentation.screens.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.core.common.UiState
import com.smartlens.domain.models.ScanRequest
import com.smartlens.domain.models.ScanType
import com.smartlens.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val scanRepository: ScanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val uiState = _uiState.asStateFlow()

    private var isProcessing = false

    fun onQrDetected(content: String) {
        if (isProcessing) return
        isProcessing = true
        _uiState.update { UiState.Detected }
        
        val request = ScanRequest(
            type = ScanType.QR,
            rawContent = content
        )

        scanRepository.analyze(request).onEach { state ->
            when (state) {
                is UiState.Success -> {
                    _uiState.update { UiState.Success(state.data.id) }
                }
                is UiState.Error -> {
                    _uiState.update { UiState.Error(state.message) }
                    isProcessing = false
                }
                else -> {
                    // Map other pipeline states if needed, for now just show processing
                    _uiState.update { UiState.Processing }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun reset() {
        isProcessing = false
        _uiState.update { UiState.Idle }
    }
}
