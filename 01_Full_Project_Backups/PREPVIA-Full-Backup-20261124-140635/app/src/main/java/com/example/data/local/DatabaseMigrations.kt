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

    const val CURRENT_DATABASE_VERSION = 10
    const val PREVIOUS_DATABASE_VERSION = 9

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

    /**
     * All registered migrations for Room database builder.
     */
    val ALL_MIGRATIONS: Array<Migration> = arrayOf(
        MIGRATION_8_9,
        MIGRATION_9_10
    )
}
