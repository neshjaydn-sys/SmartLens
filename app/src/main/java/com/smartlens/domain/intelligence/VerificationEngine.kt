package com.smartlens.domain.intelligence

import com.smartlens.domain.models.AnalysisEvidence
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.VerificationStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VerificationEngine @Inject constructor() {

    fun determineStatus(
        confidence: Int,
        riskLevel: RiskLevel,
        evidences: List<AnalysisEvidence>
    ): VerificationStatus {
        if (evidences.isEmpty()) return VerificationStatus.INFERRED

        val hasVerifiedEvidence = evidences.any { it.verificationState == VerificationStatus.VERIFIED }
        val hasContradictedEvidence = evidences.any { it.verificationState == VerificationStatus.CONTRADICTED }

        return when {
            hasContradictedEvidence -> VerificationStatus.CONTRADICTED
            confidence > 80 && hasVerifiedEvidence -> VerificationStatus.VERIFIED
            confidence > 60 -> VerificationStatus.INFERRED
            confidence < 30 -> VerificationStatus.UNVERIFIED
            else -> VerificationStatus.UNKNOWN
        }
    }
}
