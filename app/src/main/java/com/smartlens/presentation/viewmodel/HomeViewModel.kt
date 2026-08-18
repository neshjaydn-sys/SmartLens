package com.smartlens.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.domain.models.ScanResult
import com.smartlens.domain.repository.ShieldRepository
import com.smartlens.domain.usecases.DeleteScanUseCase
import com.smartlens.domain.usecases.GetScanHistoryUseCase
import com.smartlens.presentation.state.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getScanHistoryUseCase: GetScanHistoryUseCase,
    private val deleteScanUseCase: DeleteScanUseCase,
    private val shieldRepository: ShieldRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        combine(
            getScanHistoryUseCase(),
            shieldRepository.isSmsShieldEnabled(),
            shieldRepository.isCallShieldEnabled()
        ) { scans, smsEnabled, callEnabled ->
            _uiState.update { 
                it.copy(
                    recentScans = scans.take(5),
                    isSmsShieldEnabled = smsEnabled,
                    isCallShieldEnabled = callEnabled,
                    isLoading = false
                )
            }
        }.onStart {
            _uiState.update { it.copy(isLoading = true) }
        }.catch { e ->
            _uiState.update { it.copy(error = e.message, isLoading = false) }
        }.launchIn(viewModelScope)
    }

    fun toggleSmsShield(enabled: Boolean) {
        viewModelScope.launch {
            shieldRepository.setSmsShieldEnabled(enabled)
        }
    }

    fun toggleCallShield(enabled: Boolean) {
        viewModelScope.launch {
            shieldRepository.setCallShieldEnabled(enabled)
        }
    }

    fun deleteScan(scan: ScanResult) = viewModelScope.launch {
        deleteScanUseCase(scan)
    }
}
