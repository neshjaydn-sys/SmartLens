package com.smartlens.data.service

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.repository.ShieldRepository
import com.smartlens.domain.usecases.ScreenCallUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmartLensCallScreeningService : CallScreeningService() {

    @Inject
    lateinit var screenCallUseCase: ScreenCallUseCase

    @Inject
    lateinit var shieldRepository: ShieldRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        // Check for direction if supported, otherwise assume incoming for screening
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) return
        }

        val phoneNumber = callDetails.handle?.schemeSpecificPart ?: return

        scope.launch {
            if (!shieldRepository.isCallShieldEnabled().first()) {
                respondToCall(callDetails, CallResponse.Builder().build())
                return@launch
            }

            val result = screenCallUseCase(phoneNumber)
            
            val responseBuilder = CallResponse.Builder()
            
            if (result.riskLevel == RiskLevel.CRITICAL || result.isSpam) {
                responseBuilder.apply {
                    setDisallowCall(true)
                    setRejectCall(true)
                    setSkipCallLog(false)
                    setSkipNotification(false)
                }
            } else if (result.riskLevel == RiskLevel.HIGH_RISK) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    responseBuilder.setSilenceCall(true)
                } else {
                    responseBuilder.setDisallowCall(true)
                    responseBuilder.setRejectCall(true)
                }
            }

            respondToCall(callDetails, responseBuilder.build())
        }
    }
}
