package com.smartlens.domain.intelligence

import com.smartlens.domain.models.AnalysisEvidence
import com.smartlens.domain.models.Recommendation
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.ScanResult
import com.smartlens.domain.models.VerificationStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealIntelligenceEngine @Inject constructor(
    private val signalDetector: SignalDetector,
    private val riskEngine: RiskEngine,
    private val confidenceEngine: ConfidenceEngine,
    private val recommendationEngine: RecommendationEngine,
    private val verificationEngine: VerificationEngine,
    private val consistencyEngine: ConsistencyEngine
) {

    fun processAnalysis(
        content: String,
        contentType: String,
        aiSignals: List<RiskSignal>,
        aiEvidence: List<AnalysisEvidence>,
        aiUncertainties: List<String>
    ): ScanResult {
        // 1. Detect Deterministic Local Signals
        val localSignals = signalDetector.detectSignals(content)
        
        // 2. Combine with AI Signals
        val allSignals = (localSignals + aiSignals).distinctBy { it.type }
        
        // 3. Consistency Check
        val inconsistencies = consistencyEngine.checkConsistency(allSignals)
        val allUncertainties = (aiUncertainties + inconsistencies).distinct()
        
        // 4. Calculate Risk Deterministically
        val (riskScore, riskLevel) = riskEngine.calculateRiskScore(allSignals)
        
        // 5. Calculate Confidence
        val confidence = confidenceEngine.calculateConfidence(aiEvidence, allSignals)
        
        // 6. Determine Verification Status
        val verificationStatus = verificationEngine.determineStatus(confidence, riskLevel, aiEvidence)

        // 7. Generate Recommendations
        val recommendations = recommendationEngine.generateRecommendations(riskLevel, allSignals)

        val explanation = when {
            inconsistencies.isNotEmpty() -> "Analysis complete with detected inconsistencies. " + inconsistencies.joinToString(" ")
            riskLevel == RiskLevel.SAFE -> "Content appears safe based on current detection rules."
            else -> "Potential threats identified. Risk score is derived from ${allSignals.size} signals and ${aiEvidence.size} points of evidence."
        }

        return ScanResult(
            content = content,
            contentType = contentType,
            riskScore = riskScore,
            riskLevel = riskLevel,
            confidence = confidence,
            threatCategory = com.smartlens.domain.models.ThreatCategory.UNKNOWN, // AI usually provides this
            signals = allSignals,
            structuredEvidence = aiEvidence,
            recommendations = recommendations,
            uncertainties = allUncertainties,
            verificationStatus = verificationStatus,
            aiExplanation = explanation,
            recommendedAction = recommendations.firstOrNull()?.action ?: "Use caution."
        )
    }
}
