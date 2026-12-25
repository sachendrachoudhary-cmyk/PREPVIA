package com.example.data.remote.gateway

import java.util.UUID

/**
 * Phase 6A.5: Standard API contracts between Android AI Teacher and the Secure AI Gateway.
 *
 * Transmits only necessary pedagogical context and metadata.
 * Never transmits or requests server secrets or credentials.
 */

data class AiTeacherPackageRequest(
    val requestId: String = UUID.randomUUID().toString(),
    val conceptName: String,
    val chapterName: String,
    val subjectName: String,
    val sourceNotes: String = "",
    val thinkingLevel: String = "HIGH", // "HIGH" indicates deep pedagogical reasoning
    val appVersion: String = "1.0",
    val authBearerToken: String? = null // Extension point for future authentication
)

data class AiTeacherTutorRequest(
    val requestId: String = UUID.randomUUID().toString(),
    val conceptName: String,
    val approvedContent: String,
    val userQuery: String,
    val chatHistory: List<Pair<String, String>> = emptyList(),
    val appVersion: String = "1.0",
    val authBearerToken: String? = null // Extension point for future authentication
)

data class AiTeacherSearchRequest(
    val requestId: String = UUID.randomUUID().toString(),
    val conceptName: String,
    val subjectName: String,
    val appVersion: String = "1.0",
    val authBearerToken: String? = null // Extension point for future authentication
)

enum class GatewayStatus {
    SUCCESS,
    OFFLINE_REFUSAL,
    RATE_LIMITED,
    QUOTA_EXCEEDED,
    ERROR
}

enum class GatewayErrorCategory {
    NONE,
    OFFLINE,
    TIMEOUT,
    NETWORK_FAILURE,
    RATE_LIMIT_EXCEEDED,
    QUOTA_EXHAUSTED,
    UNAUTHORIZED,
    MALFORMED_RESPONSE,
    SERVER_FAULT
}

data class GatewayExecutionMetadata(
    val requestId: String,
    val status: GatewayStatus,
    val errorCategory: GatewayErrorCategory = GatewayErrorCategory.NONE,
    val modelAssignedByServer: String = "",
    val executionLatencyMs: Long = 0L,
    val tokensReportedByServer: Int = 0,
    val serverCostReportedUsd: Double = 0.0
)
