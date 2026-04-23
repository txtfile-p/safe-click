package com.safeclick.safeclick.model

data class ScanResult(
    val url: String,
    val status: String,
    val riskLevel: String,
    val score: Int,
    val reasons: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)