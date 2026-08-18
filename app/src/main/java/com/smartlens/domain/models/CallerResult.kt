package com.smartlens.domain.models

import java.util.Date

data class CallerResult(
    val id: Long = 0,
    val phoneNumber: String,
    val callerName: String? = null,
    val reputationScore: Int,
    val riskLevel: RiskLevel,
    val threatCategory: ThreatCategory,
    val isSpam: Boolean,
    val timestamp: Date = Date(),
    val evidence: List<String> = emptyList()
)
