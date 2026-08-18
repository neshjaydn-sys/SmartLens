package com.smartlens.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.repository.AuthRepository
import com.smartlens.domain.repository.ScanRepository
import com.smartlens.presentation.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val scanRepository: ScanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        combine(
            authRepository.getCurrentUser(),
            scanRepository.getScanHistory()
        ) { user, scans ->
            val totalScans = scans.size
            val threatsDetected = scans.count { it.riskLevel == RiskLevel.CRITICAL || it.riskLevel == RiskLevel.HIGH_RISK }
            
            _uiState.update { 
                it.copy(
                    user = user,
                    totalScans = totalScans,
                    threatsDetected = threatsDetected,
                    isLoading = false
                )
            }
        }.onStart {
            _uiState.update { it.copy(isLoading = true) }
        }.catch { e ->
            _uiState.update { it.copy(error = e.message, isLoading = false) }
        }.launchIn(viewModelScope)
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}
