package com.smartlens.domain.models

data class RiskSignal(
    val type: RiskSignalType,
    val severity: RiskLevel,
    val description: String,
    val evidenceReference: String? = null,
    val isDeterministic: Boolean = false,
    val confidence: Int = 100, // 0-100
    val source: String = "Engine"
)

enum class RiskSignalType {
    PAYMENT_REQUEST,
    URGENCY,
    THREAT,
    CREDENTIAL_REQUEST,
    PERSONAL_INFORMATION_REQUEST,
    IMPERSONATION,
    SUSPICIOUS_URL,
    UNREALISTIC_PROMISE,
    SECRECY_PRESSURE,
    IDENTITY_MISMATCH,
    FINANCIAL_REQUEST,
    INCONSISTENT_INFORMATION,
    UNKNOWN_SOURCE
}
