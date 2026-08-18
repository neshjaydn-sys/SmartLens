package com.smartlens.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartlens.domain.models.AnalysisEvidence
import com.smartlens.domain.models.Recommendation
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.VerificationStatus
import java.util.Date

@Entity(tableName = "scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Date,
    val content: String,
    val contentType: String,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val confidence: Int,
    val threatCategory: String,
    val signals: List<RiskSignal>,
    val structuredEvidence: List<AnalysisEvidence>,
    val recommendations: List<Recommendation>,
    val uncertainties: List<String>,
    val verificationStatus: VerificationStatus,
    val aiExplanation: String,
    val recommendedAction: String,
    val context: String?,
    val engineVersion: String,
    val modelVersion: String?
)
