package com.example.data.remote.gateway

import com.example.data.remote.GeneratedConceptPackage
import com.example.data.remote.GroundedTutorResponse
import com.example.data.remote.SearchGroundingResult

/**
 * Phase 6A.5: Production AI Teacher Gateway Abstraction.
 *
 * Decouples the Android client application from direct AI provider APIs and credentials.
 *
 * Target Production Security Architecture:
 * Android Client (AI Teacher)
 *       ↓
 *  AiTeacherGateway (Interface)
 *       ↓
 *  Secure AI Gateway / Backend Service (Holds server-side Gemini credential, rate limits, quota)
 *       ↓
 *  Gemini API (generativelanguage.googleapis.com)
 *
 * The Android client does NOT own, store, or transmit the production Gemini API key.
 */
interface AiTeacherGateway {

    /**
     * Generates a structured learning package for a concept via the secure gateway.
     */
    suspend fun generateConceptPackage(request: AiTeacherPackageRequest): GeneratedConceptPackage

    /**
     * Searches syllabus grounding notes via the secure gateway.
     */
    suspend fun searchGroundingNotes(request: AiTeacherSearchRequest): SearchGroundingResult

    /**
     * Interacts with the grounded AI Tutor via the secure gateway.
     */
    suspend fun tutorChat(request: AiTeacherTutorRequest): GroundedTutorResponse

    /**
     * Safe deterministic offline fallback package generator.
     * Guaranteed never to hallucinate or fabricate educational content or questions.
     */
    fun createOfflinePackage(
        conceptName: String,
        chapterName: String,
        subjectName: String = "",
        sourceNotes: String = ""
    ): GeneratedConceptPackage

    // Ergonomic convenience overloads ensuring complete caller compatibility
    suspend fun generateConceptPackage(
        conceptName: String,
        chapterName: String,
        subjectName: String,
        sourceNotes: String = "",
        useHighThinking: Boolean = true
    ): GeneratedConceptPackage = generateConceptPackage(
        AiTeacherPackageRequest(
            conceptName = conceptName,
            chapterName = chapterName,
            subjectName = subjectName,
            sourceNotes = sourceNotes,
            thinkingLevel = if (useHighThinking) "HIGH" else "NORMAL"
        )
    )

    suspend fun searchGroundingNotes(
        conceptName: String,
        subjectName: String
    ): SearchGroundingResult = searchGroundingNotes(
        AiTeacherSearchRequest(
            conceptName = conceptName,
            subjectName = subjectName
        )
    )

    suspend fun tutorChat(
        conceptName: String,
        approvedContent: String,
        userQuery: String,
        chatHistory: List<Pair<String, String>> = emptyList()
    ): GroundedTutorResponse = tutorChat(
        AiTeacherTutorRequest(
            conceptName = conceptName,
            approvedContent = approvedContent,
            userQuery = userQuery,
            chatHistory = chatHistory
        )
    )
}
