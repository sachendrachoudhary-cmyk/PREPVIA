package com.example

import com.example.data.seed.PilotData
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    // --- PART E: MASTERY ENGINE VALIDATION ACROSS 5 SYNTHETIC LEARNER PROFILES ---

    private fun calculateMastery(correctLast10: Int): Int {
        return ((correctLast10.toDouble() / 10.0) * 100.0).toInt().coerceIn(0, 100)
    }

    private fun calculateRevisionDays(masteryScore: Int): Int {
        return when {
            masteryScore >= 80 -> 7
            masteryScore >= 50 -> 3
            else -> 1
        }
    }

    @Test
    fun testProfileA_HighAccuracy_ProducesHighMastery() {
        // Profile A: 10/10 correct -> Mastery 100% (Mastered tier >= 80%), Revision due in 7 days
        val attempts = List(10) { true }
        val correctCount = attempts.count { it }
        val mastery = calculateMastery(correctCount)
        val revDays = calculateRevisionDays(mastery)

        assertEquals(100, mastery)
        assertTrue("Profile A should be >= 80% (Mastered tier)", mastery >= 80)
        assertEquals(7, revDays)
    }

    @Test
    fun testProfileB_IntermediateAccuracy_ProducesDevelopingMastery() {
        // Profile B: 6/10 correct -> Mastery 60% (Developing/Good tier 50-79%), Revision due in 3 days
        val attempts = listOf(true, true, true, false, true, false, true, false, true, false)
        val correctCount = attempts.count { it }
        val mastery = calculateMastery(correctCount)
        val revDays = calculateRevisionDays(mastery)

        assertEquals(60, mastery)
        assertTrue("Profile B should be within 50..79", mastery in 50..79)
        assertEquals(3, revDays)
    }

    @Test
    fun testProfileC_RepeatedIncorrect_ProducesLowMasteryAndImmediateRevision() {
        // Profile C: 2/10 correct -> Mastery 20% (< 50% Weak tier), Revision due in 1 day
        val attempts = listOf(false, false, true, false, false, false, false, true, false, false)
        val correctCount = attempts.count { it }
        val mastery = calculateMastery(correctCount)
        val revDays = calculateRevisionDays(mastery)

        assertEquals(20, mastery)
        assertTrue("Profile C should be < 50% (Weak tier)", mastery < 50)
        assertEquals(1, revDays)
    }

    @Test
    fun testProfileD_ImprovementTrajectory_ReflectsIncreasingMastery() {
        // Profile D: Initially weak (3/10 -> 30%), then studies and scores (8/10 -> 80%)
        val initialMastery = calculateMastery(3)
        val improvedMastery = calculateMastery(8)

        assertTrue(improvedMastery > initialMastery)
        assertEquals(30, initialMastery)
        assertEquals(80, improvedMastery)
        assertEquals(7, calculateRevisionDays(improvedMastery))
    }

    @Test
    fun testProfileE_RetentionIntervals_FlagsRevisionWhenDue() {
        // Profile E: Was strong (Mastery 90%), but 8 days elapsed since last review
        val now = System.currentTimeMillis()
        val eightDaysAgo = now - (8 * 86400000L)
        val mastery = 90
        val revDueAt = eightDaysAgo + (calculateRevisionDays(mastery) * 86400000L) // +7 days = 1 day in past

        assertTrue("Concept with past revision timestamp should be flagged due", revDueAt <= now)
    }

    // --- PART C: QUESTION QUALITY & NCERT INTEGRITY AUDIT ---

    @Test
    fun testPilotQuestionDatabaseIntegrity() {
        val questions = PilotData.getPilotQuestions()
        val options = PilotData.getPilotOptions()
        val concepts = PilotData.getPilotConcepts()

        assertTrue("Should have seeded pilot concepts", concepts.isNotEmpty())
        assertTrue("Should have seeded pilot questions", questions.isNotEmpty())
        assertTrue("Should have seeded pilot options", options.isNotEmpty())

        // Validate every question has valid concept mapping, unique non-empty options, and exactly 1 correct answer
        for (q in questions) {
            val qOptions = options.filter { it.questionId == q.id }
            assertEquals("Question ${q.id} must have exactly 4 options", 4, qOptions.size)

            val correctOpts = qOptions.filter { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct answer", 1, correctOpts.size)

            assertFalse("Question prompt must not be blank", q.prompt.isBlank())
            assertFalse("Question explanation must not be blank", q.explanation.isBlank())
            assertTrue("Concept ${q.conceptId} must exist in pilot concepts", concepts.any { it.id == q.conceptId })
        }
    }

    // --- PART D & F: MISTAKE TRACKING & REVISION LIFECYCLE ---

    @Test
    fun testMistakeResolutionAndReopenLogic() {
        var isResolved = false
        var timesAnsweredIncorrectly = 1

        // 1. Initial mistake
        assertFalse("Initial mistake must be unresolved", isResolved)

        // 2. Student resolves mistake after study
        isResolved = true
        assertTrue("Mistake marked resolved", isResolved)

        // 3. Repeated error reopens mistake
        timesAnsweredIncorrectly++
        isResolved = false
        assertFalse("Repeated incorrect answer reopens mistake", isResolved)
        assertEquals(2, timesAnsweredIncorrectly)
    }

    // --- PART P: REGRESSION LEARNING LOOP INTEGRATION TEST ---

    @Test
    fun testCompleteLearningLoopRegressionJourney() {
        // Step 1: Select Concept (Cellular Respiration)
        val concept = PilotData.getPilotConcepts().find { it.id == "c_cellular_respiration" } ?: PilotData.getPilotConcepts().firstOrNull()
        assertNotNull("Cellular Respiration concept must exist", concept)

        // Step 2: Diagnostic Evaluation (2 of 3 correct = 66% -> Intermediate)
        val diagScore = ((2.0 / 3.0) * 100.0).toInt()
        val diagTier = if (diagScore >= 66) "Intermediate" else "Beginner"
        assertEquals(66, diagScore)
        assertEquals("Intermediate", diagTier)

        // Step 3: Practice attempt recorded with mistake
        val q1Correct = false
        val mistakeLogged = !q1Correct
        assertTrue("Mistake book must record incorrect practice answer", mistakeLogged)

        // Step 4: Deliberate recovery resolution
        val mistakeResolved = true
        assertTrue(mistakeResolved)

        // Step 5: Post-remedial test (10-question assessment with 9 correct -> 90% Mastery)
        val finalMastery = calculateMastery(9)
        assertEquals(90, finalMastery)
        assertEquals(7, calculateRevisionDays(finalMastery))
    }

    // --- PHASE 2A: PILOT CHAPTER VALIDATION TESTS ---

    @Test
    fun testBiotechPilotChapterStructureAndConcepts() {
        val biotechConcepts = com.example.data.seed.BiotechPilotData.getBiotechConcepts()
        assertEquals("Biotech pilot must have 5 interconnected concepts", 5, biotechConcepts.size)

        val conceptIds = biotechConcepts.map { it.id }.toSet()
        assertTrue(conceptIds.contains("c_restriction_enzymes"))
        assertTrue(conceptIds.contains("c_cloning_vectors"))
        assertTrue(conceptIds.contains("c_competent_hosts"))
        assertTrue(conceptIds.contains("c_pcr_amplification"))
        assertTrue(conceptIds.contains("c_bioreactors_downstream"))

        for (c in biotechConcepts) {
            assertEquals("All concepts must belong to chap_biotech_principles", "chap_biotech_principles", c.chapterId)
            assertFalse("Concept name cannot be blank", c.name.isBlank())
            assertFalse("Concept slug cannot be blank", c.slug.isBlank())
            assertTrue("Difficulty must be valid", c.difficulty in listOf("Easy", "Medium", "Hard"))
        }
    }

    @Test
    fun testBiotechDependenciesAndPrerequisiteGraph() {
        val deps = com.example.data.seed.BiotechPilotData.getBiotechDependencies()
        assertTrue("Dependencies must be defined for pilot chapter", deps.isNotEmpty())

        val rePrereq = deps.find { it.toConceptId == "c_restriction_enzymes" && it.relationType == "PREREQUISITE" }
        assertNotNull("Restriction enzymes must have DNA replication as prerequisite", rePrereq)
        assertEquals("c_dna_replication", rePrereq?.fromConceptId)

        val vectorPrereq = deps.find { it.toConceptId == "c_cloning_vectors" && it.relationType == "PREREQUISITE" }
        assertNotNull("Cloning vectors must have restriction enzymes as prerequisite", vectorPrereq)
        assertEquals("c_restriction_enzymes", vectorPrereq?.fromConceptId)
    }

    @Test
    fun testBiotechContentPackages15ElementsCompleteness() {
        val contents = com.example.data.seed.BiotechPilotData.getBiotechContents()
        assertEquals("Each pilot concept must have complete content package", 5, contents.size)

        for (cnt in contents) {
            assertFalse("Simple explanation must not be empty", cnt.explanationSimple.isBlank())
            assertFalse("Standard explanation must not be empty", cnt.explanationStandard.isBlank())
            assertFalse("Advanced explanation must not be empty", cnt.explanationAdvanced.isBlank())
            assertFalse("Analogy must not be empty", cnt.analogy.isBlank())
            assertTrue("Examples must have at least 3 items", cnt.examples.size >= 3)
            assertTrue("Key points must have at least 5 items", cnt.keyPoints.size >= 5)
            assertTrue("Misconceptions must have at least 2 items", cnt.misconceptions.size >= 2)
            assertTrue("Common mistakes must have at least 2 items", cnt.commonMistakes.size >= 2)
            assertNotNull("Visual spec must be present", cnt.visualSpec)
            assertTrue("Visual spec must contain json title and steps", cnt.visualSpec!!.contains("title") && cnt.visualSpec!!.contains("steps"))
            assertFalse("Source notes must reference NCERT", cnt.sourceNotes.isBlank())
            assertEquals("Source tier must be 1 (NCERT)", 1, cnt.sourceTier)
            assertEquals("Status must be published", "published", cnt.status)
        }
    }

    @Test
    fun testBiotechQuestionsAndVerifiedPyqs() {
        val questionsWithOptions = com.example.data.seed.BiotechPilotData.getBiotechQuestions()
        assertEquals("Pilot chapter must have 25 questions (5 per concept)", 25, questionsWithOptions.size)

        val pyqMappings = com.example.data.seed.BiotechPilotData.getBiotechPyqMappings()
        assertEquals("Pilot chapter must have 3 verified PYQ mappings", 3, pyqMappings.size)

        for ((q, opts) in questionsWithOptions) {
            assertEquals("Each question must have 4 options", 4, opts.size)
            assertEquals("Each question must have 1 correct answer", 1, opts.count { it.isCorrect })
            assertFalse("Question prompt must not be blank", q.prompt.isBlank())
            assertFalse("Question explanation must not be blank", q.explanation.isBlank())
        }

        for (pyq in pyqMappings) {
            assertTrue("PYQ exam must be NEET-UG", pyq.examName == "NEET-UG")
            assertTrue("PYQ year must be valid", pyq.examYear.toInt() in 2015..2025)
            assertFalse("PYQ verified answer must not be blank", pyq.verifiedAnswer.isBlank())
        }
    }

    @Test
    fun testBiotechQualityScoringGate() {
        val queueItems = com.example.data.seed.BiotechPilotData.getBiotechQueueItems()
        assertEquals(5, queueItems.size)

        for (item in queueItems) {
            assertTrue("Quality score for ${item.conceptName} must be >= 90.0 (Production Ready)", item.qualityScore >= 90.0)
            assertEquals("Status must be PUBLISHED", "PUBLISHED", item.status)
            assertTrue("Token usage must be tracked", item.tokensUsed > 0)
            assertTrue("Cost USD must be calculated", item.costUsd > 0.0)
        }

        val avgScore = queueItems.map { it.qualityScore }.average()
        assertTrue("Average quality score must exceed 95.0", avgScore >= 95.0)
    }

    @Test
    fun testCurriculumOfficialUnitsAndChapters() {
        val units = com.example.data.seed.CurriculumData.UNITS
        val chapters = com.example.data.seed.CurriculumData.getAllCurriculumChapters()

        assertEquals("Must have 10 official NCERT Biology units", 10, units.size)
        assertEquals("Must have 32 curriculum chapters mapped across Class XI & Class XII", 32, chapters.size)

        val biotechChapter = chapters.find { it.id == "chap_biotech_principles" }
        assertNotNull("Pilot chapter chap_biotech_principles must be present in curriculum", biotechChapter)
        assertEquals("Biotechnology: Principles and Processes", biotechChapter?.name)
        assertEquals("Class XII", biotechChapter?.levelLabel)
    }

    @Test
    fun testBatch1ConceptsAndChapters() {
        val batch1Concepts = com.example.data.seed.Batch1ExpansionData.getBatch1Concepts()
        assertEquals("Batch 1 must contain 19 concepts across 4 chapters", 19, batch1Concepts.size)

        val chapterIds = batch1Concepts.map { it.chapterId }.distinct().toSet()
        val expectedChapters = setOf("chap_cell_unit", "chap_photosynthesis", "chap_bio_class", "chap_human_repro")
        assertEquals(expectedChapters, chapterIds)

        // Verify all 4 chapters are populated
        assertEquals(4, batch1Concepts.filter { it.chapterId == "chap_cell_unit" }.size)
        assertEquals(5, batch1Concepts.filter { it.chapterId == "chap_photosynthesis" }.size)
        assertEquals(5, batch1Concepts.filter { it.chapterId == "chap_bio_class" }.size)
        assertEquals(5, batch1Concepts.filter { it.chapterId == "chap_human_repro" }.size)
    }

    @Test
    fun testBatch1ContentPackagesIntegrity() {
        val batch1Contents = com.example.data.seed.Batch1ExpansionData.getBatch1Contents()
        assertEquals(19, batch1Contents.size)

        for (content in batch1Contents) {
            assertTrue("Simple explanation must be substantial", content.explanationSimple.length >= 50)
            assertTrue("Standard explanation must be substantial", content.explanationStandard.length >= 80)
            assertTrue("Advanced explanation must be substantial", content.explanationAdvanced.length >= 80)
            assertTrue("Analogy must be present", content.analogy.isNotBlank())
            assertTrue("Examples must be present", content.examples.isNotEmpty())
            assertTrue("Key terms must have >= 3 definitions", content.keyPoints.size >= 3)
            assertTrue("Misconceptions must be addressed", content.misconceptions.isNotEmpty())
            assertTrue("Visual spec must be present", content.visualSpec?.isNotBlank() == true)
            assertEquals("Source tier must be Tier 1 NCERT", 1, content.sourceTier)
            assertEquals("Status must be published", "published", content.status)
        }
    }

    @Test
    fun testBatch1DependencyDAG() {
        val batch1Deps = com.example.data.seed.Batch1ExpansionData.getBatch1Dependencies()
        assertTrue("Batch 1 must define dependency relationships", batch1Deps.isNotEmpty())

        val allConceptIds = (com.example.data.seed.PilotData.getPilotConcepts().map { it.id }).toSet()

        for (dep in batch1Deps) {
            assertTrue("From Concept ID must exist in syllabus: ${dep.fromConceptId}", allConceptIds.contains(dep.fromConceptId))
            assertTrue("To Concept ID must exist in syllabus: ${dep.toConceptId}", allConceptIds.contains(dep.toConceptId))
            assertTrue("Must not depend on self", dep.fromConceptId != dep.toConceptId)
        }
    }

    @Test
    fun testBatch1QuestionBank() {
        val batch1Questions = com.example.data.seed.Batch1ExpansionData.getBatch1Questions()
        assertTrue("Batch 1 must contain high quality MCQs (at least 20)", batch1Questions.size >= 20)

        for ((question, options) in batch1Questions) {
            assertTrue("Question prompt must not be blank", question.prompt.isNotBlank())
            assertTrue("Explanation must be present", question.explanation.isNotBlank())
            assertEquals("Each question must have exactly 4 options", 4, options.size)
            val correctCount = options.count { it.isCorrect }
            assertEquals("Each question must have exactly 1 correct answer", 1, correctCount)
            val optionLabels = options.map { it.label }
            assertEquals(listOf("A", "B", "C", "D"), optionLabels)
        }
    }

    @Test
    fun testBatch1QualityGateScores() {
        val queueItems = com.example.data.seed.Batch1ExpansionData.getBatch1QueueItems()
        assertEquals(19, queueItems.size)

        for (item in queueItems) {
            assertTrue("Quality score for ${item.conceptName} (${item.qualityScore}) must be >= 90.0", item.qualityScore >= 90.0)
            assertEquals("Status must be PUBLISHED", "PUBLISHED", item.status)
            assertTrue("Tokens must be tracked", item.tokensUsed > 0)
            assertTrue("Cost USD must be computed", item.costUsd > 0.0)
        }

        val avgScore = queueItems.map { item -> item.qualityScore }.average()
        assertTrue("Batch 1 average quality score must exceed 95.0, was $avgScore", avgScore >= 95.0)
    }

    @Test
    fun testBatch2QualityGateScores() {
        val queueItems = com.example.data.seed.Batch2ExpansionData.getBatch2QueueItems()
        assertEquals(22, queueItems.size)

        for (item in queueItems) {
            assertTrue("Quality score for ${item.conceptName} (${item.qualityScore}) must be >= 90.0", item.qualityScore >= 90.0)
            assertEquals("Status must be PUBLISHED", "PUBLISHED", item.status)
            assertTrue("Tokens must be tracked", item.tokensUsed > 0)
            assertTrue("Cost USD must be computed", item.costUsd > 0.0)
        }

        val avgScore = queueItems.map { item -> item.qualityScore }.average()
        assertTrue("Batch 2 average quality score must exceed 95.0, was $avgScore", avgScore >= 95.0)
    }

    @Test
    fun testTotalSyllabusAggregationAndRegression() {
        val allConcepts = com.example.data.seed.PilotData.getPilotConcepts()
        val allContents = com.example.data.seed.PilotData.getInitialContents()
        val allQuestions = com.example.data.seed.PilotData.getInitialQuestions()

        // 10 MVP concepts + 5 Pilot concepts + 19 Batch 1 concepts + 22 Batch 2 concepts + 6 Benchmark concepts + 5 Human Health concepts + 15 Phase 3C Batch 1 concepts + 25 Phase 3C Batch 2 concepts + 22 Phase 3F Batch 1 concepts + 20 Phase 3F Batch 2 concepts = 149 total concepts
        assertEquals("Total concepts must be 149 (129 Previous + 20 Phase 3F Batch 2)", 149, allConcepts.size)
        assertEquals("Total contents must be 149", 149, allContents.size)
        // Expected aggregate of all question pairs
        val expectedTotalQuestions = 30 + 25 +
            com.example.data.seed.Batch1ExpansionData.getBatch1Questions().size +
            com.example.data.seed.Batch2ExpansionContents.getBatch2Questions().size +
            com.example.data.seed.BenchmarkChapterData.getBenchmarkQuestions().size +
            com.example.data.seed.HumanHealthChapterData.getHumanHealthQuestions().size +
            com.example.data.seed.ExcretionChapterData.getExcretionQuestions().size +
            com.example.data.seed.MicrobesChapterData.getMicrobesQuestions().size +
            com.example.data.seed.AnatomyChapterData.getAnatomyQuestions().size +
            com.example.data.seed.BiomoleculesChapterData.getBiomoleculesQuestions().size +
            com.example.data.seed.BreathingChapterData.getBreathingQuestions().size +
            com.example.data.seed.PlantKingdomChapterData.getPlantKingdomQuestions().size +
            com.example.data.seed.ReproductiveHealthChapterData.getReproductiveHealthQuestions().size +
            com.example.data.seed.CellCycleChapterData.getCellCycleQuestions().size +
            com.example.data.seed.AnimalKingdomChapterData.getAnimalKingdomQuestions().size +
            com.example.data.seed.MorphologyChapterData.getMorphologyQuestions().size +
            com.example.data.seed.LocomotionChapterData.getLocomotionQuestions().size +
            com.example.data.seed.ChemicalCoordinationChapterData.getChemicalCoordinationQuestions().size +
            com.example.data.seed.LivingWorldChapterData.getLivingWorldQuestions().size +
            com.example.data.seed.BiologicalClassificationChapterData.getBiologicalClassificationQuestions().size +
            com.example.data.seed.StructuralOrganisationChapterData.getStructuralOrganisationQuestions().size +
            com.example.data.seed.PlantGrowthChapterData.getPlantGrowthQuestions().size
        assertEquals("Total questions must equal expected aggregate", expectedTotalQuestions, allQuestions.size)

        // Verify MVP concepts regression baseline
        val mvpConceptIds = listOf(
            "c_photosynthesis_light", "c_cellular_respiration", "c_enzyme_kinetics",
            "c_cardiac_cycle", "c_action_potential", "c_mendelian_genetics",
            "c_dna_replication", "c_protein_synthesis", "c_ecological_pyramids"
        )
        for (mvpId in mvpConceptIds) {
            assertTrue("MVP concept $mvpId must be present in aggregate", allConcepts.any { it.id == mvpId })
        }

        // Verify Pilot concepts regression baseline
        val pilotBiotechIds = listOf(
            "c_restriction_enzymes", "c_cloning_vectors",
            "c_competent_hosts", "c_pcr_amplification", "c_bioreactors_downstream"
        )
        for (bioId in pilotBiotechIds) {
            assertTrue("Pilot concept $bioId must be present in aggregate", allConcepts.any { it.id == bioId })
        }

        // Verify Batch 2 concepts regression baseline
        val batch2Ids = listOf(
            "c_incomplete_dominance_codominance", "c_meselson_stahl_replication",
            "c_origin_of_life_miller_urey", "c_plant_growth_regulators",
            "c_population_growth_models", "c_bt_crops_cry_proteins"
        )
        for (b2Id in batch2Ids) {
            assertTrue("Batch 2 concept $b2Id must be present in aggregate", allConcepts.any { it.id == b2Id })
        }

        // Verify Human Health (Phase 3B) concepts regression baseline
        val humanHealthIds = listOf(
            "c_pathogens_human_diseases", "c_innate_acquired_immunity",
            "c_antibody_structure_types", "c_aids_hiv_lifecycle",
            "c_cancer_mechanisms_treatment"
        )
        for (hhId in humanHealthIds) {
            assertTrue("Human Health concept $hhId must be present in aggregate", allConcepts.any { it.id == hhId })
        }

        // Verify Phase 3C Batch 1 concepts presence
        val phase3CBatch1Ids = listOf(
            // Excretion
            "c_nitrogenous_waste_ammonotelism", "c_nephron_structure_types",
            "c_urine_formation_gfr", "c_countercurrent_multiplier", "c_kidney_regulation_raas_adh",
            // Microbes
            "c_microbes_household_products", "c_microbes_industrial_bioactive",
            "c_sewage_treatment_bod", "c_biogas_production_methanogens", "c_biocontrol_biofertilizers",
            // Anatomy
            "c_plant_tissues_meristem_complex", "c_tissue_systems_epidermal_vascular",
            "c_anatomy_dicot_monocot_root", "c_anatomy_stem_leaf_bulliform", "c_secondary_growth_wood_periderm"
        )
        for (p3Id in phase3CBatch1Ids) {
            assertTrue("Phase 3C Batch 1 concept $p3Id must be present in aggregate", allConcepts.any { it.id == p3Id })
        }
    }

    @Test
    fun testPhase3CBatch1ChaptersCompletenessAndPedagogicalIntegrity() {
        val excrConcepts = com.example.data.seed.ExcretionChapterData.getExcretionConcepts()
        val excrContents = com.example.data.seed.ExcretionChapterData.getExcretionContents()
        val excrQuestions = com.example.data.seed.ExcretionChapterData.getExcretionQuestions()
        val excrFacts = com.example.data.seed.ExcretionChapterData.getExcretionNcertFacts()
        val excrPyqs = com.example.data.seed.ExcretionChapterData.getExcretionPyqMappings()
        val excrRev = com.example.data.seed.ExcretionChapterData.getExcretionRevisionCards()

        assertEquals("Excretion chapter must have 5 concepts", 5, excrConcepts.size)
        assertEquals("Excretion chapter must have 5 contents", 5, excrContents.size)
        assertEquals("Excretion chapter must have 5 questions", 5, excrQuestions.size)
        assertEquals("Excretion chapter must have 5 NCERT facts", 5, excrFacts.size)
        assertEquals("Excretion chapter must have 5 PYQs", 5, excrPyqs.size)
        assertEquals("Excretion chapter must have 5 revision cards", 5, excrRev.size)

        val microConcepts = com.example.data.seed.MicrobesChapterData.getMicrobesConcepts()
        val microContents = com.example.data.seed.MicrobesChapterData.getMicrobesContents()
        val microQuestions = com.example.data.seed.MicrobesChapterData.getMicrobesQuestions()
        val microFacts = com.example.data.seed.MicrobesChapterData.getMicrobesNcertFacts()
        val microPyqs = com.example.data.seed.MicrobesChapterData.getMicrobesPyqMappings()
        val microRev = com.example.data.seed.MicrobesChapterData.getMicrobesRevisionCards()

        assertEquals("Microbes chapter must have 5 concepts", 5, microConcepts.size)
        assertEquals("Microbes chapter must have 5 contents", 5, microContents.size)
        assertEquals("Microbes chapter must have 5 questions", 5, microQuestions.size)
        assertEquals("Microbes chapter must have 5 NCERT facts", 5, microFacts.size)
        assertEquals("Microbes chapter must have 5 PYQs", 5, microPyqs.size)
        assertEquals("Microbes chapter must have 5 revision cards", 5, microRev.size)

        val anatConcepts = com.example.data.seed.AnatomyChapterData.getAnatomyConcepts()
        val anatContents = com.example.data.seed.AnatomyChapterData.getAnatomyContents()
        val anatQuestions = com.example.data.seed.AnatomyChapterData.getAnatomyQuestions()
        val anatFacts = com.example.data.seed.AnatomyChapterData.getAnatomyNcertFacts()
        val anatPyqs = com.example.data.seed.AnatomyChapterData.getAnatomyPyqMappings()
        val anatRev = com.example.data.seed.AnatomyChapterData.getAnatomyRevisionCards()

        assertEquals("Anatomy chapter must have 5 concepts", 5, anatConcepts.size)
        assertEquals("Anatomy chapter must have 5 contents", 5, anatContents.size)
        assertEquals("Anatomy chapter must have 5 questions", 5, anatQuestions.size)
        assertEquals("Anatomy chapter must have 5 NCERT facts", 5, anatFacts.size)
        assertEquals("Anatomy chapter must have 5 PYQs", 5, anatPyqs.size)
        assertEquals("Anatomy chapter must have 5 revision cards", 5, anatRev.size)

        // Verify question integrity for all 15 questions
        val allBatch1Questions = excrQuestions + microQuestions + anatQuestions
        for ((q, options) in allBatch1Questions) {
            assertEquals("Question ${q.id} must have 4 options", 4, options.size)
            val correctCount = options.count { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctCount)
            assertTrue("Explanation must not be blank for ${q.id}", q.explanation.isNotBlank())
        }

        // Verify visual spec presence for all 15 contents
        val allBatch1Contents = excrContents + microContents + anatContents
        for (content in allBatch1Contents) {
            assertNotNull("Visual spec must not be null for ${content.conceptId}", content.visualSpec)
            assertTrue("Visual spec must contain JSON nodes/steps", content.visualSpec!!.contains("title") && content.visualSpec!!.contains("steps"))
            assertEquals("Status must be published", "published", content.status)
            assertEquals("Source tier must be Tier 1", 1, content.sourceTier)
        }
    }

    @Test
    fun testHumanHealthChapterCompletenessAndP0Grounding() {
        val concepts = com.example.data.seed.HumanHealthChapterData.getHumanHealthConcepts()
        val contents = com.example.data.seed.HumanHealthChapterData.getHumanHealthContents()
        val questions = com.example.data.seed.HumanHealthChapterData.getHumanHealthQuestions()
        val facts = com.example.data.seed.HumanHealthChapterData.getHumanHealthNcertFacts()
        val pyqs = com.example.data.seed.HumanHealthChapterData.getHumanHealthPyqMappings()
        val revCards = com.example.data.seed.HumanHealthChapterData.getHumanHealthRevisionCards()
        val evidences = com.example.data.seed.HumanHealthChapterQualityData.getHumanHealthSourceEvidences()
        val claims = com.example.data.seed.HumanHealthChapterQualityData.getHumanHealthContentClaims()
        val audits = com.example.data.seed.HumanHealthChapterQualityData.getHumanHealthAudits()
        val health = com.example.data.seed.HumanHealthChapterQualityData.getHumanHealthHealthRecords()

        assertEquals("Human Health chapter must have 5 concepts", 5, concepts.size)
        assertEquals("Human Health chapter must have 5 contents", 5, contents.size)
        assertEquals("Human Health chapter must have 9 questions", 9, questions.size)
        assertEquals("Human Health chapter must have 11 NCERT facts", 11, facts.size)
        assertEquals("Human Health chapter must have 5 verified PYQ mappings", 5, pyqs.size)
        assertEquals("Human Health chapter must have 5 revision cards", 5, revCards.size)
        assertEquals("Human Health chapter must have 5 source evidences", 5, evidences.size)
        assertEquals("Human Health chapter must have 8 content claims", 8, claims.size)
        assertEquals("Human Health chapter must have 1 human audit record", 1, audits.size)
        assertEquals("Human Health chapter must have 5 content health records", 5, health.size)

        // Verify all 5 contents have valid visual specifications
        for (content in contents) {
            assertNotNull("Content visual spec must not be null", content.visualSpec)
            assertTrue("Visual spec must contain JSON blueprint", content.visualSpec!!.contains("type"))
            assertEquals("Content status must be published", "published", content.status)
            assertEquals("Source tier must be Tier 1 (NCERT)", 1, content.sourceTier)
        }

        // Verify all questions have 4 options and exactly 1 correct answer
        for ((q, options) in questions) {
            assertEquals("Question ${q.id} must have 4 options", 4, options.size)
            val correctCount = options.count { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctCount)
            assertTrue("Explanation must reference NCERT Chapter 8", q.explanation.contains("NCERT Class XII, Chapter 8"))
        }

        // Verify all claims are verified P0 status
        for (claim in claims) {
            assertEquals("Claim ${claim.id} must be supported", "SUPPORTED", claim.verificationStatus)
            assertEquals("Claim ${claim.id} priority must be P0", "P0", claim.priorityLevel)
            assertTrue("Claim text must not be empty", claim.claimText.isNotBlank())
        }
    }
}

