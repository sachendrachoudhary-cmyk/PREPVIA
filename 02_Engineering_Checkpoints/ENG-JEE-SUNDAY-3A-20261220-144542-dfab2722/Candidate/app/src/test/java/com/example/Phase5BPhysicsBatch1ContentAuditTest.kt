package com.example

import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.seed.*
import org.junit.Assert.*
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5B
 * PHYSICS CONTENT BATCH 1 AUDIT TEST SUITE
 *
 * Subject: PHYSICS (NEET-UG Classical Mechanics Foundation)
 * Chapters Audited:
 * 1. Units and Measurements
 * 2. Kinematics (Motion in a Straight Line & Motion in a Plane)
 * 3. Laws of Motion
 * 4. Work, Energy and Power
 * 5. System of Particles and Rotational Motion
 * 6. Gravitation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5BPhysicsBatch1ContentAuditTest {

    /**
     * AUDIT GATE 1: Chapter Structure & Identity Conventions
     */
    @Test
    fun test01_batch1_chapter_structure_and_id_conventions() {
        val chapters = PhysicsBatch1SeedData.getBatch1Chapters()
        assertTrue("Batch 1 must contain at least 6 core Mechanics chapters", chapters.size >= 6)

        for (chapter in chapters) {
            assertTrue("Chapter ID must start with chap_phys_: ${chapter.id}", chapter.id.startsWith("chap_phys_"))
            assertEquals("Subject ID must be subj_phys", "subj_phys", chapter.subjectId)
            assertTrue("Chapter name must not be blank", chapter.name.isNotBlank())
            assertEquals("All Batch 1 chapters are Class XI mechanics", "Class XI", chapter.levelLabel)
        }

        val chapterIds = chapters.map { it.id }.toSet()
        assertEquals("All chapter IDs must be completely unique", chapters.size, chapterIds.size)
    }

    /**
     * AUDIT GATE 2: Concept Master, Prerequisites, & Orphan Detection
     */
    @Test
    fun test02_concept_master_and_orphan_validation() {
        val concepts = PhysicsBatch1SeedData.getAllConcepts()
        val chapterIds = PhysicsBatch1SeedData.getBatch1Chapters().map { it.id }.toSet()

        assertTrue("Batch 1 must contain at least 15 concepts", concepts.size >= 15)

        val conceptIds = mutableSetOf<String>()
        for (concept in concepts) {
            assertTrue("Concept ID must start with c_phys_: ${concept.id}", concept.id.startsWith("c_phys_"))
            assertTrue("Concept chapterId must point to a valid Batch 1 chapter: ${concept.chapterId}", chapterIds.contains(concept.chapterId))
            assertTrue("Concept name must not be blank", concept.name.isNotBlank())
            assertTrue("Concept difficulty must be valid", concept.difficulty in listOf("Easy", "Medium", "Hard"))
            assertTrue("Concept slug must not be blank", concept.slug.isNotBlank())
            conceptIds.add(concept.id)
        }

        assertEquals("All concept IDs must be strictly unique", concepts.size, conceptIds.size)
    }

    /**
     * AUDIT GATE 3: Multi-Tier Pedagogical Depth Audit
     */
    @Test
    fun test03_multi_tier_pedagogical_depth_audit() {
        val contents = PhysicsBatch1SeedData.getAllContents()
        val conceptIds = PhysicsBatch1SeedData.getAllConcepts().map { it.id }.toSet()

        assertTrue("Every concept must have educational content", contents.size >= conceptIds.size)

        for (content in contents) {
            assertTrue("Content conceptId must exist in concept list: ${content.conceptId}", conceptIds.contains(content.conceptId))
            assertTrue("Simple explanation must be substantial", content.explanationSimple.length > 50)
            assertTrue("Standard explanation must contain detailed equations and derivations", content.explanationStandard.length > 200)
            assertTrue("Analogy must be engaging and illustrative", content.analogy.length > 30)
            assertTrue("Key points must have at least 2 entries", content.keyPoints.size >= 2)
            assertTrue("Common mistakes must have at least 2 entries", content.commonMistakes.size >= 2)
            assertTrue("Misconceptions must have at least 1 entry", content.misconceptions.isNotEmpty())
            assertTrue("Source notes must cite NCERT Class XI", content.sourceNotes.contains("NCERT"))
            assertEquals("Content status must be published", "published", content.status)
        }
    }

    /**
     * AUDIT GATE 4: Question Bank Depth, Options & Step-by-Step Solutions
     */
    @Test
    fun test04_question_bank_options_and_step_by_step_solutions() {
        val questionsWithOptions = PhysicsBatch1SeedData.getAllQuestions()
        val conceptIds = PhysicsBatch1SeedData.getAllConcepts().map { it.id }.toSet()

        assertTrue("Question bank must have at least 15 questions across Batch 1", questionsWithOptions.size >= 15)

        for ((question, options) in questionsWithOptions) {
            assertTrue("Question ID must start with q_phys_: ${question.id}", question.id.startsWith("q_phys_"))
            assertTrue("Question concept must be valid: ${question.conceptId}", conceptIds.contains(question.conceptId))
            assertTrue("Question prompt must not be blank", question.prompt.isNotBlank())
            assertTrue("Question explanation must contain full step-by-step reasoning", question.explanation.length > 40)
            assertEquals("Each NEET question must have exactly 4 options", 4, options.size)

            val correctCount = options.count { it.isCorrect }
            assertEquals("Each question must have exactly 1 correct option", 1, correctCount)

            val labels = options.map { it.label }.sorted()
            assertEquals("Options must be labeled A, B, C, D", listOf("A", "B", "C", "D"), labels)

            for (opt in options) {
                assertEquals("Option questionId must match question id", question.id, opt.questionId)
                assertTrue("Option text must not be blank", opt.text.isNotBlank())
            }
        }
    }

    /**
     * AUDIT GATE 5: Concept Dependency DAG & Acyclicity
     */
    @Test
    fun test05_concept_dependency_dag_and_acyclicity() {
        val dependencies = PhysicsBatch1SeedData.getAllDependencies()
        assertTrue("Dependencies must be defined for learning pathways", dependencies.isNotEmpty())

        val graph = mutableMapOf<String, MutableList<String>>()
        for (dep in dependencies) {
            assertTrue("Dependency fromConceptId must start with c_phys_", dep.fromConceptId.startsWith("c_phys_"))
            assertTrue("Dependency toConceptId must start with c_phys_", dep.toConceptId.startsWith("c_phys_"))
            assertNotEquals("Self dependency forbidden", dep.fromConceptId, dep.toConceptId)
            graph.computeIfAbsent(dep.fromConceptId) { mutableListOf() }.add(dep.toConceptId)
        }

        // Cycle detection using DFS
        val visited = mutableSetOf<String>()
        val recursionStack = mutableSetOf<String>()

        fun hasCycle(node: String): Boolean {
            visited.add(node)
            recursionStack.add(node)

            val neighbors = graph[node] ?: emptyList()
            for (neighbor in neighbors) {
                if (!visited.contains(neighbor)) {
                    if (hasCycle(neighbor)) return true
                } else if (recursionStack.contains(neighbor)) {
                    return true
                }
            }

            recursionStack.remove(node)
            return false
        }

        for (node in graph.keys) {
            if (!visited.contains(node)) {
                assertFalse("Concept dependency graph must be strictly acyclic (DAG)", hasCycle(node))
            }
        }
    }

    /**
     * AUDIT GATE 6: NCERT Truth & Citation Accuracy
     */
    @Test
    fun test06_ncert_facts_and_page_citations() {
        val facts = PhysicsBatch1SeedData.getAllNcertFacts()
        assertTrue("NCERT facts must be populated for evidence validation", facts.isNotEmpty())

        for (fact in facts) {
            assertTrue("Fact conceptId must start with c_phys_", fact.conceptId.startsWith("c_phys_"))
            assertTrue("Fact statement must be clear and non-empty", fact.statement.isNotBlank())
            assertTrue("Fact must cite NCERT Physics Class XI", fact.ncertSourceRef.contains("NCERT Physics Class XI"))
            assertTrue("Fact must be verified", fact.isVerified)
        }
    }

    /**
     * AUDIT GATE 7: PYQ Provenance & High-Yield Mappings
     */
    @Test
    fun test07_pyq_mappings_and_provenance() {
        val pyqs = PhysicsBatch1SeedData.getAllPyqMappings()
        val questionIds = PhysicsBatch1SeedData.getAllQuestions().map { it.first.id }.toSet()

        assertTrue("PYQ mappings must be present for NEET alignment", pyqs.isNotEmpty())

        for (pyq in pyqs) {
            assertTrue("PYQ questionId must match an authored question: ${pyq.questionId}", questionIds.contains(pyq.questionId))
            assertTrue("Exam name must be NEET-UG or AIPMT: ${pyq.examName}", pyq.examName in listOf("NEET-UG", "AIPMT"))
            assertTrue("Verified answer must be A, B, C, or D", pyq.verifiedAnswer in listOf("A", "B", "C", "D"))
            assertTrue("PYQ must be verified", pyq.isVerified)
            assertEquals("Verification status must be VERIFIED", "VERIFIED", pyq.verificationStatus)
        }
    }

    /**
     * AUDIT GATE 8: 30-Second Rapid Recall Revision Cards
     */
    @Test
    fun test08_rapid_recall_revision_cards() {
        val cards = PhysicsBatch1SeedData.getAllRevisionCards()
        val conceptIds = PhysicsBatch1SeedData.getAllConcepts().map { it.id }.toSet()

        assertTrue("Revision cards must be populated", cards.isNotEmpty())

        for (card in cards) {
            assertTrue("Card conceptId must exist: ${card.conceptId}", conceptIds.contains(card.conceptId))
            assertEquals("Card type must be SUMMARY_30_SEC", "SUMMARY_30_SEC", card.cardType)
            assertTrue("Core content must be bulleted and informative", card.coreContent.length > 30)
            assertTrue("High yield points must have at least 1 entry", card.highYieldPoints.isNotEmpty())
            assertTrue("Traps to avoid must be documented", card.trapsToAvoid.isNotEmpty())
            assertTrue("NCERT reference must cite NCERT Physics Class XI", card.ncertPageRef.contains("NCERT Physics Class XI"))
            assertEquals("Read time must be 30 seconds", 30, card.readTimeSeconds)
        }
    }

    /**
     * AUDIT GATE 9: Source Evidence & P0 Content Claims
     */
    @Test
    fun test09_source_evidence_and_p0_claims() {
        val evidenceList = PhysicsBatch1SeedData.getAllSourceEvidence()
        val claims = PhysicsBatch1SeedData.getAllContentClaims()

        assertTrue("Source evidence must be present", evidenceList.isNotEmpty())
        assertTrue("Content claims must be present", claims.isNotEmpty())

        for (evidence in evidenceList) {
            assertEquals("Source type must be NCERT", "NCERT", evidence.sourceType)
            assertTrue("Evidence text must not be blank", evidence.evidenceText.isNotBlank())
            assertEquals("Evidence status must be VERIFIED", "VERIFIED", evidence.evidenceStatus)
        }

        for (claim in claims) {
            assertEquals("Priority level must be P0", "P0", claim.priorityLevel)
            assertTrue("Claim text must not be blank", claim.claimText.isNotBlank())
            assertEquals("Claim must be SUPPORTED", "SUPPORTED", claim.verificationStatus)
        }
    }

    /**
     * AUDIT GATE 10: Assessment Core Pre-Configured Test Definitions
     */
    @Test
    fun test10_default_assessments_integrity() {
        val assessments = PhysicsBatch1SeedData.getDefaultAssessments()
        assertTrue("Assessments must include chapter diagnostics and grand assessment", assessments.size >= 7)

        val grandAssessment = assessments.find { it.assessmentType == AssessmentType.SUBJECT_TEST.name }
        assertNotNull("Grand Subject assessment must be configured", grandAssessment)
        assertEquals("Grand test must have 80 marks", 80, grandAssessment?.maximumMarks)
        assertEquals("Grand test must have 20 questions", 20, grandAssessment?.questionCount)
        assertEquals("NEET marks per question must be 4", 4, grandAssessment?.marksPerQuestion)
        assertEquals("NEET negative marks must be 1", 1, grandAssessment?.negativeMarks)

        for (test in assessments) {
            assertTrue("Test ID must start with test_phys_: ${test.id}", test.id.startsWith("test_phys_"))
            assertEquals("Subject ID must be subj_phys", "subj_phys", test.subjectId)
            assertEquals("Exam type must be NEET", "NEET", test.examType)
            assertEquals("Selection mode must be CURRICULUM", AssessmentSelectionMode.CURRICULUM.name, test.selectionMode)
            assertTrue("Must be published", test.isPublished)
        }
    }
}
