package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.model.AssessmentSelectionMode
import com.example.data.repository.AssessmentQuestionSelectionService
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

/** Copy-only integration checks. PREPVIA_VALIDATION_ROOT must point to isolated DB copies. */
@RunWith(RobolectricTestRunner::class)
class PhysicsAssessmentRepairPhase2Test {

    private val root: File
        get() = File(requireNotNull(System.getenv("PREPVIA_VALIDATION_ROOT")))

    @Test
    fun cleanVersion9CopyMigratesRepairsOnceAndPreservesProtectedRows() = runBlocking {
        val file = freshDatabaseCopy("clean-v9")
        val before = protectedSnapshot(file)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.databaseBuilder(context, AppDatabase::class.java, file.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .build()
        try {
            assertEquals("10", scalar(db, "PRAGMA user_version"))
            assertEquals("1", scalar(db, "SELECT `unique` FROM pragma_index_list('assessment_questions') " +
                "WHERE name='index_assessment_questions_assessmentId_questionId'"))

            val repository = TeachingEngineRepository(db)
            withContext(Dispatchers.IO) {
                listOf(1, 2, 3).map { async { repository.seedPhysicsBatch3OnDemand() } }.awaitAll()
            }
            val targets = db.assessmentDao().getAllPublishedAssessmentsSync()
                .filter { it.id.startsWith("test_phys_") }
            assertEquals(20, targets.size)
            assertTrue(targets.all { it.isPublished })

            val concepts = db.conceptDao().getAllConceptsSync().associate { it.id to it.chapterId }
            val scope = physicsScopes()
            for (assessment in targets) {
                val links = db.assessmentDao().getQuestionsForAssessment(assessment.id)
                assertEquals(assessment.questionCount, links.size)
                val chapters = links.mapNotNull { link ->
                    db.questionDao().getQuestionByIdSync(link.questionId)?.conceptId?.let(concepts::get)
                }
                val allowed = scope[assessment.id] ?: setOf(assessment.chapterId)
                assertTrue("Scope mismatch for ${assessment.id}", chapters.all { it in allowed })
                if (allowed.size > 1) {
                    val counts = chapters.groupingBy { it }.eachCount().values
                    assertTrue("Unbalanced coverage for ${assessment.id}: $counts", counts.max() - counts.min() <= 1)
                }
            }

            val afterFirstRepair = protectedSnapshot(file)
            assertPreserved(before, afterFirstRepair, allowAssessmentQuestionGrowth = true)
            repository.seedPhysicsBatch3OnDemand()
            val afterRepeat = protectedSnapshot(file)
            assertEquals(afterFirstRepair, afterRepeat)

            val selection = AssessmentQuestionSelectionService(db)
            assertEquals(0, selection.getAvailableQuestionsCount(
                selectionMode = AssessmentSelectionMode.CURRICULUM,
                subjectId = "subj_phys",
                chapterIds = emptySet()
            ))
            assertTrue(selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.CURRICULUM,
                subjectId = "subj_phys",
                chapterIds = emptySet(),
                targetCount = 10
            ).isEmpty())
            val sparse = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.CURRICULUM,
                subjectId = "subj_phys",
                chapterId = "chap_phys_gravitation",
                targetCount = 10
            )
            assertEquals(3, sparse.size)

            val fixedCandidates = sparse.map { it.id }
            val firstFixed = sparse.first()
            val otherConcept = sparse.first { it.conceptId != firstFixed.conceptId }
            val outOfScope = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.CURRICULUM,
                subjectId = "subj_phys",
                chapterId = "chap_phys_kinematics",
                targetCount = 1
            ).single().id
            val biologyChapterIds = db.chapterDao().getAllChaptersSync()
                .filter { it.subjectId == "subj_bio" }.map { it.id }.toSet()
            val biologyQuestion = db.questionDao().getAllQuestionsSync().first { question ->
                question.status.equals("published", ignoreCase = true) &&
                    concepts[question.conceptId] in biologyChapterIds
            }.id
            val fixed = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.FIXED,
                subjectId = "subj_phys",
                chapterId = "chap_phys_gravitation",
                targetCount = 5,
                fixedQuestionIds = listOf(
                    otherConcept.id,
                    outOfScope,
                    biologyQuestion,
                    fixedCandidates.first(),
                    fixedCandidates.first()
                )
            )
            assertEquals(listOf(otherConcept.id, firstFixed.id), fixed.map { it.id })
            assertTrue(fixed.all { it.status.equals("published", ignoreCase = true) })

            val chapterSetFixed = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.FIXED,
                subjectId = "subj_phys",
                chapterIds = setOf("chap_phys_gravitation"),
                targetCount = 5,
                fixedQuestionIds = listOf(outOfScope, otherConcept.id, firstFixed.id)
            )
            assertEquals(listOf(otherConcept.id, firstFixed.id), chapterSetFixed.map { it.id })

            val combinedScopeWithoutIntersection = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.FIXED,
                subjectId = "subj_phys",
                chapterId = "chap_phys_gravitation",
                chapterIds = setOf("chap_phys_gravitation", "chap_phys_kinematics"),
                conceptId = requireNotNull(concepts.entries.firstOrNull {
                    it.value == "chap_phys_kinematics"
                }?.key),
                targetCount = 5,
                fixedQuestionIds = listOf(outOfScope, firstFixed.id)
            )
            assertTrue(combinedScopeWithoutIntersection.isEmpty())

            val combinedScopeWithIntersection = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.FIXED,
                subjectId = "subj_phys",
                chapterId = "chap_phys_gravitation",
                chapterIds = setOf("chap_phys_gravitation", "chap_phys_kinematics"),
                conceptId = firstFixed.conceptId,
                targetCount = 5,
                fixedQuestionIds = listOf(outOfScope, firstFixed.id)
            )
            assertEquals(listOf(firstFixed.id), combinedScopeWithIntersection.map { it.id })

            val cappedFixed = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.FIXED,
                subjectId = "subj_phys",
                chapterId = "chap_phys_gravitation",
                chapterIds = setOf("chap_phys_gravitation"),
                targetCount = 1,
                fixedQuestionIds = listOf(otherConcept.id, firstFixed.id)
            )
            assertEquals(listOf(otherConcept.id), cappedFixed.map { it.id })

            val draftFixed = sparse.first {
                it.id != firstFixed.id && it.id != otherConcept.id
            }
            db.questionDao().updateQuestionStatus(draftFixed.id, "draft")

            val conceptFixed = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.FIXED,
                subjectId = "subj_phys",
                conceptId = firstFixed.conceptId,
                targetCount = 5,
                fixedQuestionIds = listOf(
                    otherConcept.id,
                    outOfScope,
                    biologyQuestion,
                    firstFixed.id,
                    firstFixed.id
                )
            )
            assertEquals(listOf(firstFixed.id), conceptFixed.map { it.id })

            val publishedOnlyFixed = selection.selectQuestions(
                selectionMode = AssessmentSelectionMode.FIXED,
                subjectId = "subj_phys",
                chapterId = "chap_phys_gravitation",
                chapterIds = setOf("chap_phys_gravitation"),
                targetCount = 2,
                fixedQuestionIds = listOf(draftFixed.id, firstFixed.id)
            )
            assertEquals(listOf(firstFixed.id), publishedOnlyFixed.map { it.id })
        } finally {
            db.close()
        }
    }

    @Test
    fun insufficientPublishedQuestionsDoNotCreatePartialAssessmentLinks() = runBlocking {
        val file = freshDatabaseCopy("clean-v9")
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.databaseBuilder(context, AppDatabase::class.java, file.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .build()
        try {
            db.openHelper.writableDatabase
            val physicsChapterIds = db.chapterDao().getAllChaptersSync()
                .filter { it.subjectId == "subj_phys" }.map { it.id }.toSet()
            val physicsConceptIds = db.conceptDao().getAllConceptsSync()
                .filter { it.chapterId in physicsChapterIds }.map { it.id }.toSet()
            val physicsQuestions = db.questionDao().getAllQuestionsSync()
                .filter { it.conceptId in physicsConceptIds }
            assertTrue("Working-copy Physics questions were not found", physicsQuestions.isNotEmpty())
            physicsQuestions.forEach { db.questionDao().updateQuestionStatus(it.id, "draft") }
            val selection = AssessmentQuestionSelectionService(db)
            assertEquals(0, selection.getAvailableQuestionsCount(
                selectionMode = AssessmentSelectionMode.CURRICULUM,
                subjectId = "subj_phys",
                chapterId = "chap_phys_gravitation"
            ))
            val definitionsBefore = db.assessmentDao().getAllPublishedAssessmentsSync()
                .filter { it.id.startsWith("test_phys_") }.sortedBy { it.id }
            val before = protectedSnapshot(file)

            TeachingEngineRepository(db).seedPhysicsBatch3OnDemand()

            assertEquals(before, protectedSnapshot(file))
            val physicsDefinitions = db.assessmentDao().getAllPublishedAssessmentsSync()
                .filter { it.id.startsWith("test_phys_") }.sortedBy { it.id }
            assertEquals(20, physicsDefinitions.size)
            assertEquals(definitionsBefore, physicsDefinitions)
            assertTrue(physicsDefinitions.all { db.assessmentDao().getQuestionsForAssessment(it.id).isEmpty() })
        } finally {
            db.close()
        }
    }

    @Test
    fun duplicateVersion9CopyRejectsMigrationWithoutChangingRowsOrVersion() {
        val file = freshDatabaseCopy("duplicate-v9")
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.databaseBuilder(context, AppDatabase::class.java, file.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .build()
        try {
            var failed = false
            try {
                db.openHelper.writableDatabase
            } catch (_: IllegalStateException) {
                failed = true
            }
            assertTrue("Duplicate pair migration must fail", failed)
        } finally {
            db.close()
        }
        val raw = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        try {
            assertEquals(9, rawVersion(raw))
            assertEquals(1, raw.rawQuery(
                "SELECT COUNT(*) FROM (SELECT 1 FROM assessment_questions GROUP BY assessmentId, questionId HAVING COUNT(*) > 1)", null
            ).use { it.moveToFirst(); it.getInt(0) })
            assertEquals(0, raw.rawQuery(
                "SELECT COUNT(*) FROM sqlite_master WHERE type='index' AND name='index_assessment_questions_assessmentId_questionId'", null
            ).use { it.moveToFirst(); it.getInt(0) })
            assertEquals("ok", raw.rawQuery("PRAGMA integrity_check", null).use { it.moveToFirst(); it.getString(0) })
            assertEquals(0, raw.rawQuery("PRAGMA foreign_key_check", null).use { it.count })
        } finally {
            raw.close()
        }
    }

    private fun scalar(db: AppDatabase, sql: String): String =
        db.openHelper.readableDatabase.query(sql).use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getString(0)
        }

    private fun freshDatabaseCopy(fixtureName: String): File {
        val fixtureSource = File(root, "immutable-source/$fixtureName")
        check(fixtureSource.isDirectory) { "Missing immutable database fixture: $fixtureSource" }
        val runDirectory = Files.createTempDirectory(root.toPath(), "run-$fixtureName-").toFile()
        val sourceFiles = fixtureSource.listFiles()
            ?.filter { it.isFile && it.name.startsWith("teaching_engine_db") }
            .orEmpty()
        check(sourceFiles.any { it.name == "teaching_engine_db" }) {
            "Missing database file in immutable fixture: $fixtureSource"
        }
        sourceFiles.forEach { source ->
            source.copyTo(File(runDirectory, source.name), overwrite = false)
        }
        return File(runDirectory, "teaching_engine_db")
    }

    private fun rawVersion(db: SQLiteDatabase): Int =
        db.rawQuery("PRAGMA user_version", null).use { it.moveToFirst(); it.getInt(0) }

    private fun protectedSnapshot(file: File): Map<String, List<String>> {
        val db = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        return try {
            listOf("assessment_definitions", "assessment_questions", "assessment_sessions", "assessment_attempts",
                "assessment_results", "questions", "question_options").associateWith { table ->
                db.rawQuery("SELECT * FROM `$table` ORDER BY rowid", null).use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) add((0 until cursor.columnCount).joinToString("|") { i ->
                            if (cursor.isNull(i)) "<NULL>" else cursor.getString(i)
                        })
                    }
                }
            }
        } finally {
            db.close()
        }
    }

    private fun assertPreserved(before: Map<String, List<String>>, after: Map<String, List<String>>, allowAssessmentQuestionGrowth: Boolean) {
        for (table in before.keys) {
            if (table == "assessment_questions" && allowAssessmentQuestionGrowth) {
                assertTrue(after.getValue(table).containsAll(before.getValue(table)))
            } else {
                assertEquals("Protected rows changed in $table", before[table], after[table])
            }
        }
    }

    private fun physicsScopes(): Map<String, Set<String>> = mapOf(
        "test_phys_batch1_grand_mechanics_assessment" to setOf("chap_phys_units_measurements", "chap_phys_kinematics", "chap_phys_laws_of_motion", "chap_phys_work_energy_power", "chap_phys_rotational_motion", "chap_phys_gravitation"),
        "test_phys_batch2_thermal_waves_mastery" to setOf("chap_phys_properties_of_bulk_matter", "chap_phys_thermodynamics", "chap_phys_kinetic_theory", "chap_phys_oscillations", "chap_phys_waves"),
        "test_phys_emi_ac_mastery" to setOf("chap_phys_electromagnetic_induction", "chap_phys_alternating_current"),
        "test_phys_modern_physics_mastery" to setOf("chap_phys_dual_nature", "chap_phys_atoms", "chap_phys_nuclei", "chap_phys_semiconductors"),
        "test_phys_batch3_class12_grand_mastery" to setOf("chap_phys_electrostatics", "chap_phys_current_electricity", "chap_phys_magnetic_effects_magnetism", "chap_phys_electromagnetic_induction", "chap_phys_alternating_current", "chap_phys_electromagnetic_waves", "chap_phys_optics", "chap_phys_dual_nature", "chap_phys_atoms", "chap_phys_nuclei", "chap_phys_semiconductors")
    )
}
