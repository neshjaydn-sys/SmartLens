package com.smartlens.data.mapper

import com.smartlens.data.local.entities.ScanEntity
import com.smartlens.data.remote.dto.ScanResponseDto
import com.smartlens.domain.models.*
import java.util.Date

/**
 * Maps a [ScanResponseDto] from the AI backend to a domain [ScanResult].
 * Includes normalization, structured model conversion, and consistency checks.
 */
fun ScanResponseDto.toDomain(content: String, contentType: String): ScanResult {
    val normalizedScore = riskScore.coerceIn(0, 100)
    val validatedConfidence = (confidence ?: 0).coerceIn(0, 100)
    
    val scanType = try {
        ScanType.valueOf(contentType.uppercase())
    } catch (e: Exception) {
        ScanType.TEXT
    }
    // Map AI lists to structured domain models
    val aiSignals = warningSigns?.map { 
        RiskSignal(
            type = RiskSignalType.UNKNOWN_SOURCE, // AI should ideally specify type
            severity = RiskLevel.WARNING,
            description = it,
            isDeterministic = false,
            confidence = validatedConfidence,
            source = "AI Analysis"
        )
    } ?: emptyList()

    val aiEvidence = evidence?.map { 
        AnalysisEvidence(
            id = "ai_${it.hashCode()}",
            type = EvidenceType.TEXT_EXTRACT,
            content = it,
            source = "AI Interpretation",
            confidence = validatedConfidence,
            verificationState = VerificationStatus.INFERRED
        )
    } ?: emptyList()

    val validatedLevel = when {
        normalizedScore >= 75 -> RiskLevel.CRITICAL
        normalizedScore >= 50 -> RiskLevel.HIGH_RISK
        normalizedScore >= 25 -> RiskLevel.WARNING
        else -> RiskLevel.SAFE
    }

    val rawStatus = try {
        VerificationStatus.valueOf(verificationStatus ?: "UNKNOWN")
    } catch (e: Exception) {
        VerificationStatus.UNKNOWN
    }

    return ScanResult(
        id = System.currentTimeMillis(),
        timestamp = Date(),
        content = content,
        contentType = scanType.name,
        riskScore = normalizedScore,
        riskLevel = validatedLevel,
        confidence = validatedConfidence,
        threatCategory = try {
            ThreatCategory.valueOf(threatCategory ?: "UNKNOWN")
        } catch (e: Exception) {
            ThreatCategory.UNKNOWN
        },
        signals = aiSignals,
        structuredEvidence = aiEvidence,
        uncertainties = uncertainties ?: emptyList(),
        verificationStatus = rawStatus,
        aiExplanation = aiExplanation ?: "No detailed explanation provided.",
        recommendedAction = recommendedAction ?: "Use caution.",
        context = context,
        engineVersion = engineVersion ?: "1.1.0",
        modelVersion = modelVersion
    )
}

fun ScanEntity.toDomain(): ScanResult {
    return ScanResult(
        id = id,
        timestamp = timestamp,
        content = content,
        contentType = contentType,
        riskScore = riskScore,
        riskLevel = riskLevel,
        confidence = confidence,
        threatCategory = try {
            ThreatCategory.valueOf(threatCategory)
        } catch (e: Exception) {
            ThreatCategory.UNKNOWN
        },
        signals = signals,
        structuredEvidence = structuredEvidence,
        recommendations = recommendations,
        uncertainties = uncertainties,
        verificationStatus = verificationStatus,
        aiExplanation = aiExplanation,
        recommendedAction = recommendedAction,
        context = context,
        engineVersion = engineVersion,
        modelVersion = modelVersion
    )
}

fun ScanResult.toEntity(): ScanEntity {
    return ScanEntity(
        id = id,
        timestamp = timestamp,
        content = content,
        contentType = contentType,
        riskScore = riskScore,
        riskLevel = riskLevel,
        confidence = confidence,
        threatCategory = threatCategory.name,
        signals = signals,
        structuredEvidence = structuredEvidence,
        recommendations = recommendations,
        uncertainties = uncertainties,
        verificationStatus = verificationStatus,
        aiExplanation = aiExplanation,
        recommendedAction = recommendedAction,
        context = context,
        engineVersion = engineVersion,
        modelVersion = modelVersion
    )
}
