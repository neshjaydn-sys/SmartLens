package com.smartlens.domain.intelligence

import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.RiskSignalType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsistencyEngineTest {

    private val engine = ConsistencyEngine()

    @Test
    fun `checkConsistency identifies AI-Safe vs Deterministic-Critical conflict`() {
        val deterministicCritical = RiskSignal(
            type = RiskSignalType.SUSPICIOUS_URL,
            severity = RiskLevel.CRITICAL,
            description = "Known phishing URL",
            isDeterministic = true
        )
        
        // AI signals is empty (effectively safe claim)
        val signals = listOf(deterministicCritical)
        
        val inconsistencies = engine.checkConsistency(signals)
        
        assertTrue(inconsistencies.any { it.contains("AI analysis failed to identify high-risk deterministic signals") })
    }

    @Test
    fun `checkConsistency identifies payment request contradictions`() {
        val deterministicPayment = RiskSignal(
            type = RiskSignalType.PAYMENT_REQUEST,
            severity = RiskLevel.HIGH_RISK,
            description = "Payment requested",
            isDeterministic = true
        )
        
        val aiSafeFinancial = RiskSignal(
            type = RiskSignalType.FINANCIAL_REQUEST,
            severity = RiskLevel.SAFE,
            description = "No financial risk",
            isDeterministic = false
        )
        
        val signals = listOf(deterministicPayment, aiSafeFinancial)
        
        val inconsistencies = engine.checkConsistency(signals)
        
        assertTrue(inconsistencies.any { it.contains("Conflict detected: Payment request identified by engine but discounted by AI") })
    }

    @Test
    fun `checkConsistency returns empty for consistent signals`() {
        val detCritical = RiskSignal(
            type = RiskSignalType.THREAT,
            severity = RiskLevel.CRITICAL,
            description = "Threat detected",
            isDeterministic = true
        )
        
        val aiCritical = RiskSignal(
            type = RiskSignalType.THREAT,
            severity = RiskLevel.CRITICAL,
            description = "AI confirmed threat",
            isDeterministic = false
        )
        
        val signals = listOf(detCritical, aiCritical)
        val inconsistencies = engine.checkConsistency(signals)
        
        assertEquals(0, inconsistencies.size)
    }
}
