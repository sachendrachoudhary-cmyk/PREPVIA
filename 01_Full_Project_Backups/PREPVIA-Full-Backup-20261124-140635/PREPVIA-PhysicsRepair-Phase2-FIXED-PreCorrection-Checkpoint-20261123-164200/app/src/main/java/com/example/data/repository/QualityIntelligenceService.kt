package com.example.data.repository

import com.example.data.model.ContentClaimEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.ContentVersionEntity
import com.example.data.model.DualQualityScore
import com.example.data.model.HumanAuditEntity
import com.example.data.model.QualityAuditQueueItemEntity
import com.example.data.model.QualitySignalEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.SourceEvidenceEntity
import java.util.UUID

object QualityIntelligenceService {

    // Keywords that trigger High-Risk classification
    private val HIGH_RISK_PATTERNS = listOf(
        Regex("""\b\d+(\.\d+)?\s*%"""), // Percentages (e.g. 52%, 40%)
        Regex("""\b\d{4}\b"""), // Dates/Years (e.g. 1972, 1969)
        Regex("""\b\d+\.?\d*\s*(nm|Å|um|µm|mm|cm|bp|kb|ATP|NADPH|pH|°C|Da|kDa|S)\b""", RegexOption.IGNORE_CASE), // Exact quantities & units
        Regex("""\b(ratio|stoichiometry|palindrom|codons?|chromosome|diploid|haploid|meiosis|mitosis)\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(Singer|Nicolson|Whittaker|Diener|Mitchell|Watson|Crick|Mendel|Morgan|Avery|Griffith|Meselson|Stahl)\b""", RegexOption.IGNORE_CASE), // Named researchers
        Regex("""\b(exception|excluded|exclusive|never|always|strictly|only|all except)\b""", RegexOption.IGNORE_CASE) // Exception traps
    )

    /**
     * Module 17: Automatic High-Risk Claim Detection
     */
    fun isHighRiskClaim(claimText: String): Boolean {
        return HIGH_RISK_PATTERNS.any { pattern -> pattern.containsMatchIn(claimText) }
    }

    /**
     * Module 8: Dual Quality Score Calculator
     * QualityConfidence = AI Score × 40% + Human Audit × 60%
     */
    fun calculateDualScore(aiScore: Double, humanAudit: HumanAuditEntity?): DualQualityScore {
        return DualQualityScore.calculate(aiScore, humanAudit)
    }

    /**
     * Module 7: Human Audit Score Calculation across 8 Weighted Dimensions
     */
    fun calculateHumanAuditScore(
        scientificCorrectness: Double, // max 25
        sourceAccuracy: Double,         // max 20
        neetRelevance: Double,          // max 15
        clarity: Double,                // max 15
        pedagogy: Double,               // max 10
        questionCorrectness: Double,    // max 5
        visualCorrectness: Double,      // max 5
        priorityClassification: Double  // max 5
    ): Double {
        val total = scientificCorrectness.coerceIn(0.0, 25.0) +
                sourceAccuracy.coerceIn(0.0, 20.0) +
                neetRelevance.coerceIn(0.0, 15.0) +
                clarity.coerceIn(0.0, 15.0) +
                pedagogy.coerceIn(0.0, 10.0) +
                questionCorrectness.coerceIn(0.0, 5.0) +
                visualCorrectness.coerceIn(0.0, 5.0) +
                priorityClassification.coerceIn(0.0, 5.0)
        return String.format("%.1f", total).toDouble()
    }

    /**
     * Module 14: Confusion Index Calculation (0.0 to 100.0)
     */
    fun calculateConfusionIndex(
        totalMistakesCount: Int,
        negativeFeedbackCount: Int,
        positiveFeedbackCount: Int,
        avgDiagnosticScorePct: Double?
    ): Double {
        var index = 0.0
        // Mistakes factor
        index += (totalMistakesCount * 3.0).coerceAtMost(40.0)
        // Feedback sentiment factor
        val totalFeedback = negativeFeedbackCount + positiveFeedbackCount
        if (totalFeedback > 0) {
            val negativeRatio = negativeFeedbackCount.toDouble() / totalFeedback
            index += (negativeRatio * 40.0)
        }
        // Diagnostic weakness factor
        if (avgDiagnosticScorePct != null && avgDiagnosticScorePct < 60.0) {
            index += ((60.0 - avgDiagnosticScorePct) * 0.5).coerceAtMost(20.0)
        }
        return String.format("%.1f", index.coerceIn(0.0, 100.0)).toDouble()
    }

    /**
     * Module 25: Content Trust Score (0.0 to 100.0)
     */
    fun calculateContentTrustScore(
        hasSourceEvidence: Boolean,
        hasHumanAudit: Boolean,
        aiScore: Double,
        confusionIndex: Double,
        unsupportedClaimsCount: Int
    ): Double {
        var trust = 0.0
        // Source Evidence factor (30 pts)
        if (hasSourceEvidence) trust += 30.0
        // Human Verification factor (30 pts)
        if (hasHumanAudit) trust += 30.0 else trust += 10.0
        // AI score component (20 pts)
        trust += (aiScore / 100.0) * 20.0
        // Deductions for confusion index (up to 10 pts deduction)
        trust -= (confusionIndex * 0.1).coerceAtMost(10.0)
        // Deductions for unsupported claims (10 pts per unsupported claim)
        trust -= (unsupportedClaimsCount * 10.0)

        return String.format("%.1f", trust.coerceIn(0.0, 100.0)).toDouble()
    }

    /**
     * Module 29: Content Health Classification
     */
    fun classifyContentHealth(
        trustScore: Double,
        confusionIndex: Double,
        hasContradictions: Boolean
    ): String {
        if (hasContradictions) return "CRITICAL"
        if (confusionIndex >= 40.0 || trustScore < 70.0) return "REVIEW"
        if (confusionIndex >= 25.0 || trustScore < 85.0) return "WATCH"
        return "HEALTHY"
    }

    /**
     * Module 10: PYQ Verification Validation
     */
    fun validatePyqDisplayStatus(
        isVerified: Boolean,
        hasSourceEvidence: Boolean,
        verificationStatus: String
    ): Boolean {
        // Critical Rule: Only questions with adequate source evidence can be labelled as VERIFIED PYQ
        return isVerified && hasSourceEvidence && (verificationStatus == "VERIFIED" || verificationStatus == "HUMAN_VERIFIED")
    }

    /**
     * Module 16: Hallucination Monitor (Claim vs Evidence text matching)
     */
    fun verifyClaimAgainstEvidence(
        claimText: String,
        evidence: SourceEvidenceEntity?
    ): String {
        if (evidence == null) return "UNSUPPORTED"
        if (evidence.evidenceStatus == "CONTRADICTED") return "CONTRADICTED"

        // Simple token matching between claim and verified evidence text
        val claimTokens = claimText.lowercase().split(Regex("\\W+")).filter { it.length > 3 }
        val evidenceTokens = evidence.evidenceText.lowercase().split(Regex("\\W+")).toSet()

        val matchingTokens = claimTokens.filter { evidenceTokens.contains(it) }
        val matchRatio = if (claimTokens.isNotEmpty()) matchingTokens.size.toDouble() / claimTokens.size else 0.0

        return when {
            matchRatio >= 0.40 -> "SUPPORTED"
            matchRatio >= 0.20 -> "PARTIALLY_SUPPORTED"
            else -> "REQUIRES_HUMAN_REVIEW"
        }
    }

    /**
     * Module 23: Deterministic Quality Audit Sampling
     */
    fun determineAuditSampleReason(
        hasContradiction: Boolean,
        hasUnsupportedClaim: Boolean,
        isP0Content: Boolean,
        isPyq: Boolean,
        isHighRisk: Boolean,
        confusionIndex: Double,
        randomSampleIndex: Int
    ): Pair<String, Int>? {
        return when {
            hasContradiction -> Pair("CONTRADICTED_CLAIM", 100)
            hasUnsupportedClaim -> Pair("UNSUPPORTED_CLAIM", 95)
            isHighRisk -> Pair("HIGH_RISK_CLAIM", 90)
            isP0Content -> Pair("P0_MUST_KNOW", 85)
            isPyq -> Pair("PYQ_VERIFICATION", 80)
            confusionIndex >= 30.0 -> Pair("HIGH_CONFUSION", 75)
            randomSampleIndex % 5 == 0 -> Pair("RANDOM_SAMPLE", 60) // 20% random sample
            else -> null
        }
    }
}
