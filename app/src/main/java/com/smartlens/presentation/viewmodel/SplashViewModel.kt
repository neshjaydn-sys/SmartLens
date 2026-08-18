package com.smartlens.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.domain.models.AuthState
import com.smartlens.domain.repository.AuthRepository
import com.smartlens.domain.repository.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    sealed interface SplashEvent {
        data object NavigateToOnboarding : SplashEvent
        data object NavigateToSignIn : SplashEvent
        data object NavigateToHome : SplashEvent
    }

    private val _events = MutableSharedFlow<SplashEvent>()
    val events = _events.asSharedFlow()

    init {
        startSplashTimer()
    }

    private fun startSplashTimer() {
        viewModelScope.launch {
            delay(2000)
            val onboardingCompleted = onboardingRepository.isOnboardingCompleted().first()
            if (!onboardingCompleted) {
                _events.emit(SplashEvent.NavigateToOnboarding)
                return@launch
            }

            val authState = authRepository.authState.first()
            if (authState is AuthState.Authenticated) {
                _events.emit(SplashEvent.NavigateToHome)
            } else {
                _events.emit(SplashEvent.NavigateToSignIn)
            }
        }
    }
}
