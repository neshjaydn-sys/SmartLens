package com.smartlens.domain.repository

import com.smartlens.domain.models.CallerResult
import kotlinx.coroutines.flow.Flow

interface CallRepository {
    suspend fun screenCall(phoneNumber: String): CallerResult
    fun getCallHistory(): Flow<List<CallerResult>>
    suspend fun deleteCallRecord(call: CallerResult)
}
