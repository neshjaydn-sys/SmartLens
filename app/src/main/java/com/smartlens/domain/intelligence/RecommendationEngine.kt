package com.smartlens.domain.intelligence

import com.smartlens.domain.models.Recommendation
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.RiskSignalType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecommendationEngine @Inject constructor() {

    fun generateRecommendations(riskLevel: RiskLevel, signals: List<RiskSignal>): List<Recommendation> {
        val recommendations = mutableListOf<Recommendation>()

        if (riskLevel == RiskLevel.SAFE) {
            recommendations.add(Recommendation("No immediate action required.", 5))
            return recommendations
        }

        signals.forEach { signal ->
            when (signal.type) {
                RiskSignalType.PAYMENT_REQUEST -> {
                    recommendations.add(Recommendation("Do not send any funds via crypto or wire transfer.", 1, "Financial risk detected."))
                }
                RiskSignalType.URGENCY -> {
                    recommendations.add(Recommendation("Ignore threats of account closure or legal action.", 2, "Artificial pressure used."))
                }
                RiskSignalType.SUSPICIOUS_URL -> {
                    recommendations.add(Recommendation("Do not click the provided link. Visit the official site manually.", 1))
                }
                else -> {}
            }
        }

        if (recommendations.isEmpty()) {
            recommendations.add(Recommendation("Exercise caution before sharing personal information.", 3))
        }

        return recommendations.sortedBy { it.priority }
    }
}
