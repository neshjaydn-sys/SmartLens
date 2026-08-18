package com.smartlens.data.remote.dto

data class ScanRequestDto(
    val content: String,
    val contentType: String,
    val context: String? = null
)
