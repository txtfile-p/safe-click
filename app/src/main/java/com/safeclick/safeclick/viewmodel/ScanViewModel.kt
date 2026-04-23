package com.safeclick.safeclick.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.safeclick.safeclick.NotificationHelper
import com.safeclick.safeclick.model.ScanResult
import com.safeclick.safeclick.network.Client
import com.safeclick.safeclick.network.RetrofitInstance
import com.safeclick.safeclick.network.SafeBrowsingRequest
import com.safeclick.safeclick.network.ThreatEntry
import com.safeclick.safeclick.network.ThreatInfo
import com.safeclick.safeclick.security.RiskAnalyzer
import kotlinx.coroutines.launch

class ScanViewModel : ViewModel() {

    var scanResult = androidx.compose.runtime.mutableStateOf<ScanResult?>(null)
    var isLoading = androidx.compose.runtime.mutableStateOf(false)
    var error = androidx.compose.runtime.mutableStateOf("")
    val history = androidx.compose.runtime.mutableStateListOf<ScanResult>()

    private val db = FirebaseFirestore.getInstance()

    fun scan(url: String, context: Context) {

        if (url.isBlank()) {
            error.value = "URL cannot be empty"
            return
        }

        viewModelScope.launch {

            try {
                isLoading.value = true
                error.value = ""

                val request = SafeBrowsingRequest(
                    client = Client("SafeClick", "1.0"),
                    threatInfo = ThreatInfo(
                        threatTypes = listOf(
                            "MALWARE",
                            "SOCIAL_ENGINEERING",
                            "UNWANTED_SOFTWARE"
                        ),
                        platformTypes = listOf("ANY_PLATFORM"),
                        threatEntryTypes = listOf("URL"),
                        threatEntries = listOf(ThreatEntry(url))
                    )
                )

                val response = RetrofitInstance.api.checkUrl(
                    "YOUR_API_KEY",
                    request
                )

                val isDangerous = response.matches != null

                val result = if (isDangerous) {
                    ScanResult(
                        url = url,
                        status = "DANGEROUS",
                        riskLevel = "HIGH",
                        score = 90,
                        reasons = listOf("Detected by Google Safe Browsing"),
                        timestamp = System.currentTimeMillis()
                    )
                } else {
                    RiskAnalyzer.analyze(url)
                }

                scanResult.value = result
                history.add(0, result)
                saveToFirestore(result)

                if (result.status == "DANGEROUS") {
                    NotificationHelper.showNotification(
                        context,
                        "Dangerous Link Detected",
                        result.url
                    )
                }

            } catch (e: Exception) {
                error.value = e.message ?: "API Error"
            } finally {
                isLoading.value = false
            }
        }
    }

    private fun saveToFirestore(result: ScanResult) {

        val data = hashMapOf(
            "url" to result.url,
            "status" to result.status,
            "score" to result.score,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("scans").add(data)
    }

    fun clearHistory() {
        history.clear()
    }
}