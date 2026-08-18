package com.smartlens.domain.intelligence

import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RiskEngine @Inject constructor() {

    fun calculateRiskScore(signals: List<RiskSignal>): Pair<Int, RiskLevel> {
        if (signals.isEmpty()) return 0 to RiskLevel.SAFE

        var weightedScore = 0.0
        
        signals.forEach { signal ->
            val baseWeight = when (signal.severity) {
                RiskLevel.SAFE -> 0.0
                RiskLevel.WARNING -> 20.0
                RiskLevel.HIGH_RISK -> 45.0
                RiskLevel.CRITICAL -> 75.0
            }
            
            // Deterministic signals have higher impact as they are grounded in facts
            val multiplier = if (signal.isDeterministic) 1.2 else 0.9
            
            // Confidence adjustment
            val confidenceFactor = signal.confidence / 100.0
            
            weightedScore += (baseWeight * multiplier * confidenceFactor)
        }

        val finalScore = weightedScore.toInt().coerceIn(0, 100)

        val level = when {
            finalScore >= 80 -> RiskLevel.CRITICAL
            finalScore >= 55 -> RiskLevel.HIGH_RISK
            finalScore >= 25 -> RiskLevel.WARNING
            else -> RiskLevel.SAFE
        }

        return finalScore to level
    }
}
