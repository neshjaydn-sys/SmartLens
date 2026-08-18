package com.smartlens.data.mapper

import com.smartlens.data.remote.dto.ScanResponseDto
import com.smartlens.domain.models.RiskLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class ScanMapperTest {

    @Test
    fun `toDomain maps risk score to SAFE correctly`() {
        val dto = createDto(riskScore = 10)
        val result = dto.toDomain("content", "message")
        assertEquals(RiskLevel.SAFE, result.riskLevel)
        assertEquals(10, result.riskScore)
    }

    @Test
    fun `toDomain maps risk score to WARNING correctly`() {
        val dto = createDto(riskScore = 30)
        val result = dto.toDomain("content", "message")
        assertEquals(RiskLevel.WARNING, result.riskLevel)
        assertEquals(30, result.riskScore)
    }

    @Test
    fun `toDomain maps risk score to HIGH_RISK correctly`() {
        val dto = createDto(riskScore = 60)
        val result = dto.toDomain("content", "message")
        assertEquals(RiskLevel.HIGH_RISK, result.riskLevel)
        assertEquals(60, result.riskScore)
    }

    @Test
    fun `toDomain maps risk score to CRITICAL correctly`() {
        val dto = createDto(riskScore = 85)
        val result = dto.toDomain("content", "message")
        assertEquals(RiskLevel.CRITICAL, result.riskLevel)
        assertEquals(85, result.riskScore)
    }

    @Test
    fun `toDomain normalizes out of bounds scores`() {
        val highDto = createDto(riskScore = 150)
        val lowDto = createDto(riskScore = -20)
        
        assertEquals(100, highDto.toDomain("content", "message").riskScore)
        assertEquals(0, lowDto.toDomain("content", "message").riskScore)
    }

    private fun createDto(riskScore: Int) = ScanResponseDto(
        riskScore = riskScore,
        riskLevel = "IGNORED", // Mapper should derive level from score
        confidence = 80,
        threatCategory = "FINANCIAL",
        warningSigns = null,
        evidence = null,
        uncertainties = null,
        verificationStatus = "VERIFIED",
        aiExplanation = "Test Explanation",
        recommendedAction = "Test Action",
        context = null,
        engineVersion = "1.0.0",
        modelVersion = "test-model"
    )
}
