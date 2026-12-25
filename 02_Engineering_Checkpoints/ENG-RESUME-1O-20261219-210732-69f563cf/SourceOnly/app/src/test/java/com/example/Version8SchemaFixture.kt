package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.model.AssessmentAttemptEntity
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.repository.TeachingEngineRepository
import java.io.File

/**
 * Fixture to instantiate a canonical Room Version 8 database.
 * Version 8 contains 52 entities (all entities prior to Sunday Exam addition in Version 9).
 */
object Version8SchemaFixture {

    fun createVersion8Schema(db: SQLiteDatabase) {
        db.version = 8

        // 1. courses
        db.execSQL("CREATE TABLE IF NOT EXISTS `courses` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, PRIMARY KEY(`id`))")

        // 2. subjects
        db.execSQL("CREATE TABLE IF NOT EXISTS `subjects` (`id` TEXT NOT NULL, `courseId` TEXT NOT NULL, `name` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`courseId`) REFERENCES `courses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_subjects_courseId` ON `subjects` (`courseId`)")

        // 3. chapters
        db.execSQL("CREATE TABLE IF NOT EXISTS `chapters` (`id` TEXT NOT NULL, `subjectId` TEXT NOT NULL, `name` TEXT NOT NULL, `levelLabel` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_chapters_subjectId` ON `chapters` (`subjectId`)")

        // 4. concepts
        db.execSQL("CREATE TABLE IF NOT EXISTS `concepts` (`id` TEXT NOT NULL, `chapterId` TEXT NOT NULL, `name` TEXT NOT NULL, `slug` TEXT NOT NULL, `difficulty` TEXT NOT NULL, `prerequisites` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`chapterId`) REFERENCES `chapters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_concepts_chapterId` ON `concepts` (`chapterId`)")

        // 5. concept_content
        db.execSQL("CREATE TABLE IF NOT EXISTS `concept_content` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `version` INTEGER NOT NULL, `explanationSimple` TEXT NOT NULL, `explanationStandard` TEXT NOT NULL, `explanationAdvanced` TEXT NOT NULL, `analogy` TEXT NOT NULL, `examples` TEXT NOT NULL, `keyPoints` TEXT NOT NULL, `commonMistakes` TEXT NOT NULL, `misconceptions` TEXT NOT NULL, `formulaJson` TEXT, `visualSpec` TEXT, `diagramAssetUrl` TEXT, `sourceNotes` TEXT NOT NULL, `sourceTier` INTEGER NOT NULL, `status` TEXT NOT NULL, `aiProvider` TEXT NOT NULL, `generatedAt` INTEGER NOT NULL, `approvedBy` TEXT, `approvedAt` INTEGER, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_concept_content_conceptId` ON `concept_content` (`conceptId`)")

        // 6. questions
        db.execSQL("CREATE TABLE IF NOT EXISTS `questions` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `difficulty` TEXT NOT NULL, `questionType` TEXT NOT NULL, `prompt` TEXT NOT NULL, `explanation` TEXT NOT NULL, `status` TEXT NOT NULL, `aiProvider` TEXT NOT NULL, `generatedAt` INTEGER NOT NULL, `verifiedAt` INTEGER, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_questions_conceptId` ON `questions` (`conceptId`)")

        // 7. question_options
        db.execSQL("CREATE TABLE IF NOT EXISTS `question_options` (`id` TEXT NOT NULL, `questionId` TEXT NOT NULL, `label` TEXT NOT NULL, `text` TEXT NOT NULL, `isCorrect` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_question_options_questionId` ON `question_options` (`questionId`)")

        // 8. tutor_sessions
        db.execSQL("CREATE TABLE IF NOT EXISTS `tutor_sessions` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_tutor_sessions_conceptId` ON `tutor_sessions` (`conceptId`)")

        // 9. tutor_messages
        db.execSQL("CREATE TABLE IF NOT EXISTS `tutor_messages` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `role` TEXT NOT NULL, `content` TEXT NOT NULL, `tokensUsed` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `tutor_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_tutor_messages_sessionId` ON `tutor_messages` (`sessionId`)")

        // 10. learner_attempts
        db.execSQL("CREATE TABLE IF NOT EXISTS `learner_attempts` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `selectedOptionId` TEXT NOT NULL, `isCorrect` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learner_attempts_questionId` ON `learner_attempts` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learner_attempts_conceptId` ON `learner_attempts` (`conceptId`)")

        // 11. ai_requests
        db.execSQL("CREATE TABLE IF NOT EXISTS `ai_requests` (`id` TEXT NOT NULL, `taskType` TEXT NOT NULL, `provider` TEXT NOT NULL, `model` TEXT NOT NULL, `tokensIn` INTEGER NOT NULL, `tokensOut` INTEGER NOT NULL, `costUsd` REAL NOT NULL, `conceptId` TEXT, `promptSnippet` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")

        // 12. learner_mastery
        db.execSQL("CREATE TABLE IF NOT EXISTS `learner_mastery` (`conceptId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `masteryScore` INTEGER NOT NULL, `totalAttempts` INTEGER NOT NULL, `correctAttempts` INTEGER NOT NULL, `lastAttemptAt` INTEGER NOT NULL, `revisionDueAt` INTEGER NOT NULL, PRIMARY KEY(`conceptId`, `studentId`))")

        // 13. learner_profile
        db.execSQL("CREATE TABLE IF NOT EXISTS `learner_profile` (`id` TEXT NOT NULL, `targetExam` TEXT NOT NULL, `fullName` TEXT NOT NULL, `targetSubject` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")

        // 14. diagnostics
        db.execSQL("CREATE TABLE IF NOT EXISTS `diagnostics` (`id` TEXT NOT NULL, `learnerId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `scorePct` INTEGER NOT NULL, `level` TEXT NOT NULL, `flagTutorFollowUp` INTEGER NOT NULL, `takenAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_diagnostics_conceptId` ON `diagnostics` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_diagnostics_learnerId` ON `diagnostics` (`learnerId`)")

        // 15. mistake_book
        db.execSQL("CREATE TABLE IF NOT EXISTS `mistake_book` (`id` TEXT NOT NULL, `learnerId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `selectedOptionId` TEXT NOT NULL, `attemptedAt` INTEGER NOT NULL, `isResolved` INTEGER NOT NULL, `resolvedAt` INTEGER, PRIMARY KEY(`id`), FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistake_book_questionId` ON `mistake_book` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistake_book_conceptId` ON `mistake_book` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistake_book_learnerId` ON `mistake_book` (`learnerId`)")

        // 16. concept_dependencies
        db.execSQL("CREATE TABLE IF NOT EXISTS `concept_dependencies` (`id` TEXT NOT NULL, `fromConceptId` TEXT NOT NULL, `toConceptId` TEXT NOT NULL, `relationType` TEXT NOT NULL, `note` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`fromConceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`toConceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_concept_dependencies_fromConceptId` ON `concept_dependencies` (`fromConceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_concept_dependencies_toConceptId` ON `concept_dependencies` (`toConceptId`)")

        // 17. ncert_facts
        db.execSQL("CREATE TABLE IF NOT EXISTS `ncert_facts` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `category` TEXT NOT NULL, `statement` TEXT NOT NULL, `ncertSourceRef` TEXT NOT NULL, `isVerified` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ncert_facts_conceptId` ON `ncert_facts` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ncert_facts_category` ON `ncert_facts` (`category`)")

        // 18. content_generation_queue
        db.execSQL("CREATE TABLE IF NOT EXISTS `content_generation_queue` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `conceptName` TEXT NOT NULL, `chapterName` TEXT NOT NULL, `unitName` TEXT NOT NULL, `status` TEXT NOT NULL, `qualityScore` REAL NOT NULL, `tokensUsed` INTEGER NOT NULL, `costUsd` REAL NOT NULL, `errorMsg` TEXT, `queuedAt` INTEGER NOT NULL, `completedAt` INTEGER, PRIMARY KEY(`id`))")

        // 19. pyq_mappings
        db.execSQL("CREATE TABLE IF NOT EXISTS `pyq_mappings` (`id` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `examName` TEXT NOT NULL, `examYear` TEXT NOT NULL, `verifiedAnswer` TEXT NOT NULL, `isVerified` INTEGER NOT NULL, `sourceReference` TEXT NOT NULL, `verificationStatus` TEXT NOT NULL, `humanVerifiedBy` TEXT, `humanVerifiedAt` INTEGER, PRIMARY KEY(`id`), FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_pyq_mappings_questionId` ON `pyq_mappings` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_pyq_mappings_conceptId` ON `pyq_mappings` (`conceptId`)")

        // 20. source_evidence
        db.execSQL("CREATE TABLE IF NOT EXISTS `source_evidence` (`evidenceId` TEXT NOT NULL, `contentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `sourceTitle` TEXT NOT NULL, `sourceOrganization` TEXT NOT NULL, `edition` TEXT NOT NULL, `chapter` TEXT NOT NULL, `section` TEXT NOT NULL, `page` TEXT NOT NULL, `sourceReference` TEXT NOT NULL, `sourceLocation` TEXT NOT NULL, `evidenceText` TEXT NOT NULL, `evidenceStatus` TEXT NOT NULL, `verificationMethod` TEXT NOT NULL, `verifiedBy` TEXT, `verifiedAt` INTEGER, `confidence` REAL NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`evidenceId`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_source_evidence_conceptId` ON `source_evidence` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_source_evidence_contentId` ON `source_evidence` (`contentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_source_evidence_evidenceStatus` ON `source_evidence` (`evidenceStatus`)")

        // 21. content_claims
        db.execSQL("CREATE TABLE IF NOT EXISTS `content_claims` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `contentId` TEXT NOT NULL, `claimText` TEXT NOT NULL, `claimType` TEXT NOT NULL, `priorityLevel` TEXT NOT NULL, `isHighRisk` INTEGER NOT NULL, `evidenceId` TEXT, `verificationStatus` TEXT NOT NULL, `ncertPageRef` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_content_claims_conceptId` ON `content_claims` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_content_claims_priorityLevel` ON `content_claims` (`priorityLevel`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_content_claims_verificationStatus` ON `content_claims` (`verificationStatus`)")

        // 22. human_audits
        db.execSQL("CREATE TABLE IF NOT EXISTS `human_audits` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `contentId` TEXT NOT NULL, `reviewerName` TEXT NOT NULL, `decision` TEXT NOT NULL, `scientificCorrectnessScore` REAL NOT NULL, `sourceAccuracyScore` REAL NOT NULL, `neetRelevanceScore` REAL NOT NULL, `clarityScore` REAL NOT NULL, `pedagogicalScore` REAL NOT NULL, `questionCorrectnessScore` REAL NOT NULL, `visualCorrectnessScore` REAL NOT NULL, `priorityScore` REAL NOT NULL, `totalHumanScore` REAL NOT NULL, `notes` TEXT NOT NULL, `correctionReason` TEXT, `contentVersion` INTEGER NOT NULL, `auditedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_human_audits_conceptId` ON `human_audits` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_human_audits_decision` ON `human_audits` (`decision`)")

        // 23. quality_audit_queue
        db.execSQL("CREATE TABLE IF NOT EXISTS `quality_audit_queue` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `conceptName` TEXT NOT NULL, `chapterName` TEXT NOT NULL, `priorityReason` TEXT NOT NULL, `urgencyScore` INTEGER NOT NULL, `status` TEXT NOT NULL, `sampleType` TEXT NOT NULL, `queuedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_audit_queue_conceptId` ON `quality_audit_queue` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_audit_queue_status` ON `quality_audit_queue` (`status`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_audit_queue_priorityReason` ON `quality_audit_queue` (`priorityReason`)")

        // 24. student_feedback
        db.execSQL("CREATE TABLE IF NOT EXISTS `student_feedback` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `contentId` TEXT, `isHelpful` INTEGER NOT NULL, `rating` INTEGER NOT NULL, `feedbackType` TEXT NOT NULL, `confusionCategory` TEXT, `comment` TEXT NOT NULL, `highlightedText` TEXT, `studentId` TEXT NOT NULL, `isSynced` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_student_feedback_conceptId` ON `student_feedback` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_student_feedback_isHelpful` ON `student_feedback` (`isHelpful`)")

        // 25. question_feedback
        db.execSQL("CREATE TABLE IF NOT EXISTS `question_feedback` (`id` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `isClear` INTEGER NOT NULL, `feedbackType` TEXT NOT NULL, `issueCategory` TEXT, `comment` TEXT NOT NULL, `studentId` TEXT NOT NULL, `isSynced` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_question_feedback_questionId` ON `question_feedback` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_question_feedback_isClear` ON `question_feedback` (`isClear`)")

        // 26. content_health
        db.execSQL("CREATE TABLE IF NOT EXISTS `content_health` (`conceptId` TEXT NOT NULL, `healthStatus` TEXT NOT NULL, `sourceScore` REAL NOT NULL, `scienceScore` REAL NOT NULL, `pedagogyScore` REAL NOT NULL, `questionScore` REAL NOT NULL, `visualScore` REAL NOT NULL, `studentFeedbackScore` REAL NOT NULL, `stabilityScore` REAL NOT NULL, `confusionIndex` REAL NOT NULL, `trustScore` REAL NOT NULL, `lastEvaluatedAt` INTEGER NOT NULL, PRIMARY KEY(`conceptId`))")

        // 27. content_versions
        db.execSQL("CREATE TABLE IF NOT EXISTS `content_versions` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `versionNumber` INTEGER NOT NULL, `changeSummary` TEXT NOT NULL, `changedBy` TEXT NOT NULL, `previousVersionId` TEXT, `explanationStandardSnapshot` TEXT NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_content_versions_conceptId` ON `content_versions` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_content_versions_versionNumber` ON `content_versions` (`versionNumber`)")

        // 28. quality_signals
        db.execSQL("CREATE TABLE IF NOT EXISTS `quality_signals` (`id` TEXT NOT NULL, `entityType` TEXT NOT NULL, `entityId` TEXT NOT NULL, `signalType` TEXT NOT NULL, `description` TEXT NOT NULL, `severity` TEXT NOT NULL, `isResolved` INTEGER NOT NULL, `detectedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_signals_entityId` ON `quality_signals` (`entityId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_signals_signalType` ON `quality_signals` (`signalType`)")

        // 29. learner_concept_states
        db.execSQL("CREATE TABLE IF NOT EXISTS `learner_concept_states` (`conceptId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `id` TEXT NOT NULL, `masteryScore` REAL NOT NULL, `confidenceScore` REAL NOT NULL, `retentionScore` REAL NOT NULL, `accuracy` REAL NOT NULL, `recentAccuracy` REAL NOT NULL, `historicalAccuracy` REAL NOT NULL, `mistakeCount` INTEGER NOT NULL, `recoveryCount` INTEGER NOT NULL, `learningAttempts` INTEGER NOT NULL, `lastStudied` INTEGER NOT NULL, `lastTested` INTEGER NOT NULL, `nextRevision` INTEGER NOT NULL, `difficultyLevel` TEXT NOT NULL, `learningVelocity` REAL NOT NULL, `state` TEXT NOT NULL, `algorithmVersion` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learner_concept_states_conceptId` ON `learner_concept_states` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learner_concept_states_studentId` ON `learner_concept_states` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learner_concept_states_state` ON `learner_concept_states` (`state`)")

        // 30. mistake_diagnoses
        db.execSQL("CREATE TABLE IF NOT EXISTS `mistake_diagnoses` (`id` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `selectedOptionId` TEXT NOT NULL, `rootCause` TEXT NOT NULL, `severity` TEXT NOT NULL, `diagnosisConfidence` REAL NOT NULL, `evidenceText` TEXT NOT NULL, `missingPrerequisiteId` TEXT, `misconceptionIdentified` TEXT, `recommendedStrategy` TEXT NOT NULL, `recoveryStatus` TEXT NOT NULL, `escalationLevel` INTEGER NOT NULL, `targetedQuestionIds` TEXT NOT NULL, `diagnosedAt` INTEGER NOT NULL, `resolvedAt` INTEGER, PRIMARY KEY(`id`), FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistake_diagnoses_questionId` ON `mistake_diagnoses` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistake_diagnoses_conceptId` ON `mistake_diagnoses` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistake_diagnoses_studentId` ON `mistake_diagnoses` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistake_diagnoses_rootCause` ON `mistake_diagnoses` (`rootCause`)")

        // 31. adaptive_recommendations
        db.execSQL("CREATE TABLE IF NOT EXISTS `adaptive_recommendations` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `action` TEXT NOT NULL, `priorityScore` REAL NOT NULL, `recommendedDurationMinutes` INTEGER NOT NULL, `reason` TEXT NOT NULL, `prerequisiteConceptId` TEXT, `targetDifficulty` TEXT NOT NULL, `isPrimaryDailyFocus` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_adaptive_recommendations_conceptId` ON `adaptive_recommendations` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_adaptive_recommendations_studentId` ON `adaptive_recommendations` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_adaptive_recommendations_action` ON `adaptive_recommendations` (`action`)")

        // 32. learning_sessions
        db.execSQL("CREATE TABLE IF NOT EXISTS `learning_sessions` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `sessionType` TEXT NOT NULL, `currentStep` TEXT NOT NULL, `targetDurationMinutes` INTEGER NOT NULL, `timeSpentSeconds` INTEGER NOT NULL, `initialMastery` REAL NOT NULL, `finalMastery` REAL NOT NULL, `questionsAttempted` INTEGER NOT NULL, `questionsCorrect` INTEGER NOT NULL, `mistakeRecoverySuccess` INTEGER NOT NULL, `startedAt` INTEGER NOT NULL, `completedAt` INTEGER, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_sessions_studentId` ON `learning_sessions` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_sessions_conceptId` ON `learning_sessions` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_sessions_sessionType` ON `learning_sessions` (`sessionType`)")

        // 33. confidence_calibrations
        db.execSQL("CREATE TABLE IF NOT EXISTS `confidence_calibrations` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `confidenceRating` INTEGER NOT NULL, `isCorrect` INTEGER NOT NULL, `calibrationType` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_confidence_calibrations_questionId` ON `confidence_calibrations` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_confidence_calibrations_studentId` ON `confidence_calibrations` (`studentId`)")

        // 34. retention_states
        db.execSQL("CREATE TABLE IF NOT EXISTS `retention_states` (`conceptId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `id` TEXT NOT NULL, `recallStage` INTEGER NOT NULL, `retentionScore` REAL NOT NULL, `riskLevel` TEXT NOT NULL, `lastRecallTime` INTEGER NOT NULL, `nextScheduledRecall` INTEGER NOT NULL, `consecutiveCorrectRecalls` INTEGER NOT NULL, `memoryDecayHalfLifeDays` REAL NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_retention_states_conceptId` ON `retention_states` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_retention_states_studentId` ON `retention_states` (`studentId`)")

        // 35. learning_plans
        db.execSQL("CREATE TABLE IF NOT EXISTS `learning_plans` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `allocatedMinutes` INTEGER NOT NULL, `plannedActivitiesJson` TEXT NOT NULL, `primaryFocusConceptId` TEXT NOT NULL, `generatedAt` INTEGER NOT NULL, `completedActivitiesCount` INTEGER NOT NULL, `totalActivitiesCount` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_plans_studentId` ON `learning_plans` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_plans_allocatedMinutes` ON `learning_plans` (`allocatedMinutes`)")

        // 36. readiness_snapshots
        db.execSQL("CREATE TABLE IF NOT EXISTS `readiness_snapshots` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `overallBiologyReadiness` REAL NOT NULL, `syllabusCoveragePct` REAL NOT NULL, `activeMasteryAvg` REAL NOT NULL, `retentionIndex` REAL NOT NULL, `pyqMasteryScore` REAL NOT NULL, `confidenceCalibrationScore` REAL NOT NULL, `consistencyScore` REAL NOT NULL, `estimatedNeetMarks` INTEGER NOT NULL, `calculatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_readiness_snapshots_studentId` ON `readiness_snapshots` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_readiness_snapshots_calculatedAt` ON `readiness_snapshots` (`calculatedAt`)")

        // 37. admin_adaptive_configs
        db.execSQL("CREATE TABLE IF NOT EXISTS `admin_adaptive_configs` (`id` TEXT NOT NULL, `recentPerformanceWeight` REAL NOT NULL, `historicalPerformanceWeight` REAL NOT NULL, `questionDifficultyWeight` REAL NOT NULL, `retentionScoreWeight` REAL NOT NULL, `mistakeRecoveryWeight` REAL NOT NULL, `prerequisiteMasteryWeight` REAL NOT NULL, `confidenceCalibrationWeight` REAL NOT NULL, `weakMasteryThreshold` REAL NOT NULL, `masteredThreshold` REAL NOT NULL, `dailyPlanDefaultMinutes` INTEGER NOT NULL, `preferredAiModel` TEXT NOT NULL, `aiTutorTokenLimit` INTEGER NOT NULL, `algorithmVersion` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")

        // 38. teaching_sessions
        db.execSQL("CREATE TABLE IF NOT EXISTS `teaching_sessions` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `conceptName` TEXT NOT NULL, `chapterName` TEXT NOT NULL, `goal` TEXT NOT NULL, `currentState` TEXT NOT NULL, `teachingStrategy` TEXT NOT NULL, `teachingMode` TEXT NOT NULL, `initialMastery` REAL NOT NULL, `currentMastery` REAL NOT NULL, `targetMastery` REAL NOT NULL, `plannedDurationMinutes` INTEGER NOT NULL, `elapsedSeconds` INTEGER NOT NULL, `remediationCycles` INTEGER NOT NULL, `maxRemediationCycles` INTEGER NOT NULL, `isEscalated` INTEGER NOT NULL, `escalationReason` TEXT, `isCompleted` INTEGER NOT NULL, `activeQuestionId` TEXT, `currentHintLevel` INTEGER NOT NULL, `socraticStep` INTEGER NOT NULL, `whyThisActionReason` TEXT NOT NULL, `tokensUsed` INTEGER NOT NULL, `aiCostUsd` REAL NOT NULL, `startedAt` INTEGER NOT NULL, `completedAt` INTEGER, `lastActiveAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_sessions_studentId` ON `teaching_sessions` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_sessions_conceptId` ON `teaching_sessions` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_sessions_currentState` ON `teaching_sessions` (`currentState`)")

        // 39. teaching_actions
        db.execSQL("CREATE TABLE IF NOT EXISTS `teaching_actions` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `actionType` TEXT NOT NULL, `reason` TEXT NOT NULL, `priority` REAL NOT NULL, `sequenceOrder` INTEGER NOT NULL, `stateBefore` TEXT NOT NULL, `stateAfter` TEXT NOT NULL, `status` TEXT NOT NULL, `durationSeconds` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `teaching_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_actions_sessionId` ON `teaching_actions` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_actions_studentId` ON `teaching_actions` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_actions_actionType` ON `teaching_actions` (`actionType`)")

        // 40. teaching_interactions
        db.execSQL("CREATE TABLE IF NOT EXISTS `teaching_interactions` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `interactionType` TEXT NOT NULL, `teacherPrompt` TEXT NOT NULL, `studentResponse` TEXT, `isCorrect` INTEGER, `confidenceRating` INTEGER, `hintLevelUsed` INTEGER NOT NULL, `aiModelUsed` TEXT, `tokensIn` INTEGER NOT NULL, `tokensOut` INTEGER NOT NULL, `costUsd` REAL NOT NULL, `isFallback` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `teaching_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_interactions_sessionId` ON `teaching_interactions` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_interactions_conceptId` ON `teaching_interactions` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_interactions_studentId` ON `teaching_interactions` (`studentId`)")

        // 41. teaching_outcomes
        db.execSQL("CREATE TABLE IF NOT EXISTS `teaching_outcomes` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `initialMastery` REAL NOT NULL, `finalMastery` REAL NOT NULL, `masteryImprovement` REAL NOT NULL, `questionsAttempted` INTEGER NOT NULL, `questionsCorrect` INTEGER NOT NULL, `accuracyPct` REAL NOT NULL, `hintsUsed` INTEGER NOT NULL, `remediationCycles` INTEGER NOT NULL, `mistakeRecovered` INTEGER NOT NULL, `revisionScheduled` INTEGER NOT NULL, `nextScheduledRevision` INTEGER, `recommendedNextAction` TEXT NOT NULL, `sessionDurationSeconds` INTEGER NOT NULL, `completionStatus` TEXT NOT NULL, `evaluatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `teaching_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_outcomes_sessionId` ON `teaching_outcomes` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_outcomes_studentId` ON `teaching_outcomes` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_teaching_outcomes_conceptId` ON `teaching_outcomes` (`conceptId`)")

        // 42. revision_cards
        db.execSQL("CREATE TABLE IF NOT EXISTS `revision_cards` (`id` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `cardType` TEXT NOT NULL, `title` TEXT NOT NULL, `coreContent` TEXT NOT NULL, `highYieldPoints` TEXT NOT NULL, `trapsToAvoid` TEXT NOT NULL, `ncertPageRef` TEXT NOT NULL, `readTimeSeconds` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`conceptId`) REFERENCES `concepts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_revision_cards_conceptId` ON `revision_cards` (`conceptId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_revision_cards_cardType` ON `revision_cards` (`cardType`)")

        // 43. student_bookmarks
        db.execSQL("CREATE TABLE IF NOT EXISTS `student_bookmarks` (`id` TEXT NOT NULL, `studentId` TEXT NOT NULL, `itemType` TEXT NOT NULL, `itemId` TEXT NOT NULL, `title` TEXT NOT NULL, `subtitle` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `bookmarkedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_student_bookmarks_studentId` ON `student_bookmarks` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_student_bookmarks_itemType` ON `student_bookmarks` (`itemType`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_student_bookmarks_itemId` ON `student_bookmarks` (`itemId`)")

        // 44. exam_definitions
        db.execSQL("CREATE TABLE IF NOT EXISTS `exam_definitions` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `scheduledStartTime` INTEGER NOT NULL, `durationMinutes` INTEGER NOT NULL, `totalMarks` INTEGER NOT NULL, `markingSchemeCorrect` INTEGER NOT NULL, `markingSchemeIncorrect` INTEGER NOT NULL, `isPublished` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")

        // 45. exam_questions
        db.execSQL("CREATE TABLE IF NOT EXISTS `exam_questions` (`id` TEXT NOT NULL, `examId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, `marks` INTEGER NOT NULL, `negativeMarks` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`examId`) REFERENCES `exam_definitions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_questions_examId` ON `exam_questions` (`examId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_questions_questionId` ON `exam_questions` (`questionId`)")

        // 46. exam_sessions
        db.execSQL("CREATE TABLE IF NOT EXISTS `exam_sessions` (`id` TEXT NOT NULL, `examId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `expiresAt` INTEGER NOT NULL, `submittedAt` INTEGER, `score` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, `incorrectCount` INTEGER NOT NULL, `unattemptedCount` INTEGER NOT NULL, `accuracyPct` REAL NOT NULL, `rank` INTEGER, `percentile` REAL, `status` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`examId`) REFERENCES `exam_definitions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_sessions_examId` ON `exam_sessions` (`examId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_sessions_studentId` ON `exam_sessions` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_sessions_status` ON `exam_sessions` (`status`)")

        // 47. exam_attempts
        db.execSQL("CREATE TABLE IF NOT EXISTS `exam_attempts` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `selectedOptionId` TEXT, `isCorrect` INTEGER NOT NULL, `timeSpentSeconds` INTEGER NOT NULL, `isMarkedForReview` INTEGER NOT NULL, `answeredAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `exam_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_attempts_sessionId` ON `exam_attempts` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_attempts_questionId` ON `exam_attempts` (`questionId`)")

        // 48. assessment_definitions
        db.execSQL("CREATE TABLE IF NOT EXISTS `assessment_definitions` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `subjectId` TEXT NOT NULL, `examType` TEXT NOT NULL, `assessmentType` TEXT NOT NULL, `selectionMode` TEXT NOT NULL, `chapterId` TEXT, `topicId` TEXT, `conceptId` TEXT, `durationSeconds` INTEGER NOT NULL, `questionCount` INTEGER NOT NULL, `maximumMarks` INTEGER NOT NULL, `marksPerQuestion` INTEGER NOT NULL, `negativeMarks` INTEGER NOT NULL, `shuffleQuestions` INTEGER NOT NULL, `shuffleOptions` INTEGER NOT NULL, `allowNavigation` INTEGER NOT NULL, `allowBackNavigation` INTEGER NOT NULL, `autoSubmitOnTimeout` INTEGER NOT NULL, `startTime` INTEGER, `endTime` INTEGER, `resultReleaseTime` INTEGER, `isPublished` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_definitions_subjectId` ON `assessment_definitions` (`subjectId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_definitions_examType` ON `assessment_definitions` (`examType`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_definitions_assessmentType` ON `assessment_definitions` (`assessmentType`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_definitions_chapterId` ON `assessment_definitions` (`chapterId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_definitions_isPublished` ON `assessment_definitions` (`isPublished`)")

        // 49. assessment_questions
        db.execSQL("CREATE TABLE IF NOT EXISTS `assessment_questions` (`id` TEXT NOT NULL, `assessmentId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, `marks` INTEGER NOT NULL, `negativeMarks` INTEGER NOT NULL, `conceptId` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`assessmentId`) REFERENCES `assessment_definitions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`questionId`) REFERENCES `questions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_questions_assessmentId` ON `assessment_questions` (`assessmentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_questions_questionId` ON `assessment_questions` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_questions_conceptId` ON `assessment_questions` (`conceptId`)")

        // 50. assessment_sessions
        db.execSQL("CREATE TABLE IF NOT EXISTS `assessment_sessions` (`id` TEXT NOT NULL, `assessmentId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `durationSeconds` INTEGER NOT NULL, `expiresAt` INTEGER NOT NULL, `submittedAt` INTEGER, `score` INTEGER NOT NULL, `maximumMarks` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, `incorrectCount` INTEGER NOT NULL, `unattemptedCount` INTEGER NOT NULL, `accuracyPct` REAL NOT NULL, `percentage` REAL NOT NULL, `timeSpentSeconds` INTEGER NOT NULL, `status` TEXT NOT NULL, `isEvaluated` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`assessmentId`) REFERENCES `assessment_definitions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_sessions_assessmentId` ON `assessment_sessions` (`assessmentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_sessions_studentId` ON `assessment_sessions` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_sessions_status` ON `assessment_sessions` (`status`)")

        // 51. assessment_attempts
        db.execSQL("CREATE TABLE IF NOT EXISTS `assessment_attempts` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `questionId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, `selectedOptionId` TEXT, `isCorrect` INTEGER NOT NULL, `timeSpentSeconds` INTEGER NOT NULL, `isMarkedForReview` INTEGER NOT NULL, `confidenceLevel` INTEGER, `answeredAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `assessment_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_attempts_sessionId` ON `assessment_attempts` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_attempts_questionId` ON `assessment_attempts` (`questionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_attempts_conceptId` ON `assessment_attempts` (`conceptId`)")

        // 52. assessment_results
        db.execSQL("CREATE TABLE IF NOT EXISTS `assessment_results` (`id` TEXT NOT NULL, `assessmentId` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `assessmentTitle` TEXT NOT NULL, `subjectId` TEXT NOT NULL, `examType` TEXT NOT NULL, `assessmentType` TEXT NOT NULL, `score` INTEGER NOT NULL, `maximumMarks` INTEGER NOT NULL, `percentage` REAL NOT NULL, `correctCount` INTEGER NOT NULL, `incorrectCount` INTEGER NOT NULL, `unattemptedCount` INTEGER NOT NULL, `accuracyPct` REAL NOT NULL, `timeSpentSeconds` INTEGER NOT NULL, `completionStatus` TEXT NOT NULL, `evaluatedAt` INTEGER NOT NULL, `weakConcepts` TEXT NOT NULL, `conceptBreakdownJson` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `assessment_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_results_sessionId` ON `assessment_results` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_results_assessmentId` ON `assessment_results` (`assessmentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_results_studentId` ON `assessment_results` (`studentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_results_evaluatedAt` ON `assessment_results` (`evaluatedAt`)")
    }
}

/** Builds a historical v9 schema and fills it exclusively from a freshly seeded, disposable database. */
internal object PortableVersion9Fixture {
    private const val LEARNER = "synthetic-fixture-learner"
    private const val ASSESSMENT = "synthetic-fixture-assessment"
    private const val LINK = "synthetic-fixture-link"
    private const val SESSION = "synthetic-fixture-session"

    suspend fun create(context: Context, directory: File, duplicate: Boolean = false): File {
        require(directory.isDirectory && directory.list().orEmpty().isEmpty())
        val seedFile = File(directory, "generated-seed.sqlite")
        val seed = Room.databaseBuilder(context, AppDatabase::class.java, seedFile.absolutePath)
            .setJournalMode(androidx.room.RoomDatabase.JournalMode.TRUNCATE)
            .build()
        try {
            TeachingEngineRepository(seed).initializeSeedDataIfNeeded()
            insertSyntheticHistory(seed)
        } finally {
            seed.close()
        }

        val fixtureFile = File(directory, "synthetic-v9.sqlite")
        SQLiteDatabase.openOrCreateDatabase(fixtureFile, null).use(Version8SchemaFixture::createVersion8Schema)
        val settings = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(fixtureFile.absolutePath)
            .callback(object : SupportSQLiteOpenHelper.Callback(9) {
                override fun onCreate(db: SupportSQLiteDatabase) = error("Expected a historical v8 schema")
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {
                    check(oldVersion == 8 && newVersion == 9)
                    DatabaseMigrations.MIGRATION_8_9.migrate(db)
                }
            })
            .build()
        FrameworkSQLiteOpenHelperFactory().create(settings).use { helper ->
            val db = helper.writableDatabase
            check(db.version == 9)
            db.execSQL("PRAGMA foreign_keys = ON")
            db.execSQL("ATTACH DATABASE ? AS fixture_seed", arrayOf(seedFile.absolutePath))
            try {
                db.beginTransaction()
                try {
                    // Parent tables precede children so the historical foreign keys remain enforced.
                    val tables = listOf(
                        "courses", "subjects", "chapters", "concepts", "questions", "question_options",
                        "learner_profile", "assessment_definitions", "assessment_questions",
                        "assessment_sessions", "assessment_attempts", "assessment_results"
                    )
                    for (table in tables) {
                        val columns = db.query("PRAGMA main.table_info($table)").use { cursor ->
                            buildList {
                                while (cursor.moveToNext()) add("\"" + cursor.getString(1).replace("\"", "\"\"") + "\"")
                            }.joinToString(", ")
                        }
                        check(columns.isNotEmpty())
                        val filter = when (table) {
                            "learner_profile" -> " WHERE id = '$LEARNER'"
                            "assessment_questions" -> " WHERE substr(assessmentId, 1, 10) != 'test_phys_'"
                            else -> ""
                        }
                        db.execSQL(
                            "INSERT INTO main.$table ($columns) " +
                                "SELECT $columns FROM fixture_seed.$table$filter ORDER BY rowid"
                        )
                    }
                    if (duplicate) {
                        db.execSQL(
                            """INSERT INTO assessment_questions
                               (id, assessmentId, questionId, orderIndex, marks, negativeMarks, conceptId)
                               SELECT 'synthetic-fixture-duplicate', assessmentId, questionId,
                                      orderIndex, marks, negativeMarks, conceptId
                               FROM assessment_questions WHERE id = '$LINK'"""
                        )
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            } finally {
                db.execSQL("DETACH DATABASE fixture_seed")
            }
            db.query("PRAGMA integrity_check").use { check(it.moveToFirst() && it.getString(0) == "ok") }
            db.query("PRAGMA foreign_key_check").use { check(!it.moveToFirst()) }
        }
        return fixtureFile
    }

    private suspend fun insertSyntheticHistory(db: AppDatabase) {
        val biologyChapters = db.chapterDao().getAllChaptersSync()
            .filter { it.subjectId == "subj_bio" }.mapTo(mutableSetOf()) { it.id }
        val concepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val question = db.questionDao().getAllQuestionsSync().first {
            it.status.equals("published", true) && concepts[it.conceptId]?.chapterId in biologyChapters
        }
        db.learnerProfileDao().insertOrUpdateProfile(
            LearnerProfileEntity(
                id = LEARNER, targetExam = "NEET", fullName = "Synthetic Fixture Learner", targetSubject = "NEET Biology"
            )
        )
        val dao = db.assessmentDao()
        dao.insertAssessment(
            AssessmentDefinitionEntity(
                id = ASSESSMENT, title = "Synthetic Biology Preservation Assessment",
                subjectId = "subj_bio", questionCount = 1, maximumMarks = 4
            )
        )
        dao.insertAssessmentQuestions(
            listOf(AssessmentQuestionEntity(id = LINK, assessmentId = ASSESSMENT, questionId = question.id, conceptId = question.conceptId))
        )
        dao.insertSession(AssessmentSessionEntity(id = SESSION, assessmentId = ASSESSMENT, studentId = LEARNER))
        dao.insertOrUpdateAttempt(
            AssessmentAttemptEntity(id = "synthetic-fixture-attempt", sessionId = SESSION, questionId = question.id, conceptId = question.conceptId)
        )
        dao.insertResult(
            AssessmentResultEntity(
                id = "synthetic-fixture-result", assessmentId = ASSESSMENT, sessionId = SESSION,
                studentId = LEARNER, assessmentTitle = "Synthetic Biology Preservation Assessment"
            )
        )
    }
}
