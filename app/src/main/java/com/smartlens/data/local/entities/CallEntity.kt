package com.smartlens.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartlens.domain.models.RiskLevel
import java.util.Date

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val phoneNumber: String,
    val callerName: String?,
    val reputationScore: Int,
    val riskLevel: RiskLevel,
    val threatCategory: String,
    val isSpam: Boolean,
    val timestamp: Date,
    val evidence: List<String>
)
