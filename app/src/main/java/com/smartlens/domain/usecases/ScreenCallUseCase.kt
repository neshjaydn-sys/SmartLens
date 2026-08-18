package com.smartlens.domain.usecases

import com.smartlens.domain.models.CallerResult
import com.smartlens.domain.repository.CallRepository
import javax.inject.Inject

class ScreenCallUseCase @Inject constructor(
    private val repository: CallRepository
) {
    suspend operator fun invoke(phoneNumber: String): CallerResult {
        return repository.screenCall(phoneNumber)
    }
}
