package com.smartlens.domain.intelligence

import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.RiskSignalType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsistencyEngine @Inject constructor() {

    /**
     * Identifies contradictions between signals.
     * Returns a list of descriptions for any detected inconsistencies.
     */
    fun checkConsistency(signals: List<RiskSignal>): List<String> {
        val inconsistencies = mutableListOf<String>()

        val deterministicSignals = signals.filter { it.isDeterministic }
        val aiSignals = signals.filter { !it.isDeterministic }

        // Check 1: AI says it's safe but deterministic engine found critical signals
        val hasCriticalDeterministic = deterministicSignals.any { it.severity.name == "CRITICAL" || it.severity.name == "HIGH_RISK" }
        val aiClaimsSafe = aiSignals.isEmpty() || aiSignals.all { it.severity.name == "SAFE" }

        if (hasCriticalDeterministic && aiClaimsSafe) {
            inconsistencies.add("AI analysis failed to identify high-risk deterministic signals.")
        }

        // Check 2: Specific signal type contradictions
        val paymentDetected = deterministicSignals.any { it.type == RiskSignalType.PAYMENT_REQUEST }
        val aiDeniesPayment = aiSignals.any { it.type == RiskSignalType.FINANCIAL_REQUEST && it.severity.name == "SAFE" }

        if (paymentDetected && aiDeniesPayment) {
            inconsistencies.add("Conflict detected: Payment request identified by engine but discounted by AI.")
        }

        return inconsistencies
    }
}
