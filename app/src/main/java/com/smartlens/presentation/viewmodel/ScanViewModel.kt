package com.smartlens.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.core.common.UiState
import com.smartlens.domain.intelligence.ImageExtractor
import com.smartlens.domain.models.ScanRequest
import com.smartlens.domain.models.ScanResult
import com.smartlens.domain.models.ScanType
import com.smartlens.domain.repository.ScanRepository
import com.smartlens.presentation.state.ScanUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanRepository: ScanRepository,
    private val imageExtractor: ImageExtractor
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    private var analysisJob: kotlinx.coroutines.Job? = null

    fun onContentChange(content: String) {
        _uiState.update { it.copy(content = content, analysisState = UiState.Idle) }
    }

    fun analyze(typeString: String) {
        val type = try { 
            ScanType.valueOf(typeString.uppercase()) 
        } catch(e: Exception) { 
            ScanType.TEXT 
        }
        
        if (type == ScanType.IMAGE || type == ScanType.SCREENSHOT) {
            extractAndAnalyze(type)
            return
        }

        performAnalysis(type, _uiState.value.content)
    }

    private fun extractAndAnalyze(type: ScanType) {
        val uri = Uri.parse(_uiState.value.content)
        _uiState.update { it.copy(analysisState = UiState.Extracting) }
        
        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            imageExtractor.extractText(uri)
                .onSuccess { extractedText ->
                    performAnalysis(type, extractedText)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(analysisState = UiState.Error(error.message ?: "OCR Failed")) }
                }
        }
    }

    private fun performAnalysis(type: ScanType, content: String) {
        val request = ScanRequest(
            type = type,
            rawContent = content
        )

        analysisJob?.cancel()
        analysisJob = scanRepository.analyze(request).onEach { state ->
            _uiState.update { it.copy(analysisState = state) }
        }.launchIn(viewModelScope)
    }

    fun cancelAnalysis() {
        analysisJob?.cancel()
        _uiState.update { it.copy(analysisState = UiState.Idle) }
    }

    fun resetState() {
        _uiState.update { ScanUiState() }
    }
}
