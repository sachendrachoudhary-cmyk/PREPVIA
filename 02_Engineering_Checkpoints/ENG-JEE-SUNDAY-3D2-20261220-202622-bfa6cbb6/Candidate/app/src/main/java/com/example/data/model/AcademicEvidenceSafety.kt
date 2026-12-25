package com.example.data.model

/** Conservative display projection until a trusted revision-bound review service exists. */
internal object AcademicEvidenceSafety {
    fun evidence(row: SourceEvidenceEntity) = row.copy(
        evidenceStatus = if (row.evidenceStatus in setOf("CONTRADICTED", "UNSUPPORTED")) row.evidenceStatus else "REQUIRES_REVIEW",
        verificationMethod = "Independent verification not established", verifiedBy = null, verifiedAt = null, confidence = 0.0)
    fun claim(row: ContentClaimEntity) = row.copy(
        verificationStatus = if (row.verificationStatus in setOf("CONTRADICTED", "UNSUPPORTED")) row.verificationStatus else "REQUIRES_HUMAN_REVIEW")
    fun health(row: ContentHealthEntity) = row.copy(healthStatus = if (row.healthStatus == "CRITICAL") "CRITICAL" else "REVIEW",
        sourceScore = 0.0, scienceScore = 0.0, pedagogyScore = 0.0, questionScore = 0.0,
        visualScore = 0.0, studentFeedbackScore = 0.0, stabilityScore = 0.0, trustScore = 0.0)
    fun audit(row: HumanAuditEntity) = row.copy(reviewerName = "Unverified reviewer record",
        decision = if (row.decision == "REJECT") "REJECT" else "PENDING", notes = "Historical or local review; identity and revision not established",
        scientificCorrectnessScore = 0.0, sourceAccuracyScore = 0.0, neetRelevanceScore = 0.0,
        clarityScore = 0.0, pedagogicalScore = 0.0, questionCorrectnessScore = 0.0,
        visualCorrectnessScore = 0.0, priorityScore = 0.0, totalHumanScore = 0.0)
    fun version(row: ContentVersionEntity) = row.copy(changeSummary = "Historical version record; verification not established", changedBy = "Unverified actor")
}
