package com.smartlens.domain.usecases

import com.smartlens.core.common.UiState
import com.smartlens.domain.models.ScanRequest
import com.smartlens.domain.models.ScanType
import com.smartlens.domain.models.ScanResult
import com.smartlens.domain.repository.ScanRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AnalyzeSmsUseCase @Inject constructor(
    private val repository: ScanRepository
) {
    operator fun invoke(sender: String, message: String): Flow<UiState<ScanResult>> {
        val request = ScanRequest(
            type = ScanType.MESSAGE,
            rawContent = message,
            source = sender,
            metadata = mapOf("sender" to sender)
        )
        return repository.analyze(request)
    }
}
