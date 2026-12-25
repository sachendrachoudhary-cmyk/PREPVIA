package com.example.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Production Database Migrations for Prepvia.
 *
 * Strict Invariant:
 * Existing student learning data (attempts, mistakes, diagnoses, retention, progress, assessments)
 * must NEVER be destroyed during application upgrades.
 */
object DatabaseMigrations {

    const val CURRENT_DATABASE_VERSION = 17
    const val PREVIOUS_DATABASE_VERSION = 10

    /**
     * Migration from version 8 to version 9:
     * Adds Sunday Common NEET Biology Exam definition and participation tables
     * without modifying or dropping any existing student learning or curriculum data.
     */
    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. Create sunday_exam_definitions table
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sunday_exam_definitions` (
                    `id` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `subjectId` TEXT NOT NULL,
                    `examType` TEXT NOT NULL,
                    `scheduledStartTime` INTEGER NOT NULL,
                    `durationSeconds` INTEGER NOT NULL,
                    `questionCount` INTEGER NOT NULL,
                    `marksPerQuestion` INTEGER NOT NULL,
                    `negativeMarks` INTEGER NOT NULL,
                    `resultReleaseTime` INTEGER NOT NULL,
                    `status` TEXT NOT NULL,
                    `eligibility` TEXT NOT NULL,
                    `questionSelectionStrategy` TEXT NOT NULL,
                    `assessmentDefinitionId` TEXT,
                    `totalParticipants` INTEGER NOT NULL,
                    `averageScore` REAL NOT NULL,
                    `topScore` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            // 2. Create indices on sunday_exam_definitions
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_definitions_scheduledStartTime` ON `sunday_exam_definitions` (`scheduledStartTime`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_definitions_status` ON `sunday_exam_definitions` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_definitions_subjectId` ON `sunday_exam_definitions` (`subjectId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_definitions_examType` ON `sunday_exam_definitions` (`examType`)")

            // 3. Create sunday_exam_participations table
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sunday_exam_participations` (
                    `id` TEXT NOT NULL,
                    `examId` TEXT NOT NULL,
                    `studentId` TEXT NOT NULL,
                    `sessionId` TEXT NOT NULL,
                    `status` TEXT NOT NULL,
                    `startedAt` INTEGER,
                    `submittedAt` INTEGER,
                    `score` INTEGER NOT NULL,
                    `maximumMarks` INTEGER NOT NULL,
                    `correctCount` INTEGER NOT NULL,
                    `incorrectCount` INTEGER NOT NULL,
                    `unattemptedCount` INTEGER NOT NULL,
                    `accuracyPct` REAL NOT NULL,
                    `percentage` REAL NOT NULL,
                    `rank` INTEGER NOT NULL,
                    `totalParticipants` INTEGER NOT NULL,
                    `percentile` REAL NOT NULL,
                    `isSynced` INTEGER NOT NULL,
                    `evaluatedAt` INTEGER,
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`examId`) REFERENCES `sunday_exam_definitions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )

            // 4. Create indices on sunday_exam_participations
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_sunday_exam_participations_examId_studentId` ON `sunday_exam_participations` (`examId`, `studentId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_participations_examId` ON `sunday_exam_participations` (`examId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_participations_studentId` ON `sunday_exam_participations` (`studentId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_participations_status` ON `sunday_exam_participations` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunday_exam_participations_sessionId` ON `sunday_exam_participations` (`sessionId`)")
        }
    }

    /** Adds uniqueness for assessment/question pairs without changing existing rows. */
    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            val duplicateCursor = db.query(
                "SELECT `assessmentId`, `questionId`, COUNT(*) AS `duplicateCount` " +
                    "FROM `assessment_questions` " +
                    "GROUP BY `assessmentId`, `questionId` " +
                    "HAVING COUNT(*) > 1 LIMIT 1"
            )
            val hasDuplicates = duplicateCursor.use { it.moveToFirst() }
            check(!hasDuplicates) {
                "Cannot migrate PREPVIA database 9 to 10: duplicate assessment/question links exist"
            }

            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS " +
                    "`index_assessment_questions_assessmentId_questionId` " +
                    "ON `assessment_questions` (`assessmentId`, `questionId`)"
            )
        }
    }

    /** Add-only package revision history; existing tables remain unchanged. */
    val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `ace_package_revisions` (
                    `packageId` TEXT NOT NULL, `contentVersion` INTEGER NOT NULL,
                    `schemaVersion` INTEGER NOT NULL, `sha256` TEXT NOT NULL,
                    `previousVersion` INTEGER, `status` TEXT NOT NULL,
                    `importedAt` INTEGER NOT NULL, `chaptersAdded` INTEGER NOT NULL,
                    `conceptsAdded` INTEGER NOT NULL, `notesAdded` INTEGER NOT NULL,
                    `questionsAdded` INTEGER NOT NULL, `changeSummary` TEXT NOT NULL,
                    PRIMARY KEY(`packageId`, `contentVersion`)
                )
            """.trimIndent())
        }
    }

    val MIGRATION_11_12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_reviewers` (`reviewerId` TEXT NOT NULL, `subjectId` TEXT NOT NULL, `role` TEXT NOT NULL, `enabled` INTEGER NOT NULL, PRIMARY KEY(`reviewerId`, `subjectId`, `role`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_package_membership` (`recordType` TEXT NOT NULL, `recordId` TEXT NOT NULL, `packageId` TEXT NOT NULL, PRIMARY KEY(`recordType`, `recordId`))")
        }
    }

    val MIGRATION_12_13 = object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_approval_evidence` (`packageId` TEXT NOT NULL, `version` INTEGER NOT NULL, `packageSha` TEXT NOT NULL, `snapshotSha` TEXT NOT NULL, `reviewerId` TEXT NOT NULL, `decision` TEXT NOT NULL, `evidenceRef` TEXT NOT NULL, `reviewedAt` INTEGER NOT NULL, PRIMARY KEY(`packageId`, `version`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_publication_events` (`packageId` TEXT NOT NULL, `version` INTEGER NOT NULL, `kind` TEXT NOT NULL, `packageSha` TEXT NOT NULL, `snapshotSha` TEXT NOT NULL, `actorId` TEXT NOT NULL, `occurredAt` INTEGER NOT NULL, PRIMARY KEY(`packageId`, `version`, `kind`))")
        }
    }

    val MIGRATION_13_14 = object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_syllabus_versions` (`exam` TEXT NOT NULL, `year` INTEGER NOT NULL, `revision` INTEGER NOT NULL, `authority` TEXT NOT NULL, `sourceUrl` TEXT NOT NULL, `sourceSha` TEXT NOT NULL, `status` TEXT NOT NULL, PRIMARY KEY(`exam`, `year`, `revision`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_syllabus_topics` (`exam` TEXT NOT NULL, `year` INTEGER NOT NULL, `revision` INTEGER NOT NULL, `topicId` TEXT NOT NULL, `subject` TEXT NOT NULL, `reference` TEXT NOT NULL, PRIMARY KEY(`exam`, `year`, `revision`, `topicId`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_learning_units` (`unitId` TEXT NOT NULL, `subject` TEXT NOT NULL, `title` TEXT NOT NULL, PRIMARY KEY(`unitId`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_concept_units` (`conceptId` TEXT NOT NULL, `unitId` TEXT NOT NULL, PRIMARY KEY(`conceptId`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_syllabus_mappings` (`exam` TEXT NOT NULL, `year` INTEGER NOT NULL, `revision` INTEGER NOT NULL, `unitId` TEXT NOT NULL, `topicId` TEXT NOT NULL, `status` TEXT NOT NULL, `evidenceRef` TEXT NOT NULL, PRIMARY KEY(`exam`, `year`, `revision`, `unitId`))")
        }
    }

    val MIGRATION_14_15 = object : Migration(14, 15) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_assessment_snapshots` (`assessmentId` TEXT NOT NULL, `version` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `questionCount` INTEGER NOT NULL, `maximumMarks` INTEGER NOT NULL, `sha256` TEXT NOT NULL, PRIMARY KEY(`assessmentId`), FOREIGN KEY(`assessmentId`) REFERENCES `assessment_definitions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_assessment_question_snapshots` (`assessmentId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `questionType` TEXT NOT NULL, `prompt` TEXT NOT NULL, `explanation` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, `marks` INTEGER NOT NULL, `negativeMarks` INTEGER NOT NULL, PRIMARY KEY(`assessmentId`, `questionId`), FOREIGN KEY(`assessmentId`) REFERENCES `ace_assessment_snapshots`(`assessmentId`) ON UPDATE NO ACTION ON DELETE CASCADE)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_assessment_option_snapshots` (`assessmentId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `optionId` TEXT NOT NULL, `label` TEXT NOT NULL, `text` TEXT NOT NULL, `isCorrect` INTEGER NOT NULL, PRIMARY KEY(`assessmentId`, `questionId`, `optionId`), FOREIGN KEY(`assessmentId`, `questionId`) REFERENCES `ace_assessment_question_snapshots`(`assessmentId`, `questionId`) ON UPDATE NO ACTION ON DELETE CASCADE)")
        }
    }

    // Add only new JEE V2 tables; historical NEET/V1 formats are unchanged.
    val MIGRATION_15_16 = object : Migration(15, 16) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_jee_paper_snapshots_v2` (`assessmentId` TEXT NOT NULL, `slotId` TEXT NOT NULL, `formatVersion` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `sha256` TEXT NOT NULL, `canonicalPayload` BLOB NOT NULL, PRIMARY KEY(`assessmentId`), FOREIGN KEY(`assessmentId`) REFERENCES `assessment_definitions`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ace_jee_paper_snapshots_v2_slotId` ON `ace_jee_paper_snapshots_v2` (`slotId`)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_jee_typed_sessions` (`sessionId` TEXT NOT NULL, `assessmentId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `paperSha256` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `expiresAt` INTEGER NOT NULL, `lastActionAt` INTEGER NOT NULL, `submittedAt` INTEGER, `status` TEXT NOT NULL, PRIMARY KEY(`sessionId`), FOREIGN KEY(`assessmentId`) REFERENCES `ace_jee_paper_snapshots_v2`(`assessmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ace_jee_typed_sessions_assessmentId_studentId` ON `ace_jee_typed_sessions` (`assessmentId`, `studentId`)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_jee_typed_responses` (`sessionId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `responseType` TEXT NOT NULL, `responseValue` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`sessionId`, `questionId`), FOREIGN KEY(`sessionId`) REFERENCES `ace_jee_typed_sessions`(`sessionId`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
        }
    }

    // Add only sealed result evidence; no writes to existing learner or academic rows.
    val MIGRATION_16_17 = object : Migration(16, 17) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_jee_sealed_results` (`sessionId` TEXT NOT NULL, `formatVersion` INTEGER NOT NULL, `submissionSha256` TEXT NOT NULL, `resultSha256` TEXT NOT NULL, `canonicalEvidence` BLOB NOT NULL, PRIMARY KEY(`sessionId`), FOREIGN KEY(`sessionId`) REFERENCES `ace_jee_typed_sessions`(`sessionId`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `ace_jee_advanced_results` (`firstSessionId` TEXT NOT NULL, `secondSessionId` TEXT NOT NULL, `formatVersion` INTEGER NOT NULL, `combinedSha256` TEXT NOT NULL, `canonicalEvidence` BLOB NOT NULL, PRIMARY KEY(`firstSessionId`), FOREIGN KEY(`firstSessionId`) REFERENCES `ace_jee_sealed_results`(`sessionId`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`secondSessionId`) REFERENCES `ace_jee_sealed_results`(`sessionId`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ace_jee_advanced_results_secondSessionId` ON `ace_jee_advanced_results` (`secondSessionId`)")
        }
    }

    /**
     * All registered migrations for Room database builder.
     */
    val ALL_MIGRATIONS: Array<Migration> = arrayOf(
        MIGRATION_8_9,
        MIGRATION_9_10,
        MIGRATION_10_11,
        MIGRATION_11_12,
        MIGRATION_12_13,
        MIGRATION_13_14,
        MIGRATION_14_15,
        MIGRATION_15_16,
        MIGRATION_16_17
    )
}
