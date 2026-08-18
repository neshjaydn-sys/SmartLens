package com.smartlens.domain.usecases

import com.smartlens.domain.models.ScanResult
import com.smartlens.domain.repository.ScanRepository
import javax.inject.Inject

class DeleteScanUseCase @Inject constructor(
    private val repository: ScanRepository
) {
    suspend operator fun invoke(scan: ScanResult) {
        repository.deleteScan(scan)
    }
}
