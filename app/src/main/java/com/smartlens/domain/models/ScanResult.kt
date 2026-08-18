package com.smartlens.domain.models

import java.util.Date

data class ScanResult(
    val id: Long = 0,
    val timestamp: Date = Date(),
    val content: String,
    val contentType: String,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val confidence: Int = 0,
    val threatCategory: ThreatCategory,
    val signals: List<RiskSignal> = emptyList(),
    val structuredEvidence: List<AnalysisEvidence> = emptyList(),
    val recommendations: List<Recommendation> = emptyList(),
    val uncertainties: List<String> = emptyList(),
    val verificationStatus: VerificationStatus = VerificationStatus.UNKNOWN,
    val aiExplanation: String,
    val recommendedAction: String,
    val context: String? = null,
    val engineVersion: String = "1.1.0",
    val modelVersion: String? = null
)
