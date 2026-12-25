package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.AceStudentMcqPool
import com.example.data.repository.TeachingEngineRepository
import com.example.data.seed.AssessmentSeedData
import com.example.data.seed.ChemistryBatch1SeedData
import com.example.data.seed.ChemistryBatch2SeedData
import com.example.data.seed.ChemistryBatch3SeedData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAssessmentCapacityRecoveryProbeTest {

    @Test
    fun measureHeldDefinitionsWithoutActivation() = runBlocking {

        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        try {
            val repo = TeachingEngineRepository(db)
            repo.initializeSeedDataIfNeeded()

            val dao = db.assessmentDao()

            val publishedBefore =
                dao.getAllPublishedAssessmentsSync().map { it.id }.toSet()

            val definitions =
                AssessmentSeedData.getDefaultAssessments() +
                ChemistryBatch1SeedData.getDefaultAssessments() +
                ChemistryBatch2SeedData.getDefaultAssessments() +
                ChemistryBatch3SeedData.getDefaultAssessments()

            assertEquals(31, definitions.size)
            assertEquals(31, definitions.map { it.id }.toSet().size)

            val existingBefore = definitions.associate {
                it.id to (dao.getAssessmentById(it.id) != null)
            }

            assertTrue(existingBefore.values.none { it })

            val mappings = mapOf(
                "ch_biomolecules" to "chap_biomolecules",
                "ch_breathing_exchange" to "chap_breathing",
                "ch_cell_cycle" to "chap_cell_cycle",
                "ch_plant_kingdom" to "chap_plant_king",
                "ch_reproductive_health" to "chap_repro_health",
                "ch_human_health_disease" to "chap_human_health",
                "ch_microbes_human_welfare" to "chap_microbes",
                "ch_excretory_products" to "chap_excretion",
                "ch_anatomy_flowering_plants" to "chap_anatomy",
                "ch_biotech_principles" to "chap_biotech_principles"
            )

            val allChapters = db.chapterDao()
                .getAllChaptersSync().associateBy { it.id }

            val routeChapters = repo.getChaptersForExam("NEET")
                .associateBy { it.id }

            val concepts = repo.getConceptsForExam("NEET")
                .associateBy { it.id }

            val technicalIDs = AceStudentMcqPool.eligible(db)
                .map { it.id }.toSet()

            val routeQuestions = repo.getQuestionsForExam("NEET")
                .filter { it.id in technicalIDs }
                .distinctBy { it.id }

            val optionsByQuestion = db.questionOptionDao()
                .getAllOptionsSync().groupBy { it.questionId }

            val summary = mutableListOf(
                "AssessmentID\tLegacySubject\tCanonicalSubject\tLegacyChapter\tProposedChapter\tSelectionMode\tRouteStatus\tRequested\tTechnicalCount\tDisposition\tActivated"
            )

            val candidateRows = mutableListOf(
                "AssessmentID\tQuestionID\tConceptID\tChapterID\tQuestionType\tContentFingerprintSHA256"
            )

            fun field(value: String): String {
                require(value.matches(Regex("[A-Za-z0-9._:-]+")))
                return value
            }

            fun appendRow(target: MutableList<String>, vararg values: Any) {
                target.add(values.joinToString("\t") {
                    field(it.toString())
                })
            }

            for (d in definitions.sortedBy { it.id }) {

                assertEquals("NEET", d.examType)
                assertNull(d.topicId)

                val subject =
                    if (d.subjectId == "BIOLOGY") "subj_bio"
                    else d.subjectId

                val legacyChapter = d.chapterId

                val proposedChapter =
                    legacyChapter?.let { mappings[it] ?: it }

                val routeStatus = when {
                    proposedChapter == null ->
                        "SUBJECT_WIDE_UPPER_BOUND"

                    allChapters[proposedChapter] == null ->
                        "CHAPTER_NOT_FOUND"

                    routeChapters[proposedChapter] == null ->
                        "EXCLUDED_FROM_NEET_ROUTE"

                    routeChapters[proposedChapter]?.subjectId != subject ->
                        "SUBJECT_MISMATCH"

                    else -> "IN_NEET_ROUTE"
                }

                val scoped = routeQuestions.filter { q ->

                    val concept = concepts[q.conceptId]

                    concept != null &&
                        routeChapters[concept.chapterId]?.subjectId == subject &&
                        (proposedChapter == null ||
                            concept.chapterId == proposedChapter) &&
                        (d.conceptId == null || q.conceptId == d.conceptId)

                }.sortedBy { it.id }

                val disposition = when {
                    routeStatus !in setOf(
                        "IN_NEET_ROUTE",
                        "SUBJECT_WIDE_UPPER_BOUND"
                    ) -> "HOLD_ROUTE"

                    d.selectionMode == "PYQ" ->
                        "HOLD_PYQ_PROVENANCE"

                    d.selectionMode in setOf("MISTAKE_BASED","ADAPTIVE") ->
                        "HOLD_PERSONALIZED_MODE"

                    scoped.size < d.questionCount ->
                        "HOLD_INSUFFICIENT_TECHNICAL_POOL"

                    else -> "TECHNICAL_CAPACITY_ONLY"
                }

                appendRow(
                    summary,
                    d.id, d.subjectId, subject,
                    legacyChapter ?: "-",
                    proposedChapter ?: "-",
                    d.selectionMode, routeStatus,
                    d.questionCount, scoped.size,
                    disposition, false
                )

                for (q in scoped) {

                    val bytes = ByteArrayOutputStream()

                    DataOutputStream(bytes).use { out ->

                        fun text(value: String) {
                            val encoded = value.toByteArray(Charsets.UTF_8)
                            out.writeInt(encoded.size)
                            out.write(encoded)
                        }

                        text("PREPVIA-RECOVERY-QUESTION-FINGERPRINT-V1")
                        text(q.id)
                        text(q.conceptId)
                        text(q.questionType)
                        text(q.prompt)
                        text(q.explanation)

                        val answers = optionsByQuestion[q.id]
                            .orEmpty().sortedBy { it.label }

                        out.writeInt(answers.size)

                        for (option in answers) {
                            text(option.label)
                            text(option.text)
                            out.writeBoolean(option.isCorrect)
                        }
                    }

                    val fingerprint = MessageDigest.getInstance("SHA-256")
                        .digest(bytes.toByteArray())
                        .joinToString("") {
                            "%02x".format(it.toInt() and 0xff)
                        }

                    appendRow(
                        candidateRows,
                        d.id,
                        q.id,
                        q.conceptId,
                        requireNotNull(concepts[q.conceptId]).chapterId,
                        q.questionType,
                        fingerprint
                    )
                }
            }

            assertEquals(
                publishedBefore,
                dao.getAllPublishedAssessmentsSync().map { it.id }.toSet()
            )

            assertEquals(
                existingBefore,
                definitions.associate {
                    it.id to (dao.getAssessmentById(it.id) != null)
                }
            )

            assertEquals(32, summary.size)

            val summaryFile = File(
                requireNotNull(System.getenv("PREPVIA_RECOVERY_SUMMARY"))
            )

            val questionsFile = File(
                requireNotNull(System.getenv("PREPVIA_RECOVERY_QUESTIONS"))
            )

            assertTrue(summaryFile.createNewFile())
            assertTrue(questionsFile.createNewFile())

            summaryFile.writeText(summary.joinToString("\n") + "\n")
            questionsFile.writeText(candidateRows.joinToString("\n") + "\n")

        } finally {
            db.close()
        }
    }
}
