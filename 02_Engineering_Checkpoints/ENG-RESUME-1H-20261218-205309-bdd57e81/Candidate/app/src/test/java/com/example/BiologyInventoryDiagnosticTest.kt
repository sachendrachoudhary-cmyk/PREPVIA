package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import com.example.data.seed.PilotData
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BiologyInventoryDiagnosticTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repo = TeachingEngineRepository(db, GeminiClient())
        repo.initializeSeedDataIfNeeded()
        repo.seedPhysicsBatch1OnDemand()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun printBiologyInventoryComparison() = runBlocking {
        val sourceQuestions = PilotData.getInitialQuestions().map { it.first }
        val sourceIds = sourceQuestions.map { it.id }
        val duplicateIds = sourceIds.groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }

        val databaseQuestions = db.questionDao().getAllQuestionsSync()
        val databaseIds = databaseQuestions.map { it.id }.toSet()
        val missingSourceIds = sourceIds.toSet() - databaseIds
        val sourceIdsPresent = sourceIds.toSet().intersect(databaseIds)

        val misclassifiedSourceQuestions = sourceQuestions.filter { q ->
            val physics = repo.unifiedLearningPriorityService.isPhysicsQuestion(q)
            val chemistry = repo.unifiedLearningPriorityService.isChemistryQuestion(q)
            val mathematics = repo.unifiedLearningPriorityService.isMathematicsQuestion(q)

            if (physics || chemistry || mathematics) {
                println(
                    "BIOLOGY_CLASSIFIER_FLAGS " +
                        "id=${q.id} conceptId=${q.conceptId} " +
                        "physics=$physics chemistry=$chemistry mathematics=$mathematics"
                )
            }

            physics || chemistry || mathematics
        }

        val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

        misclassifiedSourceQuestions.forEach { q ->
            val concept = allConcepts[q.conceptId]
            val chapter = concept?.let { allChapters[it.chapterId] }

            println(
                "BIOLOGY_DIAGNOSTIC_LINK " +
                    "questionId=${q.id} " +
                    "conceptId=${q.conceptId} " +
                    "conceptFound=${concept != null} " +
                    "chapterId=${concept?.chapterId} " +
                    "chapterName=${chapter?.name} " +
                    "subjectId=${chapter?.subjectId}"
            )
        }
        val biologyMappingMismatches = sourceQuestions.filter { q ->
            val concept = allConcepts[q.conceptId]
            val chapter = concept?.let { allChapters[it.chapterId] }
            val mappedToBiology = chapter?.subjectId == "subj_bio"
            val classifiedAsBiology =
                repo.unifiedLearningPriorityService.isBiologyQuestion(q)

            mappedToBiology != classifiedAsBiology
        }

        biologyMappingMismatches.forEach { q ->
            val concept = allConcepts[q.conceptId]
            val chapter = concept?.let { allChapters[it.chapterId] }

            println(
                "BIOLOGY_AUTHORITATIVE_MAPPING_MISMATCH " +
                    "id=${q.id} conceptId=${q.conceptId} " +
                    "chapterId=${chapter?.id} subjectId=${chapter?.subjectId} " +
                    "classifiedAsBiology=${repo.unifiedLearningPriorityService.isBiologyQuestion(q)}"
            )
        }

        println("BIOLOGY_AUTHORITATIVE_MAPPING_MISMATCH_COUNT=${biologyMappingMismatches.size}")
        println("BIOLOGY_DIAGNOSTIC_CLASSIFIED_OUT_OF_BIOLOGY=${misclassifiedSourceQuestions.size}")
        misclassifiedSourceQuestions.forEach { q ->
            println("BIOLOGY_DIAGNOSTIC_OUTSIDE_BIO id=${q.id} conceptId=${q.conceptId}")
        }
        sourceQuestions.groupBy { q ->
            val concept = allConcepts[q.conceptId]
            val chapter = concept?.let { allChapters[it.chapterId] }
            "${chapter?.subjectId ?: "NO_SUBJECT"}|" +
                "${chapter?.id ?: "NO_CHAPTER"}|" +
                "${chapter?.name ?: "UNKNOWN_CHAPTER"}"
        }.toSortedMap().forEach { (chapterKey, questions) ->
            println(
                "BIOLOGY_CHAPTER_INVENTORY chapter=$chapterKey " +
                    "count=${questions.size} " +
                    "ids=${questions.joinToString(",") { it.id }}"
            )
        }

        val availability = repo.checkNeet720AssessmentAvailability()

        allChapters.values.groupBy { it.subjectId }
            .toSortedMap()
            .forEach { (subjectId, subjectChapters) ->
                println(
                    "CHAPTER_SUBJECT_INVENTORY subject=$subjectId " +
                        "count=${subjectChapters.size} " +
                        "ids=${subjectChapters.joinToString(",") { it.id }}"
                )
            }

        println("BIOLOGY_DIAGNOSTIC_SOURCE_COUNT=${sourceQuestions.size}")
        println("BIOLOGY_DIAGNOSTIC_UNIQUE_SOURCE_IDS=${sourceIds.toSet().size}")
        println("BIOLOGY_DIAGNOSTIC_DUPLICATE_SOURCE_IDS=$duplicateIds")
        println("BIOLOGY_DIAGNOSTIC_DATABASE_TOTAL=${databaseQuestions.size}")
        println("BIOLOGY_DIAGNOSTIC_SOURCE_IDS_PRESENT=${sourceIdsPresent.size}")
        println("BIOLOGY_DIAGNOSTIC_SOURCE_IDS_MISSING=$missingSourceIds")
        println("BIOLOGY_DIAGNOSTIC_AVAILABLE_BIO=${availability.availableBioCount}")
        println("BIOLOGY_DIAGNOSTIC_AVAILABLE_CHEM=${availability.availableChemCount}")
        println("BIOLOGY_DIAGNOSTIC_AVAILABLE_PHYS=${availability.availablePhysCount}")

        assertTrue("Diagnostic completed", true)
    }

    @Test
    fun printPhysicsInventoryScopeDiagnostic() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }
        val service = repo.unifiedLearningPriorityService

        val physicsQuestions = allQuestions.filter { service.isPhysicsQuestion(it) }
        val neetFilteredPhysics = physicsQuestions.filter {
            !it.id.startsWith("q_jee_") &&
                !it.conceptId.contains("jee", ignoreCase = true)
        }

        println("PHYSICS_DIAG_CLASSIFIED_TOTAL=${physicsQuestions.size}")
        println("PHYSICS_DIAG_AFTER_EXISTING_NEET_FILTER=${neetFilteredPhysics.size}")

        physicsQuestions.groupBy { q ->
            val concept = allConcepts[q.conceptId]
            val chapter = concept?.let { allChapters[it.chapterId] }
            "${chapter?.subjectId ?: "NO_SUBJECT"}|" +
                "${chapter?.id ?: "NO_CHAPTER"}|" +
                "${chapter?.name ?: "UNKNOWN_CHAPTER"}"
        }.toSortedMap().forEach { (mapping, questions) ->
            val countedByExistingFilter = questions.filter {
                !it.id.startsWith("q_jee_") &&
                    !it.conceptId.contains("jee", ignoreCase = true)
            }

            println(
                "PHYSICS_DIAG_GROUP mapping=[$mapping] " +
                    "total=${questions.size} " +
                    "neetFilterCount=${countedByExistingFilter.size} " +
                    "questionIds=${questions.joinToString(",") { it.id }}"
            )
        }

        physicsQuestions.forEach { q ->
            val concept = allConcepts[q.conceptId]
            val chapter = concept?.let { allChapters[it.chapterId] }
            val passesFilter = !q.id.startsWith("q_jee_") &&
                !q.conceptId.contains("jee", ignoreCase = true)

            if (chapter?.subjectId != "subj_phys" ||
                q.conceptId.contains("jee", ignoreCase = true) ||
                q.id.startsWith("q_jee_") ||
                concept == null || chapter == null
            ) {
                println(
                    "PHYSICS_DIAG_REVIEW id=${q.id} " +
                        "conceptId=${q.conceptId} " +
                        "chapterId=${chapter?.id} " +
                        "chapterSubject=${chapter?.subjectId} " +
                        "passesExistingNeetFilter=$passesFilter"
                )
            }
        }

        assertTrue("Physics scope diagnostic completed", true)
    }
}






