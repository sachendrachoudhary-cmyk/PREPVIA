package com.example.data.remote.gateway

import com.example.data.remote.GeneratedConceptPackage
import com.example.data.remote.GroundedTutorResponse
import com.example.data.remote.SearchGroundingResult

/**
 * Phase 6A.5: Development & Offline-Safe Gateway Provider.
 *
 * Implements deterministic educational grounding without external network calls.
 * Guaranteed never to hallucinate or fabricate questions, options, or unverified claims.
 */
class DevelopmentSafeGateway : AiTeacherGateway {

    override suspend fun generateConceptPackage(request: AiTeacherPackageRequest): GeneratedConceptPackage {
        return createOfflinePackage(
            conceptName = request.conceptName,
            chapterName = request.chapterName,
            subjectName = request.subjectName,
            sourceNotes = request.sourceNotes
        )
    }

    override suspend fun searchGroundingNotes(request: AiTeacherSearchRequest): SearchGroundingResult {
        return SearchGroundingResult(
            enrichedNotes = "Offline mode: Live search grounding unavailable without network connectivity.",
            sources = listOf("Local Offline Store"),
            tokensUsed = 0,
            costUsd = 0.0
        )
    }

    override suspend fun tutorChat(request: AiTeacherTutorRequest): GroundedTutorResponse {
        val approved = request.approvedContent.trim()
        val reply = if (approved.isNotBlank()) {
            "Based on verified curriculum materials for '${request.conceptName}':\n\n$approved"
        } else {
            AiTeacherGatewayConfig.OFFLINE_REFUSAL_MESSAGE
        }

        return GroundedTutorResponse(
            replyText = reply,
            tokensUsed = 0,
            modelUsed = "Deterministic Offline Grounding",
            costUsd = 0.0
        )
    }

    override fun createOfflinePackage(
        conceptName: String,
        chapterName: String,
        subjectName: String,
        sourceNotes: String
    ): GeneratedConceptPackage {
        if (sourceNotes.isNotBlank()) {
            return GeneratedConceptPackage(
                explanationSimple = "Verified Curriculum Content for $conceptName:\n$sourceNotes",
                explanationStandard = sourceNotes,
                explanationAdvanced = "Verified curriculum notes for $conceptName in $chapterName:\n$sourceNotes",
                analogy = "",
                examples = emptyList(),
                keyPoints = listOf("Grounded directly in verified curriculum notes for $conceptName."),
                commonMistakes = emptyList(),
                misconceptions = emptyList(),
                visualSpecJson = "{}",
                questions = emptyList(),
                tokensIn = 0,
                tokensOut = 0,
                costUsd = 0.0,
                modelUsed = "Verified Local Curriculum (offline-safe-engine)",
                isOfflineRefusal = true
            )
        }

        return GeneratedConceptPackage(
            explanationSimple = AiTeacherGatewayConfig.OFFLINE_REFUSAL_MESSAGE,
            explanationStandard = "Offline content unavailable for $conceptName. Please reconnect or open an available verified curriculum topic.",
            explanationAdvanced = "Offline content unavailable for $conceptName. No verified offline materials are stored for this concept.",
            analogy = "",
            examples = emptyList(),
            keyPoints = emptyList(),
            commonMistakes = emptyList(),
            misconceptions = emptyList(),
            visualSpecJson = "{}",
            questions = emptyList(),
            tokensIn = 0,
            tokensOut = 0,
            costUsd = 0.0,
            modelUsed = "Safe Deterministic Offline Refusal (offline-safe-engine)",
            isOfflineRefusal = true
        )
    }
}
