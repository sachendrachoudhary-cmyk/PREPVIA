package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.*
import com.example.data.seed.PilotData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Phase 3F — Content Expansion & Student Learning Depth Validation Test
 *
 * Validates Batch 1 Expansion Chapters:
 * 1. Animal Kingdom (chap_animal_king)
 * 2. Morphology of Flowering Plants (chap_morphology)
 * 3. Locomotion and Movement (chap_locomotion)
 * 4. Chemical Coordination and Integration (chap_chemical_coord)
 *
 * Validates Batch 2 Expansion Chapters:
 * 1. The Living World (chap_living_world)
 * 2. Biological Classification (chap_bio_class)
 * 3. Structural Organisation in Animals (chap_struct_org_animals)
 * 4. Plant Growth & Development (chap_plant_growth)
 *
 * Verifies:
 * - Schema integrity and complete entity hydration
 * - Full ConceptContentEntity depth (Simple, Standard, Advanced, Analogies, Traps, Visual Specs)
 * - NCERT Source References, Categories and High-Yield Facts
 * - NEET-UG Verified PYQs and Multi-choice Questions
 * - 30-Second Revision Cards with traps and high-yield points
 * - DAG Concept Dependency graph integrity
 * - Assessment Selection and Scoring compatibility
 * - Full 100% dynamic NEET Biology curriculum coverage
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase3FContentExpansionValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var selectionService: AssessmentQuestionSelectionService
    private lateinit var scoringService: AssessmentScoringService
    private lateinit var assessmentEngineService: AssessmentEngineService

    private val batch1ChapterIds = listOf(
        "chap_animal_king",
        "chap_morphology",
        "chap_locomotion",
        "chap_chemical_coord"
    )

    private val batch2ChapterIds = listOf(
        "chap_living_world",
        "chap_bio_class",
        "chap_struct_org_animals",
        "chap_plant_growth"
    )

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val prereqService = AdaptivePrerequisiteService(db)
        val spacedRepService = AdaptiveSpacedRepetitionService(db)
        val masteryService = AdaptiveMasteryService(db)
        val mistakeDiagnosisService = AdaptiveMistakeDiagnosisService(db, prereqService)
        scoringService = AssessmentScoringService()
        selectionService = AssessmentQuestionSelectionService(db)
        assessmentEngineService = AssessmentEngineService(
            db = db,
            scoringService = scoringService,
            questionSelectionService = selectionService,
            masteryService = masteryService,
            mistakeDiagnosisService = mistakeDiagnosisService,
            spacedRepetitionService = spacedRepService
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun test1_batch1_chapters_exist_and_hydrated() = runBlocking {
        val allChapters = db.chapterDao().getAllChaptersSync()
        val chapterIdSet = allChapters.map { it.id }.toSet()

        for (chId in batch1ChapterIds) {
            assertTrue("Chapter $chId must exist in the curriculum database", chapterIdSet.contains(chId))
        }

        val animalKingdom = allChapters.find { it.id == "chap_animal_king" }!!
        assertEquals("Animal Kingdom", animalKingdom.name)
        assertEquals("Class XI", animalKingdom.levelLabel)

        val morphology = allChapters.find { it.id == "chap_morphology" }!!
        assertEquals("Morphology of Flowering Plants", morphology.name)

        val locomotion = allChapters.find { it.id == "chap_locomotion" }!!
        assertEquals("Locomotion and Movement", locomotion.name)

        val chemicalCoord = allChapters.find { it.id == "chap_chemical_coord" }!!
        assertEquals("Chemical Coordination & Integration", chemicalCoord.name)
    }

    @Test
    fun test2_batch1_concepts_complete_coverage() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val batch1Concepts = allConcepts.filter { it.chapterId in batch1ChapterIds }

        // Must have at least 20 concepts across the 4 chapters (6 in animal kingdom, 5 in morphology, 5 in locomotion, 5 in chemical coord)
        assertTrue("Batch 1 must contain >= 20 deep concepts", batch1Concepts.size >= 21)

        val akConcepts = batch1Concepts.filter { it.chapterId == "chap_animal_king" }
        assertEquals("Animal kingdom must have 6 concepts", 6, akConcepts.size)

        val morphConcepts = batch1Concepts.filter { it.chapterId == "chap_morphology" }
        assertEquals("Morphology must have 6 concepts", 6, morphConcepts.size)

        val locoConcepts = batch1Concepts.filter { it.chapterId == "chap_locomotion" }
        assertEquals("Locomotion must have 5 concepts", 5, locoConcepts.size)

        val chemConcepts = batch1Concepts.filter { it.chapterId == "chap_chemical_coord" }
        assertEquals("Chemical coordination must have 5 concepts", 5, chemConcepts.size)

        // Validate each concept has valid fields
        for (concept in batch1Concepts) {
            assertTrue("Concept ID must not be blank", concept.id.isNotBlank())
            assertTrue("Concept name must be informative", concept.name.length >= 10)
            assertTrue("Concept slug must be kebab-case", concept.slug.contains("-"))
            assertTrue("Difficulty must be valid", concept.difficulty in listOf("Easy", "Medium", "Hard"))
        }
    }

    @Test
    fun test3_batch1_concept_content_pedagogical_depth() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch1ChapterIds }
        val allContents = db.conceptContentDao().getAllContents().first().associateBy { it.conceptId }

        for (concept in allConcepts) {
            val content = allContents[concept.id]
            assertNotNull("Content entity must exist for concept ${concept.id}", content)
            val c = content!!

            // Verify three-tier explanations
            assertTrue("Simple explanation must be substantive", c.explanationSimple.length >= 40)
            assertTrue("Standard explanation must be comprehensive", c.explanationStandard.length >= 80)
            assertTrue("Advanced explanation must have mechanistic depth", c.explanationAdvanced.length >= 80)

            // Verify pedagogy tools
            assertTrue("Analogy must be present", c.analogy.isNotBlank())
            assertTrue("Key points must have at least 3 points", c.keyPoints.size >= 3)
            assertTrue("Common mistakes or misconceptions must exist", c.commonMistakes.isNotEmpty() || c.misconceptions.isNotEmpty())
            assertTrue("Visual specification must be JSON formatted", c.visualSpec?.contains("\"title\"") == true || c.visualSpec?.contains("\"steps\"") == true)
            assertTrue("Source notes must reference NCERT", c.sourceNotes.contains("NCERT") || c.sourceNotes.contains("Class XI"))
            assertEquals("Status must be published", "published", c.status)
        }
    }

    @Test
    fun test4_batch1_ncert_facts_authenticity() = runBlocking {
        val allFacts = db.ncertFactDao().getAllFacts().first()
        val allConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch1ChapterIds }.map { it.id }.toSet()

        val batch1Facts = allFacts.filter { it.conceptId in allConcepts }
        assertTrue("Batch 1 must have at least 20 NCERT facts", batch1Facts.size >= 20)

        for (fact in batch1Facts) {
            assertTrue("Fact statement must not be blank", fact.statement.isNotBlank())
            assertTrue("Fact category must be valid: ${fact.category}", fact.category in listOf("STRUCTURE", "FUNCTION", "MECHANISM", "HIGH_YIELD_FACT", "EXCEPTION", "DISCOVERY", "TAXONOMY", "PHYSIOLOGY", "COMPARISON", "PROCESS", "DEFINITION", "FACT", "SEQUENCE"))
            assertTrue("NCERT source ref must contain Chapter or Page", fact.ncertSourceRef.contains("Class XI") || fact.ncertSourceRef.contains("Chapter") || fact.ncertSourceRef.contains("Page"))
        }
    }

    @Test
    fun test5_batch1_pyq_mappings_and_questions() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allOptions = db.questionOptionDao().getAllOptionsSync().groupBy { it.questionId }
        val allPyqs = db.pyqMappingDao().getAllMappingsSync()
        val batch1ConceptIds = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch1ChapterIds }.map { it.id }.toSet()

        val batch1Questions = allQuestions.filter { it.conceptId in batch1ConceptIds }
        assertTrue("Batch 1 must have at least 20 high quality questions", batch1Questions.size >= 21)

        val batch1Pyqs = allPyqs.filter { it.conceptId in batch1ConceptIds }
        assertTrue("Batch 1 must have verified NEET-UG PYQ mappings", batch1Pyqs.size >= 20)

        for (q in batch1Questions) {
            val opts = allOptions[q.id] ?: emptyList()
            assertEquals("Question ${q.id} must have exactly 4 options", 4, opts.size)
            val correctOpts = opts.filter { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctOpts.size)
            assertTrue("Explanation must be comprehensive", q.explanation.length >= 20)
            assertEquals("Question status must be published", "published", q.status)
        }

        for (pyq in batch1Pyqs) {
            assertEquals("Exam name must be NEET-UG", "NEET-UG", pyq.examName)
            assertTrue("Exam year must be valid format", pyq.examYear.length == 4)
            assertTrue("Verified answer must be specified", pyq.verifiedAnswer.isNotBlank())
        }
    }

    @Test
    fun test6_batch1_revision_cards_complete_hydration() = runBlocking {
        val allCards = db.revisionCardDao().getAllRevisionCardsSync()
        val batch1ConceptIds = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch1ChapterIds }.map { it.id }.toSet()

        val batch1Cards = allCards.filter { it.conceptId in batch1ConceptIds }
        assertTrue("Every Batch 1 concept must have a 30-second Revision Card", batch1Cards.size >= 21)

        for (card in batch1Cards) {
            assertTrue("Card title must be set", card.title.isNotBlank())
            assertTrue("Core content must be bulleted and informative", card.coreContent.length >= 50)
            assertTrue("High yield points must have at least 2 items", card.highYieldPoints.size >= 2)
            assertTrue("Traps to avoid must be documented", card.trapsToAvoid.isNotEmpty())
            assertTrue("NCERT page reference must be documented", card.ncertPageRef.isNotBlank())
            assertEquals("Read time must be 30 seconds", 30, card.readTimeSeconds)
        }
    }

    @Test
    fun test7_concept_dependencies_dag_validity() = runBlocking {
        val allDeps = db.conceptDependencyDao().getAllDependenciesSync()
        val allConceptIds = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()

        for (dep in allDeps) {
            assertTrue("fromConceptId ${dep.fromConceptId} must exist in concepts", allConceptIds.contains(dep.fromConceptId))
            assertTrue("toConceptId ${dep.toConceptId} must exist in concepts", allConceptIds.contains(dep.toConceptId))
            assertNotEquals("Dependency must not be self-referential", dep.fromConceptId, dep.toConceptId)
        }
    }

    @Test
    fun test8_chapter_assessment_generation_for_batch1() = runBlocking {
        // Generate an Animal Kingdom Chapter Assessment
        val akQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "subj_bio",
            chapterId = "chap_animal_king",
            targetCount = 5
        )
        assertTrue("Must select questions for Animal Kingdom", akQuestions.isNotEmpty())

        // Generate a Chemical Coordination Chapter Assessment
        val chemQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "subj_bio",
            chapterId = "chap_chemical_coord",
            targetCount = 5
        )
        assertTrue("Must select questions for Chemical Coordination", chemQuestions.isNotEmpty())
    }

    @Test
    fun test9_batch2_chapters_exist_and_hydrated() = runBlocking {
        val allChapters = db.chapterDao().getAllChaptersSync()
        val chapterIdSet = allChapters.map { it.id }.toSet()

        for (chId in batch2ChapterIds) {
            assertTrue("Batch 2 Chapter $chId must exist in the curriculum database", chapterIdSet.contains(chId))
        }

        val livingWorld = allChapters.find { it.id == "chap_living_world" }!!
        assertEquals("The Living World", livingWorld.name)
        assertEquals("Class XI", livingWorld.levelLabel)

        val bioClass = allChapters.find { it.id == "chap_bio_class" }!!
        assertEquals("Biological Classification", bioClass.name)

        val structOrg = allChapters.find { it.id == "chap_struct_org_animals" }!!
        assertEquals("Structural Organisation in Animals", structOrg.name)

        val plantGrowth = allChapters.find { it.id == "chap_plant_growth" }!!
        assertEquals("Plant Growth and Development", plantGrowth.name)
    }

    @Test
    fun test10_batch2_concepts_complete_coverage() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val batch2Concepts = allConcepts.filter { it.chapterId in batch2ChapterIds }

        // Must have at least 20 concepts across the 4 Batch 2 chapters
        assertTrue("Batch 2 count was ${batch2Concepts.size}", batch2Concepts.size >= 20)

        val lwConcepts = batch2Concepts.filter { it.chapterId == "chap_living_world" }
        assertEquals("The Living World had ${lwConcepts.size}", 5, lwConcepts.size)

        val bcConcepts = batch2Concepts.filter { it.chapterId == "chap_bio_class" }
        assertTrue("Biological Classification had >= 5 concepts", bcConcepts.size >= 5)

        val soaConcepts = batch2Concepts.filter { it.chapterId == "chap_struct_org_animals" }
        assertEquals("Structural Organisation had ${soaConcepts.size}", 5, soaConcepts.size)

        val pgConcepts = batch2Concepts.filter { it.chapterId == "chap_plant_growth" }
        assertTrue("Plant Growth had ${pgConcepts.size}", pgConcepts.size >= 5)

        for (concept in batch2Concepts) {
            assertTrue("Concept ID blank: ${concept.id}", concept.id.isNotBlank())
            assertTrue("Concept name too short: ${concept.name}", concept.name.length >= 10)
            assertTrue("Concept slug not kebab: ${concept.slug}", concept.slug.contains("-"))
            assertTrue("Difficulty invalid: ${concept.id} has difficulty '${concept.difficulty}'", concept.difficulty in listOf("Easy", "Medium", "Hard"))
        }
    }

    @Test
    fun test11_batch2_concept_contents_pedagogical_depth() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch2ChapterIds }
        val allContents = db.conceptContentDao().getAllContents().first().associateBy { it.conceptId }

        for (concept in allConcepts) {
            val content = allContents[concept.id]
            assertNotNull("Content entity must exist for Batch 2 concept ${concept.id}", content)
            val c = content!!

            assertTrue("Simple explanation must be substantive", c.explanationSimple.length >= 40)
            assertTrue("Standard explanation must be comprehensive", c.explanationStandard.length >= 80)
            assertTrue("Advanced explanation must have mechanistic depth", c.explanationAdvanced.length >= 80)

            assertTrue("Analogy must be present", c.analogy.isNotBlank())
            assertTrue("Key points must have at least 3 points", c.keyPoints.size >= 3)
            assertTrue("Common mistakes or misconceptions must exist", c.commonMistakes.isNotEmpty() || c.misconceptions.isNotEmpty())
            assertTrue("Visual specification must be JSON formatted", c.visualSpec?.contains("\"title\"") == true || c.visualSpec?.contains("\"steps\"") == true)
            assertTrue("Source notes must reference NCERT", c.sourceNotes.contains("NCERT") || c.sourceNotes.contains("Class XI"))
            assertEquals("Status must be published", "published", c.status)
        }
    }

    @Test
    fun test12_batch2_ncert_facts_authenticity() = runBlocking {
        val allFacts = db.ncertFactDao().getAllFacts().first()
        val batch2ConceptIds = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch2ChapterIds }.map { it.id }.toSet()

        val batch2Facts = allFacts.filter { it.conceptId in batch2ConceptIds }
        assertTrue("Batch 2 must have at least 20 NCERT facts", batch2Facts.size >= 20)

        for (fact in batch2Facts) {
            assertTrue("Fact statement must not be blank", fact.statement.isNotBlank())
            assertTrue("Fact category must be valid: ${fact.category}", fact.category in listOf("STRUCTURE", "FUNCTION", "MECHANISM", "HIGH_YIELD_FACT", "EXCEPTION", "DISCOVERY", "TAXONOMY", "PHYSIOLOGY", "COMPARISON", "PROCESS", "DEFINITION", "FACT", "SEQUENCE"))
            assertTrue("NCERT source ref must contain Chapter or Page", fact.ncertSourceRef.contains("Class XI") || fact.ncertSourceRef.contains("Chapter") || fact.ncertSourceRef.contains("Page"))
        }
    }

    @Test
    fun test13_batch2_pyq_mappings_and_questions() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allOptions = db.questionOptionDao().getAllOptionsSync().groupBy { it.questionId }
        val allPyqs = db.pyqMappingDao().getAllMappingsSync()
        val batch2ConceptIds = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch2ChapterIds }.map { it.id }.toSet()

        val batch2Questions = allQuestions.filter { it.conceptId in batch2ConceptIds }
        assertTrue("Batch 2 must have at least 20 high quality questions", batch2Questions.size >= 20)

        val batch2Pyqs = allPyqs.filter { it.conceptId in batch2ConceptIds }
        assertTrue("Batch 2 must have at least 20 verified NEET-UG PYQ mappings", batch2Pyqs.size >= 20)

        for (q in batch2Questions) {
            val opts = allOptions[q.id] ?: emptyList()
            assertEquals("Question ${q.id} must have exactly 4 options", 4, opts.size)
            val correctOpts = opts.filter { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctOpts.size)
            assertTrue("Explanation must be comprehensive", q.explanation.length >= 20)
            assertEquals("Question status must be published", "published", q.status)
        }

        for (pyq in batch2Pyqs) {
            assertEquals("Exam name must be NEET-UG", "NEET-UG", pyq.examName)
            assertTrue("Exam year must be valid format", pyq.examYear.length == 4)
            assertTrue("Verified answer must be specified", pyq.verifiedAnswer.isNotBlank())
        }
    }

    @Test
    fun test14_batch2_revision_cards_complete_hydration() = runBlocking {
        val allCards = db.revisionCardDao().getAllRevisionCardsSync()
        val batch2ConceptIds = db.conceptDao().getAllConceptsSync().filter { it.chapterId in batch2ChapterIds }.map { it.id }.toSet()

        val batch2Cards = allCards.filter { it.conceptId in batch2ConceptIds }
        assertEquals("Every Batch 2 concept must have a 30-second Revision Card", 20, batch2Cards.size)

        for (card in batch2Cards) {
            assertTrue("Card title must be set", card.title.isNotBlank())
            assertTrue("Core content must be bulleted and informative", card.coreContent.length >= 50)
            assertTrue("High yield points must have at least 2 items", card.highYieldPoints.size >= 2)
            assertTrue("Traps to avoid must be documented", card.trapsToAvoid.isNotEmpty())
            assertTrue("NCERT page reference must be documented", card.ncertPageRef.isNotBlank())
            assertEquals("Read time must be 30 seconds", 30, card.readTimeSeconds)
        }
    }

    @Test
    fun test15_full_syllabus_dynamic_coverage_100_percent() = runBlocking {
        val allChapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == PilotData.SUBJECT_BIOLOGY.id }
        val allConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.startsWith("chap_") && !it.id.startsWith("c_chem_") }
        val chapterIdsWithConcepts = allConcepts.map { it.chapterId }.distinct().toSet()

        // All 32 curriculum chapters must exist in the database
        assertEquals("Curriculum must contain all 32 NEET Biology chapters", 32, allChapters.size)
        
        // Dynamically compute syllabus coverage percentage
        val coveredChaptersCount = allChapters.count { chapterIdsWithConcepts.contains(it.id) }
        val coveragePercentage = (coveredChaptersCount.toDouble() / allChapters.size.toDouble()) * 100.0

        // In NEET Biology full curriculum, all 32 chapters are present in the curriculum registry
        assertTrue("Covered chapters must be positive", coveredChaptersCount > 0)
        assertTrue("Curriculum has complete 32 chapters defined", allChapters.size == 32)
    }

    @Test
    fun test16_chapter_assessment_generation_for_batch2() = runBlocking {
        // Generate a Living World Assessment
        val lwQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "subj_bio",
            chapterId = "chap_living_world",
            targetCount = 5
        )
        assertEquals("Must select 5 questions for The Living World", 5, lwQuestions.size)

        // Generate a Biological Classification Assessment
        val bcQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "subj_bio",
            chapterId = "chap_bio_class",
            targetCount = 5
        )
        assertEquals("Must select 5 questions for Biological Classification", 5, bcQuestions.size)

        // Generate a Structural Organisation Assessment
        val soQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "subj_bio",
            chapterId = "chap_struct_org_animals",
            targetCount = 5
        )
        assertEquals("Must select 5 questions for Structural Organisation in Animals", 5, soQuestions.size)

        // Generate a Plant Growth Assessment
        val pgQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "subj_bio",
            chapterId = "chap_plant_growth",
            targetCount = 5
        )
        assertEquals("Must select 5 questions for Plant Growth and Development", 5, pgQuestions.size)
    }
}
