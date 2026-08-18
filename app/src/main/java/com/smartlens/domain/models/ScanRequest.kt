package com.smartlens.domain.models

data class ScanRequest(
    val type: ScanType,
    val rawContent: String,
    val source: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val metadata: Map<String, String> = emptyMap()
)
