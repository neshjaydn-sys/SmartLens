package com.smartlens.domain.usecases

import com.smartlens.domain.models.ScanResult
import com.smartlens.domain.repository.ScanRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetScanHistoryUseCase @Inject constructor(
    private val repository: ScanRepository
) {
    operator fun invoke(): Flow<List<ScanResult>> {
        return repository.getScanHistory()
    }
}
