package com.smartlens.domain.usecases

import com.smartlens.domain.models.ScanResult
import com.smartlens.domain.repository.ScanRepository
import javax.inject.Inject

class GetScanByIdUseCase @Inject constructor(
    private val repository: ScanRepository
) {
    suspend operator fun invoke(id: Long): ScanResult? {
        return repository.getScanById(id)
    }
}
