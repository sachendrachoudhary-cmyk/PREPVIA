package com.example.data.remote

import com.example.data.remote.gateway.AiTeacherGateway
import com.example.data.remote.gateway.AiTeacherGatewayConfig
import com.example.data.remote.gateway.AiTeacherPackageRequest
import com.example.data.remote.gateway.AiTeacherSearchRequest
import com.example.data.remote.gateway.AiTeacherTutorRequest
import com.example.data.remote.gateway.ProductionAiTeacherGateway

data class GeneratedConceptPackage(
    val explanationSimple: String,
    val explanationStandard: String,
    val explanationAdvanced: String,
    val analogy: String,
    val examples: List<String>,
    val keyPoints: List<String>,
    val commonMistakes: List<String>,
    val misconceptions: List<String>,
    val visualSpecJson: String,
    val questions: List<GeneratedQuestionItem>,
    val tokensIn: Int,
    val tokensOut: Int,
    val costUsd: Double,
    val modelUsed: String,
    val isOfflineRefusal: Boolean = false
)

data class GeneratedQuestionItem(
    val prompt: String,
    val difficulty: String,
    val explanation: String,
    val options: List<GeneratedOptionItem>
)

data class GeneratedOptionItem(
    val label: String, // A, B, C, D
    val text: String,
    val isCorrect: Boolean
)

data class GroundedTutorResponse(
    val replyText: String,
    val tokensUsed: Int,
    val modelUsed: String,
    val costUsd: Double
)

data class SearchGroundingResult(
    val enrichedNotes: String,
    val sources: List<String>,
    val tokensUsed: Int,
    val costUsd: Double
)

/**
 * Phase 6A.5 Production AI Architecture:
 *
 * GeminiClient acts as an AiTeacherGateway client facade.
 * In accordance with production security mandates:
 * 1. The client does NOT contain, store, or read a production Gemini API key (no BuildConfig.GEMINI_API_KEY).
 * 2. The client does NOT directly connect to generativelanguage.googleapis.com.
 * 3. All requests are routed through the secure AiTeacherGateway boundary.
 * 4. The server-side gateway owns provider credentials, rate limiting, and model selection.
 * 5. Offline and ungrounded queries deterministically refuse to fabricate educational content.
 */
class GeminiClient(
    private val gateway: AiTeacherGateway = ProductionAiTeacherGateway()
) : AiTeacherGateway {

    companion object {
        const val OFFLINE_REFUSAL_MESSAGE = AiTeacherGatewayConfig.OFFLINE_REFUSAL_MESSAGE
    }

    override suspend fun generateConceptPackage(request: AiTeacherPackageRequest): GeneratedConceptPackage {
        return gateway.generateConceptPackage(request)
    }

    override suspend fun generateConceptPackage(
        conceptName: String,
        chapterName: String,
        subjectName: String,
        sourceNotes: String,
        useHighThinking: Boolean
    ): GeneratedConceptPackage {
        return gateway.generateConceptPackage(
            AiTeacherPackageRequest(
                conceptName = conceptName,
                chapterName = chapterName,
                subjectName = subjectName,
                sourceNotes = sourceNotes,
                thinkingLevel = if (useHighThinking) "HIGH" else "NORMAL"
            )
        )
    }

    override suspend fun searchGroundingNotes(request: AiTeacherSearchRequest): SearchGroundingResult {
        return gateway.searchGroundingNotes(request)
    }

    override suspend fun searchGroundingNotes(
        conceptName: String,
        subjectName: String
    ): SearchGroundingResult {
        return gateway.searchGroundingNotes(
            AiTeacherSearchRequest(
                conceptName = conceptName,
                subjectName = subjectName
            )
        )
    }

    override suspend fun tutorChat(request: AiTeacherTutorRequest): GroundedTutorResponse {
        return gateway.tutorChat(request)
    }

    override suspend fun tutorChat(
        conceptName: String,
        approvedContent: String,
        userQuery: String,
        chatHistory: List<Pair<String, String>>
    ): GroundedTutorResponse {
        return gateway.tutorChat(
            AiTeacherTutorRequest(
                conceptName = conceptName,
                approvedContent = approvedContent,
                userQuery = userQuery,
                chatHistory = chatHistory
            )
        )
    }

    override fun createOfflinePackage(
        conceptName: String,
        chapterName: String,
        subjectName: String,
        sourceNotes: String
    ): GeneratedConceptPackage {
        return gateway.createOfflinePackage(conceptName, chapterName, subjectName, sourceNotes)
    }

    fun createOfflinePackage(
        conceptName: String,
        chapterName: String,
        subjectName: String = "",
        sourceNotes: String = "",
        model: String = "offline-safe-engine"
    ): GeneratedConceptPackage {
        return gateway.createOfflinePackage(conceptName, chapterName, subjectName, sourceNotes)
    }

    /**
     * Builds a subject-aware prompt enforcing strict domain rules and syllabus integrity.
     * Preserved for validation and domain prompt testing.
     */
    fun buildSubjectAwarePrompt(
        conceptName: String,
        chapterName: String,
        subjectName: String,
        sourceNotes: String = ""
    ): String {
        val subjectUpper = subjectName.trim().uppercase()
        val subjectSpecificRules = when {
            subjectUpper.contains("BIO") -> """
                SUBJECT-SPECIFIC GUIDELINES (BIOLOGY - NEET):
                - Use precise biological and medical terminology appropriate for NEET Biology (Botany & Zoology).
                - Stay strictly within the supplied authoritative source notes and local approved curriculum.
                - Do NOT introduce Chemistry or Physics concepts unless explicitly required by the supplied source material.
                - Include clinical or physiological context ONLY when directly supported by the source material and curriculum.
            """.trimIndent()

            subjectUpper.contains("CHEM") -> """
                SUBJECT-SPECIFIC GUIDELINES (CHEMISTRY - NEET):
                - Use precise chemical terminology, IUPAC nomenclature, periodic trends, reaction mechanisms, and oxidation states.
                - When explaining physical chemistry concepts, include relevant SI units and fundamental gas/thermodynamic relations.
                - When explaining inorganic or organic concepts, emphasize reaction conditions, reagents, and electronic configurations.
                - Ground every claim strictly in authoritative NCERT curriculum standards.
            """.trimIndent()

            subjectUpper.contains("PHYS") -> """
                SUBJECT-SPECIFIC GUIDELINES (PHYSICS - NEET):
                - Emphasize fundamental principles, mathematical relationships, standard SI units, and vector vs. scalar distinctions.
                - Distinguish clearly between experimental observation and mathematical derivations.
                - Highlight common sign convention errors and typical dimensional analysis traps.
                - Ground all explanations strictly in standard curriculum concepts without fabricating unverified equations.
            """.trimIndent()

            else -> """
                GENERAL SUBJECT GUIDELINES:
                - Present standard, scientifically verified curriculum principles strictly grounded in the approved notes.
                - Avoid speculation, unverified claims, or off-syllabus digressions.
            """.trimIndent()
        }

        return """
            You are the Prepvia AI Teacher for competitive examination preparation (NEET & JEE).
            Your mission is to generate a comprehensive, structured, and strictly syllabus-grounded educational package for:
            Concept: "$conceptName"
            Chapter: "$chapterName"
            Subject: "$subjectName"

            $subjectSpecificRules

            AUTHORITATIVE CURRICULUM SOURCE NOTES:
            ${if (sourceNotes.isNotBlank()) sourceNotes else "Standard NCERT / NMC Syllabus Core Curriculum for $conceptName in $chapterName ($subjectName)."}

            MANDATORY CONSTRAINTS:
            1. All explanations, examples, formulas, and questions must be strictly grounded in official syllabus standards.
            2. Do NOT hallucinate unverified theories, incorrect chemical reactions, or fake physical constants.
            3. In the questions section, produce exactly 2 distinct Multiple Choice Questions (MCQs) relevant to $conceptName.
            4. Each question MUST have exactly 4 options (labeled A, B, C, D) and EXACTLY ONE correct option.
            5. Return output STRICTLY as a valid JSON object matching this schema:
            {
              "explanationSimple": "Concise summary for quick conceptual grasp.",
              "explanationStandard": "A rigorous, complete explanation using exact subject terminology and mechanisms.",
              "explanationAdvanced": "In-depth advanced perspective appropriate for $subjectName without introducing ungrounded claims.",
              "analogy": "A memorable real-world analogy explaining the core mechanism or phenomenon.",
              "examples": ["Example 1 strictly relevant to $subjectName", "Example 2 with practical context"],
              "keyPoints": ["Crucial exam rule 1", "Key takeaway 2", "Important distinction 3"],
              "commonMistakes": ["Specific mistake students often make in $subjectName", "Conceptual error 2"],
              "misconceptions": ["Misconception 1 and the scientific reality", "Misconception 2 and why it is wrong"],
              "visualSpec": {
                "title": "Diagram of $conceptName",
                "steps": [
                  {"id": 1, "name": "Step / Component 1", "desc": "Detailed description"},
                  {"id": 2, "name": "Step / Component 2", "desc": "Detailed description"},
                  {"id": 3, "name": "Step / Component 3", "desc": "Detailed description"},
                  {"id": 4, "name": "Step / Component 4", "desc": "Detailed description"}
                ],
                "nodes": [
                  {"label": "Core Element 1", "type": "primary"},
                  {"label": "Mechanism / Relation 2", "type": "process"},
                  {"label": "Outcome / Product 3", "type": "product"}
                ]
              },
              "questions": [
                {
                  "prompt": "MCQ Question 1 testing conceptual depth in $conceptName",
                  "difficulty": "Medium",
                  "explanation": "Detailed rationale explaining why the correct answer is right and why others are wrong",
                  "options": [
                    {"label": "A", "text": "Option A text", "isCorrect": false},
                    {"label": "B", "text": "Option B text", "isCorrect": true},
                    {"label": "C", "text": "Option C text", "isCorrect": false},
                    {"label": "D", "text": "Option D text", "isCorrect": false}
                  ]
                },
                {
                  "prompt": "MCQ Question 2 testing application in $conceptName",
                  "difficulty": "Hard",
                  "explanation": "Step-by-step scientific justification",
                  "options": [
                    {"label": "A", "text": "Option A text", "isCorrect": true},
                    {"label": "B", "text": "Option B text", "isCorrect": false},
                    {"label": "C", "text": "Option C text", "isCorrect": false},
                    {"label": "D", "text": "Option D text", "isCorrect": false}
                  ]
                }
              ]
            }
        """.trimIndent()
    }
}
