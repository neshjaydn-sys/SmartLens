package com.smartlens.domain.intelligence

import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.models.RiskSignal
import com.smartlens.domain.models.RiskSignalType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SignalDetector @Inject constructor() {

    fun detectSignals(content: String): List<RiskSignal> {
        val signals = mutableListOf<RiskSignal>()

        // 1. Detect Payment Requests (Deterministic)
        if (containsPaymentPatterns(content)) {
            signals.add(
                RiskSignal(
                    type = RiskSignalType.PAYMENT_REQUEST,
                    severity = RiskLevel.HIGH_RISK,
                    description = "Request for immediate payment detected in content.",
                    isDeterministic = true,
                    confidence = 95,
                    source = "Deterministic Detector"
                )
            )
        }

        // 2. Detect Urgency (Deterministic)
        if (containsUrgencyPatterns(content)) {
            signals.add(
                RiskSignal(
                    type = RiskSignalType.URGENCY,
                    severity = RiskLevel.WARNING,
                    description = "Artificial urgency or pressure detected.",
                    isDeterministic = true,
                    confidence = 85,
                    source = "Deterministic Detector"
                )
            )
        }

        // 3. Detect Suspicious URLs
        if (containsSuspiciousUrls(content)) {
            signals.add(
                RiskSignal(
                    type = RiskSignalType.SUSPICIOUS_URL,
                    severity = RiskLevel.CRITICAL,
                    description = "Highly suspicious or spoofed URL detected.",
                    isDeterministic = true,
                    confidence = 90,
                    source = "Deterministic Detector"
                )
            )
        }
        
        // 4. Detect Financial Requests
        if (containsFinancialPatterns(content)) {
            signals.add(
                RiskSignal(
                    type = RiskSignalType.FINANCIAL_REQUEST,
                    severity = RiskLevel.WARNING,
                    description = "Financial-related request or mention detected.",
                    isDeterministic = true,
                    confidence = 80,
                    source = "Deterministic Detector"
                )
            )
        }

        return signals
    }

    private fun containsPaymentPatterns(content: String): Boolean {
        val patterns = listOf(
            "wire transfer", "gift card", "bitcoin", "crypto", 
            "send money", "payment required", "KSh", "MPESA", 
            "western union", "moneygram", "cashapp", "venmo"
        )
        return patterns.any { content.contains(it, ignoreCase = true) }
    }

    private fun containsUrgencyPatterns(content: String): Boolean {
        val patterns = listOf(
            "immediately", "urgent", "24 hours", "expires", 
            "last chance", "act now", "action required", "suspended",
            "blocked", "unauthorized access", "verification required"
        )
        return patterns.any { content.contains(it, ignoreCase = true) }
    }

    private fun containsSuspiciousUrls(content: String): Boolean {
        val suspiciousTlds = listOf(".xyz", ".top", ".info", ".click", ".pw", ".zip", ".review", ".country")
        val shorteners = listOf("bit.ly", "t.co", "tinyurl.com", "is.gd", "buff.ly")
        return (suspiciousTlds + shorteners).any { content.contains(it, ignoreCase = true) }
    }
    
    private fun containsFinancialPatterns(content: String): Boolean {
        val patterns = listOf("bank", "account", "transaction", "balance", "login", "password", "security", "tax", "refund", "invoice")
        return patterns.any { content.contains(it, ignoreCase = true) }
    }
}
