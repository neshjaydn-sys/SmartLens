package com.smartlens.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ScanResponseDto(
    @SerializedName("risk_score")
    val riskScore: Int,
    @SerializedName("risk_level")
    val riskLevel: String,
    @SerializedName("confidence")
    val confidence: Int?,
    @SerializedName("threat_category")
    val threatCategory: String?,
    @SerializedName("warning_signs")
    val warningSigns: List<String>?,
    @SerializedName("evidence")
    val evidence: List<String>?,
    @SerializedName("uncertainties")
    val uncertainties: List<String>?,
    @SerializedName("verification_status")
    val verificationStatus: String?,
    @SerializedName("ai_explanation")
    val aiExplanation: String?,
    @SerializedName("recommended_action")
    val recommendedAction: String?,
    @SerializedName("context")
    val context: String?,
    @SerializedName("engine_version")
    val engineVersion: String?,
    @SerializedName("model_version")
    val modelVersion: String?
)
