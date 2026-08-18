package com.smartlens.domain.models

data class AnalysisEvidence(
    val id: String,
    val type: EvidenceType,
    val content: String,
    val source: String,
    val confidence: Int,
    val verificationState: VerificationStatus
)

enum class EvidenceType {
    TEXT_EXTRACT,
    URL_ANALYSIS,
    IMAGE_FEATURE,
    DOCUMENT_METADATA,
    OCR_RESULT,
    USER_CONTEXT
}
