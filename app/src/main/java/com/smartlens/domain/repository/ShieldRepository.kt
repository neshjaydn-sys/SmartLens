package com.smartlens.domain.repository

import kotlinx.coroutines.flow.Flow

interface ShieldRepository {
    fun isSmsShieldEnabled(): Flow<Boolean>
    suspend fun setSmsShieldEnabled(enabled: Boolean)
    
    fun isCallShieldEnabled(): Flow<Boolean>
    suspend fun setCallShieldEnabled(enabled: Boolean)
}
