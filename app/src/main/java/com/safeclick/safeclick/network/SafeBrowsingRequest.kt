package com.safeclick.safeclick.network

data class SafeBrowsingRequest(
    val client: Client,
    val threatInfo: ThreatInfo
)

data class Client(
    val clientId: String,
    val clientVersion: String
)

data class ThreatInfo(
    val threatTypes: List<String>,
    val platformTypes: List<String>,
    val threatEntryTypes: List<String>,
    val threatEntries: List<ThreatEntry>
)

data class ThreatEntry(
    val url: String
)