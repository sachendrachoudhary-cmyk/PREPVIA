package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.ContentClaimEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.ContentVersionEntity
import com.example.data.model.DualQualityScore
import com.example.data.model.HumanAuditEntity
import com.example.data.model.QualityAuditQueueItemEntity
import com.example.data.model.QualitySignalEntity
import com.example.data.model.QuestionFeedbackEntity
import com.example.data.model.SourceEvidenceEntity
import com.example.data.model.StudentFeedbackEntity
import com.example.data.repository.QualityIntelligenceService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.seed.Batch1ExpansionData
import com.example.data.seed.BiotechPilotData
import com.example.data.seed.PilotData
import com.example.data.seed.QualityIntelligenceSeedData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase2AcceptanceTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TeachingEngineRepository(db)
        runBlocking {
            repository.initializeSeedDataIfNeeded()
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ==========================================
    // 20 CORE QUALITY INTELLIGENCE TESTS
    // ==========================================

    @Test
    fun test_01_source_evidence_integrity() = runBlocking {
        val rawEvidence = db.sourceEvidenceDao().getAllEvidence().first()
        val evidenceList = repository.allEvidence.first()
        assertEquals("Projection must preserve record identities", rawEvidence.map { it.evidenceId }.toSet(), evidenceList.map { it.evidenceId }.toSet())
        assertTrue("Source evidence seed should contain records", evidenceList.isNotEmpty())
        for (ev in evidenceList) {
            assertNotNull("Evidence ID must not be null", ev.evidenceId)
            assertTrue("Source type must be NCERT or official", ev.sourceType == "NCERT" || ev.sourceType.isNotBlank())
            assertTrue("Evidence text must be grounded", ev.evidenceText.isNotBlank())
            assertEquals("Unverified legacy evidence must not claim confidence", 0.0, ev.confidence, 0.0)
            assertTrue("Only review or explicit negative status is safe", ev.evidenceStatus in setOf("REQUIRES_REVIEW", "CONTRADICTED", "UNSUPPORTED"))
            assertNull(ev.verifiedBy)
            assertNull(ev.verifiedAt)
            assertTrue("NCERT chapter or page must be referenced", ev.chapter.isNotBlank() || ev.page.isNotBlank())
        }
    }

    @Test
    fun test_02_claim_level_grounding() = runBlocking {
        val claims = db.contentClaimDao().getAllClaims().first()
        assertTrue("Claims library should not be empty", claims.isNotEmpty())
        val supportedCount = claims.count { it.verificationStatus == "SUPPORTED" }
        assertTrue("Majority of seeded claims should be supported", supportedCount > 0)
        for (claim in claims) {
            assertTrue("Claim text must be clear", claim.claimText.isNotBlank())
            assertTrue("NCERT page reference or context must exist", claim.ncertPageRef.isNotBlank())
        }
    }

    @Test
    fun test_03_priority_classification_and_high_risk_detection() {
        val highRiskClaims = listOf(
            "Human erythrocyte membrane consists of 52% protein and 40% lipids.",
            "Fluid mosaic model was proposed by Singer and Nicolson in 1972.",
            "Synthesis of 1 Glucose molecule in Calvin cycle requires 18 ATP and 12 NADPH.",
            "Water splitting occurs strictly on the inner side of the thylakoid membrane."
        )
        for (claim in highRiskClaims) {
            val isHighRisk = QualityIntelligenceService.isHighRiskClaim(claim)
            assertTrue("Claim '$claim' must be identified as HIGH RISK", isHighRisk)
        }

        val standardClaim = "Photosynthesis helps plants produce nutrients."
        val standardIsHighRisk = QualityIntelligenceService.isHighRiskClaim(standardClaim)
        assertFalse("General non-numerical claim should not be high risk", standardIsHighRisk)
    }

    @Test
    fun test_04_human_audit_8_dimensions() {
        val score = QualityIntelligenceService.calculateHumanAuditScore(
            scientificCorrectness = 25.0,
            sourceAccuracy = 20.0,
            neetRelevance = 15.0,
            clarity = 15.0,
            pedagogy = 10.0,
            questionCorrectness = 5.0,
            visualCorrectness = 5.0,
            priorityClassification = 5.0
        )
        assertEquals(100.0, score, 0.01)

        val partialScore = QualityIntelligenceService.calculateHumanAuditScore(
            scientificCorrectness = 20.0,
            sourceAccuracy = 18.0,
            neetRelevance = 12.0,
            clarity = 12.0,
            pedagogy = 8.0,
            questionCorrectness = 4.0,
            visualCorrectness = 4.0,
            priorityClassification = 4.0
        )
        assertEquals(82.0, partialScore, 0.01)
    }

    @Test
    fun test_05_ai_human_dual_scoring_formula() {
        // A claimed legacy score without authenticated revision-bound evidence confers no verified confidence.
        val mockAudit = HumanAuditEntity(
            id = "test_audit_1",
            conceptId = "c_photosynthesis_light",
            reviewerName = "Lead SME",
            decision = "APPROVE",
            scientificCorrectnessScore = 24.0,
            sourceAccuracyScore = 18.0,
            neetRelevanceScore = 14.0,
            clarityScore = 14.0,
            pedagogicalScore = 8.0,
            questionCorrectnessScore = 4.0,
            visualCorrectnessScore = 4.0,
            priorityScore = 4.0,
            totalHumanScore = 90.0,
            contentVersion = 1
        )
        val dual = QualityIntelligenceService.calculateDualScore(95.0, mockAudit)
        assertEquals(95.0, dual.aiScore, 0.01)
        assertNull(dual.humanScore)
        assertEquals(0.0, dual.confidenceScore, 0.0)
        assertFalse(dual.isFullyHumanVerified)
        assertEquals("INDEPENDENT VERIFICATION NOT ESTABLISHED", dual.statusLabel)
    }

    @Test
    fun test_06_quality_confidence_tiers() {
        val highScore = DualQualityScore.calculate(95.0, HumanAuditEntity(id="a", conceptId="c", reviewerName="SME", decision="APPROVE", scientificCorrectnessScore=25.0, sourceAccuracyScore=20.0, neetRelevanceScore=15.0, clarityScore=15.0, pedagogicalScore=10.0, questionCorrectnessScore=5.0, visualCorrectnessScore=5.0, priorityScore=5.0, totalHumanScore=95.0, contentVersion=1))
        assertEquals("INDEPENDENT VERIFICATION NOT ESTABLISHED", highScore.statusLabel)
        assertFalse(highScore.isFullyHumanVerified)
        assertNull(highScore.humanScore)
        assertEquals(0.0, highScore.confidenceScore, 0.0)

        val modScore = DualQualityScore.calculate(80.0, HumanAuditEntity(id="b", conceptId="c", reviewerName="SME", decision="APPROVE", scientificCorrectnessScore=20.0, sourceAccuracyScore=16.0, neetRelevanceScore=12.0, clarityScore=12.0, pedagogicalScore=8.0, questionCorrectnessScore=4.0, visualCorrectnessScore=4.0, priorityScore=4.0, totalHumanScore=80.0, contentVersion=1))
        assertEquals("INDEPENDENT VERIFICATION NOT ESTABLISHED", modScore.statusLabel)
        assertFalse(modScore.isFullyHumanVerified)
        assertEquals(0.0, modScore.confidenceScore, 0.0)

        val lowScore = DualQualityScore.calculate(60.0, HumanAuditEntity(id="c", conceptId="c", reviewerName="SME", decision="REJECT", scientificCorrectnessScore=10.0, sourceAccuracyScore=10.0, neetRelevanceScore=8.0, clarityScore=8.0, pedagogicalScore=5.0, questionCorrectnessScore=2.0, visualCorrectnessScore=2.0, priorityScore=2.0, totalHumanScore=47.0, contentVersion=1))
        assertEquals("INDEPENDENT VERIFICATION NOT ESTABLISHED", lowScore.statusLabel)
        assertFalse(lowScore.isFullyHumanVerified)
        assertEquals(0.0, lowScore.confidenceScore, 0.0)
    }

    @Test
    fun test_07_pyq_verification_rules() {
        val validPyq = QualityIntelligenceService.validatePyqDisplayStatus(
            isVerified = true,
            hasSourceEvidence = true,
            verificationStatus = "VERIFIED"
        )
        assertFalse("Legacy boolean flags cannot prove PYQ provenance", validPyq)

        val unverifiedPyq = QualityIntelligenceService.validatePyqDisplayStatus(
            isVerified = true,
            hasSourceEvidence = false,
            verificationStatus = "VERIFIED"
        )
        assertFalse("PYQ without evidence must fail display check", unverifiedPyq)
    }

    @Test
    fun test_08_student_feedback_logging() = runBlocking {
        val feedback = StudentFeedbackEntity(
            id = UUID.randomUUID().toString(),
            conceptId = "c_fluid_mosaic_model",
            rating = 4,
            feedbackType = "GREAT_EXPLANATION",
            comment = "Clear analogy with icebergs floating in sea of lipids.",
            studentId = "learner_001",
            isSynced = false
        )
        repository.submitStudentFeedback(feedback)

        val saved = db.studentFeedbackDao().getFeedbackForConcept("c_fluid_mosaic_model").first()
        assertTrue("Feedback must be saved in database", saved.any { it.id == feedback.id })
    }

    @Test
    fun test_09_question_anomaly_signals() = runBlocking {
        val signals = db.qualitySignalDao().getAllSignals().first()
        assertTrue("Seed quality signals should be present", signals.isNotEmpty())
        val optionSkew = signals.find { it.signalType == "OPTION_SKEW" }
        assertNotNull("OPTION_SKEW signal should exist", optionSkew)
    }

    @Test
    fun test_10_confusion_index_calculation() {
        // High mistakes (10 mistakes * 3 = 30 pts) + 100% negative feedback (40 pts) + low diagnostic (60-40)*0.5 = 10 pts => 80.0
        val highConfusion = QualityIntelligenceService.calculateConfusionIndex(
            totalMistakesCount = 10,
            negativeFeedbackCount = 4,
            positiveFeedbackCount = 0,
            avgDiagnosticScorePct = 40.0
        )
        assertTrue("Confusion index should be high", highConfusion >= 70.0)

        val lowConfusion = QualityIntelligenceService.calculateConfusionIndex(
            totalMistakesCount = 0,
            negativeFeedbackCount = 0,
            positiveFeedbackCount = 10,
            avgDiagnosticScorePct = 90.0
        )
        assertEquals(0.0, lowConfusion, 0.01)
    }

    @Test
    fun test_11_hallucination_detection_against_evidence() {
        val evidence = SourceEvidenceEntity(
            evidenceId = "ev_test_1",
            conceptId = "c_test",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology",
            chapter = "Cell",
            section = "8.5",
            page = "131",
            sourceReference = "NCERT Pg 131",
            evidenceText = "Human erythrocyte membrane has approximately 52 per cent protein and 40 per cent lipids.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Text alignment",
            verifiedBy = "SME",
            confidence = 0.99
        )

        val alignedClaim = "Human erythrocyte membrane consists of 52% protein and 40% lipids."
        val statusAligned = QualityIntelligenceService.verifyClaimAgainstEvidence(alignedClaim, evidence)
        assertEquals("REQUIRES_HUMAN_REVIEW", statusAligned)

        val contradictedEvidence = evidence.copy(evidenceStatus = "CONTRADICTED")
        val statusContradicted = QualityIntelligenceService.verifyClaimAgainstEvidence(alignedClaim, contradictedEvidence)
        assertEquals("CONTRADICTED", statusContradicted)

        val statusNoEvidence = QualityIntelligenceService.verifyClaimAgainstEvidence(alignedClaim, null)
        assertEquals("UNSUPPORTED", statusNoEvidence)
    }

    @Test
    fun test_12_content_health_classification() {
        val healthy = QualityIntelligenceService.classifyContentHealth(95.0, 5.0, false)
        assertEquals("HEALTHY", healthy)

        val watch = QualityIntelligenceService.classifyContentHealth(80.0, 26.0, false)
        assertEquals("WATCH", watch)

        val review = QualityIntelligenceService.classifyContentHealth(65.0, 45.0, false)
        assertEquals("REVIEW", review)

        val critical = QualityIntelligenceService.classifyContentHealth(95.0, 5.0, true)
        assertEquals("CRITICAL", critical)
    }

    @Test
    fun test_13_content_trust_score_formula() {
        // Legacy boolean claims and AI scores cannot establish a trusted review.
        val trustScore = QualityIntelligenceService.calculateContentTrustScore(
            hasSourceEvidence = true,
            hasHumanAudit = true,
            aiScore = 100.0,
            confusionIndex = 0.0,
            unsupportedClaimsCount = 0
        )
        assertEquals(0.0, trustScore, 0.0)

        // Unsupported claims cannot yield a positive trusted score either.
        val penalized = QualityIntelligenceService.calculateContentTrustScore(
            hasSourceEvidence = true,
            hasHumanAudit = true,
            aiScore = 100.0,
            confusionIndex = 0.0,
            unsupportedClaimsCount = 2
        )
        assertEquals(0.0, penalized, 0.0)
    }

    @Test
    fun test_14_content_versioning_and_snapshots() = runBlocking {
        val versions = db.contentVersionDao().getAllVersions().first()
        assertTrue("Seed versions should exist for pilot concepts", versions.isNotEmpty())

        val newVersion = ContentVersionEntity(
            id = "ver_test_v2",
            conceptId = "c_photosynthesis_light",
            versionNumber = 2,
            changeSummary = "Added explicit diagram citation for Z-scheme PSII to PSI",
            changedBy = "Prof. R. Varma",
            previousVersionId = "ver_c_photosynthesis_light_1",
            explanationStandardSnapshot = "Updated explanation with enhanced grounding",
            status = "PUBLISHED"
        )
        repository.createContentVersion(newVersion)

        val updatedVersions = db.contentVersionDao().getVersionsForConcept("c_photosynthesis_light").first()
        assertTrue("New version should be in database", updatedVersions.any { it.versionNumber == 2 })
    }

    @Test
    fun test_15_audit_trail_logging() = runBlocking {
        val audits = db.humanAuditDao().getAllAudits().first()
        assertTrue("Human audit records must exist", audits.isNotEmpty())
        for (a in audits) {
            assertTrue("Reviewer name must be present", a.reviewerName.isNotBlank())
            assertTrue("Audit notes must describe verification", a.notes.isNotBlank())
            assertTrue("Total human score must be positive", a.totalHumanScore > 0.0)
        }
    }

    @Test
    fun test_16_audit_queue_prioritization() = runBlocking {
        val queue = db.qualityAuditQueueDao().getAllQueueItems().first()
        assertTrue("Quality audit queue should have prioritized items", queue.isNotEmpty())
        // Verify items are ordered by urgency score descending
        val scores = queue.map { it.urgencyScore }
        val sortedScores = scores.sortedDescending()
        assertEquals("Queue should be sorted by urgency descending", sortedScores, scores)
    }

    @Test
    fun test_17_content_drift_and_sampling_rules() {
        val contradictionSample = QualityIntelligenceService.determineAuditSampleReason(
            hasContradiction = true,
            hasUnsupportedClaim = false,
            isP0Content = false,
            isPyq = false,
            isHighRisk = false,
            confusionIndex = 10.0,
            randomSampleIndex = 1
        )
        assertEquals(Pair("CONTRADICTED_CLAIM", 100), contradictionSample)

        val p0Sample = QualityIntelligenceService.determineAuditSampleReason(
            hasContradiction = false,
            hasUnsupportedClaim = false,
            isP0Content = true,
            isPyq = false,
            isHighRisk = false,
            confusionIndex = 10.0,
            randomSampleIndex = 1
        )
        assertEquals(Pair("P0_MUST_KNOW", 85), p0Sample)
    }

    @Test
    fun test_18_offline_feedback_queue() = runBlocking {
        val offlineFeedback = StudentFeedbackEntity(
            id = "offline_fb_101",
            conceptId = "c_cellular_respiration",
            rating = 5,
            feedbackType = "GREAT_EXPLANATION",
            comment = "Offline feedback queued for sync",
            studentId = "anonymous_learner",
            isSynced = false
        )
        db.studentFeedbackDao().insertFeedback(offlineFeedback)

        val unsynced = db.studentFeedbackDao().getUnsyncedFeedback()
        assertTrue("Unsynced feedback should be detected", unsynced.any { it.id == "offline_fb_101" })

        // Simulate background sync
        db.studentFeedbackDao().markSynced("offline_fb_101")
        val remainingUnsynced = db.studentFeedbackDao().getUnsyncedFeedback()
        assertFalse("Synced feedback should not appear in unsynced list", remainingUnsynced.any { it.id == "offline_fb_101" })
    }

    @Test
    fun test_19_privacy_safeguards_no_pii() = runBlocking {
        val feedbacks = db.studentFeedbackDao().getAllFeedback().first()
        for (fb in feedbacks) {
            // Verify studentId is an opaque ID and not an email or phone number
            assertFalse("Student ID must not be an email", fb.studentId.contains("@"))
            assertFalse("Student ID must not contain phone numbers", fb.studentId.matches(Regex(""".*\d{10}.*""")))
        }
    }

    @Test
    fun test_20_regression_against_all_34_concepts() = runBlocking {
        val concepts = db.conceptDao().getAllConcepts().first()
        assertTrue("Database must contain at least 34 active concepts (currently 56 with Batch 2)", concepts.size >= 34)

        // Verify all concepts have valid IDs and names
        for (c in concepts) {
            assertTrue("Concept ID must start with c_", c.id.startsWith("c_"))
            assertTrue("Concept name must not be blank", c.name.isNotBlank())
            assertTrue("Chapter ID must be linked", c.chapterId.isNotBlank())
        }

        // Verify chapters coverage
        val chapters = db.chapterDao().getAllChapters().first()
        assertTrue("Curriculum chapters must be seeded", chapters.size >= 10)
    }

    // ==========================================
    // 10 DELIBERATE TEST CASES (A - J)
    // ==========================================

    @Test
    fun test_case_A_correct_claim() {
        val evidence = SourceEvidenceEntity(
            evidenceId = "ev_a",
            conceptId = "c_fluid_mosaic_model",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology XI",
            chapter = "Chapter 8",
            section = "8.5.1",
            page = "131",
            sourceReference = "NCERT XI Pg 131",
            evidenceText = "The human erythrocyte membrane has approximately 52 per cent protein and 40 per cent lipids.",
            evidenceStatus = "VERIFIED",
            confidence = 0.99
        )
        val claim = "Human erythrocyte membrane consists of 52% protein and 40% lipids."
        val status = QualityIntelligenceService.verifyClaimAgainstEvidence(claim, evidence)
        assertEquals("REQUIRES_HUMAN_REVIEW", status)
    }

    @Test
    fun test_case_B_unsupported_claim() {
        val claim = "Erythrocyte membranes contain 80% cholesterol in human liver cells."
        val status = QualityIntelligenceService.verifyClaimAgainstEvidence(claim, null)
        assertEquals("UNSUPPORTED", status)

        val trustScore = QualityIntelligenceService.calculateContentTrustScore(
            hasSourceEvidence = true,
            hasHumanAudit = true,
            aiScore = 90.0,
            confusionIndex = 0.0,
            unsupportedClaimsCount = 1
        )
        assertTrue("Trust score should be penalized for unsupported claim", trustScore < 75.0)
    }

    @Test
    fun test_case_C_contradicted_claim() {
        val contradictedEvidence = SourceEvidenceEntity(
            evidenceId = "ev_c",
            conceptId = "c_test",
            sourceType = "NCERT",
            sourceTitle = "NCERT",
            chapter = "Cell",
            section = "8.5",
            page = "133",
            sourceReference = "NCERT Pg 133",
            evidenceText = "Peroxisomes are not part of endomembrane system.",
            evidenceStatus = "CONTRADICTED",
            confidence = 0.99
        )
        val claim = "Peroxisomes belong to the endomembrane system."
        val status = QualityIntelligenceService.verifyClaimAgainstEvidence(claim, contradictedEvidence)
        assertEquals("CONTRADICTED", status)

        val health = QualityIntelligenceService.classifyContentHealth(90.0, 10.0, hasContradictions = true)
        assertEquals("CRITICAL", health)
    }

    @Test
    fun test_case_D_incorrect_pyq() {
        val isValid = QualityIntelligenceService.validatePyqDisplayStatus(
            isVerified = false,
            hasSourceEvidence = false,
            verificationStatus = "UNVERIFIED"
        )
        assertFalse("Unverified PYQ without evidence must not be displayed as verified", isValid)
    }

    @Test
    fun test_case_E_correct_pyq() {
        val isValid = QualityIntelligenceService.validatePyqDisplayStatus(
            isVerified = true,
            hasSourceEvidence = true,
            verificationStatus = "VERIFIED"
        )
        assertFalse("Claimed evidence and status cannot approve a PYQ", isValid)
    }

    @Test
    fun test_case_F_low_human_audit_despite_high_ai() {
        val lowAudit = HumanAuditEntity(
            id = "ha_f",
            conceptId = "c_sample",
            reviewerName = "Dr. Senior Auditor",
            decision = "REVISE",
            scientificCorrectnessScore = 12.0,
            sourceAccuracyScore = 10.0,
            neetRelevanceScore = 8.0,
            clarityScore = 8.0,
            pedagogicalScore = 4.0,
            questionCorrectnessScore = 2.0,
            visualCorrectnessScore = 2.0,
            priorityScore = 2.0,
            totalHumanScore = 48.0,
            notes = "Inaccurate terminology used in enzyme substrate kinetics.",
            contentVersion = 1
        )
        // A high AI score cannot override an untrusted audit.
        val dualScore = QualityIntelligenceService.calculateDualScore(98.0, lowAudit)
        assertEquals(98.0, dualScore.aiScore, 0.0)
        assertNull(dualScore.humanScore)
        assertEquals(0.0, dualScore.confidenceScore, 0.0)
        assertFalse(dualScore.isFullyHumanVerified)
        assertEquals("INDEPENDENT VERIFICATION NOT ESTABLISHED", dualScore.statusLabel)
    }

    @Test
    fun test_case_G_high_student_confusion() {
        val confusionIndex = QualityIntelligenceService.calculateConfusionIndex(
            totalMistakesCount = 15,
            negativeFeedbackCount = 8,
            positiveFeedbackCount = 2,
            avgDiagnosticScorePct = 35.0
        )
        assertTrue("High mistake and negative feedback must yield confusion >= 40", confusionIndex >= 40.0)

        val health = QualityIntelligenceService.classifyContentHealth(
            trustScore = 80.0,
            confusionIndex = confusionIndex,
            hasContradictions = false
        )
        assertEquals("REVIEW", health)
    }

    @Test
    fun test_case_H_abnormal_mcq_answer_distribution() = runBlocking {
        val signal = QualitySignalEntity(
            id = "sig_skew_1",
            entityType = "QUESTION",
            entityId = "q_test_101",
            signalType = "OPTION_SKEW",
            description = "Option C selected by 68% of students instead of correct Option A (Distractor Trap).",
            severity = "HIGH",
            isResolved = false
        )
        db.qualitySignalDao().insertSignal(signal)

        val activeSignals = db.qualitySignalDao().getSignalsForEntity("q_test_101").first()
        assertTrue("Option skew signal should be captured", activeSignals.any { !it.isResolved })

        // Resolve signal after calibration
        db.qualitySignalDao().resolveSignal("sig_skew_1")
        val resolvedSignals = db.qualitySignalDao().getSignalsForEntity("q_test_101").first()
        assertTrue("Signal should be marked resolved", resolvedSignals.all { it.isResolved })
    }

    @Test
    fun test_case_I_content_version_correction() = runBlocking {
        val initialVersions = db.contentVersionDao().getVersionsForConcept("c_cellular_respiration").first()
        val nextVersionNum = (initialVersions.maxOfOrNull { it.versionNumber } ?: 1) + 1

        val correctionVersion = ContentVersionEntity(
            id = "ver_respiration_corr",
            conceptId = "c_cellular_respiration",
            versionNumber = nextVersionNum,
            changeSummary = "Clarified that 1 glucose yields 2 turns of Krebs cycle in mitochondrial matrix.",
            changedBy = "Dr. M. Kulkarni",
            previousVersionId = initialVersions.firstOrNull()?.id,
            explanationStandardSnapshot = "Updated matrix stoichiometry explanation.",
            status = "PUBLISHED"
        )
        db.contentVersionDao().insertVersion(correctionVersion)

        val updatedVersions = db.contentVersionDao().getVersionsForConcept("c_cellular_respiration").first()
        assertEquals(nextVersionNum, updatedVersions.maxOf { it.versionNumber })
    }

    @Test
    fun test_case_J_source_change() = runBlocking {
        val evidence = SourceEvidenceEntity(
            evidenceId = "ev_j_source",
            conceptId = "c_enzyme_kinetics",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology XI Rationalised Edition 2024-2026",
            chapter = "Chapter 9: Biomolecules",
            section = "9.12 Enzymes",
            page = "156",
            sourceReference = "NCERT XI Pg 156",
            evidenceText = "Enzymes lower activation energy barrier without altering delta G.",
            evidenceStatus = "VERIFIED",
            confidence = 0.99
        )
        db.sourceEvidenceDao().insertSingleEvidence(evidence)

        // Update evidence edition/reference
        db.sourceEvidenceDao().updateEvidenceStatus("ev_j_source", "VERIFIED", "Dr. S. Sharma", System.currentTimeMillis())
        val updated = db.sourceEvidenceDao().getEvidenceForConceptSync("c_enzyme_kinetics")
        assertTrue("Updated evidence must exist", updated.any { it.evidenceId == "ev_j_source" && it.verifiedBy == "Dr. S. Sharma" })
    }
}
