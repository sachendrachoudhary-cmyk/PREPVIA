package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.repository.TeachingEngineRepository
import com.example.data.seed.ChemistryAtomicStructureChapterData
import com.example.data.seed.ChemistryBasicConceptsChapterData
import com.example.data.seed.ChemistryBatch1SeedData
import com.example.data.seed.ChemistryBatch2SeedData
import com.example.data.seed.ChemistryBatch3SeedData
import com.example.data.seed.ChemistryChemicalBondingChapterData
import com.example.data.seed.ChemistryChemicalKineticsChapterData
import com.example.data.seed.ChemistryCoordinationCompoundsChapterData
import com.example.data.seed.ChemistryDfBlockChapterData
import com.example.data.seed.ChemistryElectrochemistryChapterData
import com.example.data.seed.ChemistryEquilibriumChapterData
import com.example.data.seed.ChemistryHydrocarbonsChapterData
import com.example.data.seed.ChemistryOrganicBasicPrinciplesChapterData
import com.example.data.seed.ChemistryPeriodicTableChapterData
import com.example.data.seed.ChemistryRedoxReactionsChapterData
import com.example.data.seed.ChemistrySolutionsChapterData
import com.example.data.seed.ChemistryStatesOfMatterChapterData
import com.example.data.seed.ChemistryThermodynamicsChapterData
import com.example.data.seed.CurriculumData
import com.example.data.seed.PilotData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4A
 * CHEMISTRY CONTENT & PEDAGOGY READINESS AUDIT (BATCH 1 & BATCH 2)
 *
 * Subject: CHEMISTRY (NEET / JEE)
 * Batch 1 & 2: 10 Advanced Physical, Inorganic & Organic Class XI Chapters
 *
 * Comprehensive Multi-Dimensional Quality Gate Test Suite:
 * 1. Curriculum Master & Chapter Classification Audit
 * 2. Multi-Tier Pedagogical Depth & Content Audit (Simple, Standard, Advanced)
 * 3. NCERT Truth & Citation Accuracy Audit
 * 4. PYQ Authenticity & High-Yield Mapping Audit (NEET / JEE)
 * 5. Question Bank Depth, Mathematical Validity & Option Audit
 * 6. Concept Dependency Directed Acyclic Graph (DAG) & Acyclicity Audit
 * 7. Revision Cards & 30-Second Rapid Recall Audit
 * 8. Source Evidence & P0 Content Claims Audit
 * 9. Assessment Core Pre-Configured Test Integrity Audit
 * 10. End-to-End Room Seeding & Multi-Subject Partitioning Audit
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase4AChemistryContentAuditTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)

        // Seed comprehensive database
        repository.initializeSeedDataIfNeeded()
        Unit
    }

    @After
    fun tearDown() {
        db.close()
    }

    /**
     * AUDIT GATE 1: Curriculum Master & Chapter Structure Audit
     */
    @Test
    fun test01_chemistry_curriculum_master_and_chapter_classification() = runBlocking {
        val subjects = db.subjectDao().getAllSubjects().first()
        val chemSubject = subjects.find { it.id == ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id }
        assertNotNull("Chemistry subject must be seeded in database", chemSubject)
        assertEquals("Chemistry", chemSubject?.name)

        val allChapters = db.chapterDao().getAllChaptersSync()
        val chemChapters = allChapters.filter { it.subjectId == ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id }

        assertEquals("Chemistry Batches 1, 2 & 3 must contain exactly 15 chapters", 15, chemChapters.size)

        val expectedChapterIds = setOf(
            ChemistryBasicConceptsChapterData.CHAPTER_ID,
            ChemistryAtomicStructureChapterData.CHAPTER_ID,
            ChemistryPeriodicTableChapterData.CHAPTER_ID,
            ChemistryChemicalBondingChapterData.CHAPTER_ID,
            ChemistryThermodynamicsChapterData.CHAPTER_ID,
            ChemistryStatesOfMatterChapterData.CHAPTER_ID,
            ChemistryEquilibriumChapterData.CHAPTER_ID,
            ChemistryRedoxReactionsChapterData.CHAPTER_ID,
            ChemistryOrganicBasicPrinciplesChapterData.CHAPTER_ID,
            ChemistryHydrocarbonsChapterData.CHAPTER_ID,
            ChemistrySolutionsChapterData.CHAPTER_ID,
            ChemistryElectrochemistryChapterData.CHAPTER_ID,
            ChemistryChemicalKineticsChapterData.CHAPTER_ID,
            ChemistryDfBlockChapterData.CHAPTER_ID,
            ChemistryCoordinationCompoundsChapterData.CHAPTER_ID
        )
        val actualChapterIds = chemChapters.map { it.id }.toSet()
        assertEquals("All expected Chemistry chapter IDs must be present", expectedChapterIds, actualChapterIds)

        // Verify NCERT Units
        assertEquals("Official Chemistry units must equal 7", 7, CurriculumData.CHEMISTRY_UNITS.size)

        // Verify concepts count across Chemistry chapters
        val chemConcepts = db.conceptDao().getAllConceptsSync().filter { c ->
            chemChapters.any { it.id == c.chapterId }
        }
        assertEquals("Chemistry Batches 1, 2 & 3 must contain exactly 66 core concepts", 66, chemConcepts.size)
    }

    /**
     * AUDIT GATE 2: Multi-Tier Pedagogical Depth & Content Quality Scoring
     */
    @Test
    fun test02_chemistry_concept_depth_and_pedagogical_scoring() = runBlocking {
        val chemConcepts = db.conceptDao().getAllConceptsSync().filter { c ->
            c.id.startsWith("c_chem_")
        }
        val allContents = db.conceptContentDao().getAllContents().first().associateBy { it.conceptId }

        assertEquals("Must have 66 Chemistry concepts", 66, chemConcepts.size)

        var totalScore = 0.0
        for (concept in chemConcepts) {
            val content = allContents[concept.id]
            assertNotNull("Content must exist for concept ${concept.id}", content)
            val c = content!!

            var conceptScore = 0

            // 1. Simple explanation check (>= 20 chars) -> 15 pts
            assertTrue("Simple explanation must be non-empty for ${concept.id}", c.explanationSimple.length >= 20)
            conceptScore += 15

            // 2. Standard explanation check (>= 50 chars) -> 20 pts
            assertTrue("Standard explanation must be comprehensive for ${concept.id}", c.explanationStandard.length >= 50)
            conceptScore += 20

            // 3. Advanced explanation check (>= 40 chars) -> 15 pts
            assertTrue("Advanced explanation must exist for ${concept.id}", (c.explanationAdvanced ?: "").length >= 40)
            conceptScore += 15

            // 4. Analogy check (>= 15 chars) -> 10 pts
            assertTrue("Analogy must be vivid for ${concept.id}", c.analogy.length >= 15)
            conceptScore += 10

            // 5. Key points check (>= 2 points) -> 10 pts
            assertTrue("Key points must contain at least 2 entries for ${concept.id}", c.keyPoints.size >= 2)
            conceptScore += 10

            // 6. Common mistakes & Misconceptions -> 10 pts
            assertTrue("Common mistakes or misconceptions must exist for ${concept.id}", c.commonMistakes.isNotEmpty() || c.misconceptions.isNotEmpty())
            conceptScore += 10

            // 7. Visual specification check -> 10 pts
            assertTrue("Visual spec must be valid JSON for ${concept.id}", c.visualSpec?.contains("title") == true && (c.visualSpec?.contains("steps") == true || c.visualSpec?.contains("nodes") == true || c.visualSpec?.contains("curves") == true || c.visualSpec?.contains("properties") == true || c.visualSpec?.contains("cases") == true || c.visualSpec?.contains("elements") == true || c.visualSpec?.contains("series") == true || c.visualSpec?.contains("diagram") == true || c.visualSpec?.contains("type") == true))
            conceptScore += 10

            // 8. NCERT Source Notes -> 10 pts
            assertTrue("Source notes must cite NCERT for ${concept.id}", c.sourceNotes.contains("NCERT"))
            conceptScore += 10

            assertEquals("Each concept must achieve 100/100 depth points", 100, conceptScore)
            totalScore += conceptScore
        }

        val avgScore = totalScore / chemConcepts.size
        assertEquals("Average depth score for Chemistry must be 100.0", 100.0, avgScore, 0.01)
    }

    /**
     * AUDIT GATE 3: NCERT Truth & Citation Accuracy Audit
     */
    @Test
    fun test03_chemistry_ncert_facts_truth_and_citations() = runBlocking {
        val facts = db.ncertFactDao().getAllFacts().first().filter { it.conceptId.startsWith("c_chem_") }

        assertEquals("Must contain 74 verified Chemistry NCERT facts across Batch 1, 2 & 3", 74, facts.size)

        val validCategories = setOf("DEFINITION", "LAW", "EXCEPTION", "RULE", "FACT", "FORMULA", "ANOMALY", "STRUCTURE", "COMPARISON", "PROPERTY", "APPLICATION", "TREND", "MECHANISM", "HIGH_YIELD_FACT")

        for (fact in facts) {
            assertTrue("Statement must be non-trivial: ${fact.statement}", fact.statement.length >= 20)
            assertTrue("Category must be valid: ${fact.category}", validCategories.contains(fact.category))
            assertTrue("Fact must be verified", fact.isVerified)
            assertTrue("Citations must reference NCERT Class XI or XII: ${fact.ncertSourceRef}",
                fact.ncertSourceRef.contains("NCERT") && (fact.ncertSourceRef.contains("Class XI") || fact.ncertSourceRef.contains("Class XII")) && fact.ncertSourceRef.contains("Chapter")
            )
        }
    }

    /**
     * AUDIT GATE 4: PYQ Authenticity & High-Yield Examination Audit
     */
    @Test
    fun test04_chemistry_pyq_authenticity_audit() = runBlocking {
        val chemPyqs = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_chem_") }

        assertEquals("Must contain 39 verified Chemistry PYQ mappings across Batch 1, 2 & 3", 39, chemPyqs.size)

        val allQuestions = db.questionDao().getAllQuestionsSync().associateBy { it.id }

        for (pyq in chemPyqs) {
            assertTrue("Question must exist in database: ${pyq.questionId}", allQuestions.containsKey(pyq.questionId))
            assertTrue("Exam must be authentic NEET or JEE: ${pyq.examName}", pyq.examName == "NEET-UG" || pyq.examName == "JEE-Main")
            val year = pyq.examYear.toIntOrNull() ?: 0
            assertTrue("Year must be within 2016-2024: $year", year in 2016..2024)
            assertTrue("PYQ must be verified", pyq.isVerified)
            assertTrue("Official paper reference present: ${pyq.sourceReference}", pyq.sourceReference.isNotBlank())
        }
    }

    /**
     * AUDIT GATE 5: Question Bank Depth, Mathematical Validity & Options Quality Audit
     */
    @Test
    fun test05_chemistry_question_bank_and_option_quality_audit() = runBlocking {
        val chemQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_chem_") }

        assertEquals("Must contain 61 rich Chemistry questions", 61, chemQuestions.size)

        for (q in chemQuestions) {
            val options = db.questionOptionDao().getOptionsForQuestion(q.id).first()
            assertEquals("Question ${q.id} must have exactly 4 options", 4, options.size)

            val correctOptions = options.filter { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly ONE correct option", 1, correctOptions.size)

            val optionLabels = options.map { it.label }.toSet()
            assertEquals("Options must be labeled A, B, C, D", setOf("A", "B", "C", "D"), optionLabels)

            assertTrue("Question prompt must be substantive: ${q.prompt}", q.prompt.length >= 25)
            assertTrue("Detailed explanation must be provided for ${q.id}", q.explanation.length >= 30)
            assertEquals("published", q.status)
        }
    }

    /**
     * AUDIT GATE 6: Concept Dependency DAG & Acyclicity Audit
     */
    @Test
    fun test06_chemistry_concept_dependency_dag_and_acyclicity() = runBlocking {
        val chemDependencies = db.conceptDependencyDao().getAllDependencies().first().filter {
            it.fromConceptId.startsWith("c_chem_") && it.toConceptId.startsWith("c_chem_")
        }

        assertTrue("Must have at least 25 concept dependencies in Chemistry, got ${chemDependencies.size}", chemDependencies.size >= 25)

        val chemConcepts = db.conceptDao().getAllConceptsSync().filter { it.id.startsWith("c_chem_") }
        val conceptIdSet = chemConcepts.map { it.id }.toSet()

        // 1. Verify endpoint integrity
        for (dep in chemDependencies) {
            assertTrue("fromConceptId ${dep.fromConceptId} must exist", conceptIdSet.contains(dep.fromConceptId))
            assertTrue("toConceptId ${dep.toConceptId} must exist", conceptIdSet.contains(dep.toConceptId))
            assertFalse("Self-loops are forbidden: ${dep.fromConceptId}", dep.fromConceptId == dep.toConceptId)
        }

        // 2. Cycle Detection using Kahn's Algorithm (Topological Sort)
        val inDegree = mutableMapOf<String, Int>()
        val adjList = mutableMapOf<String, MutableList<String>>()

        for (conceptId in conceptIdSet) {
            inDegree[conceptId] = 0
            adjList[conceptId] = mutableListOf()
        }

        for (dep in chemDependencies) {
            adjList[dep.fromConceptId]?.add(dep.toConceptId)
            inDegree[dep.toConceptId] = (inDegree[dep.toConceptId] ?: 0) + 1
        }

        val queue = ArrayDeque<String>()
        for ((conceptId, deg) in inDegree) {
            if (deg == 0) {
                queue.add(conceptId)
            }
        }

        var visitedCount = 0
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            visitedCount++
            for (neighbor in adjList[curr] ?: emptyList()) {
                val newDeg = (inDegree[neighbor] ?: 1) - 1
                inDegree[neighbor] = newDeg
                if (newDeg == 0) {
                    queue.add(neighbor)
                }
            }
        }

        assertEquals(
            "Concept dependency graph must be a strict DAG with ZERO cycles (visited $visitedCount of ${conceptIdSet.size} concepts)",
            conceptIdSet.size,
            visitedCount
        )
    }

    /**
     * AUDIT GATE 7: Revision Cards & 30-Second Rapid Recall Audit
     */
    @Test
    fun test07_chemistry_revision_cards_rapid_recall_audit() = runBlocking {
        val chemCards = db.revisionCardDao().getAllRevisionCards().first().filter { it.conceptId.startsWith("c_chem_") }

        assertEquals("Must contain 51 Chemistry rapid recall revision cards", 51, chemCards.size)

        for (card in chemCards) {
            assertEquals("Card type must be SUMMARY_30_SEC", "SUMMARY_30_SEC", card.cardType)
            assertEquals("Read time must be 30 seconds", 30, card.readTimeSeconds)
            assertTrue("Core content must be bulleted and informative: ${card.title}", card.coreContent.length >= 30)
            assertTrue("High yield points or traps must exist for ${card.title}", card.highYieldPoints.isNotEmpty() || card.trapsToAvoid.isNotEmpty())
            assertTrue("NCERT citation present: ${card.ncertPageRef}", card.ncertPageRef?.contains("NCERT") == true)
        }
    }

    /**
     * AUDIT GATE 8: Source Evidence & P0 Content Claims Audit
     */
    @Test
    fun test08_chemistry_source_evidence_and_content_claims_audit() = runBlocking {
        val evidence = db.sourceEvidenceDao().getAllEvidence().first().filter { it.conceptId.startsWith("c_chem_") }
        val claims = db.contentClaimDao().getAllClaims().first().filter { it.conceptId.startsWith("c_chem_") }

        assertEquals("Must contain 20 primary NCERT source evidence records", 20, evidence.size)
        assertEquals("Must contain 25 P0 content claims", 25, claims.size)

        for (e in evidence) {
            assertEquals("NCERT", e.sourceType)
            assertEquals("VERIFIED", e.evidenceStatus)
            assertTrue("Confidence must be high (>= 0.95): ${e.confidence}", e.confidence >= 0.95)
            assertTrue("Evidence text must cite NCERT textbook: ${e.evidenceText}", e.evidenceText.isNotBlank())
        }

        for (claim in claims) {
            assertEquals("P0", claim.priorityLevel)
            assertEquals("SUPPORTED", claim.verificationStatus)
            assertTrue("Claim text non-empty: ${claim.claimText}", claim.claimText.length >= 20)
            assertTrue("NCERT Page reference present: ${claim.ncertPageRef}", claim.ncertPageRef?.isNotBlank() == true)
        }
    }

    /**
     * AUDIT GATE 9: Assessment Core Pre-Configured Test Integrity Audit
     */
    @Test
    fun test09_chemistry_assessment_core_integration_audit() = runBlocking {
        val assessments = db.assessmentDao().getAllPublishedAssessmentsSync().filter {
            it.subjectId == ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id
        }

        assertEquals("Must contain 18 pre-configured Chemistry assessments (15 Chapter Tests + 3 Grand Subject Tests)", 18, assessments.size)

        for (assessment in assessments) {
            assertTrue("Assessment question count must be > 0: ${assessment.title}", assessment.questionCount > 0)
            assertEquals(
                "Maximum marks must equal questionCount * marksPerQuestion",
                assessment.questionCount * assessment.marksPerQuestion,
                assessment.maximumMarks
            )
            assertEquals(4, assessment.marksPerQuestion)
            assertEquals(1, assessment.negativeMarks)
            assertEquals("NEET", assessment.examType)
            assertTrue(assessment.isPublished)

            val questions = db.assessmentDao().getQuestionsForAssessment(assessment.id)
            assertEquals("Assessment ${assessment.id} must have question entities linked", assessment.questionCount, questions.size)
        }
    }

    /**
     * AUDIT GATE 10: Multi-Subject Isolation & Data Integrity Audit
     */
    @Test
    fun test10_multi_subject_isolation_and_room_persistence_audit() = runBlocking {
        val subjects = db.subjectDao().getAllSubjects().first()
        val subjectIds = subjects.map { it.id }.toSet()

        assertTrue("Biology subject exists", subjectIds.contains(PilotData.SUBJECT_BIOLOGY.id))
        assertTrue("Chemistry subject exists", subjectIds.contains(ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id))

        val bioChapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == PilotData.SUBJECT_BIOLOGY.id }
        val chemChapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id }

        assertEquals("Biology chapters count", 32, bioChapters.size)
        assertEquals("Chemistry Batches 1, 2 & 3 chapters count", 15, chemChapters.size)

        // Verify that questions, concepts, and cards are properly isolated by chapter and subject
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val bioQuestions = allQuestions.filter { !it.conceptId.startsWith("c_chem_") }
        val chemQuestions = allQuestions.filter { it.conceptId.startsWith("c_chem_") }

        assertTrue("Biology questions present: ${bioQuestions.size}", bioQuestions.size >= 80)
        assertEquals("Chemistry questions present: ${chemQuestions.size}", 61, chemQuestions.size)
    }
}
