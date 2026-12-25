package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.AiRequestEntity
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.DiagnosticEntity
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerMasteryEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.MistakeBookEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.SubjectEntity
import com.example.data.model.TutorMessageEntity
import com.example.data.model.TutorSessionEntity

@Database(
    entities = [
        CourseEntity::class,
        SubjectEntity::class,
        ChapterEntity::class,
        ConceptEntity::class,
        ConceptContentEntity::class,
        QuestionEntity::class,
        QuestionOptionEntity::class,
        TutorSessionEntity::class,
        TutorMessageEntity::class,
        LearnerAttemptEntity::class,
        AiRequestEntity::class,
        LearnerMasteryEntity::class,
        LearnerProfileEntity::class,
        DiagnosticEntity::class,
        MistakeBookEntity::class,
        com.example.data.model.ConceptDependencyEntity::class,
        com.example.data.model.NcertFactEntity::class,
        com.example.data.model.ContentQueueItemEntity::class,
        com.example.data.model.PyqMappingEntity::class,
        com.example.data.model.SourceEvidenceEntity::class,
        com.example.data.model.ContentClaimEntity::class,
        com.example.data.model.HumanAuditEntity::class,
        com.example.data.model.QualityAuditQueueItemEntity::class,
        com.example.data.model.StudentFeedbackEntity::class,
        com.example.data.model.QuestionFeedbackEntity::class,
        com.example.data.model.ContentHealthEntity::class,
        com.example.data.model.ContentVersionEntity::class,
        com.example.data.model.QualitySignalEntity::class,
        com.example.data.model.LearnerConceptStateEntity::class,
        com.example.data.model.MistakeDiagnosisEntity::class,
        com.example.data.model.AdaptiveRecommendationEntity::class,
        com.example.data.model.LearningSessionEntity::class,
        com.example.data.model.ConfidenceCalibrationEntity::class,
        com.example.data.model.RetentionStateEntity::class,
        com.example.data.model.LearningPlanEntity::class,
        com.example.data.model.ReadinessSnapshotEntity::class,
        com.example.data.model.AdminAdaptiveConfigEntity::class,
        com.example.data.model.TeachingSessionEntity::class,
        com.example.data.model.TeachingActionEntity::class,
        com.example.data.model.TeachingInteractionEntity::class,
        com.example.data.model.TeachingOutcomeEntity::class,
        com.example.data.model.RevisionCardEntity::class,
        com.example.data.model.BookmarkEntity::class,
        com.example.data.model.ExamDefinitionEntity::class,
        com.example.data.model.ExamQuestionEntity::class,
        com.example.data.model.ExamSessionEntity::class,
        com.example.data.model.ExamAttemptEntity::class,
        com.example.data.model.AssessmentDefinitionEntity::class,
        com.example.data.model.AssessmentQuestionEntity::class,
        com.example.data.model.AssessmentSessionEntity::class,
        com.example.data.model.AssessmentAttemptEntity::class,
        com.example.data.model.AssessmentResultEntity::class,
        com.example.data.model.SundayExamDefinitionEntity::class,
        com.example.data.model.SundayExamParticipationEntity::class,
        com.example.data.ace.AcePackageRevision::class,
        com.example.data.ace.AceAcademicReviewerEntity::class,
        com.example.data.ace.AcePackageMembershipEntity::class,
        com.example.data.ace.AceApprovalEvidenceEntity::class,
        com.example.data.ace.AcePublicationEventEntity::class,
        com.example.data.ace.AceSyllabusVersionEntity::class,
        com.example.data.ace.AceSyllabusTopicEntity::class,
        com.example.data.ace.AceLearningUnitEntity::class,
        com.example.data.ace.AceConceptLearningUnitEntity::class,
        com.example.data.ace.AceSyllabusMappingEntity::class,
        com.example.data.ace.AceAssessmentSnapshot::class,
        com.example.data.ace.AceAssessmentQuestionSnapshot::class,
        com.example.data.ace.AceAssessmentOptionSnapshot::class,
        com.example.data.ace.AceJeePaperSnapshotV2::class,
        com.example.data.ace.AceJeeTypedSession::class,
        com.example.data.ace.AceJeeTypedResponse::class,
        com.example.data.ace.AceJeeSealedResult::class,
        com.example.data.ace.AceJeeAdvancedResult::class
    ],
    version = 17,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun aceJeeResultDao(): com.example.data.ace.AceJeeResultDao
    abstract fun aceJeeTypedDao(): com.example.data.ace.AceJeeTypedDao
    abstract fun aceAssessmentSnapshotDao(): com.example.data.ace.AceAssessmentSnapshotDao
    abstract fun aceSyllabusDao(): com.example.data.ace.AceSyllabusDao
    abstract fun acePublicationDao(): com.example.data.ace.AcePublicationDao
    abstract fun aceGovernanceDao(): com.example.data.ace.AceGovernanceDao
    abstract fun acePackageRevisionDao(): com.example.data.ace.AcePackageRevisionDao
    abstract fun courseDao(): CourseDao
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun conceptDao(): ConceptDao
    abstract fun conceptContentDao(): ConceptContentDao
    abstract fun questionDao(): QuestionDao
    abstract fun questionOptionDao(): QuestionOptionDao
    abstract fun tutorDao(): TutorDao
    abstract fun learnerDao(): LearnerDao
    abstract fun aiRequestDao(): AiRequestDao
    abstract fun learnerProfileDao(): LearnerProfileDao
    abstract fun diagnosticDao(): DiagnosticDao
    abstract fun mistakeBookDao(): MistakeBookDao
    abstract fun conceptDependencyDao(): ConceptDependencyDao
    abstract fun ncertFactDao(): NcertFactDao
    abstract fun contentQueueDao(): ContentQueueDao
    abstract fun pyqMappingDao(): PyqMappingDao
    abstract fun sourceEvidenceDao(): SourceEvidenceDao
    abstract fun contentClaimDao(): ContentClaimDao
    abstract fun humanAuditDao(): HumanAuditDao
    abstract fun qualityAuditQueueDao(): QualityAuditQueueDao
    abstract fun studentFeedbackDao(): StudentFeedbackDao
    abstract fun questionFeedbackDao(): QuestionFeedbackDao
    abstract fun contentHealthDao(): ContentHealthDao
    abstract fun contentVersionDao(): ContentVersionDao
    abstract fun qualitySignalDao(): QualitySignalDao
    abstract fun learnerConceptStateDao(): LearnerConceptStateDao
    abstract fun mistakeDiagnosisDao(): MistakeDiagnosisDao
    abstract fun adaptiveRecommendationDao(): AdaptiveRecommendationDao
    abstract fun learningSessionDao(): LearningSessionDao
    abstract fun confidenceCalibrationDao(): ConfidenceCalibrationDao
    abstract fun retentionStateDao(): RetentionStateDao
    abstract fun learningPlanDao(): LearningPlanDao
    abstract fun readinessSnapshotDao(): ReadinessSnapshotDao
    abstract fun adminAdaptiveConfigDao(): AdminAdaptiveConfigDao
    abstract fun teachingSessionDao(): TeachingSessionDao
    abstract fun teachingActionDao(): TeachingActionDao
    abstract fun teachingInteractionDao(): TeachingInteractionDao
    abstract fun teachingOutcomeDao(): TeachingOutcomeDao
    abstract fun revisionCardDao(): RevisionCardDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun examDao(): ExamDao
    abstract fun assessmentDao(): AssessmentDao
    abstract fun sundayExamDao(): SundayExamDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Global toggle: If true, allows destructive migration during DEBUG development only.
         * Default is false. NEVER enabled in production/release builds.
         */
        var allowDestructiveMigrationForDebug: Boolean = false

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val builder = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "teaching_engine_db"
                ).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)

                // Production safety: destructive migration is strictly forbidden in production.
                // In debug mode it can only be enabled if explicitly requested for development iteration.
                if (com.example.BuildConfig.DEBUG && allowDestructiveMigrationForDebug) {
                    builder.fallbackToDestructiveMigration()
                }

                val instance = builder.build()
                INSTANCE = instance
                instance
            }
        }
    }
}
