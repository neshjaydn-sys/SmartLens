package com.smartlens.domain.intelligence

import com.smartlens.domain.models.AnalysisEvidence
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.VerificationStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfidenceEngine @Inject constructor() {

    fun calculateConfidence(
        evidences: List<AnalysisEvidence>,
        signals: List<RiskSignal>
    ): Int {
        if (evidences.isEmpty() && signals.isEmpty()) return 10

        var baseConfidence = 30.0
        
        // Evidence contribution
        evidences.forEach { evidence ->
            val weight = when (evidence.verificationState) {
                VerificationStatus.VERIFIED -> 15.0
                VerificationStatus.INFERRED -> 5.0
                VerificationStatus.CONTRADICTED -> -20.0
                else -> 2.0
            }
            baseConfidence += weight + (evidence.confidence / 10.0)
        }
        
        // Signal contribution
        signals.forEach { signal ->
            val reliability = if (signal.isDeterministic) 10.0 else 5.0
            baseConfidence += reliability * (signal.confidence / 100.0)
        }

        // Penalize for small evidence pools when risk is high
        if (evidences.size < 2 && signals.any { it.severity == RiskLevel.CRITICAL }) {
            baseConfidence -= 15.0
        }

        return baseConfidence.toInt().coerceIn(5, 100)
    }
}
