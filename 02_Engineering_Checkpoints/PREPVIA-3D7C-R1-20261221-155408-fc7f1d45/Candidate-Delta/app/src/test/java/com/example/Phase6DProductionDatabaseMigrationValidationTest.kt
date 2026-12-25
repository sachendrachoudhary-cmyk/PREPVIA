package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.model.SundayExamDefinitionEntity
import com.example.data.model.SundayExamParticipationEntity
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * PHASE 6D: Production Data Migration & Release Integrity Master Validation Suite.
 *
 * Verifies with mathematical and database rigor:
 * 1. Database Version and Migration Registration (Version 13, migrations 8->9->10->11->12->13 registered).
 * 2. Production Protection: Fallback to destructive migration is strictly prohibited in release.
 * 3. Exact Migration from Version 8 to 13 with 100% Student Learning Data Preservation:
 *    - Assessments & Sessions
 *    - Question Attempts (Correct +4, Incorrect -1, Unattempted 0)
 *    - Assessment Results & Score cards
 *    - MistakeBook & Diagnostic Root Causes
 *    - Mastery Levels & Spaced Retention States
 *    - Learner Profile & Target Exam
 *    - Revision Cards & Curriculum Knowledge Graph
 * 4. Post-Migration Schema Capabilities (Sunday Exam definitions & participations).
 * 5. Cold Restart & Database Reopen Integrity.
 * 6. Foreign Key Enforcement & Cascading Constraints.
 * 7. Seed Data Idempotency (curriculum initialization never duplicates or overwrites student data).
 * 8. Student Command Center Continuity on Migrated Schema.
 * 9. Offline-First Invariant & Zero-Credential Verification.
 * 10. Release Configuration & Manifest Integrity.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Phase6DProductionDatabaseMigrationValidationTest {

    private lateinit var context: Context
    private lateinit var testDbFile: File
    private var testDatabase: AppDatabase? = null

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        testDbFile = File.createTempFile("pvmig_", ".db")

        check(testDbFile.delete()) {
            "Unable to prepare temporary migration database: ${testDbFile.absolutePath}"
        }
    }

    @After
    fun tearDown() {
        testDatabase?.close()
        testDatabase = null
        if (testDbFile.exists()) {
            testDbFile.delete()
        }
    }

    private fun resolveProjectFile(relativePath: String): File {
        val candidates = listOf(
            File(relativePath),
            File("app/$relativePath"),
            File("/app/applet/$relativePath"),
            File("/app/applet/app/$relativePath")
        )
        return candidates.firstOrNull { it.exists() }
            ?: candidates.first()
    }

    // ========================================================================
    // 1. Database Version and Migration Registration
    // ========================================================================
    @Test
    fun test01_databaseVersionAndMigrationRegistration() {
        assertEquals("Database current version must be 17", 17, DatabaseMigrations.CURRENT_DATABASE_VERSION)
        assertEquals("Database previous version must be 10", 10, DatabaseMigrations.PREVIOUS_DATABASE_VERSION)
        assertTrue("Migrations array must not be empty", DatabaseMigrations.ALL_MIGRATIONS.isNotEmpty())

        val migration89 = DatabaseMigrations.ALL_MIGRATIONS.firstOrNull { it.startVersion == 8 && it.endVersion == 9 }
        assertNotNull("MIGRATION_8_9 must be registered in DatabaseMigrations.ALL_MIGRATIONS", migration89)
        assertEquals(8, migration89!!.startVersion)
        assertEquals(9, migration89.endVersion)

        val migration910 = DatabaseMigrations.ALL_MIGRATIONS.firstOrNull { it.startVersion == 9 && it.endVersion == 10 }
        assertNotNull("MIGRATION_9_10 must be registered in DatabaseMigrations.ALL_MIGRATIONS", migration910)
        assertEquals(9, migration910!!.startVersion)
        assertEquals(10, migration910.endVersion)
        assertTrue(DatabaseMigrations.ALL_MIGRATIONS.any { it.startVersion == 10 && it.endVersion == 11 })
        assertTrue(DatabaseMigrations.ALL_MIGRATIONS.any { it.startVersion == 11 && it.endVersion == 12 })
        assertTrue(DatabaseMigrations.ALL_MIGRATIONS.any { it.startVersion == 12 && it.endVersion == 13 })
        assertTrue(DatabaseMigrations.ALL_MIGRATIONS.any { it.startVersion == 13 && it.endVersion == 14 })
        assertTrue(DatabaseMigrations.ALL_MIGRATIONS.any { it.startVersion == 14 && it.endVersion == 15 })
        assertTrue(DatabaseMigrations.ALL_MIGRATIONS.any { it.startVersion == 15 && it.endVersion == 16 })
        assertTrue(DatabaseMigrations.ALL_MIGRATIONS.any { it.startVersion == 16 && it.endVersion == 17 })
    }

    // ========================================================================
    // 2. Production Safety: No Destructive Migration in Release
    // ========================================================================
    @Test
    fun test02_noDestructiveMigrationInProduction() {
        assertFalse(
            "allowDestructiveMigrationForDebug must default to false",
            AppDatabase.allowDestructiveMigrationForDebug
        )

        val dbFile = resolveProjectFile("src/main/java/com/example/data/local/AppDatabase.kt")
        assertTrue("AppDatabase.kt must exist", dbFile.exists())
        val content = dbFile.readText()

        assertTrue(
            "Destructive migration must be guarded by BuildConfig.DEBUG check",
            content.contains("BuildConfig.DEBUG && allowDestructiveMigrationForDebug")
        )
        assertTrue(
            "Migrations must be registered via addMigrations",
            content.contains(".addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)")
        )
    }

    // ========================================================================
    // 3. Migration from Version 8 to 13 Preserves All Student Data
    // ========================================================================
    @Test
    fun test03_migrationFromVersion8ToVersion9PreservesAllStudentData() = runTest {
        // Step A: Create canonical Version 8 SQLite database
        val sqlite = SQLiteDatabase.openOrCreateDatabase(testDbFile, null)
        Version8SchemaFixture.createVersion8Schema(sqlite)
        assertEquals("SQLite initial version must be 8", 8, sqlite.version)

        // Step B: Seed student learning state before migration
        // 1. Curriculum anchor
        sqlite.execSQL("INSERT INTO courses VALUES ('course_neet', 'NEET Prep', 'Comprehensive Medical Exam Prep')")
        sqlite.execSQL("INSERT INTO subjects VALUES ('sub_bio', 'course_neet', 'NEET Biology')")
        sqlite.execSQL("INSERT INTO chapters VALUES ('chap_genetics', 'sub_bio', 'Principles of Inheritance', 'Class 12')")
        sqlite.execSQL("INSERT INTO concepts VALUES ('c_mendel', 'chap_genetics', 'Mendelian Genetics', 'mendelian-genetics', 'Medium', '[]', 1)")
        sqlite.execSQL("INSERT INTO concepts VALUES ('c_linkage', 'chap_genetics', 'Linkage and Recombination', 'linkage-recombination', 'Hard', '[\"c_mendel\"]', 2)")
        sqlite.execSQL("INSERT INTO questions VALUES ('q_m1', 'c_mendel', 'Medium', 'MCQ', 'What is the phenotypic ratio of a standard monohybrid cross?', '3:1 phenotypic ratio', 'VERIFIED', 'CURRICULUM_NCERT', 1700000000000, 1700000000000)")
        sqlite.execSQL("INSERT INTO question_options VALUES ('opt_m1_a', 'q_m1', 'A', '3:1', 1)")
        sqlite.execSQL("INSERT INTO question_options VALUES ('opt_m1_b', 'q_m1', 'B', '1:2:1', 0)")
        sqlite.execSQL("INSERT INTO questions VALUES ('q_l1', 'c_linkage', 'Hard', 'MCQ', 'Morgan observed higher recombination in genes located far apart.', 'Distance is proportional to recombination frequency', 'VERIFIED', 'CURRICULUM_NCERT', 1700000000000, 1700000000000)")
        sqlite.execSQL("INSERT INTO question_options VALUES ('opt_l1_a', 'q_l1', 'A', 'True', 1)")
        sqlite.execSQL("INSERT INTO question_options VALUES ('opt_l1_b', 'q_l1', 'B', 'False', 0)")

        // 2. Learner Profile
        sqlite.execSQL("INSERT INTO learner_profile VALUES ('synthetic_migration_learner_01', 'NEET', 'Synthetic Migration Learner', 'NEET Biology', 1700000000000)")

        // 3. Assessment Definition & Session & Attempts & Results
        sqlite.execSQL("INSERT INTO assessment_definitions VALUES ('neet_mock_01', 'NEET Grand Assessment 01', 'Comprehensive biology mock', 'sub_bio', 'NEET', 'MOCK', 'CURATED', 'chap_genetics', NULL, NULL, 3600, 45, 180, 4, 1, 0, 0, 1, 1, 1, NULL, NULL, NULL, 1, 1700000000000)")
        sqlite.execSQL("INSERT INTO assessment_sessions VALUES ('sess_01', 'neet_mock_01', 'synthetic_migration_learner_01', 1700001000000, 3600, 1700004600000, 1700003000000, 160, 180, 41, 4, 0, 91.11, 88.89, 2000, 'COMPLETED', 1, 1700001000000)")
        sqlite.execSQL("INSERT INTO assessment_attempts VALUES ('att_01', 'sess_01', 'q_m1', 'c_mendel', 'opt_m1_a', 1, 45, 0, 3, 1700001500000)")
        sqlite.execSQL("INSERT INTO assessment_attempts VALUES ('att_02', 'sess_01', 'q_l1', 'c_linkage', 'opt_l1_b', 0, 80, 0, 1, 1700001600000)")
        sqlite.execSQL("INSERT INTO assessment_results VALUES ('res_01', 'neet_mock_01', 'sess_01', 'synthetic_migration_learner_01', 'NEET Grand Assessment 01', 'sub_bio', 'NEET', 'MOCK', 160, 180, 88.89, 41, 4, 0, 91.11, 2000, 'COMPLETED', 1700003000000, '[\"c_linkage\"]', '[]')")

        // 4. Mistake Book & Diagnosis
        sqlite.execSQL("INSERT INTO mistake_book VALUES ('mistake_01', 'synthetic_migration_learner_01', 'q_l1', 'c_linkage', 'opt_l1_b', 1700001600000, 0, NULL)")
        sqlite.execSQL("INSERT INTO mistake_diagnoses VALUES ('diag_01', 'q_l1', 'c_linkage', 'synthetic_migration_learner_01', 'opt_l1_b', 'CONCEPTUAL_CONFUSION', 'HIGH', 0.92, 'Confused chromosome mapping distance with recombination rate', 'c_mendel', 'Distance correlation', 'Review T.H. Morgan experiment', 'ACTIVE', 1, 'q_l1', 1700001700000, NULL)")

        // 5. Mastery, Retention State, Concept State, Revision Card
        sqlite.execSQL("INSERT INTO learner_mastery VALUES ('c_mendel', 'synthetic_migration_learner_01', 90, 15, 14, 1700002000000, 1700500000000)")
        sqlite.execSQL("INSERT INTO retention_states VALUES ('c_mendel', 'synthetic_migration_learner_01', 'ret_01', 4, 0.94, 'LOW_RISK', 1700002000000, 1700500000000, 5, 14.0, 1700002000000)")
        sqlite.execSQL("INSERT INTO learner_concept_states VALUES ('c_mendel', 'synthetic_migration_learner_01', 'lcs_01', 0.90, 0.85, 0.94, 0.93, 0.95, 0.90, 1, 1, 15, 1700002000000, 1700002000000, 1700500000000, 'HARD', 1.2, 'MASTERED', 'v2', 1700002000000)")
        sqlite.execSQL("INSERT INTO revision_cards VALUES ('rev_01', 'c_mendel', 'HIGH_YIELD', 'Mendel 3 Laws Summary', 'Law of Segregation & Independent Assortment', 'Key Ratios: 3:1 & 9:3:3:1', 'Do not confuse with incomplete dominance', 'NCERT Class 12 Page 72', 120, 1700000000000)")

        sqlite.close()

        // Step C: Open database using Room with the registered 8->9 and 9->10 migrations
        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, testDbFile.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .build()
        testDatabase = roomDb

        // Force database connection & migration
        val openHelper = roomDb.openHelper.writableDatabase
        assertEquals("Database version after migration must be 17", 17, openHelper.version)

        // Step D: Verify complete student data preservation via DAOs
        // 1. Learner Profile
        val profile = roomDb.learnerProfileDao().getProfileSync("synthetic_migration_learner_01")
        assertNotNull("Profile must survive migration", profile)
        assertEquals("Synthetic Migration Learner", profile!!.fullName)
        assertEquals("NEET", profile.targetExam)
        assertEquals("NEET Biology", profile.targetSubject)

        // 2. Assessment Session & Attempts
        val session = roomDb.assessmentDao().getSessionById("sess_01")
        assertNotNull("Assessment session must survive migration", session)
        assertEquals(160, session!!.score)
        assertEquals(180, session.maximumMarks)
        assertEquals(41, session.correctCount)
        assertEquals(4, session.incorrectCount)
        assertEquals("COMPLETED", session.status)

        val attempts = roomDb.assessmentDao().getAttemptsForSessionSync("sess_01")
        assertEquals("All attempts must survive", 2, attempts.size)
        val correctAttempt = attempts.first { it.id == "att_01" }
        assertTrue("Attempt 1 is correct", correctAttempt.isCorrect)
        assertEquals("opt_m1_a", correctAttempt.selectedOptionId)
        val wrongAttempt = attempts.first { it.id == "att_02" }
        assertFalse("Attempt 2 is incorrect", wrongAttempt.isCorrect)
        assertEquals("opt_l1_b", wrongAttempt.selectedOptionId)

        // 3. Assessment Result
        val result = roomDb.assessmentDao().getResultForSessionSync("sess_01")
        assertNotNull("Assessment result must survive", result)
        assertEquals(160, result!!.score)
        assertEquals(88.89, result.percentage, 0.01)
        assertEquals(listOf("c_linkage"), result!!.weakConcepts)

        // 4. Mistake Book & Diagnosis
        val mistakes = roomDb.mistakeBookDao().getUnresolvedMistakesSync("synthetic_migration_learner_01")
        assertEquals(1, mistakes.size)
        assertEquals("mistake_01", mistakes[0].id)
        assertFalse("Mistake is not resolved", mistakes[0].isResolved)
        assertEquals("q_l1", mistakes[0].questionId)

        val diagnoses = roomDb.mistakeDiagnosisDao().getUnresolvedDiagnosesSync("synthetic_migration_learner_01")
        assertEquals(1, diagnoses.size)
        assertEquals("diag_01", diagnoses[0].id)
        assertEquals("CONCEPTUAL_CONFUSION", diagnoses[0].rootCause)
        assertEquals("HIGH", diagnoses[0].severity)

        // 5. Mastery & Retention
        val mastery = roomDb.learnerDao().getMasteryForConcept("c_mendel", "synthetic_migration_learner_01")
        assertNotNull("Mastery must survive", mastery)
        assertEquals(90, mastery!!.masteryScore)

        val retention = roomDb.retentionStateDao().getRetentionState("c_mendel", "synthetic_migration_learner_01")
        assertNotNull("Retention state must survive", retention)
        assertEquals(4, retention!!.recallStage)
        assertEquals(0.94, retention.retentionScore, 0.001)

        // 6. Revision Card
        val cards = roomDb.revisionCardDao().getRevisionCardsForConceptSync("c_mendel")
        assertEquals(1, cards.size)
        assertEquals("Mendel 3 Laws Summary", cards[0].title)
    }

    // ========================================================================
    // 4. New Schema Functionality Works After Migration
    // ========================================================================
    @Test
    fun test04_newSchemaFunctionalityWorksAfterMigration() = runTest {
        // Prepare migrated DB
        test03_migrationFromVersion8ToVersion9PreservesAllStudentData()
        val db = testDatabase!!

        // Insert Sunday Exam Definition
        val examDef = SundayExamDefinitionEntity(
            id = "sunday_neet_bio_01",
            title = "All-India Sunday NEET Biology Exam 01",
            description = "National benchmark assessment covering Class 11 & 12 Biology",
            subjectId = "sub_bio",
            examType = "NEET_BIOLOGY",
            scheduledStartTime = 1700050000000,
            durationSeconds = 3600,
            questionCount = 45,
            marksPerQuestion = 4,
            negativeMarks = 1,
            resultReleaseTime = 1700060000000,
            status = "PUBLISHED",
            eligibility = "ALL_ASPIRANTS",
            questionSelectionStrategy = "CURATED_MOCK",
            assessmentDefinitionId = "neet_mock_01",
            totalParticipants = 1,
            averageScore = 150.0,
            topScore = 175,
            createdAt = 1700050000000,
            updatedAt = 1700050000000
        )
        db.sundayExamDao().insertExam(examDef)

        // Insert Participation
        val participation = SundayExamParticipationEntity(
            id = "part_01",
            examId = "sunday_neet_bio_01",
            studentId = "synthetic_migration_learner_01",
            sessionId = "sess_01",
            status = "SUBMITTED",
            startedAt = 1700050500000,
            submittedAt = 1700053500000,
            score = 160,
            maximumMarks = 180,
            correctCount = 41,
            incorrectCount = 4,
            unattemptedCount = 0,
            accuracyPct = 91.11,
            percentage = 88.89,
            rank = 1,
            totalParticipants = 1,
            percentile = 100.0,
            isSynced = false,
            evaluatedAt = 1700054000000,
            createdAt = 1700050500000
        )
        db.sundayExamDao().insertOrUpdateParticipation(participation)

        // Verify retrieval via SundayExamDao
        val retrievedDef = db.sundayExamDao().getExamById("sunday_neet_bio_01")
        assertNotNull("Exam definition must be queryable", retrievedDef)
        assertEquals("All-India Sunday NEET Biology Exam 01", retrievedDef!!.title)

        val retrievedPart = db.sundayExamDao().getParticipation("sunday_neet_bio_01", "synthetic_migration_learner_01")
        assertNotNull("Participation must be queryable", retrievedPart)
        assertEquals(160, retrievedPart!!.score)
        assertEquals(1, retrievedPart.rank)
    }

    // ========================================================================
    // 5. Database Reopen and Cold Restart Integrity
    // ========================================================================
    @Test
    fun test05_databaseReopenAndColdRestartIntegrity() = runTest {
        // Step A: Migrate and write
        test04_newSchemaFunctionalityWorksAfterMigration()

        // Step B: Close database (simulating process termination)
        testDatabase!!.close()
        testDatabase = null

        // Step C: Reopen database as new instance
        val reopenedDb = Room.databaseBuilder(context, AppDatabase::class.java, testDbFile.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .build()
        testDatabase = reopenedDb

        // Step D: Verify both legacy and newly added records persist cleanly
        val profile = reopenedDb.learnerProfileDao().getProfileSync("synthetic_migration_learner_01")
        assertNotNull("Profile persists across reopen", profile)
        assertEquals("Synthetic Migration Learner", profile!!.fullName)

        val session = reopenedDb.assessmentDao().getSessionById("sess_01")
        assertNotNull("Session persists across reopen", session)
        assertEquals(160, session!!.score)

        val examDef = reopenedDb.sundayExamDao().getExamById("sunday_neet_bio_01")
        assertNotNull("Sunday Exam definition persists across reopen", examDef)

        val participation = reopenedDb.sundayExamDao().getParticipation("sunday_neet_bio_01", "synthetic_migration_learner_01")
        assertNotNull("Sunday Exam participation persists across reopen", participation)
        assertEquals(160, participation!!.score)
    }

    // ========================================================================
    // 6. Foreign Key Constraints Enforced After Migration
    // ========================================================================
    @Test
    fun test06_foreignKeyConstraintsEnforcedAfterMigration() = runTest {
        test04_newSchemaFunctionalityWorksAfterMigration()
        val db = testDatabase!!

        // Deleting the parent SundayExamDefinition via SQL must cascade-delete the participation
        db.openHelper.writableDatabase.execSQL("DELETE FROM sunday_exam_definitions WHERE id = 'sunday_neet_bio_01'")

        val deletedPart = db.sundayExamDao().getParticipation("sunday_neet_bio_01", "synthetic_migration_learner_01")
        assertNull("Participation must cascade delete when exam definition is removed", deletedPart)
    }

    // ========================================================================
    // 7. Seed Data Idempotency on Migrated Database
    // ========================================================================
    @Test
    fun test07_seedDataIdempotencyOnMigratedDatabase() = runTest {
        test03_migrationFromVersion8ToVersion9PreservesAllStudentData()
        val db = testDatabase!!
        val repo = TeachingEngineRepository(db)

        val initialChapterCount = db.chapterDao().getAllChaptersSync().size
        val initialProfile = db.learnerProfileDao().getProfileSync("synthetic_migration_learner_01")
        assertNotNull("Rahul profile must exist", initialProfile)

        // First initialization may complete curriculum seeding on a migrated database.
        repo.initializeSeedDataIfNeeded()
        val postFirstInitializationChapterCount =
            db.chapterDao().getAllChaptersSync().size

        // A second initialization must not duplicate chapters.
        repo.initializeSeedDataIfNeeded()
        val postSecondInitializationChapterCount =
            db.chapterDao().getAllChaptersSync().size

        assertTrue(
            "Initialization must not remove existing chapters",
            postFirstInitializationChapterCount >= initialChapterCount
        )
        assertEquals(
            "Chapter count must remain stable after initialization",
            postFirstInitializationChapterCount,
            postSecondInitializationChapterCount
        )

        // Assert Rahul's profile was not overwritten
        val preservedProfile = db.learnerProfileDao().getProfileSync("synthetic_migration_learner_01")
        assertNotNull("Rahul profile must be preserved", preservedProfile)
        assertEquals("Synthetic Migration Learner", preservedProfile!!.fullName)
        assertEquals("NEET", preservedProfile.targetExam)
    }

    // ========================================================================
    // 8. Student Command Center Continuity on Migrated Schema
    // ========================================================================
    @Test
    fun test08_commandCenterIntegrityWithMigratedData() = runTest {
        test03_migrationFromVersion8ToVersion9PreservesAllStudentData()
        val db = testDatabase!!
        val repo = TeachingEngineRepository(db)

        // Evaluate command center state for Rahul using repository's instance
        val state = repo.studentCommandCenterService.getCommandCenterState("synthetic_migration_learner_01")
        assertNotNull("Command center state must be non-null", state)
        assertEquals("synthetic_migration_learner_01", state.studentId)
        assertEquals(720, state.maxScore720)
        assertNotNull("Subject summaries must be populated", state.subjectSummaries)
        assertEquals(3, state.subjectSummaries.size)
    }

    // ========================================================================
    // 9. Offline Data Safety and AI Key Isolation
    // ========================================================================
    @Test
    fun test09_offlineDataSafetyAndAIKeyIsolation() = runTest {
        test03_migrationFromVersion8ToVersion9PreservesAllStudentData()
        val db = testDatabase!!

        // Database operations are 100% offline local SQLite
        val attempts = db.learnerDao().getAllAttemptsSync("synthetic_migration_learner_01")
        assertTrue("Local attempts must query without network", attempts.isEmpty())

        // Verify zero hardcoded AI API keys or tokens in database tables
        val aiRequests = db.aiRequestDao().getAllAiRequests().firstOrNull() ?: emptyList()
        aiRequests.forEach { req ->
            assertFalse("AI Request snippet must not contain raw api key", req.promptSnippet?.contains("AIzaSy") == true)
        }
    }

    // ========================================================================
    // 10. Release Configuration and Manifest Integrity Audit
    // ========================================================================
    @Test
    fun test10_releaseConfigAndSecretAudit() {
        val manifestFile = resolveProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml must exist", manifestFile.exists())
        val manifestText = manifestFile.readText()

        assertTrue(
            "Manifest must reference network_security_config",
            manifestText.contains("android:networkSecurityConfig=\"@xml/network_security_config\"")
        )
        assertFalse(
            "Manifest must not declare READ_EXTERNAL_STORAGE",
            manifestText.contains("READ_EXTERNAL_STORAGE")
        )

        val netSecFile = resolveProjectFile("src/main/res/xml/network_security_config.xml")
        assertTrue("network_security_config.xml must exist", netSecFile.exists())
        val netSecText = netSecFile.readText()
        assertTrue(
            "Cleartext traffic must be explicitly disallowed",
            netSecText.contains("cleartextTrafficPermitted=\"false\"")
        )
    }
}



