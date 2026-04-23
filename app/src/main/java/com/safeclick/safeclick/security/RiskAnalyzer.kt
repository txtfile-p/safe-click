package com.safeclick.safeclick.security

import com.safeclick.safeclick.model.ScanResult
import java.net.URI

object RiskAnalyzer {

    fun analyze(url: String): ScanResult {

        var score = 0
        val reasons = mutableListOf<String>()

        val lowerUrl = url.lowercase()

        if (!lowerUrl.startsWith("http://") && !lowerUrl.startsWith("https://")) {
            return ScanResult(
                url = url,
                status = "INVALID",
                riskLevel = "HIGH",
                score = 100,
                reasons = listOf("Invalid URL format"),
                timestamp = System.currentTimeMillis()
            )
        }

        val domain = try {
            URI(url).host ?: ""
        } catch (e: Exception) {
            ""
        }

        val dangerousKeywords = listOf(
            "bank", "login", "verify", "update", "secure", "account", "free", "gift"
        )

        val suspiciousKeywords = listOf(
            "offer", "bonus", "click", "win"
        )

        for (keyword in dangerousKeywords) {
            if (lowerUrl.contains(keyword)) {
                score += 20
                reasons.add("Contains risky keyword: $keyword")
            }
        }

        for (keyword in suspiciousKeywords) {
            if (lowerUrl.contains(keyword)) {
                score += 10
                reasons.add("Contains suspicious keyword: $keyword")
            }
        }

        if (lowerUrl.startsWith("http://")) {
            score += 20
            reasons.add("Not using secure HTTPS")
        }

        if (domain.contains("bank") &&
            !domain.contains("sbi") &&
            !domain.contains("hdfc") &&
            !domain.contains("icici")
        ) {
            score += 30
            reasons.add("Possible fake banking domain")
        }

        if (lowerUrl.length > 50) {
            score += 10
            reasons.add("URL is too long")
        }

        val status: String
        val riskLevel: String

        if (score >= 60) {
            status = "DANGEROUS"
            riskLevel = "HIGH"
        } else if (score >= 30) {
            status = "SUSPICIOUS"
            riskLevel = "MEDIUM"
        } else {
            status = "SAFE"
            riskLevel = "LOW"
        }

        return ScanResult(
            url = url,
            status = status,
            riskLevel = riskLevel,
            score = score,
            reasons = reasons,
            timestamp = System.currentTimeMillis()
        )
    }
}