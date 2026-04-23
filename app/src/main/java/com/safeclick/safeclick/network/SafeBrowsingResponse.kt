package com.safeclick.safeclick.network

data class SafeBrowsingResponse(
    val matches: List<ThreatMatch>?
)

data class ThreatMatch(
    val threatType: String
)