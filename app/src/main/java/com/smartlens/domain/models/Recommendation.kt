package com.smartlens.domain.models

data class Recommendation(
    val action: String,
    val priority: Int, // 1 (Highest) to 5
    val reason: String? = null
)
