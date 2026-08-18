package com.smartlens.data.repository

import com.smartlens.data.local.dao.CallDao
import com.smartlens.data.local.entities.CallEntity
import com.smartlens.domain.models.CallerResult
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.ThreatCategory
import com.smartlens.domain.repository.CallRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import javax.inject.Inject

class CallRepositoryImpl @Inject constructor(
    private val callDao: CallDao
) : CallRepository {

    override suspend fun screenCall(phoneNumber: String): CallerResult {
        // Architectural placeholder for reputation check logic
        val result = CallerResult(
            phoneNumber = phoneNumber,
            reputationScore = 0,
            riskLevel = RiskLevel.SAFE,
            threatCategory = ThreatCategory.UNKNOWN,
            isSpam = false
        )
        
        callDao.insertCall(result.toEntity())
        return result
    }

    override fun getCallHistory(): Flow<List<CallerResult>> {
        return callDao.getAllCalls().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun deleteCallRecord(call: CallerResult) {
        callDao.deleteCall(call.toEntity())
    }
}

// Mapper extensions for Call
fun CallEntity.toDomain(): CallerResult {
    return CallerResult(
        id = id,
        phoneNumber = phoneNumber,
        callerName = callerName,
        reputationScore = reputationScore,
        riskLevel = riskLevel,
        threatCategory = ThreatCategory.valueOf(threatCategory),
        isSpam = isSpam,
        timestamp = timestamp,
        evidence = evidence
    )
}

fun CallerResult.toEntity(): CallEntity {
    return CallEntity(
        id = id,
        phoneNumber = phoneNumber,
        callerName = callerName,
        reputationScore = reputationScore,
        riskLevel = riskLevel,
        threatCategory = threatCategory.name,
        isSpam = isSpam,
        timestamp = timestamp,
        evidence = evidence
    )
}
