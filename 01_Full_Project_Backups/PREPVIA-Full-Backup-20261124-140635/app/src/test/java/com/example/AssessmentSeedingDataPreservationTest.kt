package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.model.*
import com.example.data.repository.*
import com.example.data.seed.AssessmentSeedData
import com.example.data.seed.JeeChemistryCurriculumFoundation
import com.example.data.seed.JeePhysicsCurriculumFoundation
import com.example.data.seed.MathematicsCurriculumFoundation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files

/** Every test starts from its own copy of the immutable v9 fixture. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AssessmentSeedingDataPreservationTest {

    private val validationRoot: File
        get() = File(requireNotNull(System.getenv("PREPVIA_VALIDATION_ROOT")))

    @Test
    fun A_unpublishedDefaultCollisionPreservesDefinitionLinksAndLearnerHistory() = runBlocking {
        withFreshDatabase { db ->
            val definition = installSeedCollision(db, published = false, label = "A")
            val before = assessmentSnapshot(db, definition.id)
            TeachingEngineRepository(db).seedDefaultAssessmentsIfNonePublished()
            assertEquals(before, assessmentSnapshot(db, definition.id))
        }
    }

    @Test
    fun B_publishedAssessmentAndHistoryRemainUnchanged() = runBlocking {
        withFreshDatabase { db ->
            val definition = installSeedCollision(db, published = true, label = "B")
            val before = assessmentSnapshot(db, definition.id)
            TeachingEngineRepository(db).seedDefaultAssessmentsIfNonePublished()
            assertEquals(before, assessmentSnapshot(db, definition.id))
        }
    }

    @Test
    fun C_missingDefaultDefinitionIsInsertedWithOnlySelectedLinks() = runBlocking {
        withFreshDatabase { db ->
            setAllAssessmentsUnpublished(db)
            val target = AssessmentSeedData.getDefaultAssessments().first()
            assertNull(db.assessmentDao().getAssessmentById(target.id))
            val expectedQuestionIds = AssessmentQuestionSelectionService(db).selectQuestions(
                selectionMode = AssessmentSelectionMode.valueOf(target.selectionMode),
                subjectId = target.subjectId,
                chapterId = target.chapterId,
                conceptId = target.conceptId,
                targetCount = target.questionCount
            ).map { it.id }

            TeachingEngineRepository(db).seedDefaultAssessmentsIfNonePublished()

            val inserted = requireNotNull(db.assessmentDao().getAssessmentById(target.id))
            val links = db.assessmentDao().getQuestionsForAssessment(target.id)
            assertEquals(expectedQuestionIds.toSet(), links.map { it.questionId }.toSet())
            assertEquals(expectedQuestionIds.size, inserted.questionCount)
        }
    }

    @Test
    fun D_repeatedStartupFallbackDoesNotChangeAnyAssessmentRows() = runBlocking {
        withFreshDatabase { db ->
            setAllAssessmentsUnpublished(db)
            val repository = TeachingEngineRepository(db)
            repository.seedDefaultAssessmentsIfNonePublished()
            val first = assessmentTablesSnapshot(db)
            repository.seedDefaultAssessmentsIfNonePublished()
            assertEquals(first, assessmentTablesSnapshot(db))
        }
    }

    @Test
    fun E_mathJeeAndPhysicsSeedingPreservesExistingDefinitionsAndLearnerHistory() = runBlocking {
        withFreshDatabase { db ->
            val existing = db.assessmentDao().getAllPublishedAssessmentsSync()
                .first { it.id.startsWith("test_phys_") }
            val question = db.questionDao().getAllQuestionsSync().first()
            val link = AssessmentQuestionEntity(
                id = "phase3a2-E-link", assessmentId = existing.id,
                questionId = question.id, conceptId = question.conceptId
            )
            db.assessmentDao().insertAssessmentQuestions(listOf(link))
            val session = AssessmentSessionEntity(
                id = "phase3a2-E-session", assessmentId = existing.id,
                status = AssessmentStatus.SUBMITTED.name
            )
            db.assessmentDao().insertSession(session)
            db.assessmentDao().insertOrUpdateAttempt(
                AssessmentAttemptEntity(id = "phase3a2-E-attempt", sessionId = session.id, questionId = question.id)
            )
            db.assessmentDao().insertResult(
                AssessmentResultEntity(
                    id = "phase3a2-E-result", assessmentId = existing.id, sessionId = session.id,
                    assessmentTitle = existing.title, subjectId = existing.subjectId,
                    examType = existing.examType, assessmentType = existing.assessmentType
                )
            )

            val (mathQuestion, mathOptions) = MathematicsCurriculumFoundation.getAllQuestions().first()
            val (jeeQuestion, jeeOptions) = JeePhysicsCurriculumFoundation.getAllQuestions().first()
            db.questionDao().insertQuestionIfAbsent(mathQuestion)
            db.questionOptionDao().insertOptionsIfAbsent(mathOptions)
            db.questionDao().insertQuestionIfAbsent(jeeQuestion)
            db.questionOptionDao().insertOptionsIfAbsent(jeeOptions)
            val mathDefinition = installDefinitionHistory(
                db, MathematicsCurriculumFoundation.getDefaultAssessments().first().copy(
                    title = "Existing Math definition", questionCount = 1, maximumMarks = 4
                ), mathQuestion, "E-math"
            )
            val jeeDefinition = installDefinitionHistory(
                db, JeePhysicsCurriculumFoundation.getDefaultAssessments().first().copy(
                    title = "Existing JEE Physics definition", questionCount = 1, maximumMarks = 4
                ), jeeQuestion, "E-jee"
            )
            val before = listOf(existing.id, mathDefinition.id, jeeDefinition.id)
                .associateWith { assessmentSnapshot(db, it) }

            val repository = TeachingEngineRepository(db)
            repository.seedMathematicsOnDemand()
            repository.seedJeePhysicsOnDemand()
            repository.seedJeeChemistryOnDemand()

            before.forEach { (assessmentId, snapshot) ->
                assertEquals(snapshot, assessmentSnapshot(db, assessmentId))
            }
        }
    }

    @Test
    fun F_generatedAssessmentIdCollisionFailsWithoutChangingExistingRows() = runBlocking {
        withFreshDatabase { db ->
            val question = eligibleQuestion(db)
            val definition = AssessmentDefinitionEntity(
                id = "phase3a2-F-collision", title = "Existing definition", subjectId = question.subjectId
            )
            db.assessmentDao().insertAssessment(definition)
            db.assessmentDao().insertAssessmentQuestions(listOf(question.link(definition.id)))
            val session = AssessmentSessionEntity(id = "phase3a2-F-session", assessmentId = definition.id)
            db.assessmentDao().insertSession(session)
            db.assessmentDao().insertOrUpdateAttempt(
                AssessmentAttemptEntity(id = "phase3a2-F-attempt", sessionId = session.id, questionId = question.question.id)
            )
            db.assessmentDao().insertResult(
                AssessmentResultEntity(
                    id = "phase3a2-F-result", assessmentId = definition.id, sessionId = session.id,
                    assessmentTitle = definition.title, subjectId = definition.subjectId
                )
            )
            val before = assessmentTablesSnapshot(db)
            val engine = assessmentEngine(db, assessmentId = { definition.id })

            val failure = runCatching { engine.createAssessmentFromFixture(question) }.exceptionOrNull()
            assertNotNull("Conflicting generated ID must fail", failure)
            assertEquals(before, assessmentTablesSnapshot(db))
        }
    }

    @Test
    fun G_generatedAssessmentCreatesDefinitionAndLinksTogether() = runBlocking {
        withFreshDatabase { db ->
            val question = eligibleQuestion(db)
            val engine = assessmentEngine(db, assessmentId = { "phase3a2-G-created" })
            val created = engine.createAssessmentFromFixture(question)
            assertEquals("phase3a2-G-created", created.id)
            assertNotNull(db.assessmentDao().getAssessmentById(created.id))
            assertEquals(listOf(question.question.id), db.assessmentDao().getQuestionsForAssessment(created.id).map { it.questionId })
        }
    }

    @Test
    fun H_concurrentGeneratedAssessmentCollisionCreatesOnlyOneDefinitionAndLinkSet() = runBlocking {
        withFreshDatabase { db ->
            val question = eligibleQuestion(db)
            val engine = assessmentEngine(db, assessmentId = { "phase3a2-H-shared" })
            val outcomes = listOf(1, 2).map {
                async(Dispatchers.IO) { runCatching { engine.createAssessmentFromFixture(question) } }
            }.awaitAll()
            assertEquals(1, outcomes.count { it.isSuccess })
            assertEquals(1, outcomes.count { it.isFailure })
            assertEquals(1, db.assessmentDao().getQuestionsForAssessment("phase3a2-H-shared").size)
        }
    }

    @Test
    fun I_sessionIdCollisionFailsAndPreservesExistingSessionAttemptsAndResult() = runBlocking {
        withFreshDatabase { db ->
            val question = eligibleQuestion(db)
            val definition = AssessmentDefinitionEntity(id = "phase3a2-I-assessment", title = "I", subjectId = question.subjectId)
            db.assessmentDao().insertAssessment(definition)
            db.assessmentDao().insertAssessmentQuestions(listOf(question.link(definition.id)))
            val session = AssessmentSessionEntity(
                id = "phase3a2-I-collision", assessmentId = definition.id,
                status = AssessmentStatus.SUBMITTED.name
            )
            db.assessmentDao().insertSession(session)
            db.assessmentDao().insertOrUpdateAttempt(
                AssessmentAttemptEntity(id = "phase3a2-I-attempt", sessionId = session.id, questionId = question.question.id)
            )
            db.assessmentDao().insertResult(
                AssessmentResultEntity(
                    id = "phase3a2-I-result", assessmentId = definition.id, sessionId = session.id,
                    assessmentTitle = definition.title, subjectId = definition.subjectId
                )
            )
            val before = sessionHistorySnapshot(db, session.id)
            val engine = assessmentEngine(db, sessionId = { session.id })
            val failure = runCatching { engine.startOrResumeSession(definition.id) }.exceptionOrNull()
            assertNotNull("Conflicting generated session ID must fail", failure)
            assertEquals(before, sessionHistorySnapshot(db, session.id))
        }
    }

    @Test
    fun J_successfulSessionCreationCanStoreItsAttemptsAndResult() = runBlocking {
        withFreshDatabase { db ->
            val question = eligibleQuestion(db)
            val definition = AssessmentDefinitionEntity(id = "phase3a2-J-assessment", title = "J", subjectId = question.subjectId)
            db.assessmentDao().insertAssessment(definition)
            db.assessmentDao().insertAssessmentQuestions(listOf(question.link(definition.id)))
            val engine = assessmentEngine(db, sessionId = { "sess_${"a".repeat(36)}" })
            val state = engine.startOrResumeSession(definition.id)
            assertEquals("sess_${"a".repeat(36)}", state.session.id)
            val attempt = AssessmentAttemptEntity(id = "phase3a2-J-attempt", sessionId = state.session.id, questionId = question.question.id)
            val result = AssessmentResultEntity(
                id = "phase3a2-J-result", assessmentId = definition.id, sessionId = state.session.id,
                assessmentTitle = definition.title, subjectId = definition.subjectId
            )
            db.assessmentDao().insertOrUpdateAttempt(attempt)
            db.assessmentDao().insertResult(result)
            assertEquals(attempt, db.assessmentDao().getAttempt(state.session.id, question.question.id))
            assertEquals(result, db.assessmentDao().getResultForSessionSync(state.session.id))
        }
    }

    @Test
    fun K_concurrentSessionIdInsertHasOneWinnerAndCannotReplaceHistory() = runBlocking {
        withFreshDatabase { db ->
            val parent = db.assessmentDao().getAllPublishedAssessmentsSync().first()
            val question = eligibleQuestion(db)
            val id = "phase3a2-K-shared-session"
            val attempts = listOf(1, 2).map { index ->
                async(Dispatchers.IO) {
                    runCatching {
                        db.assessmentDao().insertSession(
                            AssessmentSessionEntity(id = id, assessmentId = parent.id, startedAt = index.toLong())
                        )
                    }
                }
            }.awaitAll()
            assertEquals(1, attempts.count { it.isSuccess })
            assertEquals(1, attempts.count { it.isFailure })
            db.assessmentDao().insertOrUpdateAttempt(
                AssessmentAttemptEntity(id = "phase3a2-K-attempt", sessionId = id, questionId = question.question.id)
            )
            db.assessmentDao().insertResult(
                AssessmentResultEntity(
                    id = "phase3a2-K-result", assessmentId = parent.id, sessionId = id,
                    assessmentTitle = parent.title, subjectId = parent.subjectId
                )
            )
            val before = sessionHistorySnapshot(db, id)
            assertTrue(runCatching {
                db.assessmentDao().insertSession(AssessmentSessionEntity(id = id, assessmentId = parent.id))
            }.isFailure)
            assertEquals(before, sessionHistorySnapshot(db, id))
        }
    }

    @Test
    fun L_mathQuestionIdCollisionPreservesQuestionAndDependentAssessmentLink() = runBlocking {
        withFreshDatabase { db ->
            val repository = TeachingEngineRepository(db)
            repository.seedMathematicsOnDemand()
            val (seedQuestion, _) = MathematicsCurriculumFoundation.getAllQuestions().first()
            val seeded = requireNotNull(db.questionDao().getQuestionByIdSync(seedQuestion.id))
            val assessment = AssessmentDefinitionEntity(id = "phase3a2-L-assessment", title = "L", subjectId = "subj_math")
            db.assessmentDao().insertAssessment(assessment)
            db.assessmentDao().insertAssessmentQuestions(listOf(AssessmentQuestionEntity(
                id = "phase3a2-L-link", assessmentId = assessment.id,
                questionId = seeded.id, conceptId = seeded.conceptId
            )))
            db.openHelper.writableDatabase.execSQL(
                "UPDATE questions SET prompt = 'preserved sentinel' WHERE id = ?", arrayOf(seeded.id)
            )
            val before = questionDependencySnapshot(db, seeded.id)

            repository.seedMathematicsOnDemand()

            assertEquals(before, questionDependencySnapshot(db, seeded.id))
            assertEquals("preserved sentinel", requireNotNull(db.questionDao().getQuestionByIdSync(seeded.id)).prompt)
        }
    }

    @Test
    fun M_mathOptionIdCollisionPreservesExistingOptionContent() = runBlocking {
        withFreshDatabase { db ->
            val repository = TeachingEngineRepository(db)
            repository.seedMathematicsOnDemand()
            val (_, seedOptions) = MathematicsCurriculumFoundation.getAllQuestions().first()
            val option = seedOptions.first()
            db.openHelper.writableDatabase.execSQL(
                "UPDATE question_options SET text = 'preserved option sentinel' WHERE id = ?", arrayOf(option.id)
            )
            val before = rows(db, "SELECT * FROM question_options WHERE id = '${option.id}' ORDER BY rowid")

            repository.seedMathematicsOnDemand()

            assertEquals(before, rows(db, "SELECT * FROM question_options WHERE id = '${option.id}' ORDER BY rowid"))
            assertEquals("preserved option sentinel", db.questionOptionDao()
                .getOptionsForQuestionSync(option.questionId).first { it.id == option.id }.text)
        }
    }

    @Test
    fun N_missingMathQuestionAndOptionsAreInserted() = runBlocking {
        withFreshDatabase { db ->
            val (seedQuestion, seedOptions) = MathematicsCurriculumFoundation.getAllQuestions().first()
            db.openHelper.writableDatabase.execSQL("DELETE FROM questions WHERE id = ?", arrayOf(seedQuestion.id))
            assertNull(db.questionDao().getQuestionByIdSync(seedQuestion.id))

            TeachingEngineRepository(db).seedMathematicsOnDemand()

            val inserted = requireNotNull(db.questionDao().getQuestionByIdSync(seedQuestion.id))
            assertEquals(seedQuestion.prompt, inserted.prompt)
            val insertedOptions = db.questionOptionDao().getOptionsForQuestionSync(seedQuestion.id).associateBy { it.id }
            assertEquals(seedOptions.map { it.id }.toSet(), insertedOptions.keys)
            seedOptions.forEach { expected ->
                assertEquals(expected.text, insertedOptions.getValue(expected.id).text)
                assertEquals(expected.isCorrect, insertedOptions.getValue(expected.id).isCorrect)
            }
        }
    }

    @Test
    fun O_repeatedMathAndJeeSeedingLeavesQuestionsOptionsAndDefinitionsIdentical() = runBlocking {
        withFreshDatabase { db ->
            val repository = TeachingEngineRepository(db)
            repository.seedMathematicsOnDemand()
            repository.seedJeePhysicsOnDemand()
            repository.seedJeeChemistryOnDemand()
            val first = seedDataSnapshot(db)

            repository.seedMathematicsOnDemand()
            repository.seedJeePhysicsOnDemand()
            repository.seedJeeChemistryOnDemand()

            assertEquals(first, seedDataSnapshot(db))
        }
    }

    private data class EligibleQuestion(val question: QuestionEntity, val subjectId: String, val chapterId: String) {
        fun link(assessmentId: String) = AssessmentQuestionEntity(
            assessmentId = assessmentId, questionId = question.id, conceptId = question.conceptId
        )
    }

    private suspend fun eligibleQuestion(db: AppDatabase): EligibleQuestion {
        val question = db.questionDao().getAllQuestionsSync().first {
            it.status.equals("published", true) || it.status.equals("verified", true)
        }
        val concept = requireNotNull(db.conceptDao().getConceptById(question.conceptId))
        val chapter = db.chapterDao().getAllChaptersSync().first { it.id == concept.chapterId }
        return EligibleQuestion(question, chapter.subjectId, concept.chapterId)
    }

    private fun assessmentEngine(
        db: AppDatabase,
        assessmentId: () -> String = { "phase3a2-generated-${System.nanoTime()}" },
        sessionId: () -> String = { "sess_${java.util.UUID.randomUUID()}" }
    ): AssessmentEngineService {
        val prerequisite = AdaptivePrerequisiteService(db)
        return AssessmentEngineService(
            db = db,
            scoringService = AssessmentScoringService(),
            questionSelectionService = AssessmentQuestionSelectionService(db),
            masteryService = AdaptiveMasteryService(db),
            mistakeDiagnosisService = AdaptiveMistakeDiagnosisService(db, prerequisite),
            spacedRepetitionService = AdaptiveSpacedRepetitionService(db),
            assessmentIdGenerator = assessmentId,
            sessionIdGenerator = sessionId
        )
    }

    private suspend fun AssessmentEngineService.createAssessmentFromFixture(question: EligibleQuestion) =
        createAssessment(
            title = "Generated fixture assessment", subjectId = question.subjectId,
            selectionMode = AssessmentSelectionMode.FIXED, chapterId = question.chapterId,
            conceptId = question.question.conceptId, questionCount = 1, fixedQuestionIds = listOf(question.question.id)
        )

    private suspend fun installSeedCollision(db: AppDatabase, published: Boolean, label: String): AssessmentDefinitionEntity {
        setAllAssessmentsUnpublished(db)
        val seed = AssessmentSeedData.getDefaultAssessments().first()
        var definition = db.assessmentDao().getAssessmentById(seed.id)
        if (definition == null) {
            db.assessmentDao().insertAssessmentIfAbsent(seed.copy(isPublished = false))
            definition = requireNotNull(db.assessmentDao().getAssessmentById(seed.id))
        }
        db.openHelper.writableDatabase.execSQL(
            "UPDATE assessment_definitions SET isPublished = ? WHERE id = ?",
            arrayOf<Any>(if (published) 1 else 0, definition.id)
        )
        definition = requireNotNull(db.assessmentDao().getAssessmentById(definition.id))
        val question = db.questionDao().getAllQuestionsSync().first()
        if (db.assessmentDao().getQuestionsForAssessment(definition.id).none { it.questionId == question.id }) {
            db.assessmentDao().insertAssessmentQuestions(listOf(AssessmentQuestionEntity(
                id = "phase3a2-$label-link", assessmentId = definition.id,
                questionId = question.id, conceptId = question.conceptId
            )))
        }
        val session = AssessmentSessionEntity(
            id = "phase3a2-$label-session", assessmentId = definition.id,
            status = AssessmentStatus.SUBMITTED.name
        )
        db.assessmentDao().insertSession(session)
        db.assessmentDao().insertOrUpdateAttempt(AssessmentAttemptEntity(
            id = "phase3a2-$label-attempt", sessionId = session.id, questionId = question.id
        ))
        db.assessmentDao().insertResult(AssessmentResultEntity(
            id = "phase3a2-$label-result", assessmentId = definition.id, sessionId = session.id,
            assessmentTitle = definition.title, subjectId = definition.subjectId,
            examType = definition.examType, assessmentType = definition.assessmentType
        ))
        return definition
    }

    private suspend fun installDefinitionHistory(
        db: AppDatabase,
        definition: AssessmentDefinitionEntity,
        question: QuestionEntity,
        label: String
    ): AssessmentDefinitionEntity {
        val existing = db.assessmentDao().getAssessmentById(definition.id)
        if (existing == null) {
            db.assessmentDao().insertAssessment(definition)
        } else {
            // Make the fixture's existing row observably different from seed defaults.
            db.openHelper.writableDatabase.execSQL(
                "UPDATE assessment_definitions SET title = ?, questionCount = 1, maximumMarks = 4 WHERE id = ?",
                arrayOf<Any>("Preserved $label definition", definition.id)
            )
        }
        val storedDefinition = requireNotNull(db.assessmentDao().getAssessmentById(definition.id))
        if (db.assessmentDao().getQuestionsForAssessment(definition.id).none { it.questionId == question.id }) {
            db.assessmentDao().insertAssessmentQuestions(listOf(AssessmentQuestionEntity(
                id = "phase3a2-$label-link", assessmentId = definition.id,
                questionId = question.id, conceptId = question.conceptId
            )))
        }
        val session = AssessmentSessionEntity(
            id = "phase3a2-$label-session", assessmentId = storedDefinition.id,
            status = AssessmentStatus.SUBMITTED.name
        )
        db.assessmentDao().insertSession(session)
        db.assessmentDao().insertOrUpdateAttempt(AssessmentAttemptEntity(
            id = "phase3a2-$label-attempt", sessionId = session.id, questionId = question.id
        ))
        db.assessmentDao().insertResult(AssessmentResultEntity(
            id = "phase3a2-$label-result", assessmentId = storedDefinition.id, sessionId = session.id,
            assessmentTitle = storedDefinition.title, subjectId = storedDefinition.subjectId,
            examType = storedDefinition.examType, assessmentType = storedDefinition.assessmentType
        ))
        return storedDefinition
    }

    private fun setAllAssessmentsUnpublished(db: AppDatabase) {
        db.openHelper.writableDatabase.execSQL("UPDATE assessment_definitions SET isPublished = 0")
    }

    private fun assessmentSnapshot(db: AppDatabase, assessmentId: String): Map<String, List<String>> {
        val sessionIds = rows(db, "SELECT id FROM assessment_sessions WHERE assessmentId = '$assessmentId'")
            .map { it.substringBefore('|') }
        return mapOf(
            "definition" to rows(db, "SELECT * FROM assessment_definitions WHERE id = '$assessmentId' ORDER BY rowid"),
            "links" to rows(db, "SELECT * FROM assessment_questions WHERE assessmentId = '$assessmentId' ORDER BY rowid"),
            "sessions" to rows(db, "SELECT * FROM assessment_sessions WHERE assessmentId = '$assessmentId' ORDER BY rowid"),
            "attempts" to sessionIds.flatMap { rows(db, "SELECT * FROM assessment_attempts WHERE sessionId = '$it' ORDER BY rowid") }.sorted(),
            "results" to sessionIds.flatMap { rows(db, "SELECT * FROM assessment_results WHERE sessionId = '$it' ORDER BY rowid") }.sorted()
        )
    }

    private fun sessionHistorySnapshot(db: AppDatabase, sessionId: String) = mapOf(
        "session" to rows(db, "SELECT * FROM assessment_sessions WHERE id = '$sessionId' ORDER BY rowid"),
        "attempts" to rows(db, "SELECT * FROM assessment_attempts WHERE sessionId = '$sessionId' ORDER BY rowid"),
        "results" to rows(db, "SELECT * FROM assessment_results WHERE sessionId = '$sessionId' ORDER BY rowid")
    )

    private fun assessmentTablesSnapshot(db: AppDatabase) = listOf(
        "assessment_definitions", "assessment_questions", "assessment_sessions", "assessment_attempts", "assessment_results"
    ).associateWith { table -> rows(db, "SELECT * FROM `$table` ORDER BY rowid") }

    private fun questionDependencySnapshot(db: AppDatabase, questionId: String) = mapOf(
        "question" to rows(db, "SELECT * FROM questions WHERE id = '$questionId' ORDER BY rowid"),
        "options" to rows(db, "SELECT * FROM question_options WHERE questionId = '$questionId' ORDER BY rowid"),
        "assessmentLinks" to rows(db, "SELECT * FROM assessment_questions WHERE questionId = '$questionId' ORDER BY rowid")
    )

    private fun seedDataSnapshot(db: AppDatabase) = listOf(
        "questions", "question_options", "assessment_definitions", "assessment_questions"
    ).associateWith { table -> rows(db, "SELECT * FROM `$table` ORDER BY rowid") }

    private fun rows(db: AppDatabase, sql: String): List<String> =
        db.openHelper.readableDatabase.query(sql).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add((0 until cursor.columnCount).joinToString("|") { index ->
                    if (cursor.isNull(index)) "<NULL>" else cursor.getString(index)
                })
            }
        }

    private suspend fun withFreshDatabase(block: suspend (AppDatabase) -> Unit) {
        val sourceDir = File(validationRoot, "immutable-source/clean-v9")
        check(sourceDir.isDirectory) { "Missing immutable v9 fixture: $sourceDir" }
        val runDir = Files.createTempDirectory(validationRoot.toPath(), "phase3a2-").toFile()
        val sourceFiles = sourceDir.listFiles().orEmpty().filter { it.isFile && it.name.startsWith("teaching_engine_db") }
        check(sourceFiles.any { it.name == "teaching_engine_db" }) { "Missing database file in $sourceDir" }
        sourceFiles.forEach { it.copyTo(File(runDir, it.name), overwrite = false) }
        val databaseFile = File(runDir, "teaching_engine_db")
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.databaseBuilder(context, AppDatabase::class.java, databaseFile.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()
        try {
            block(db)
            val integrity = rows(db, "PRAGMA integrity_check")
            assertEquals(listOf("ok"), integrity)
            assertTrue(rows(db, "PRAGMA foreign_key_check").isEmpty())
        } finally {
            db.close()
        }
    }
}
