package com.example

import com.example.data.model.*
import com.example.data.repository.QualityIntelligenceService
import org.junit.Assert.*
import org.junit.Test

class PrepviaAceQualitySafetyTest {
    @Test fun defaultsAndUntrustedApprovalsFailClosed() {
        val audit = HumanAuditEntity(conceptId = "probe")
        assertEquals("PENDING", audit.decision)
        assertEquals("", audit.reviewerName)
        assertEquals(0.0, audit.totalHumanScore, 0.0)
        for (decision in listOf("APPROVE", "REJECT", "MINOR_CORRECTION", "PENDING")) {
            val row = audit.copy(decision = decision, reviewerName = "Synthetic reviewer", totalHumanScore = 100.0)
            val score = DualQualityScore.calculate(100.0, row)
            assertFalse(score.isFullyHumanVerified)
            assertNull(score.humanScore)
            assertEquals(0.0, score.confidenceScore, 0.0)
            assertEquals(100.0, row.totalHumanScore, 0.0)
            assertEquals(0.0, AcademicEvidenceSafety.audit(row).totalHumanScore, 0.0)
        }
        assertFalse(DualQualityScore.calculate(Double.NaN, null).isFullyHumanVerified)
        assertEquals(0.0, DualQualityScore.calculate(Double.NaN, null).aiScore, 0.0)
    }
    @Test fun sourceClaimsAndTrustRemainUnverified() {
        val source = SourceEvidenceEntity(conceptId="probe", sourceTitle="Synthetic", chapter="Test", page="1", sourceReference="ref", evidenceText="Identical claim words")
        assertEquals("REQUIRES_REVIEW", source.evidenceStatus)
        assertNull(source.verifiedBy)
        assertNull(source.verifiedAt)
        val claimed = source.copy(evidenceStatus="VERIFIED", verifiedBy="Synthetic", confidence=1.0)
        assertEquals("REQUIRES_REVIEW", AcademicEvidenceSafety.evidence(claimed).evidenceStatus)
        assertEquals("VERIFIED", claimed.evidenceStatus)
        assertEquals("REQUIRES_HUMAN_REVIEW", QualityIntelligenceService.verifyClaimAgainstEvidence(claimed.evidenceText, claimed))
        assertEquals("CONTRADICTED", QualityIntelligenceService.verifyClaimAgainstEvidence("claim", claimed.copy(evidenceStatus="CONTRADICTED")))
        val claim = ContentClaimEntity(conceptId="probe", claimText="claim")
        assertEquals("REQUIRES_HUMAN_REVIEW", claim.verificationStatus)
        assertEquals("CONTRADICTED", AcademicEvidenceSafety.claim(claim.copy(verificationStatus="CONTRADICTED")).verificationStatus)
        assertEquals(0.0, QualityIntelligenceService.calculateContentTrustScore(true,true,100.0,0.0,0), 0.0)
        assertFalse(QualityIntelligenceService.validatePyqDisplayStatus(true,true,"VERIFIED"))
        assertEquals("CRITICAL", AcademicEvidenceSafety.health(ContentHealthEntity(conceptId="probe",healthStatus="CRITICAL",trustScore=100.0)).healthStatus)
    }
}
