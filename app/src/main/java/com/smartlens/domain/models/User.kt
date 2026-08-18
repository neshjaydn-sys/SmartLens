package com.smartlens.domain.models

data class User(
    val id: String,
    val name: String,
    val email: String,
    val profilePictureUrl: String? = null,
    val securityStatus: SecurityStatus = SecurityStatus.PROTECTED
)

enum class SecurityStatus {
    PROTECTED,
    RISK_DETECTED,
    SCAN_REQUIRED
}
