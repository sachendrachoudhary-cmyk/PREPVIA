# Production Database Migration Guide

**Project:** AI Teaching Engine — NEET Learning Platform  
**Target Platform:** Android (Jetpack Compose, Room SQLite ORM, Kotlin Coroutines & Flow)  
**Current Database Version:** `9`  
**Latest Migration:** `MIGRATION_8_9` (`DatabaseMigrations.kt`)  
**Production Integrity Level:** Strict Zero-Data-Loss Enforcement  

---

## 1. Executive Summary & Policy

Under no circumstances may a student's learning progress, historical assessment attempts, diagnosed mistakes, spaced retention states, or mastery profiles be deleted or reset during an application update.

### The Golden Rules of Production Persistence
1. **Never Fall Back to Destructive Migration in Production:**  
   `fallbackToDestructiveMigration()` is strictly prohibited in release builds. In `AppDatabase.kt`, destructive fallback is guarded by:
   ```kotlin
   if (BuildConfig.DEBUG && allowDestructiveMigrationForDebug) {
       builder.fallbackToDestructiveMigration()
   }
   ```
   In production/release APKs, `BuildConfig.DEBUG` evaluates to `false`, guaranteeing that any unhandled schema delta will fail fast with an informative exception rather than silently destroying the student's study history.
2. **Explicit Migrations for Every Version Bump:**  
   Every increment of `@Database(version = N)` must be accompanied by an explicit `Migration(N - 1, N)` registered in `DatabaseMigrations.ALL_MIGRATIONS`.
3. **Automated Robolectric Migration Regression Testing:**  
   Every schema migration must have an automated test asserting 100% preservation of student data from the previous schema fixture.
4. **Offline-First & Local Sovereignty:**  
   All core learning state resides locally in SQLite. Cloud synchronization (e.g., Sunday Exam participation sync) is strictly additive and non-blocking.

---

## 2. Database Schema Version History

| Version | Key Features & Additions | Migration Path |
|:-------:|:-------------------------|:---------------|
| **1-3** | Core Curriculum (Courses, Subjects, Chapters, Concepts, NCERT Facts, Questions, Options). | Base SQLite Schema |
| **4**   | Quality Intelligence, Audit Queues, Source Evidence, PYQ Mapping, Feedback loops. | Initial Iterations |
| **5**   | Adaptive Learning Engine (Learner Concept State, Mistake Diagnoses, Spaced Retention, Confidence Calibrations). | Phase 3/4 Additions |
| **6**   | AI Teaching Agent Sessions (Teaching Actions, Dialog Interactions, Session Outcomes). | Phase 4 Expansion |
| **7**   | Micro-Revision Cards, High-Yield Bookmarks, Quick Recaps. | Phase 5A |
| **8**   | Standardized Assessment Engine (`assessment_definitions`, `assessment_questions`, `assessment_sessions`, `assessment_attempts`, `assessment_results`). | Phase 5F Master Hardening |
| **9**   | All-India Sunday Exam Architecture (`sunday_exam_definitions`, `sunday_exam_participations`). | **Phase 6D Migration (`MIGRATION_8_9`)** |

---

## 3. Detailed Specification: Migration 8 to 9 (`MIGRATION_8_9`)

Migration from version 8 to 9 introduces nationwide scheduled benchmark tests without modifying or invalidating any pre-existing tables.

### SQL Executed During `MIGRATION_8_9`
```sql
-- 1. Create Sunday Exam Definitions Table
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
);

CREATE INDEX IF NOT EXISTS `index_sunday_exam_definitions_scheduledStartTime` 
    ON `sunday_exam_definitions` (`scheduledStartTime`);
CREATE INDEX IF NOT EXISTS `index_sunday_exam_definitions_status` 
    ON `sunday_exam_definitions` (`status`);

-- 2. Create Sunday Exam Participations Table
CREATE TABLE IF NOT EXISTS `sunday_exam_participations` (
    `id` TEXT NOT NULL,
    `examId` TEXT NOT NULL,
    `studentId` TEXT NOT NULL,
    `sessionId` TEXT NOT NULL,
    `status` TEXT NOT NULL,
    `startedAt` INTEGER NOT NULL,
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
);

CREATE INDEX IF NOT EXISTS `index_sunday_exam_participations_examId` 
    ON `sunday_exam_participations` (`examId`);
CREATE INDEX IF NOT EXISTS `index_sunday_exam_participations_studentId` 
    ON `sunday_exam_participations` (`studentId`);
CREATE INDEX IF NOT EXISTS `index_sunday_exam_participations_sessionId` 
    ON `sunday_exam_participations` (`sessionId`);
```

---

## 4. Student Data Preservation Contract

The following tables and entities are guaranteed to remain 100% intact across upgrades:

1. **Learner Identity & Targets (`learner_profile`):**
   - Learner ID, Name, Target Exam (`NEET`), Target Subject (`Biology`/`720`).
2. **Standardized Assessments & History (`assessment_definitions`, `assessment_sessions`, `assessment_attempts`, `assessment_results`):**
   - Every completed exam session.
   - Question-by-question attempts (Option selected, marks awarded +4/-1/0, response time).
   - Evaluated score cards, percentage, accuracy, and weak concept mappings.
3. **Mistake Analytics & Adaptive Engine (`mistake_book`, `mistake_diagnoses`):**
   - Unresolved mistake queue, resolution flags.
   - AI root cause classification (`CONCEPTUAL_CONFUSION`, `CALCULATION_ERROR`, `READING_MISINTERPRETATION`).
   - Remediation action plans and escalation levels.
4. **Mastery & Retention Engine (`learner_mastery`, `retention_states`, `learner_concept_states`):**
   - Concept-level mastery scores (0–100).
   - Spaced repetition recall intervals, stability, decay risk, and next scheduled review timestamps.
5. **Curriculum & Micro-Revision Content (`revision_cards`, `student_bookmarks`):**
   - High-yield summary cards, formulas, mnemonics.
   - Student-saved concept bookmarks.

---

## 5. Protocol for Future Schema Modifications

When adding or altering tables in future releases (e.g., Version 9 to 10):

1. **Increment Version:** In `AppDatabase.kt`, set `@Database(version = 10, ...)`.
2. **Define Migration:** In `DatabaseMigrations.kt`:
   ```kotlin
   val MIGRATION_9_10 = object : Migration(9, 10) {
       override fun migrate(database: SupportSQLiteDatabase) {
           // Execute safe DDL operations (ALTER TABLE, CREATE TABLE)
       }
   }
   ```
3. **Register in Array:** Append `MIGRATION_9_10` to `DatabaseMigrations.ALL_MIGRATIONS`.
4. **Update Constants:** Increment `DatabaseMigrations.CURRENT_DATABASE_VERSION`.
5. **Create Automated Test:** Update/add unit test in `Phase6DProductionDatabaseMigrationValidationTest` confirming:
   - Migration from V9 to V10 executes cleanly without error.
   - All historical student rows in V9 tables persist unchanged.
   - Reopening the database on cold restart succeeds without crash.

---

## 6. Disaster Recovery & Rollback Protocol

If an end-user device encounters a corrupted local database during an unexpected OS shutdown or migration failure:
1. **Non-Destructive Error Handling:**  
   Room emits `SQLiteException`. The app logs the error via the production telemetry pipeline without wiping student data.
2. **Idempotent Seeding:**  
   `TeachingEngineRepository.initializeSeedDataIfNeeded()` verifies existing row counts before running DDL or inserts. Calling it repeatedly never overwrites student modifications.
3. **Database Export & Diagnostic Utility:**  
   In debug and diagnostic builds, database files can be backed up to the cache directory for developer inspection without exposing plain-text user secrets.
