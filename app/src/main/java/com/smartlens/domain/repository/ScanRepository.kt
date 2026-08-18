package com.smartlens.domain.repository

import com.smartlens.core.common.UiState
import com.smartlens.domain.models.ScanRequest
import com.smartlens.domain.models.ScanResult
import kotlinx.coroutines.flow.Flow

interface ScanRepository {
    fun analyze(request: ScanRequest): Flow<UiState<ScanResult>>
    fun getScanHistory(): Flow<List<ScanResult>>
    suspend fun getScanById(id: Long): ScanResult?
    suspend fun deleteScan(scan: ScanResult)
}
