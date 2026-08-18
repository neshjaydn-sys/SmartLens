package com.smartlens.domain.intelligence

import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.RiskSignalType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskEngineTest {

    private val engine = RiskEngine()

    @Test
    fun `calculateRiskScore returns SAFE for empty signals`() {
        val (score, level) = engine.calculateRiskScore(emptyList())
        assertEquals(0, score)
        assertEquals(RiskLevel.SAFE, level)
    }

    @Test
    fun `calculateRiskScore gives higher weight to deterministic signals`() {
        val deterministicSignal = RiskSignal(
            type = RiskSignalType.PAYMENT_REQUEST,
            severity = RiskLevel.HIGH_RISK,
            description = "Test",
            isDeterministic = true,
            confidence = 100
        )
        
        val aiSignal = RiskSignal(
            type = RiskSignalType.PAYMENT_REQUEST,
            severity = RiskLevel.HIGH_RISK,
            description = "Test",
            isDeterministic = false,
            confidence = 100
        )

        val (detScore, _) = engine.calculateRiskScore(listOf(deterministicSignal))
        val (aiScore, _) = engine.calculateRiskScore(listOf(aiSignal))

        assertTrue("Deterministic score ($detScore) should be higher than AI score ($aiScore)", detScore > aiScore)
    }

    @Test
    fun `calculateRiskScore caps at 100`() {
        val criticalSignal = RiskSignal(
            type = RiskSignalType.THREAT,
            severity = RiskLevel.CRITICAL,
            description = "Test",
            isDeterministic = true,
            confidence = 100
        )
        
        // Multiple critical signals should cap at 100
        val (score, _) = engine.calculateRiskScore(listOf(criticalSignal, criticalSignal, criticalSignal))
        assertEquals(100, score)
    }
}
