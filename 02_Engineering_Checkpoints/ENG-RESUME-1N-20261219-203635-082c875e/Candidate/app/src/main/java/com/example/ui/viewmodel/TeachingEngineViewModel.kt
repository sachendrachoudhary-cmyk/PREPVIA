package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import com.example.data.local.AppDatabase
import com.example.data.model.AiRequestEntity
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ConceptWithFullDetails
import com.example.data.model.ConceptWithStage2Metrics
import com.example.data.model.CourseEntity
import com.example.data.model.DiagnosticEntity
import com.example.data.model.LearnerMasteryEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.MistakeWithDetails
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.StudentDashboardMetrics
import com.example.data.model.SubjectEntity
import com.example.data.model.TutorMessageEntity
import com.example.data.remote.GeneratedConceptPackage
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.data.model.ContentClaimEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.ContentVersionEntity
import com.example.data.model.DualQualityScore
import com.example.data.model.HumanAuditEntity
import com.example.data.model.QualityAuditQueueItemEntity
import com.example.data.model.QualitySignalEntity
import com.example.data.model.QuestionFeedbackEntity
import com.example.data.model.SourceEvidenceEntity
import com.example.data.model.StudentFeedbackEntity
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentSessionState
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.model.QuestionNavStatus
import com.example.data.repository.QualityIntelligenceService

enum class AppRole {
    LEARNER_PORTAL,
    ADAPTIVE_ENGINE,
    AI_TEACHER,
    ADMIN_CMS,
    QUALITY_INTELLIGENCE,
    AI_ANALYTICS;

    val isInternalAdmin: Boolean
        get() = this == ADMIN_CMS || this == QUALITY_INTELLIGENCE || this == AI_ANALYTICS
}

data class UiState(
    val role: AppRole = AppRole.LEARNER_PORTAL, // Default to Student Product Layer for NEET
    val courses: List<CourseEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val concepts: List<ConceptEntity> = emptyList(),
    val selectedCourseId: String? = null,
    val selectedSubjectId: String? = null,
    val selectedChapterId: String? = null,
    val selectedConceptId: String? = null,
    val currentConceptDetails: ConceptWithFullDetails? = null,
    val isLessonLoading: Boolean = false,
    val allQuestions: List<QuestionEntity> = emptyList(),
    val aiRequests: List<AiRequestEntity> = emptyList(),
    val isGenerating: Boolean = false,
    val isSearchingNotes: Boolean = false,
    val statusMessage: String? = null,
    val comparePackage: GeneratedConceptPackage? = null,
    val showCompareDialog: Boolean = false,
    val tutorSessionId: String? = null,
    val tutorMessages: List<TutorMessageEntity> = emptyList(),
    val isTutorThinking: Boolean = false,
    val practiceQuizAnswers: Map<String, String> = emptyMap(), // questionId -> optionId
    val practiceQuizSubmitted: Boolean = false,
    val quizScore: Int = 0,
    val toastMessage: String? = null,
    // Stage 2 Additions (PRD ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â§3 - ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â§7)
    val learnerProfile: LearnerProfileEntity = LearnerProfileEntity(),
    val googleProfileRequired: Boolean = false,
    val googleProfileSaving: Boolean = false,
    val dashboardMetrics: StudentDashboardMetrics = StudentDashboardMetrics(),
    val mistakesList: List<MistakeWithDetails> = emptyList(),
    val learnerDiagnostics: List<DiagnosticEntity> = emptyList(),
    val studentTab: Int = 0, // 0: Dashboard, 1: Concept Study, 2: 3-Q Diagnostic, 3: Practice Test, 4: Mistake Book, 5: AI Tutor
    val syllabusSortBy: String = "weak_first", // "weak_first", "chapter_order"
    val mistakeFilter: String = "unresolved", // "unresolved", "all", "resolved"
    val showExamSelectorDialog: Boolean = false,
    val activeStudyTier: String = "standard", // "simple", "standard", "advanced"
    val activeDiagnosticConceptId: String? = null,
    val diagnosticAnswers: Map<String, String> = emptyMap(),
    val diagnosticSubmitted: Boolean = false,
    val diagnosticResult: DiagnosticEntity? = null,
    // Phase 2A Content Expansion Additions
    val contentQueue: List<com.example.data.model.ContentQueueItemEntity> = emptyList(),
    val curriculumUnits: List<com.example.data.model.CurriculumUnit> = com.example.data.seed.CurriculumData.UNITS,
    val selectedUnitName: String? = null,
    val curriculumSearchQuery: String = "",
    val queueFilterStatus: String = "ALL", // "ALL", "QUEUED", "GENERATING", "REVIEW", "PUBLISHED"
    val adminStudioTab: Int = 0, // 0: Content Studio & Gen, 1: Curriculum & Concept Graph, 2: Batch Queue
    // Phase 2 Quality Intelligence Subsystem (Modules 1 - 32)
    val sourceEvidenceList: List<SourceEvidenceEntity> = emptyList(),
    val contentClaimsList: List<ContentClaimEntity> = emptyList(),
    val humanAuditsList: List<HumanAuditEntity> = emptyList(),
    val qualityAuditQueue: List<QualityAuditQueueItemEntity> = emptyList(),
    val qualitySignals: List<QualitySignalEntity> = emptyList(),
    val contentHealthList: List<ContentHealthEntity> = emptyList(),
    val contentVersionsList: List<ContentVersionEntity> = emptyList(),
    val studentFeedbackList: List<StudentFeedbackEntity> = emptyList(),
    val questionFeedbackList: List<QuestionFeedbackEntity> = emptyList(),
    val selectedAuditQueueItem: QualityAuditQueueItemEntity? = null,
    val showAuditDialog: Boolean = false,
    val qualityDashboardTab: Int = 0, // 0: Overview & Health, 1: Audit Queue, 2: Claims & NCERT Evidence, 3: Signals & Anomalies, 4: Version History
    val showFeedbackDialog: Boolean = false,
    val feedbackTargetQuestionId: String? = null,
    val feedbackTargetConceptId: String? = null,
    // Phase 2B Adaptive AI Teaching & Personalized Learning Engine
    val conceptStates: List<com.example.data.model.LearnerConceptStateEntity> = emptyList(),
    val mistakeDiagnoses: List<com.example.data.model.MistakeDiagnosisEntity> = emptyList(),
    val unresolvedDiagnoses: List<com.example.data.model.MistakeDiagnosisEntity> = emptyList(),
    val adaptiveRecommendations: List<com.example.data.model.AdaptiveRecommendationEntity> = emptyList(),
    val latestReadiness: com.example.data.model.ReadinessSnapshotEntity? = null,
    val latestLearningPlan: com.example.data.model.LearningPlanEntity? = null,
    val plannedActivities: List<com.example.data.model.PlannedActivity> = emptyList(),
    val weakAreaAnalyses: List<com.example.data.model.WeakAreaAnalysis> = emptyList(),
    val chapterReadinessList: List<com.example.data.model.ChapterReadiness> = emptyList(),
    val selectedAllocatedMinutes: Int = 30,
    val activeLearningSession: com.example.data.model.LearningSessionEntity? = null,
    val adaptiveTeachingMode: com.example.data.model.AdaptiveTeachingMode = com.example.data.model.AdaptiveTeachingMode.STANDARD,
    val questionConfidenceRating: Int = 3,
    val adaptiveTutorContext: com.example.data.model.AdaptiveTutorContext? = null,
    val adminAdaptiveConfig: com.example.data.model.AdminAdaptiveConfigEntity = com.example.data.model.AdminAdaptiveConfigEntity(),
    val adaptiveTab: Int = 0, // 0: Daily Plan & Recommendations, 1: NEET Readiness & Chapters, 2: Mistake Diagnosis & Recovery, 3: Knowledge Map & Adaptive Settings
    // Phase 2C AI Teacher Agent & Instructional Orchestration
    val teachingSessions: List<com.example.data.model.TeachingSessionEntity> = emptyList(),
    val teachingOutcomes: List<com.example.data.model.TeachingOutcomeEntity> = emptyList(),
    val activeTeacherSession: com.example.data.model.TeachingSessionEntity? = null,
    val activeTeacherPlan: com.example.data.model.TeachingPlan? = null,
    val activeTeacherAction: com.example.data.model.LearningAction? = null,
    val teacherSecondaryActions: List<com.example.data.model.LearningAction> = emptyList(),
    val activeTeacherContext: com.example.data.model.TeacherContext? = null,
    val activeTeacherExplanation: String? = null,
    val activeTeacherQuestion: com.example.data.model.QuestionWithOptions? = null,
    val teacherSelectedOptionId: String? = null,
    val teacherConfidenceRating: Int = 3,
    val teacherAnswerResult: com.example.data.repository.AnswerEvaluationResult? = null,
    val teacherUserQuery: String = "",
    val isTeacherThinking: Boolean = false,
    val teacherChatHistory: List<Pair<String, String>> = emptyList(), // role ("user"/"teacher") -> message
    val teacherPerformanceSummary: com.example.data.model.TeacherAgentPerformanceSummary = com.example.data.model.TeacherAgentPerformanceSummary(),
    val teacherSocraticTurn: com.example.data.model.SocraticTurn? = null,
    val teacherSocraticStepIndex: Int = 0,
    val teacherSocraticInput: String = "",
    val activeHintText: String? = null,
    val activeExampleText: String? = null,
    val teacherTab: Int = 0, // 0: Active Instructional Session, 1: Past Sessions & Outcomes, 2: Agent Performance & Analytics
    // Phase 3D.1 Subject-Agnostic Assessment Core
    val allAssessments: List<AssessmentDefinitionEntity> = emptyList(),
    val studentAssessmentResults: List<AssessmentResultEntity> = emptyList(),
    val activeAssessmentSession: AssessmentSessionState? = null,
    val assessmentReviewMode: Boolean = false,
    val selectedAssessmentTypeFilter: String = "ALL", // ALL, CHAPTER_TEST, FULL_SYLLABUS_TEST, PYQ_TEST, MISTAKE_TEST
    // Phase 3D.2 Biology Assessment & Test Library
    val testLibraryTab: Int = 0,
    val configuredTestPreFlight: com.example.ui.components.ConfiguredTestPreFlight? = null,
    val solutionReviewFilter: String = "ALL",
    // Phase 3D.3 Student Progress Intelligence
    val progressSnapshot: com.example.data.model.StudentProgressSnapshot = com.example.data.model.StudentProgressSnapshot(),
    // Phase 3E Sunday Common NEET Biology Exam
    val activeSundayExam: com.example.data.model.SundayExamDefinitionEntity? = null,
    val activeSundayParticipation: com.example.data.model.SundayExamParticipationEntity? = null,
    val sundayExamStudentResult: com.example.data.model.SundayExamStudentResult? = null,
    val sundayExamCountdownSeconds: Long = 0L,
    val isSundayExamLaunching: Boolean = false,
    val allSundayExams: List<com.example.data.model.SundayExamDefinitionEntity> = emptyList(),
    val studentSundayParticipations: List<com.example.data.model.SundayExamParticipationEntity> = emptyList(),
    // Phase 4D Chemistry Student Learning Intelligence
    val chemistryProgress: com.example.data.model.ChemistryOverallReadiness = com.example.data.model.ChemistryOverallReadiness(),
    val activeNumericalProblem: com.example.data.model.NumericalLearningProblem? = null,
    val numericalProgressiveHintLevel: Int = 1,
    val activeNumericalEvaluation: com.example.data.model.NumericalEvaluationResult? = null,
    // Phase 4E & 4F Unified Learning Intelligence State
    val unifiedCombinedReadiness: com.example.data.model.UnifiedCombinedReadiness? = null,
    val unifiedBiologyReadiness: com.example.data.model.UnifiedSubjectReadiness? = null,
    val unifiedChemistryReadiness: com.example.data.model.UnifiedSubjectReadiness? = null,
    // Phase 5F Unified NEET 720 Additions
    val dashboardMode: com.example.data.model.DashboardMode = com.example.data.model.DashboardMode.NEET_720,
    val unifiedPhysicsReadiness: com.example.data.model.UnifiedSubjectReadiness? = null,
    val unifiedNeet720Readiness: com.example.data.model.UnifiedNeet720Readiness? = null,
    val unifiedSubjectFilter: com.example.data.model.SubjectType = com.example.data.model.SubjectType.COMBINED,
    val unifiedPriorities: List<com.example.data.model.LearningPriorityItem> = emptyList(),
    val unifiedDailyPlan: com.example.data.model.UnifiedDailyStudyPlan? = null,
    val unifiedChapterReadiness: List<com.example.data.model.UnifiedChapterReadiness> = emptyList(),
    val crossSubjectMistakePatterns: List<com.example.data.model.CrossSubjectMistakePattern> = emptyList(),
    val unifiedRevisionQueue: List<com.example.data.model.UnifiedRevisionItem> = emptyList(),
    val unifiedLearningTrends: com.example.data.model.LearningTrendSnapshot? = null,
    val unifiedStudyStreak: com.example.data.model.StudyStreakRecord = com.example.data.model.StudyStreakRecord(),
    val isUnifiedLoading: Boolean = false,
    val selectedMixedBreakdownSessionId: String? = null,
    val activeMixedBreakdown: com.example.data.model.MixedAssessmentResultBreakdown? = null,
    // Phase 5L Student Command Center Additions
    val commandCenterState: com.example.data.model.StudentCommandCenterState? = null,
    val activeTacticalMission: com.example.data.model.TacticalMissionPayload? = null,
    // Phase 7A User Identity & Authentication Additions
    val authState: com.example.data.auth.AuthenticationState = com.example.data.auth.AuthenticationState.Authenticating,
    val showAuthDialog: Boolean = false,
    // Phase 7B Entitlement & Access Control Additions
    val userEntitlement: com.example.data.entitlement.UserEntitlement = com.example.data.entitlement.UserEntitlement.defaultFree("guest"),
    val isEntitlementOnlineVerified: Boolean = false
)


class TeachingEngineViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = TeachingEngineRepository(db)
    private val lessonResumeStore = LessonResumeStore(application)

    // The dashboard reads only an authenticated, matching profile's pointer.
    fun savedLessonId(learnerId: String, exam: String): String? {
        val state = _uiState.value
        if (authenticatedLearnerId() != learnerId || state.learnerProfile.id != learnerId || state.learnerProfile.targetExam != exam) return null
        return lessonResumeStore.read(learnerId, exam)
    }

    fun observeResumeEligibility(conceptId: String): kotlinx.coroutines.flow.Flow<Boolean> =
        db.conceptContentDao().observeLatestPublishedContent(conceptId).let { flow ->
            flow.map { it != null }
        }

    fun rememberVisibleLesson(conceptId: String) {
        val state = _uiState.value
        val learner = authenticatedLearnerId() ?: return
        if (state.role.isInternalAdmin || state.learnerProfile.id != learner || state.studentTab != 1 ||
            state.selectedConceptId != conceptId || state.currentConceptDetails?.concept?.id != conceptId ||
            state.currentConceptDetails?.content == null) return
        val exam = state.learnerProfile.targetExam
        val allowed = com.example.ui.screens.StudentExam.forProfile(exam).concepts(state.chapters, state.concepts)
        if (allowed.none { it.id == conceptId }) return
        lessonResumeStore.save(learner, exam, conceptId)
    }

    val authService = com.example.data.auth.AuthenticationService.getInstance(application)
    val entitlementService = com.example.data.entitlement.EntitlementService.getInstance(application)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    private var conceptDetailsJob: Job? = null
    private var tutorMessagesJob: Job? = null

    init {
        viewModelScope.launch {
            repository.initializeSeedDataIfNeeded()
            authService.initialize()
            entitlementService.initialize()
            observeAuth()
            observeEntitlement()
            observeDatabase()
            observeStage2Data()
            refreshUnifiedIntelligence()
        }
    }

    private fun observeEntitlement() {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(
                entitlementService.currentEntitlement,
                entitlementService.isOnlineVerified
            ) { entitlement, isVerified ->
                _uiState.value = _uiState.value.copy(
                    userEntitlement = entitlement,
                    isEntitlementOnlineVerified = isVerified
                )
            }.collectLatest { }
        }
    }

    fun checkFeatureAccess(feature: com.example.data.entitlement.FeatureKey): com.example.data.entitlement.AccessDecision {
        return entitlementService.evaluateAccess(feature)
    }

    private fun clearLearnerScopedUiState() {
        conceptDetailsJob?.cancel()
        conceptDetailsJob = null
        tutorMessagesJob?.cancel()
        tutorMessagesJob = null
        _uiState.value = _uiState.value.copy(
            tutorSessionId = null,
            tutorMessages = emptyList(),
            isTutorThinking = false,
            learnerProfile = com.example.data.model.LearnerProfileEntity(
                id = "signed_out_placeholder",
                targetExam = "NEET",
                fullName = "NEET Aspirant",
                targetSubject = "NEET Biology"
            ),
            dashboardMetrics = StudentDashboardMetrics(),
            mistakesList = emptyList(),
            learnerDiagnostics = emptyList(),
            conceptStates = emptyList(),
            mistakeDiagnoses = emptyList(),
            unresolvedDiagnoses = emptyList(),
            adaptiveRecommendations = emptyList(),
            latestReadiness = null,
            latestLearningPlan = null,
            plannedActivities = emptyList(),
            weakAreaAnalyses = emptyList(),
            chapterReadinessList = emptyList(),
            currentConceptDetails = null,
            isLessonLoading = false,
            selectedConceptId = null,
            selectedChapterId = null,
            selectedSubjectId = null,
            selectedCourseId = null,
            practiceQuizAnswers = emptyMap(),
            practiceQuizSubmitted = false,
            activeLearningSession = null,
            adaptiveTutorContext = null,
            teachingSessions = emptyList(),
            teachingOutcomes = emptyList(),
            activeTeacherSession = null,
            activeTeacherPlan = null,
            activeTeacherAction = null,
            teacherSecondaryActions = emptyList(),
            activeTeacherContext = null,
            activeTeacherExplanation = null,
            activeTeacherQuestion = null,
            teacherAnswerResult = null,
            teacherUserQuery = "",
            teacherSelectedOptionId = null,
            teacherSocraticInput = "",
            teacherSocraticStepIndex = 0,
            teacherChatHistory = emptyList(),
            teacherPerformanceSummary = com.example.data.model.TeacherAgentPerformanceSummary(),
            teacherSocraticTurn = null,
            activeHintText = null,
            activeExampleText = null,
            studentAssessmentResults = emptyList(),
            activeAssessmentSession = null,
            assessmentReviewMode = false,
            progressSnapshot = com.example.data.model.StudentProgressSnapshot(),
            activeSundayParticipation = null,
            sundayExamStudentResult = null,
            studentSundayParticipations = emptyList(),
            chemistryProgress = com.example.data.model.ChemistryOverallReadiness(),
            activeNumericalProblem = null,
            activeNumericalEvaluation = null,
            unifiedCombinedReadiness = null,
            unifiedBiologyReadiness = null,
            unifiedChemistryReadiness = null,
            unifiedPhysicsReadiness = null,
            unifiedNeet720Readiness = null,
            unifiedPriorities = emptyList(),
            unifiedDailyPlan = null,
            unifiedChapterReadiness = emptyList(),
            crossSubjectMistakePatterns = emptyList(),
            unifiedRevisionQueue = emptyList(),
            unifiedLearningTrends = null,
            unifiedStudyStreak = com.example.data.model.StudyStreakRecord(),
            activeMixedBreakdown = null,
            selectedMixedBreakdownSessionId = null,
            commandCenterState = null,
            activeTacticalMission = null,
            isUnifiedLoading = false,
            isTeacherThinking = false
        )
    }

    private fun observeAuth() {
        viewModelScope.launch {
            authService.authState.collectLatest { state ->
                _uiState.value = _uiState.value.copy(authState = state, googleProfileRequired = false)

                when (state) {
                    is com.example.data.auth.AuthenticationState.Authenticated,
                    is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> {
                        val identity = when (state) {
                            is com.example.data.auth.AuthenticationState.Authenticated -> state.identity
                            is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> state.identity
                            else -> null
                        } ?: return@collectLatest

                        val learnerId = identity.userId
                        clearLearnerScopedUiState()
                        val existing = repository.getProfileSync(learnerId)

                        if (existing == null && identity.signedInWithGoogle) {
                            _uiState.value = _uiState.value.copy(googleProfileRequired = true)
                        } else if (existing == null) {
                            repository.updateProfile(
                                targetExam = "NEET",
                                fullName = identity.displayName
                                    ?.takeIf { it.isNotBlank() }
                                    ?: "NEET Aspirant",
                                learnerId = learnerId
                            )
                        }
                        _uiState.value.selectedConceptId?.let(::observeConcept)

                        kotlinx.coroutines.coroutineScope {
                            launch {
                                repository.getProfile(learnerId).collectLatest { profile ->
                                    if (profile != null && authenticatedLearnerId() == learnerId) {
                                        _uiState.value = _uiState.value.copy(learnerProfile = profile, googleProfileRequired = false)
                                    }
                                }
                            }
                            kotlinx.coroutines.awaitCancellation()
                        }
                    }

                    is com.example.data.auth.AuthenticationState.SignedOut,
                    is com.example.data.auth.AuthenticationState.AuthErrorState -> {
                        clearLearnerScopedUiState()
                        _uiState.value = _uiState.value.copy(
                            learnerProfile = com.example.data.model.LearnerProfileEntity(
                                id = "signed_out_placeholder",
                                targetExam = "NEET",
                                fullName = "NEET Aspirant",
                                targetSubject = "NEET Biology"
                            )
                        )
                    }

                    else -> clearLearnerScopedUiState()
                }
            }
        }
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            combine(
                combine(repository.courses, repository.subjects) { courses, subjects -> courses to subjects },
                repository.chapters,
                repository.concepts,
                repository.allQuestions,
                repository.allAiRequests
            ) { hierarchy, chapters, concepts, questions, aiRequests ->
                val state = _uiState.value
                val (courses, subjects) = hierarchy
                val selected = concepts.find { it.id == state.selectedConceptId }
                    ?: if (state.role.isInternalAdmin) concepts.firstOrNull() else null
                val chapter = chapters.find { it.id == selected?.chapterId }
                val subject = subjects.find { it.id == chapter?.subjectId }
                val course = courses.find { it.id == subject?.courseId }
                state.copy(
                    courses = courses, subjects = subjects, chapters = chapters,
                    concepts = concepts, allQuestions = questions, aiRequests = aiRequests,
                    selectedCourseId = course?.id, selectedSubjectId = subject?.id,
                    selectedChapterId = chapter?.id, selectedConceptId = selected?.id,
                    currentConceptDetails = state.currentConceptDetails?.takeIf { it.concept.id == selected?.id }
                )
            }.collectLatest { newState ->
                val previousId = _uiState.value.selectedConceptId
                _uiState.value = newState
                if (previousId != newState.selectedConceptId || conceptDetailsJob == null) {
                    newState.selectedConceptId?.let(::observeConcept)
                }
            }
        }
    }

    private fun observeStage2Data() {

        // Observe learner-specific dashboard data for the authenticated account.
        viewModelScope.launch {
            authService.authState.collectLatest { auth ->
                val learnerId = when (auth) {
                    is com.example.data.auth.AuthenticationState.Authenticated -> auth.identity.userId
                    is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> auth.identity.userId
                    else -> null
                }

                if (learnerId == null) {
                    _uiState.value = _uiState.value.copy(
                        dashboardMetrics = StudentDashboardMetrics(),
                        mistakesList = emptyList(),
                        learnerDiagnostics = emptyList()
                    )
                } else {
                    kotlinx.coroutines.coroutineScope {
                        launch {
                            repository.observeStudentDashboardMetrics(learnerId).collectLatest { metrics ->
                                _uiState.value = _uiState.value.copy(dashboardMetrics = metrics)
                            }
                        }
                        launch {
                            repository.observeMistakesWithDetails(learnerId).collectLatest { mistakes ->
                                _uiState.value = _uiState.value.copy(mistakesList = mistakes)
                            }
                        }
                        launch {
                            repository.observeDiagnosticsForLearner(learnerId).collectLatest { diagnostics ->
                                _uiState.value = _uiState.value.copy(learnerDiagnostics = diagnostics)
                            }
                        }
                        kotlinx.coroutines.awaitCancellation()
                    }
                }
            }
        }

        // Observe Content Generation Queue
        viewModelScope.launch {
            repository.contentQueue.collectLatest { queue ->
                _uiState.value = _uiState.value.copy(contentQueue = queue)
            }
        }

        // Observe Assessments & Results
        viewModelScope.launch {
            repository.allAssessments.collectLatest { list ->
                _uiState.value = _uiState.value.copy(allAssessments = list)
            }
        }

        viewModelScope.launch {
            authService.authState.collectLatest { auth ->
                val learnerId = when (auth) {
                    is com.example.data.auth.AuthenticationState.Authenticated -> auth.identity.userId
                    is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> auth.identity.userId
                    else -> null
                }
                if (learnerId == null) {
                    _uiState.value = _uiState.value.copy(studentAssessmentResults = emptyList())
                } else {
                    repository.studentAssessmentResults(learnerId).collectLatest { results ->
                        if (authenticatedLearnerId() == learnerId) {
                            _uiState.value = _uiState.value.copy(studentAssessmentResults = results)
                        }
                    }
                }
            }
        }

        // Observe Quality Intelligence Flows
        viewModelScope.launch {
            repository.allEvidence.collectLatest { evidence ->
                _uiState.value = _uiState.value.copy(sourceEvidenceList = evidence)
            }
        }

        viewModelScope.launch {
            repository.allClaims.collectLatest { claims ->
                _uiState.value = _uiState.value.copy(contentClaimsList = claims)
            }
        }

        viewModelScope.launch {
            repository.allHumanAudits.collectLatest { audits ->
                _uiState.value = _uiState.value.copy(humanAuditsList = audits)
            }
        }

        viewModelScope.launch {
            repository.qualityAuditQueue.collectLatest { queue ->
                _uiState.value = _uiState.value.copy(qualityAuditQueue = queue)
            }
        }

        viewModelScope.launch {
            repository.allQualitySignals.collectLatest { signals ->
                _uiState.value = _uiState.value.copy(qualitySignals = signals)
            }
        }

        viewModelScope.launch {
            repository.allContentHealth.collectLatest { health ->
                _uiState.value = _uiState.value.copy(contentHealthList = health)
            }
        }

        viewModelScope.launch {
            repository.allContentVersions.collectLatest { versions ->
                _uiState.value = _uiState.value.copy(contentVersionsList = versions)
            }
        }

        viewModelScope.launch {
            repository.allStudentFeedback.collectLatest { feedback ->
                _uiState.value = _uiState.value.copy(studentFeedbackList = feedback)
            }
        }

        viewModelScope.launch {
            repository.allQuestionFeedback.collectLatest { feedback ->
                _uiState.value = _uiState.value.copy(questionFeedbackList = feedback)
            }
        }

        // Phase 2B/2C learner-private observers are scoped to the active identity.
        viewModelScope.launch {
            authService.authState.collectLatest { auth ->
                val learnerId = when (auth) {
                    is com.example.data.auth.AuthenticationState.Authenticated -> auth.identity.userId
                    is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> auth.identity.userId
                    else -> null
                }
                if (learnerId == null) {
                    _uiState.value = _uiState.value.copy(
                        conceptStates = emptyList(),
                        mistakeDiagnoses = emptyList(),
                        unresolvedDiagnoses = emptyList(),
                        adaptiveRecommendations = emptyList(),
                        latestReadiness = null,
                        latestLearningPlan = null,
                        teachingSessions = emptyList(),
                        teachingOutcomes = emptyList()
                    )
                } else {
                    kotlinx.coroutines.coroutineScope {
                        launch {
                            repository.allConceptStates(learnerId).collectLatest { states ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(conceptStates = states)
                            }
                        }
                        launch {
                            repository.allMistakeDiagnoses(learnerId).collectLatest { diagnoses ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(mistakeDiagnoses = diagnoses)
                            }
                        }
                        launch {
                            repository.unresolvedDiagnoses(learnerId).collectLatest { unresolved ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(unresolvedDiagnoses = unresolved)
                            }
                        }
                        launch {
                            repository.adaptiveRecommendations(learnerId).collectLatest { recs ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(adaptiveRecommendations = recs)
                            }
                        }
                        launch {
                            repository.latestReadinessSnapshot(learnerId).collectLatest { snapshot ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(latestReadiness = snapshot)
                            }
                        }
                        launch {
                            repository.latestLearningPlan(learnerId).collectLatest { plan ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(latestLearningPlan = plan)
                            }
                        }
                        launch {
                            repository.allTeachingSessions(learnerId).collectLatest { sessions ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(teachingSessions = sessions)
                            }
                        }
                        launch {
                            repository.allTeachingOutcomes(learnerId).collectLatest { outcomes ->
                                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(teachingOutcomes = outcomes)
                            }
                        }
                        kotlinx.coroutines.awaitCancellation()
                    }
                }
            }
        }


        viewModelScope.launch {
            repository.adminAdaptiveConfig.collectLatest { config ->
                if (config != null) {
                    _uiState.value = _uiState.value.copy(adminAdaptiveConfig = config)
                }
            }
        }

        // Phase 2C AI Teacher observers are collected in the learner-scoped group above.

        // Phase 3E Sunday Common NEET Biology Exam Observers
        viewModelScope.launch {
            repository.allSundayExams.collectLatest { exams ->
                _uiState.value = _uiState.value.copy(allSundayExams = exams)
            }
        }

        viewModelScope.launch {
            authService.authState.collectLatest { auth ->
                val learnerId = when (auth) {
                    is com.example.data.auth.AuthenticationState.Authenticated -> auth.identity.userId
                    is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> auth.identity.userId
                    else -> null
                }

                if (learnerId == null) {
                    _uiState.value = _uiState.value.copy(studentSundayParticipations = emptyList())
                } else {
                    repository.getStudentSundayParticipations(learnerId).collectLatest { parts ->
                        _uiState.value = _uiState.value.copy(studentSundayParticipations = parts)
                    }
                }
            }
        }

        // Refresh dynamic calculations
        refreshAdaptiveDashboard()
        refreshTeacherAnalytics()
        refreshProgressSnapshot()
        refreshSundayExamState()
        refreshUnifiedIntelligence()
    }


    fun setRole(role: AppRole, isDebug: Boolean = com.example.BuildConfig.DEBUG) {
        val safeRole = if (!isDebug && role.isInternalAdmin) {
            AppRole.LEARNER_PORTAL
        } else {
            role
        }
        val audienceChanged = _uiState.value.role.isInternalAdmin != safeRole.isInternalAdmin
        _uiState.value = _uiState.value.copy(role = safeRole)
        if (audienceChanged) _uiState.value.selectedConceptId?.let(::observeConcept)
        if (safeRole == AppRole.LEARNER_PORTAL) {
            _uiState.value.selectedConceptId?.let { setupTutorForConcept(it) }
        }
    }

    fun setStudentTab(tab: Int) {
        _uiState.value = _uiState.value.copy(studentTab = tab)
        if (tab == 0) {
            refreshProgressSnapshot()
        }
    }

    fun setSyllabusSortBy(sortBy: String) {
        _uiState.value = _uiState.value.copy(syllabusSortBy = sortBy)
    }

    fun setMistakeFilter(filter: String) {
        _uiState.value = _uiState.value.copy(mistakeFilter = filter)
    }

    fun openExamSelector(show: Boolean) {
        _uiState.value = _uiState.value.copy(showExamSelectorDialog = show)
    }

    private fun authenticatedLearnerId(): String? {
        return when (val auth = _uiState.value.authState) {
            is com.example.data.auth.AuthenticationState.Authenticated -> auth.identity.userId
            is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> auth.identity.userId
            else -> null
        }
    }
    fun updateTargetExam(exam: String, name: String) {
        viewModelScope.launch {
            if (exam == "JEE_MAIN" || exam == "JEE_ADVANCED") {
                repository.seedMathematicsOnDemand()
                repository.seedJeePhysicsOnDemand()
                repository.seedJeeChemistryOnDemand()
            }

            val learnerId = when (val auth = _uiState.value.authState) {
                is com.example.data.auth.AuthenticationState.Authenticated -> auth.identity.userId
                is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> auth.identity.userId
                else -> null
            }

            if (learnerId == null) {
                _uiState.value = _uiState.value.copy(
                    toastMessage = "Please log in before updating your exam selection."
                )
                return@launch
            }

            repository.updateProfile(exam, name, learnerId)
            _uiState.value = _uiState.value.copy(
                showExamSelectorDialog = false,
                toastMessage = "Target exam updated to $exam!"
            )
        }
    }

    // Phase 7A Authentication Actions
    fun openAuthDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAuthDialog = show)
    }

    fun registerWithEmailPassword(displayName: String, email: String, mobileNumber: String, password: String, course: String) {
        if (displayName.isBlank() || email.isBlank() || password.length < 6 ||
            !mobileNumber.matches(Regex("^[0-9]{10}$")) ||
            course !in setOf("NEET", "JEE_MAIN")) {
            _uiState.value = _uiState.value.copy(
                toastMessage = "Enter your name, valid email, 10-digit mobile number, password (6+ characters), and choose NEET or JEE."
            )
            return
        }
        viewModelScope.launch {
            val result = authService.registerWithEmailPassword(
                email = email.trim(),
                password = password,
                displayName = displayName.trim()
            )
            when (result) {
                is com.example.data.auth.AuthResult.Success -> {
                    try {
                        if (course == "JEE_MAIN") {
                            repository.seedMathematicsOnDemand()
                            repository.seedJeePhysicsOnDemand()
                            repository.seedJeeChemistryOnDemand()
                        }

                        repository.updateProfile(
                            targetExam = course,
                            fullName = displayName.trim(),
                            learnerId = result.identity.userId
                        )

                        val savedProfile = repository.getProfileSync(result.identity.userId)
                            ?: throw IllegalStateException("Saved learner profile could not be loaded.")

                        _uiState.value = _uiState.value.copy(
                            learnerProfile = savedProfile,
                            showAuthDialog = false,
                            toastMessage = "Account created. Course saved: ${savedProfile.targetExam}."
                        )
                    } catch (e: Exception) {
                        _uiState.value = _uiState.value.copy(
                            toastMessage = "Account created, but course setup failed. Please contact support before continuing."
                        )
                    }
                }
                is com.example.data.auth.AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Registration failed: ${result.error.userMessage}"
                    )
                }
            }
        }
    }

    fun signInWithEmailPassword(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(toastMessage = "Enter your email and password.")
            return
        }
        viewModelScope.launch {
            val result = authService.signInWithEmailPassword(email = email.trim(), password = password)
            when (result) {
                is com.example.data.auth.AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        showAuthDialog = false,
                        toastMessage = "Welcome back, ${result.identity.displayName ?: email}!"
                    )
                }
                is com.example.data.auth.AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Login failed: ${result.error.userMessage}"
                    )
                }
            }
        }
    }
    fun acceptGoogleCredential(idToken: String) {
        viewModelScope.launch { authService.signInWithGoogle(idToken) }
    }

    fun linkGoogleCredential(idToken: String, expectedUid: String) {
        viewModelScope.launch {
            val message = try {
                if (authService.linkGoogleAccount(idToken, expectedUid)) {
                    "Google account linked. Your existing PREPVIA profile is ready to use with Google Sign-In."
                } else {
                    "Could not link Google to this PREPVIA account. Sign in again and retry."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                "This Google account is already in use. Your current PREPVIA profile was kept."
            } catch (_: Exception) {
                "Could not link your Google account. Please try again."
            }
            if (authenticatedLearnerId() == expectedUid) {
                _uiState.value = _uiState.value.copy(showAuthDialog = false, toastMessage = message)
            }
        }
    }

    fun reportGooglePickerError(message: String) {
        _uiState.value = _uiState.value.copy(toastMessage = message)
    }

    fun completeGoogleProfile(name: String, mobile: String, course: String) {
        val learnerId = authenticatedLearnerId() ?: return
        if (!_uiState.value.googleProfileRequired || _uiState.value.googleProfileSaving ||
            name.isBlank() || !mobile.matches(Regex("^[0-9]{10}$")) ||
            course !in setOf("NEET", "JEE_MAIN")
        ) return
        _uiState.value = _uiState.value.copy(googleProfileSaving = true)
        viewModelScope.launch {
            try {
                if (course == "JEE_MAIN") {
                    repository.seedMathematicsOnDemand()
                    repository.seedJeePhysicsOnDemand()
                    repository.seedJeeChemistryOnDemand()
                }
                if (!authService.rememberOnboardingMobile(learnerId, mobile)) {
                    if (authenticatedLearnerId() == learnerId) {
                        reportGooglePickerError("Reconnect and sign in again to finish setting up your profile.")
                    }
                    return@launch
                }
                if (authenticatedLearnerId() == learnerId && repository.getProfileSync(learnerId) == null) {
                    repository.updateProfile(course, name.trim(), learnerId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (authenticatedLearnerId() == learnerId) {
                    reportGooglePickerError("Could not set up your PREPVIA profile. Please try again.")
                }
            } finally {
                _uiState.value = _uiState.value.copy(googleProfileSaving = false)
            }
        }
    }

    fun sendPasswordResetEmail(email: String) {
        val normalizedEmail = email.trim()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            _uiState.value = _uiState.value.copy(
                toastMessage = "Enter a valid email address first."
            )
            return
        }

        viewModelScope.launch {
            val result = authService.sendPasswordResetEmail(normalizedEmail)
            _uiState.value = _uiState.value.copy(
                toastMessage = if (result.isSuccess) {
                    "If an account exists for that email, a reset link has been sent. Check your inbox and spam folder."
                } else {
                    "Unable to send the reset email. Check your connection and try again."
                }
            )
        }
    }

    fun signInDevelopment(displayName: String, email: String) {
        viewModelScope.launch {
            val result = authService.signInDevelopment(
                displayName = displayName,
                email = email
            )
            when (result) {
                is com.example.data.auth.AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        showAuthDialog = false,
                        toastMessage = "Welcome, ${result.identity.displayName ?: displayName}!"
                    )
                }
                is com.example.data.auth.AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Authentication error: ${result.error.userMessage}"
                    )
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authService.signOut()
            _uiState.value = _uiState.value.copy(
                showAuthDialog = false,
                toastMessage = "Signed out successfully. Learning history preserved."
            )
        }
    }

    fun clearAuthError() {
        authService.clearError()
    }

    fun setActiveStudyTier(tier: String) {
        _uiState.value = _uiState.value.copy(activeStudyTier = tier)
    }

    fun startConceptStudy(conceptId: String) {
        selectConcept(conceptId)
        val diag = _uiState.value.learnerDiagnostics.find { it.conceptId == conceptId }
        val recommendedTier = if (diag?.level == "Beginner") "simple" else "standard"
        _uiState.value = _uiState.value.copy(
            studentTab = 1, // Study Tab
            activeStudyTier = recommendedTier
        )
    }

    fun startDiagnosticForConcept(conceptId: String) {
        selectConcept(conceptId)
        _uiState.value = _uiState.value.copy(
            activeDiagnosticConceptId = conceptId,
            diagnosticAnswers = emptyMap(),
            diagnosticSubmitted = false,
            diagnosticResult = null,
            studentTab = 2 // Diagnostic Tab
        )
    }

    fun selectDiagnosticAnswer(questionId: String, optionId: String) {
        val updated = _uiState.value.diagnosticAnswers.toMutableMap()
        updated[questionId] = optionId
        _uiState.value = _uiState.value.copy(diagnosticAnswers = updated)
    }

    fun submitDiagnosticTest() {
        val conceptId = _uiState.value.activeDiagnosticConceptId
            ?: _uiState.value.selectedConceptId ?: return
        val answers = _uiState.value.diagnosticAnswers

        viewModelScope.launch {
            val learnerId = authenticatedLearnerId()
            if (learnerId == null) {
                _uiState.value = _uiState.value.copy(
                    toastMessage = "Please sign in before submitting the diagnostic."
                )
                return@launch
            }

            val result = repository.evaluateAndSaveDiagnostic(conceptId, answers, learnerId)
            _uiState.value = _uiState.value.copy(
                diagnosticSubmitted = true,
                diagnosticResult = result,
                activeStudyTier = if (result.level == "Beginner") "simple" else "standard",
                toastMessage = "Diagnostic completed! Placed in: ${result.level} Tier (${result.scorePct}%)"
            )
        }
    }

    fun resetDiagnostic() {
        _uiState.value = _uiState.value.copy(
            diagnosticAnswers = emptyMap(),
            diagnosticSubmitted = false,
            diagnosticResult = null
        )
    }

    fun resolveMistake(mistakeId: String) {
        viewModelScope.launch {
            repository.resolveMistake(mistakeId)
            _uiState.value = _uiState.value.copy(toastMessage = "Mistake marked as resolved!")
        }
    }

    fun unresolveMistake(mistakeId: String) {
        viewModelScope.launch {
            repository.unresolveMistake(mistakeId)
            _uiState.value = _uiState.value.copy(toastMessage = "Mistake re-opened for practice.")
        }
    }

    fun deleteMistake(mistakeId: String) {
        viewModelScope.launch {
            repository.deleteMistake(mistakeId)
            _uiState.value = _uiState.value.copy(toastMessage = "Mistake item removed.")
        }
    }

    fun askTutorAboutMistake(mistake: MistakeWithDetails) {
        selectConcept(mistake.mistake.conceptId)
        setStudentTab(5)
        val prompt = "I made a mistake on this question: \"${mistake.question.prompt}\". I selected \"${mistake.selectedOptionText}\", but the correct answer is \"${mistake.correctOptionText}\". Can you explain the underlying concept clearly and help me avoid this trap in the exam?"
        sendTutorQuery(prompt)
    }

    fun selectConcept(conceptId: String) {
        val state = _uiState.value
        val concept = state.concepts.find { it.id == conceptId }
        val chapter = state.chapters.find { it.id == concept?.chapterId }
        val subject = state.subjects.find { it.id == chapter?.subjectId }
        val course = state.courses.find { it.id == subject?.courseId }
        _uiState.value = state.copy(
            selectedConceptId = conceptId,
            selectedChapterId = chapter?.id,
            selectedSubjectId = subject?.id,
            selectedCourseId = course?.id,
            currentConceptDetails = null,
            practiceQuizAnswers = emptyMap(),
            practiceQuizSubmitted = false
        )
        observeConcept(conceptId)
        setupTutorForConcept(conceptId)
    }

    private fun observeConcept(conceptId: String) {
        conceptDetailsJob?.cancel()
        _uiState.value = _uiState.value.copy(currentConceptDetails = null, isLessonLoading = authenticatedLearnerId() != null)
        conceptDetailsJob = viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            val publishedOnly = !_uiState.value.role.isInternalAdmin
            repository.observeConceptDetails(conceptId, learnerId, publishedOnly = publishedOnly).collectLatest { details ->
                if (authenticatedLearnerId() == learnerId && _uiState.value.selectedConceptId == conceptId && publishedOnly == !_uiState.value.role.isInternalAdmin) {
                    _uiState.value = _uiState.value.copy(currentConceptDetails = details, isLessonLoading = false)
                }
            }
        }
    }

    fun generateConceptPackage(useHighThinking: Boolean = true, sourceNotes: String = "") {
        val conceptId = _uiState.value.selectedConceptId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isGenerating = true,
                statusMessage = if (useHighThinking) "Gemini 3.1 Pro (High Thinking) generating package..." else "Gemini 3.5 Flash generating package..."
            )
            val result = repository.generateConceptPackage(conceptId, useHighThinking, sourceNotes)
            _uiState.value = _uiState.value.copy(
                isGenerating = false,
                statusMessage = if (result.isSuccess) "Generated learning package ready for review!" else "Generation failed: ${result.exceptionOrNull()?.message}"
            )
        }
    }

    fun searchGroundingNotes() {
        val conceptId = _uiState.value.selectedConceptId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSearchingNotes = true,
                statusMessage = "Grounding with Google Search & Academic Curriculum..."
            )
            val result = repository.searchGroundingNotes(conceptId)
            _uiState.value = _uiState.value.copy(
                isSearchingNotes = false,
                statusMessage = if (result.isSuccess) "Authoritative syllabus grounded successfully!" else "Grounding lookup failed."
            )
            if (result.isSuccess) {
                val notes = result.getOrNull() ?: ""
                val currentContent = _uiState.value.currentConceptDetails?.content
                if (currentContent != null) {
                    repository.saveContentEdits(currentContent.copy(sourceNotes = notes))
                }
            }
        }
    }

    fun saveContentEdits(
        explanationSimple: String,
        explanationStandard: String,
        explanationAdvanced: String,
        analogy: String,
        examples: List<String>,
        keyPoints: List<String>,
        commonMistakes: List<String>,
        misconceptions: List<String>,
        sourceNotes: String
    ) {
        val current = _uiState.value.currentConceptDetails?.content ?: return
        viewModelScope.launch {
            val updated = current.copy(
                explanationSimple = explanationSimple,
                explanationStandard = explanationStandard,
                explanationAdvanced = explanationAdvanced,
                analogy = analogy,
                examples = examples,
                keyPoints = keyPoints,
                commonMistakes = commonMistakes,
                misconceptions = misconceptions,
                sourceNotes = sourceNotes
            )
            try {
                repository.saveContentEdits(updated)
                _uiState.value = _uiState.value.copy(toastMessage = "Draft edits saved")
            } catch (e: IllegalArgumentException) {
                _uiState.value = _uiState.value.copy(toastMessage = e.message ?: "Academic action denied")
            }
        }
    }

    fun approveContent(approverName: String = "Lead Academic Reviewer") {
        val contentId = _uiState.value.currentConceptDetails?.content?.id ?: return
        viewModelScope.launch {
            try {
                repository.approveContent(contentId, approverName)
            } catch (e: IllegalArgumentException) {
                _uiState.value = _uiState.value.copy(toastMessage = e.message ?: "Academic action denied")
            }
        }
    }

    fun publishContent() {
        val contentId = _uiState.value.currentConceptDetails?.content?.id ?: return
        viewModelScope.launch {
            try {
                repository.publishContent(contentId)
            } catch (e: IllegalArgumentException) {
                _uiState.value = _uiState.value.copy(toastMessage = e.message ?: "Academic action denied")
            }
        }
    }

    fun updateQuestionStatus(questionId: String, status: String) {
        viewModelScope.launch {
            try {
                repository.updateQuestionStatus(questionId, status)
            } catch (e: IllegalArgumentException) {
                _uiState.value = _uiState.value.copy(toastMessage = e.message ?: "Academic action denied")
            }
        }
    }

    fun addCustomQuestion(
        prompt: String,
        difficulty: String,
        explanation: String,
        options: List<Pair<String, Boolean>>
    ) {
        val conceptId = _uiState.value.selectedConceptId ?: return
        viewModelScope.launch {
            try {
                repository.addCustomQuestion(conceptId, prompt, difficulty, explanation, options)
                _uiState.value = _uiState.value.copy(toastMessage = "Draft question saved; not published")
            } catch (e: IllegalArgumentException) {
                _uiState.value = _uiState.value.copy(toastMessage = e.message ?: "Academic action denied")
            }
        }
    }

    fun createNewConcept(chapterId: String, name: String, difficulty: String) {
        viewModelScope.launch {
            val newId = repository.createNewConcept(chapterId, name, difficulty)
            selectConcept(newId)
            _uiState.value = _uiState.value.copy(toastMessage = "Created concept '$name'. Ready for AI generation!")
        }
    }

    // AI Tutor Flow
    fun setupTutorForConcept(conceptId: String) {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId()
            if (learnerId.isNullOrBlank()) {
                tutorMessagesJob?.cancel()
                tutorMessagesJob = null
                _uiState.value = _uiState.value.copy(
                    tutorSessionId = null,
                    tutorMessages = emptyList(),
                    isTutorThinking = false,
                    toastMessage = "Please sign in to use the AI Tutor."
                )
                return@launch
            }

            tutorMessagesJob?.cancel()
            tutorMessagesJob = null
            _uiState.value = _uiState.value.copy(
                tutorSessionId = null,
                tutorMessages = emptyList(),
                isTutorThinking = false
            )

            val sessionId = repository.getOrCreateTutorSession(conceptId, learnerId)
            if (authenticatedLearnerId() != learnerId || _uiState.value.selectedConceptId != conceptId) return@launch

            _uiState.value = _uiState.value.copy(tutorSessionId = sessionId)
            tutorMessagesJob = viewModelScope.launch {
                repository.getTutorMessages(sessionId, learnerId).collectLatest { msgs ->
                    if (authenticatedLearnerId() == learnerId &&
                        _uiState.value.tutorSessionId == sessionId
                    ) {
                        _uiState.value = _uiState.value.copy(tutorMessages = msgs)
                    }
                }
            }
        }
    }

    fun sendTutorQuery(query: String) {
        val sessionId = _uiState.value.tutorSessionId ?: return
        val conceptId = _uiState.value.selectedConceptId ?: return
        val learnerId = authenticatedLearnerId() ?: return
        if (query.isBlank()) return

        viewModelScope.launch {
            if (authenticatedLearnerId() != learnerId ||
                _uiState.value.tutorSessionId != sessionId
            ) return@launch

            _uiState.value = _uiState.value.copy(isTutorThinking = true)
            try {
                repository.askTutor(sessionId, conceptId, query, learnerId)
            } finally {
                if (authenticatedLearnerId() == learnerId &&
                    _uiState.value.tutorSessionId == sessionId
                ) {
                    _uiState.value = _uiState.value.copy(isTutorThinking = false)
                }
            }
        }
    }

    // Learner Assessment & Mastery Flow
    fun selectQuizAnswer(questionId: String, optionId: String) {
        if (practiceSubmissionInFlight || _uiState.value.practiceQuizSubmitted) return
        val question = _uiState.value.currentConceptDetails?.questions?.firstOrNull { it.question.id == questionId } ?: return
        if (question.options.none { it.id == optionId }) return
        val updated = _uiState.value.practiceQuizAnswers.toMutableMap()
        updated[questionId] = optionId
        _uiState.value = _uiState.value.copy(practiceQuizAnswers = updated)
    }

    private var practiceSubmissionInFlight = false

    fun submitPracticeQuiz() {
        if (practiceSubmissionInFlight || _uiState.value.practiceQuizSubmitted) return
        val conceptDetails = _uiState.value.currentConceptDetails ?: return
        val answers = _uiState.value.practiceQuizAnswers.toMap()
        val confidence = _uiState.value.questionConfidenceRating
        val learnerId = authenticatedLearnerId() ?: return
        practiceSubmissionInFlight = true
        viewModelScope.launch {
            try {
                if (authenticatedLearnerId() != learnerId) return@launch
                val score = repository.submitPracticeBatch(learnerId, conceptDetails.concept.id, conceptDetails.questions, answers, confidence)
                if (authenticatedLearnerId() != learnerId || _uiState.value.currentConceptDetails?.concept?.id != conceptDetails.concept.id) return@launch
                _uiState.value = _uiState.value.copy(practiceQuizSubmitted = true, quizScore = score, toastMessage = "Practice submitted ($score%)")
                refreshAdaptiveDashboard()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(toastMessage = "Practice submission could not be completed. Check the session before retrying.")
            } finally {
                practiceSubmissionInFlight = false
            }
        }
    }

    fun resetQuiz() {
        if (practiceSubmissionInFlight) return
        _uiState.value = _uiState.value.copy(
            practiceQuizAnswers = emptyMap(),
            practiceQuizSubmitted = false,
            quizScore = 0
        )
    }

    fun clearToast() {
        _uiState.value = _uiState.value.copy(toastMessage = null)
    }

    // Phase 2A Management Actions
    fun setAdminStudioTab(tab: Int) {
        _uiState.value = _uiState.value.copy(adminStudioTab = tab)
    }

    fun setCurriculumSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(curriculumSearchQuery = query)
    }

    fun setCurriculumUnit(unitName: String?) {
        _uiState.value = _uiState.value.copy(selectedUnitName = unitName)
    }

    fun setQueueFilter(status: String) {
        _uiState.value = _uiState.value.copy(queueFilterStatus = status)
    }

    fun updateQueueItemStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateQueueItemStatus(id, status)
            _uiState.value = _uiState.value.copy(toastMessage = "Queue item updated to $status")
        }
    }

    fun enqueueConceptForGeneration(conceptId: String) {
        viewModelScope.launch {
            repository.enqueueConceptForGeneration(conceptId)
            _uiState.value = _uiState.value.copy(toastMessage = "Enqueued concept into generation queue")
        }
    }

    fun deleteQueueItem(id: String) {
        viewModelScope.launch {
            repository.deleteQueueItem(id)
            _uiState.value = _uiState.value.copy(toastMessage = "Item removed from queue")
        }
    }

    fun addConceptDependency(fromConceptId: String, toConceptId: String, relationType: String, note: String) {
        viewModelScope.launch {
            val dep = com.example.data.model.ConceptDependencyEntity(
                id = java.util.UUID.randomUUID().toString(),
                fromConceptId = fromConceptId,
                toConceptId = toConceptId,
                relationType = relationType,
                note = note
            )
            repository.addConceptDependency(dep)
            _uiState.value = _uiState.value.copy(toastMessage = "Dependency relationship saved")
        }
    }

    fun addNcertFact(conceptId: String, category: String, statement: String, sourceRef: String) {
        viewModelScope.launch {
            val fact = com.example.data.model.NcertFactEntity(
                id = java.util.UUID.randomUUID().toString(),
                conceptId = conceptId,
                category = category,
                statement = statement,
                ncertSourceRef = sourceRef
            )
            repository.addNcertFact(fact)
            _uiState.value = _uiState.value.copy(toastMessage = "NCERT Fact added")
        }
    }

    // ==========================================
    // Phase 2 Quality Intelligence Actions
    // ==========================================

    fun setQualityDashboardTab(tab: Int) {
        _uiState.value = _uiState.value.copy(qualityDashboardTab = tab)
    }

    fun setSelectedAuditQueueItem(item: QualityAuditQueueItemEntity?) {
        _uiState.value = _uiState.value.copy(
            selectedAuditQueueItem = item,
            showAuditDialog = (item != null)
        )
    }

    fun setShowAuditDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAuditDialog = show)
    }

    fun submitHumanAudit(
        conceptId: String,
        reviewerName: String,
        decision: String,
        scientificScore: Double,
        sourceScore: Double,
        neetScore: Double,
        clarityScore: Double,
        pedagogyScore: Double,
        qScore: Double,
        visualScore: Double,
        priorityScore: Double,
        notes: String
    ) {
        viewModelScope.launch {
            val totalScore = QualityIntelligenceService.calculateHumanAuditScore(
                scientificScore, sourceScore, neetScore, clarityScore,
                pedagogyScore, qScore, visualScore, priorityScore
            )
            val audit = HumanAuditEntity(
                id = java.util.UUID.randomUUID().toString(),
                conceptId = conceptId,
                reviewerName = reviewerName,
                decision = decision,
                scientificCorrectnessScore = scientificScore,
                sourceAccuracyScore = sourceScore,
                neetRelevanceScore = neetScore,
                clarityScore = clarityScore,
                pedagogicalScore = pedagogyScore,
                questionCorrectnessScore = qScore,
                visualCorrectnessScore = visualScore,
                priorityScore = priorityScore,
                totalHumanScore = totalScore,
                notes = notes,
                auditedAt = System.currentTimeMillis()
            )
            repository.submitHumanAudit(audit)

            // If an audit queue item matches this concept, mark it COMPLETED
            val queueItem = _uiState.value.qualityAuditQueue.find { it.conceptId == conceptId }
            if (queueItem != null) {
                repository.updateAuditQueueItemStatus(queueItem.id, "PENDING")
            }

            _uiState.value = _uiState.value.copy(
                showAuditDialog = false,
                selectedAuditQueueItem = null,
                toastMessage = "Local review recorded; independent verification pending"
            )
        }
    }

    fun openFeedbackDialog(targetQuestionId: String? = null, targetConceptId: String? = null) {
        _uiState.value = _uiState.value.copy(
            showFeedbackDialog = true,
            feedbackTargetQuestionId = targetQuestionId,
            feedbackTargetConceptId = targetConceptId
        )
    }

    fun closeFeedbackDialog() {
        _uiState.value = _uiState.value.copy(
            showFeedbackDialog = false,
            feedbackTargetQuestionId = null,
            feedbackTargetConceptId = null
        )
    }

    fun submitStudentFeedback(
        conceptId: String,
        rating: Int,
        feedbackType: String,
        comment: String,
        highlightedText: String? = null
    ) {
        viewModelScope.launch {
            val feedback = StudentFeedbackEntity(
                id = java.util.UUID.randomUUID().toString(),
                conceptId = conceptId,
                rating = rating,
                feedbackType = feedbackType,
                comment = comment,
                highlightedText = highlightedText,
                createdAt = System.currentTimeMillis()
            )
            repository.submitStudentFeedback(feedback)
            _uiState.value = _uiState.value.copy(
                showFeedbackDialog = false,
                toastMessage = "Feedback submitted. Thank you!"
            )
        }
    }

    fun submitQuestionFeedback(
        questionId: String,
        feedbackType: String,
        comment: String
    ) {
        viewModelScope.launch {
            val feedback = QuestionFeedbackEntity(
                id = java.util.UUID.randomUUID().toString(),
                questionId = questionId,
                feedbackType = feedbackType,
                comment = comment,
                createdAt = System.currentTimeMillis()
            )
            repository.submitQuestionFeedback(feedback)
            _uiState.value = _uiState.value.copy(
                showFeedbackDialog = false,
                toastMessage = "Question feedback recorded!"
            )
        }
    }

    fun resolveQualitySignal(signalId: String) {
        viewModelScope.launch {
            repository.resolveQualitySignal(signalId)
            _uiState.value = _uiState.value.copy(toastMessage = "Quality signal marked resolved")
        }
    }

    fun updateAuditQueueStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateAuditQueueItemStatus(id, status)
            _uiState.value = _uiState.value.copy(toastMessage = "Audit item updated to $status")
        }
    }

    fun addSourceEvidence(
        conceptId: String,
        sourceType: String,
        sourceTitle: String,
        chapter: String,
        section: String,
        page: String,
        sourceRef: String,
        evidenceText: String,
        verifiedBy: String
    ) {
        viewModelScope.launch {
            val evidence = SourceEvidenceEntity(
                evidenceId = java.util.UUID.randomUUID().toString(),
                conceptId = conceptId,
                sourceType = sourceType,
                sourceTitle = sourceTitle,
                chapter = chapter,
                section = section,
                page = page,
                sourceReference = sourceRef,
                evidenceText = evidenceText,
                evidenceStatus = "VERIFIED",
                verifiedBy = verifiedBy.ifBlank { "Subject Review Committee" }
            )
            repository.addSourceEvidence(evidence)
            _uiState.value = _uiState.value.copy(toastMessage = "Source Evidence saved")
        }
    }

    fun addContentClaim(
        conceptId: String,
        claimText: String,
        claimType: String,
        priorityLevel: String,
        ncertPageRef: String
    ) {
        viewModelScope.launch {
            val isHighRisk = QualityIntelligenceService.isHighRiskClaim(claimText)
            val claim = ContentClaimEntity(
                id = java.util.UUID.randomUUID().toString(),
                conceptId = conceptId,
                claimText = claimText,
                claimType = claimType,
                priorityLevel = priorityLevel,
                isHighRisk = isHighRisk,
                verificationStatus = "SUPPORTED",
                ncertPageRef = ncertPageRef
            )
            repository.addContentClaim(claim)
            _uiState.value = _uiState.value.copy(toastMessage = "Claim added (High-Risk: $isHighRisk)")
        }
    }

    // ============================================================
    // Phase 2B Adaptive Engine Actions
    // ============================================================

    fun setAdaptiveTab(tab: Int) {
        _uiState.value = _uiState.value.copy(adaptiveTab = tab)
    }

    fun setAllocatedPlanMinutes(minutes: Int) {
        _uiState.value = _uiState.value.copy(selectedAllocatedMinutes = minutes)
        generateDailyPlan(minutes)
    }

    fun setAdaptiveTeachingMode(mode: com.example.data.model.AdaptiveTeachingMode) {
        _uiState.value = _uiState.value.copy(adaptiveTeachingMode = mode)
    }

    fun setQuestionConfidenceRating(rating: Int) {
        _uiState.value = _uiState.value.copy(questionConfidenceRating = rating.coerceIn(1, 5))
    }

    fun refreshAdaptiveDashboard() {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            val weakAreas = repository.getWeakAreaAnalyses(learnerId)
            val chapterReadiness = repository.getChapterReadinessList(learnerId)
            val (plan, activities) = repository.generateDailyPlan(
                _uiState.value.selectedAllocatedMinutes,
                learnerId
            )
            _uiState.value = _uiState.value.copy(
                weakAreaAnalyses = weakAreas,
                chapterReadinessList = chapterReadiness,
                latestLearningPlan = plan,
                plannedActivities = activities
            )
            refreshUnifiedIntelligence(learnerId)
        }
    }

    fun generateDailyPlan(minutes: Int) {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            val (plan, activities) = repository.generateDailyPlan(minutes, learnerId)
            _uiState.value = _uiState.value.copy(
                latestLearningPlan = plan,
                plannedActivities = activities,
                toastMessage = "Personalized $minutes-Minute Daily Plan Generated!"
            )
        }
    }

    fun submitAdaptiveAnswer(
        questionId: String,
        conceptId: String,
        selectedOptionId: String,
        confidenceRating: Int = _uiState.value.questionConfidenceRating
    ) {
        val conceptDetails = _uiState.value.currentConceptDetails ?: return
        val question = conceptDetails.questions.firstOrNull { it.question.id == questionId && it.question.conceptId == conceptId } ?: return
        val selectedOpt = question.options.firstOrNull { it.id == selectedOptionId } ?: return
        val isCorrect = selectedOpt.isCorrect

        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            val updatedState = try { repository.recordAdaptiveQuestionAttempt(
                studentId = learnerId,
                questionId = questionId,
                conceptId = conceptId,
                selectedOptionId = selectedOptionId,
                isCorrect = isCorrect,
                confidenceRating = confidenceRating
            ) } catch (_: IllegalArgumentException) {
                _uiState.value = _uiState.value.copy(toastMessage = "Practice content changed. Reopen the concept.")
                return@launch
            }

            // Refresh dashboards
            refreshAdaptiveDashboard()

            val feedback = if (isCorrect) {
                "Correct! Mastery updated to ${updatedState.masteryScore}% (${updatedState.state})"
            } else {
                "Incorrect. Mistake Diagnosis generated. Root-cause remediation active."
            }

            _uiState.value = _uiState.value.copy(
                toastMessage = feedback
            )
        }
    }

    fun resolveMistakeDiagnosis(diagnosisId: String) {
        viewModelScope.launch {
            repository.adaptiveMistakeDiagnosisService.resolveDiagnosis(diagnosisId)
            _uiState.value = _uiState.value.copy(toastMessage = "Mistake successfully resolved and mastered!")
            refreshAdaptiveDashboard()
        }
    }

    fun escalateMistakeDiagnosis(diagnosisId: String) {
        viewModelScope.launch {
            repository.adaptiveMistakeDiagnosisService.escalateDiagnosis(diagnosisId)
            _uiState.value = _uiState.value.copy(toastMessage = "Mistake escalated to Deep Remediation & Prerequisite Review.")
            refreshAdaptiveDashboard()
        }
    }

    fun saveAdminAdaptiveConfig(config: com.example.data.model.AdminAdaptiveConfigEntity) {
        viewModelScope.launch {
            repository.saveAdminAdaptiveConfig(config)
            _uiState.value = _uiState.value.copy(
                adminAdaptiveConfig = config,
                toastMessage = "Adaptive Engine parameters saved!"
            )
        }
    }

    // ============================================================
    // Phase 2C AI Teacher Agent Operations
    // ============================================================
    fun setTeacherTab(tab: Int) {
        _uiState.value = _uiState.value.copy(teacherTab = tab)
        if (tab == 2) {
            refreshTeacherAnalytics()
        }
    }

    fun setTeacherQuery(query: String) {
        _uiState.value = _uiState.value.copy(teacherUserQuery = query)
    }

    fun setTeacherConfidenceRating(rating: Int) {
        _uiState.value = _uiState.value.copy(teacherConfidenceRating = rating)
    }

    fun setTeacherSelectedOption(optionId: String?) {
        _uiState.value = _uiState.value.copy(teacherSelectedOptionId = optionId)
    }

    fun setTeacherSocraticInput(input: String) {
        _uiState.value = _uiState.value.copy(teacherSocraticInput = input)
    }

    fun startAiTeacherSession(
        conceptId: String? = null,
        goal: String = "Master core biological mechanisms and exam distinctions",
        mode: com.example.data.model.AdaptiveTeachingMode = com.example.data.model.AdaptiveTeachingMode.STANDARD,
        durationMinutes: Int = 15
    ) {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            val targetConceptId = conceptId
                ?: _uiState.value.selectedConceptId
                ?: _uiState.value.concepts.firstOrNull()?.id
                ?: return@launch

            _uiState.value = _uiState.value.copy(
                isTeacherThinking = true,
                teacherChatHistory = emptyList(),
                teacherAnswerResult = null,
                activeHintText = null,
                activeExampleText = null,
                teacherSelectedOptionId = null
            )

            try {
                val result = repository.startTeacherSession(
                    conceptId = targetConceptId,
                    goal = goal,
                    mode = mode,
                    durationMinutes = durationMinutes,
                    studentId = learnerId
                )

                // Load initial check question using this learner's adaptive history.
                val initialQuestion = repository.aiTeacherAgent.getNextCheckQuestion(targetConceptId, learnerId)

                // If Socratic, load initial socratic turn
                val socraticTurn = if (result.plan.teachingStrategy == com.example.data.model.TeachingStrategy.SOCRATIC) {
                    repository.aiTeacherAgent.executeSocraticStep(result.session.id, learnerId, 0)
                } else null

                val initialChat = listOf(
                    "teacher" to "Welcome to your AI Teacher session on ${result.session.conceptName}!\n\n${result.currentExplanation}"
                )

                if (authenticatedLearnerId() != learnerId) return@launch
                _uiState.value = _uiState.value.copy(
                    activeTeacherSession = result.session,
                    activeTeacherPlan = result.plan,
                    activeTeacherAction = result.primaryAction,
                    teacherSecondaryActions = result.secondaryActions,
                    activeTeacherContext = result.teacherContext,
                    activeTeacherExplanation = result.currentExplanation,
                    activeTeacherQuestion = initialQuestion,
                    teacherSocraticTurn = socraticTurn,
                    teacherSocraticStepIndex = 0,
                    teacherChatHistory = initialChat,
                    isTeacherThinking = false,
                    role = AppRole.AI_TEACHER,
                    toastMessage = "AI Teacher session started: ${result.plan.teachingStrategy.name}"
                )
            } catch (e: Exception) {
                if (authenticatedLearnerId() != learnerId) return@launch
                _uiState.value = _uiState.value.copy(
                    isTeacherThinking = false,
                    toastMessage = "Failed to start AI Teacher session: ${e.message}"
                )
            }
        }
    }

    fun submitTeacherAnswer(
        questionId: String,
        optionId: String,
        confidence: Int = 3
    ) {
        val session = _uiState.value.activeTeacherSession ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isTeacherThinking = true)
            try {
                val learnerId = authenticatedLearnerId() ?: throw SecurityException("Please sign in again.")
                if (session.studentId != learnerId) throw SecurityException("This session belongs to another learner.")
                val result = repository.submitTeacherQuestionAnswer(
                    sessionId = session.id,
                    questionId = questionId,
                    selectedOptionId = optionId,
                    confidenceRating = confidence,
                    studentId = learnerId
                )
                if (authenticatedLearnerId() != learnerId) return@launch

                val chatUpdate = _uiState.value.teacherChatHistory.toMutableList().apply {
                    add("teacher" to (result.feedback + if (result.fatigueWarning != null) "\n\nÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¯ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¸ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â ${result.fatigueWarning}" else ""))
                }

                // Next question or complete
                val nextQ = if (!result.isEscalated) {
                    repository.aiTeacherAgent.getNextCheckQuestion(session.conceptId, learnerId)
                } else null

                val updatedSession = repository.db.teachingSessionDao().getSessionById(session.id)
                if (authenticatedLearnerId() != learnerId) return@launch

                _uiState.value = _uiState.value.copy(
                    activeTeacherSession = updatedSession,
                    activeTeacherAction = result.nextAction,
                    teacherAnswerResult = result,
                    activeTeacherQuestion = nextQ,
                    teacherSelectedOptionId = null,
                    teacherChatHistory = chatUpdate,
                    isTeacherThinking = false,
                    toastMessage = if (result.isCorrect) "Understanding confirmed!" else "Remediation activated"
                )

                refreshAdaptiveDashboard()
            } catch (e: Exception) {
                if (authenticatedLearnerId() != session.studentId) return@launch
                _uiState.value = _uiState.value.copy(
                    isTeacherThinking = false,
                    toastMessage = "Evaluation error: ${e.message}"
                )
            }
        }
    }

    fun askAiTeacher(query: String) {
        val session = _uiState.value.activeTeacherSession ?: return
        if (query.isBlank()) return

        viewModelScope.launch {
            val updatedChat = _uiState.value.teacherChatHistory.toMutableList().apply {
                add("user" to query)
            }
            _uiState.value = _uiState.value.copy(
                isTeacherThinking = true,
                teacherUserQuery = "",
                teacherChatHistory = updatedChat
            )

            try {
                val learnerId = authenticatedLearnerId() ?: throw SecurityException("Please sign in again.")
                if (session.studentId != learnerId) throw SecurityException("This session belongs to another learner.")
                val (reply, isOffTopic) = repository.askTeacherQuestion(session.id, query, learnerId)
                if (authenticatedLearnerId() != learnerId) return@launch
                val finalChat = updatedChat.toMutableList().apply {
                    add("teacher" to reply)
                }
                _uiState.value = _uiState.value.copy(
                    isTeacherThinking = false,
                    teacherChatHistory = finalChat
                )
            } catch (e: Exception) {
                if (authenticatedLearnerId() != session.studentId) return@launch
                val errorChat = updatedChat.toMutableList().apply {
                    add("teacher" to "I am having trouble connecting to verified notes right now. Please try again.")
                }
                _uiState.value = _uiState.value.copy(
                    isTeacherThinking = false,
                    teacherChatHistory = errorChat
                )
            }
        }
    }

    fun requestTeacherHint(hintLevel: com.example.data.model.HintLevel) {
        val session = _uiState.value.activeTeacherSession ?: return
        val questionId = _uiState.value.activeTeacherQuestion?.question?.id ?: "dummy_q"
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            if (session.studentId != learnerId) return@launch
            val hint = repository.aiTeacherAgent.getProgressiveHint(session.conceptId, questionId, hintLevel)
            if (authenticatedLearnerId() != learnerId) return@launch
            val updatedChat = _uiState.value.teacherChatHistory.toMutableList().apply {
                add("teacher" to hint)
            }
            _uiState.value = _uiState.value.copy(
                activeHintText = hint,
                teacherChatHistory = updatedChat
            )
        }
    }

    fun requestTeacherExample(tier: com.example.data.model.ExampleTier) {
        val session = _uiState.value.activeTeacherSession ?: return
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            if (session.studentId != learnerId) return@launch
            val example = repository.aiTeacherAgent.getExampleByTier(session.conceptId, tier)
            if (authenticatedLearnerId() != learnerId) return@launch
            val updatedChat = _uiState.value.teacherChatHistory.toMutableList().apply {
                add("teacher" to example)
            }
            _uiState.value = _uiState.value.copy(
                activeExampleText = example,
                teacherChatHistory = updatedChat
            )
        }
    }

    fun submitSocraticResponse(input: String) {
        val session = _uiState.value.activeTeacherSession ?: return
        val currentTurn = _uiState.value.teacherSocraticTurn ?: return
        if (input.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isTeacherThinking = true)
            val learnerId = authenticatedLearnerId() ?: throw SecurityException("Please sign in again.")
            if (session.studentId != learnerId) throw SecurityException("This session belongs to another learner.")
            val evaluated = repository.aiTeacherAgent.executeSocraticStep(
                sessionId = session.id,
                studentId = learnerId,
                stepIndex = currentTurn.turnIndex - 1,
                studentResponse = input
            )
            if (authenticatedLearnerId() != learnerId) return@launch

            val updatedChat = _uiState.value.teacherChatHistory.toMutableList().apply {
                add("user" to input)
                add("teacher" to evaluated.feedback)
            }

            val nextStepIndex = if (evaluated.isUnderstood) currentTurn.turnIndex else currentTurn.turnIndex - 1
            val nextTurn = if (nextStepIndex < 3 && evaluated.isUnderstood) {
                val nextT = repository.aiTeacherAgent.executeSocraticStep(session.id, learnerId, nextStepIndex)
                updatedChat.add("teacher" to nextT.questionPrompt)
                nextT
            } else {
                evaluated
            }

            _uiState.value = _uiState.value.copy(
                teacherSocraticTurn = nextTurn,
                teacherSocraticStepIndex = nextStepIndex,
                teacherSocraticInput = "",
                teacherChatHistory = updatedChat,
                isTeacherThinking = false
            )
        }
    }

    fun endAiTeacherSession() {
        val session = _uiState.value.activeTeacherSession ?: return
        viewModelScope.launch {
            try {
                val learnerId = authenticatedLearnerId() ?: throw SecurityException("Please sign in again.")
                if (session.studentId != learnerId) throw SecurityException("This session belongs to another learner.")
                val outcome = repository.endTeacherSession(session.id, learnerId)
                if (authenticatedLearnerId() != learnerId) return@launch
                _uiState.value = _uiState.value.copy(
                    activeTeacherSession = null,
                    activeTeacherPlan = null,
                    activeTeacherQuestion = null,
                    activeTeacherAction = null,
                    toastMessage = "Session completed! Mastery Gain: +${outcome.masteryImprovement.toInt()}%",
                    teacherTab = 1
                )
                refreshTeacherAnalytics()
                refreshAdaptiveDashboard()
            } catch (e: Exception) {
                if (authenticatedLearnerId() != session.studentId) return@launch
                _uiState.value = _uiState.value.copy(toastMessage = "Error ending session: ${e.message}")
            }
        }
    }

    fun refreshTeacherAnalytics() {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            val summary = repository.getTeacherPerformanceSummary(learnerId)
            _uiState.value = _uiState.value.copy(teacherPerformanceSummary = summary)
        }
    }

    // ============================================================
    // Phase 3D.1 Assessment Core Actions
    // ============================================================
    fun setAssessmentTypeFilter(filter: String) {
        _uiState.value = _uiState.value.copy(selectedAssessmentTypeFilter = filter)
    }

    fun startAssessment(assessmentId: String, studentId: String? = null) {
        viewModelScope.launch {
            val learnerId = studentId ?: authenticatedLearnerId()
            if (learnerId == null) {
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    toastMessage = "Please sign in before starting an assessment."
                )
                return@launch
            }

            try {
                _uiState.value = _uiState.value.copy(isGenerating = true)
                val sessionState = repository.startAssessment(assessmentId, learnerId)
                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = sessionState,
                    assessmentReviewMode = false,
                    isGenerating = false,
                    studentTab = 6
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    toastMessage = "Failed to start assessment: ${e.message}"
                )
            }
        }
    }

    fun selectAssessmentOption(questionId: String, optionId: String) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        val updatedQuestions = currentSession.questions.map { qd ->
            if (qd.question.id == questionId) {
                val newStatus = if (qd.isMarkedForReview) QuestionNavStatus.ANSWERED_AND_MARKED else QuestionNavStatus.ANSWERED
                qd.copy(selectedOptionId = optionId, status = newStatus)
            } else qd
        }
        _uiState.value = _uiState.value.copy(
            activeAssessmentSession = currentSession.copy(questions = updatedQuestions)
        )

        val targetQ = updatedQuestions.find { it.question.id == questionId }
        viewModelScope.launch {
            repository.saveAssessmentAnswer(
                sessionId = currentSession.session.id,
                questionId = questionId,
                selectedOptionId = optionId,
                timeSpentSeconds = targetQ?.timeSpentSeconds ?: 0,
                isMarkedForReview = targetQ?.isMarkedForReview ?: false,
                confidenceLevel = targetQ?.confidenceLevel
            )
        }
    }

    fun clearAssessmentAnswer(questionId: String) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        val updatedQuestions = currentSession.questions.map { qd ->
            if (qd.question.id == questionId) {
                val newStatus = if (qd.isMarkedForReview) QuestionNavStatus.MARKED_FOR_REVIEW else QuestionNavStatus.UNANSWERED
                qd.copy(selectedOptionId = null, status = newStatus)
            } else qd
        }
        _uiState.value = _uiState.value.copy(
            activeAssessmentSession = currentSession.copy(questions = updatedQuestions)
        )

        val targetQ = updatedQuestions.find { it.question.id == questionId }
        viewModelScope.launch {
            repository.saveAssessmentAnswer(
                sessionId = currentSession.session.id,
                questionId = questionId,
                selectedOptionId = null,
                timeSpentSeconds = targetQ?.timeSpentSeconds ?: 0,
                isMarkedForReview = targetQ?.isMarkedForReview ?: false,
                confidenceLevel = targetQ?.confidenceLevel
            )
        }
    }

    fun toggleMarkForReview(questionId: String) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        val updatedQuestions = currentSession.questions.map { qd ->
            if (qd.question.id == questionId) {
                val newMarked = !qd.isMarkedForReview
                val hasAnswer = !qd.selectedOptionId.isNullOrBlank()
                val newStatus = when {
                    hasAnswer && newMarked -> QuestionNavStatus.ANSWERED_AND_MARKED
                    hasAnswer -> QuestionNavStatus.ANSWERED
                    newMarked -> QuestionNavStatus.MARKED_FOR_REVIEW
                    else -> QuestionNavStatus.UNANSWERED
                }
                qd.copy(isMarkedForReview = newMarked, status = newStatus)
            } else qd
        }
        _uiState.value = _uiState.value.copy(
            activeAssessmentSession = currentSession.copy(questions = updatedQuestions)
        )

        val targetQ = updatedQuestions.find { it.question.id == questionId }
        viewModelScope.launch {
            repository.saveAssessmentAnswer(
                sessionId = currentSession.session.id,
                questionId = questionId,
                selectedOptionId = targetQ?.selectedOptionId,
                timeSpentSeconds = targetQ?.timeSpentSeconds ?: 0,
                isMarkedForReview = targetQ?.isMarkedForReview ?: false,
                confidenceLevel = targetQ?.confidenceLevel
            )
        }
    }

    fun setAssessmentConfidence(questionId: String, confidence: Int) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        val updatedQuestions = currentSession.questions.map { qd ->
            if (qd.question.id == questionId) {
                qd.copy(confidenceLevel = confidence)
            } else qd
        }
        _uiState.value = _uiState.value.copy(
            activeAssessmentSession = currentSession.copy(questions = updatedQuestions)
        )

        val targetQ = updatedQuestions.find { it.question.id == questionId }
        viewModelScope.launch {
            repository.saveAssessmentAnswer(
                sessionId = currentSession.session.id,
                questionId = questionId,
                selectedOptionId = targetQ?.selectedOptionId,
                timeSpentSeconds = targetQ?.timeSpentSeconds ?: 0,
                isMarkedForReview = targetQ?.isMarkedForReview ?: false,
                confidenceLevel = confidence
            )
        }
    }

    fun navigateToAssessmentQuestion(index: Int) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        val clamped = index.coerceIn(0, (currentSession.questions.size - 1).coerceAtLeast(0))
        _uiState.value = _uiState.value.copy(
            activeAssessmentSession = currentSession.copy(currentQuestionIndex = clamped)
        )
    }

    fun updateAssessmentTimer(remainingSeconds: Long) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        if (currentSession.isFinished) return

        if (remainingSeconds <= 0L && !currentSession.isSubmitting) {
            submitAssessment(isAutoSubmit = true)
        } else {
            _uiState.value = _uiState.value.copy(
                activeAssessmentSession = currentSession.copy(remainingTimeSeconds = remainingSeconds)
            )
        }
    }

    fun submitAssessment(isAutoSubmit: Boolean = false) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        if (currentSession.isSubmitting || currentSession.isFinished) return
        if (_uiState.value.activeSundayParticipation?.sessionId == currentSession.session.id) {
            submitSundayExam(isAutoSubmit)
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = currentSession.copy(isSubmitting = true)
                )
                val evalResult = repository.submitAssessment(currentSession.session.id, isAutoSubmit)

                val isMixedTest = currentSession.definition.subjectId == "subj_combined" ||
                        currentSession.definition.subjectId == "subj_neet_720" ||
                        currentSession.definition.selectionMode == "MIXED" ||
                        currentSession.definition.selectionMode == "NEET_720_FULL" ||
                        run {
                            val hasBio = currentSession.questions.any { !it.question.conceptId.contains("chem", ignoreCase = true) && !it.question.conceptId.contains("phys", ignoreCase = true) }
                            val hasChem = currentSession.questions.any { it.question.conceptId.contains("chem", ignoreCase = true) }
                            val hasPhys = currentSession.questions.any { it.question.conceptId.contains("phys", ignoreCase = true) }
                            (hasBio && hasChem) || (hasBio && hasPhys) || (hasChem && hasPhys)
                        }
                val mixedBreakdown = if (isMixedTest) {
                    try {
                        repository.unifiedLearningPriorityService.generateAssessmentBreakdown(currentSession.session.id)
                    } catch (e: Exception) {
                        null
                    }
                } else null

                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = currentSession.copy(
                        session = evalResult.session,
                        result = evalResult.result,
                        reviewItems = evalResult.reviewItems,
                        isSubmitting = false,
                        isFinished = true
                    ),
                    activeMixedBreakdown = mixedBreakdown,
                    toastMessage = if (isAutoSubmit) "Time is up! Assessment auto-submitted." else "Assessment submitted successfully! Score: ${evalResult.result.score}/${evalResult.result.maximumMarks}"
                )
                refreshAdaptiveDashboard()
                refreshUnifiedIntelligence()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = currentSession.copy(isSubmitting = false),
                    toastMessage = "Error submitting assessment: ${e.message}"
                )
            }
        }
    }

    fun openAssessmentReview(sessionId: String) {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            try {
                val session = db.assessmentDao().getSessionById(sessionId) ?: return@launch
                if (session.studentId != learnerId) {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "You cannot open another learner's assessment."
                    )
                    return@launch
                }
                val sundayParticipation = db.sundayExamDao().getParticipationBySessionId(sessionId)
                if (sundayParticipation != null) {
                    val sundayExam = db.sundayExamDao().getExamById(sundayParticipation.examId)
                    if (sundayExam == null || System.currentTimeMillis() < sundayExam.resultReleaseTime) {
                        _uiState.value = _uiState.value.copy(toastMessage = "Sunday results are not available yet.")
                        return@launch
                    }
                    // The existing generic review launcher starts another attempt; do not use it here.
                    loadSundayExamResult(sundayParticipation.examId)
                    return@launch
                }
                val sessionState = repository.startAssessment(session.assessmentId, learnerId)
                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = sessionState,
                    assessmentReviewMode = true,
                    studentTab = 6
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(toastMessage = "Error opening review: ${e.message}")
            }
        }
    }

    fun toggleAssessmentReviewMode() {
        _uiState.value = _uiState.value.copy(
            assessmentReviewMode = !_uiState.value.assessmentReviewMode
        )
    }

    fun exitAssessment() {
        _uiState.value = _uiState.value.copy(
            activeAssessmentSession = null,
            assessmentReviewMode = false
        )
    }

    fun setTestLibraryTab(tab: Int) {
        _uiState.value = _uiState.value.copy(testLibraryTab = tab)
        if (tab == 0 && _uiState.value.learnerProfile.targetExam.startsWith("NEET")) refreshSundayExamState()
    }

    fun setSolutionReviewFilter(filter: String) {
        _uiState.value = _uiState.value.copy(solutionReviewFilter = filter)
    }

    fun dismissTestPreFlight() {
        _uiState.value = _uiState.value.copy(configuredTestPreFlight = null)
    }

    fun prepareChapterTestPreFlight(
        chapterId: String,
        count: Int,
        difficulty: String,
        timed: Boolean,
        source: String
    ) {
        viewModelScope.launch {
            val chapter = _uiState.value.chapters.firstOrNull { it.id == chapterId }
            val chTitle = chapter?.name ?: "Biology Chapter"
            val mode = when (source) {
                "VERIFIED_PYQ" -> AssessmentSelectionMode.PYQ
                "MIXED" -> AssessmentSelectionMode.MIXED
                else -> AssessmentSelectionMode.CURRICULUM
            }

            val available = repository.getAvailableQuestionsCount(
                requireCompleteQuestions = true,
                studentId = authenticatedLearnerId() ?: return@launch,
                selectionMode = mode,
                subjectId = "BIOLOGY",
                chapterId = chapterId,
                difficulty = difficulty,
                questionSource = source
            )

            val durationSecs = if (timed) count * 60 else 7200
            val preFlight = com.example.ui.components.ConfiguredTestPreFlight(
                title = "$chTitle Test",
                scopeDescription = "Targeted chapter assessment covering NCERT concepts and verified items.",
                questionCount = count,
                availableCount = available,
                durationSeconds = durationSecs,
                isTimed = timed,
                selectionMode = mode,
                chapterId = chapterId,
                difficulty = difficulty,
                questionSource = source
            )
            _uiState.value = _uiState.value.copy(configuredTestPreFlight = preFlight)
        }
    }

    fun prepareConceptTestPreFlight(
        conceptId: String,
        count: Int,
        difficulty: String,
        timed: Boolean
    ) {
        viewModelScope.launch {
            val concept = _uiState.value.concepts.firstOrNull { it.id == conceptId }
            val cTitle = concept?.name ?: "Concept"

            val available = repository.getAvailableQuestionsCount(
                requireCompleteQuestions = true,
                studentId = authenticatedLearnerId() ?: return@launch,
                selectionMode = AssessmentSelectionMode.CURRICULUM,
                subjectId = "BIOLOGY",
                conceptId = conceptId,
                difficulty = difficulty
            )

            val durationSecs = if (timed) count * 60 else 3600
            val preFlight = com.example.ui.components.ConfiguredTestPreFlight(
                title = "$cTitle Micro-Test",
                scopeDescription = "High-precision assessment targeting '$cTitle'.",
                questionCount = count,
                availableCount = available,
                durationSeconds = durationSecs,
                isTimed = timed,
                selectionMode = AssessmentSelectionMode.CURRICULUM,
                conceptId = conceptId,
                difficulty = difficulty
            )
            _uiState.value = _uiState.value.copy(configuredTestPreFlight = preFlight)
        }
    }

    fun preparePyqDrillPreFlight(
        chapterId: String?,
        year: String,
        difficulty: String,
        attemptStatus: String,
        count: Int
    ) {
        viewModelScope.launch {
            val chName = if (chapterId != null) _uiState.value.chapters.firstOrNull { it.id == chapterId }?.name ?: "Chapter" else "All Biology Chapters"
            val yrTitle = if (year == "ALL") "All NEET Years" else "NEET $year"

            val available = repository.getAvailableQuestionsCount(
                requireCompleteQuestions = true,
                studentId = authenticatedLearnerId() ?: return@launch,
                selectionMode = AssessmentSelectionMode.PYQ,
                subjectId = "BIOLOGY",
                chapterId = chapterId,
                difficulty = difficulty,
                examYear = year,
                attemptStatus = attemptStatus
            )

            val durationSecs = count * 60
            val preFlight = com.example.ui.components.ConfiguredTestPreFlight(
                title = "NEET PYQ Drill ($yrTitle)",
                scopeDescription = "$chName ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ Exam: $yrTitle ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ Status: $attemptStatus",
                questionCount = count,
                availableCount = available,
                durationSeconds = durationSecs,
                isTimed = true,
                selectionMode = AssessmentSelectionMode.PYQ,
                chapterId = chapterId,
                difficulty = difficulty,
                examYear = year,
                attemptStatus = attemptStatus
            )
            _uiState.value = _uiState.value.copy(configuredTestPreFlight = preFlight)
        }
    }

    fun prepareMistakeRecoveryPreFlight(count: Int) {
        viewModelScope.launch {
            val available = repository.getAvailableQuestionsCount(
                requireCompleteQuestions = true,
                studentId = authenticatedLearnerId() ?: return@launch,
                selectionMode = AssessmentSelectionMode.MISTAKE_BASED,
                subjectId = "BIOLOGY"
            )

            val preFlight = com.example.ui.components.ConfiguredTestPreFlight(
                title = "Mistake Recovery Assessment",
                scopeDescription = "Generated directly from active Mistake Book logs and weak concepts.",
                questionCount = count,
                availableCount = available,
                durationSeconds = count * 60,
                isTimed = true,
                selectionMode = AssessmentSelectionMode.MISTAKE_BASED
            )
            _uiState.value = _uiState.value.copy(configuredTestPreFlight = preFlight)
        }
    }

    fun prepareMixedTestPreFlight(
        presetName: String,
        count: Int,
        durationMins: Int,
        difficulty: String
    ) {
        viewModelScope.launch {
            val available = repository.getAvailableQuestionsCount(
                requireCompleteQuestions = true,
                studentId = authenticatedLearnerId() ?: return@launch,
                selectionMode = AssessmentSelectionMode.MIXED,
                subjectId = "BIOLOGY",
                difficulty = difficulty
            )

            val preFlight = com.example.ui.components.ConfiguredTestPreFlight(
                title = presetName,
                scopeDescription = "Comprehensive NEET Biology mock across 107 verified concepts.",
                questionCount = count,
                availableCount = available,
                durationSeconds = durationMins * 60,
                isTimed = true,
                selectionMode = AssessmentSelectionMode.MIXED,
                difficulty = difficulty
            )
            _uiState.value = _uiState.value.copy(configuredTestPreFlight = preFlight)
        }
    }

    fun launchConfiguredTest(questionCountToUse: Int) {
        val preFlight = _uiState.value.configuredTestPreFlight ?: return
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            try {
                _uiState.value = _uiState.value.copy(
                    isGenerating = true,
                    configuredTestPreFlight = null
                )

                val def = repository.createAssessment(
                    title = preFlight.title,
                    description = preFlight.scopeDescription,
                    subjectId = "BIOLOGY",
                    examType = "NEET",
                    assessmentType = when (preFlight.selectionMode) {
                        AssessmentSelectionMode.CURRICULUM -> if (preFlight.conceptId != null) AssessmentType.TOPIC_TEST.name else AssessmentType.CHAPTER_TEST.name
                        AssessmentSelectionMode.PYQ -> AssessmentType.PYQ_TEST.name
                        AssessmentSelectionMode.MISTAKE_BASED -> AssessmentType.MISTAKE_TEST.name
                        else -> AssessmentType.FULL_SYLLABUS_TEST.name
                    },
                    selectionMode = preFlight.selectionMode,
                    chapterId = preFlight.chapterId,
                    conceptId = preFlight.conceptId,
                    difficulty = preFlight.difficulty,
                    examYear = preFlight.examYear,
                    questionSource = preFlight.questionSource,
                    attemptStatus = preFlight.attemptStatus,
                    durationSeconds = preFlight.durationSeconds,
                    questionCount = questionCountToUse,
                    studentId = learnerId,
                    rotateForLearner = true
                )
                startAssessment(def.id, learnerId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    toastMessage = "Failed to launch test: ${e.message}"
                )
            }
        }
    }

    fun retakeAssessment(assessmentId: String) {
        startAssessment(assessmentId)
    }

    fun createAndLaunchCustomAssessment(
        title: String,
        description: String = "",
        chapterId: String? = null,
        selectionMode: AssessmentSelectionMode = AssessmentSelectionMode.CURRICULUM,
        questionCount: Int = 15,
        durationSeconds: Int = 1800
    ) {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            try {
                _uiState.value = _uiState.value.copy(isGenerating = true)
                val def = repository.createAssessment(
                    title = title,
                    description = description,
                    subjectId = "BIOLOGY",
                    examType = "NEET",
                    assessmentType = AssessmentType.CHAPTER_TEST.name,
                    selectionMode = selectionMode,
                    chapterId = chapterId,
                    durationSeconds = durationSeconds,
                    questionCount = questionCount,
                    studentId = learnerId,
                    rotateForLearner = true
                )
                startAssessment(def.id, learnerId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    toastMessage = "Failed to create assessment: ${e.message}"
                )
            }
        }
    }

    // ============================================================
    // Phase 3D.3 Student Progress Intelligence Methods
    // ============================================================
    fun refreshProgressSnapshot() {
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            try {
                val snapshot = repository.getStudentProgressSnapshot(learnerId)
                _uiState.value = _uiState.value.copy(progressSnapshot = snapshot)
            } catch (e: Exception) {
                // Log or gracefully keep previous snapshot
            }
        }
    }

    fun handleNextBestAction(actionType: String, targetId: String) {
        when (actionType) {
            "RECOVER" -> {
                if (targetId.isNotBlank()) {
                    selectConcept(targetId)
                }
                setStudentTab(4) // Mistake Book / Recovery
            }
            "REVISE" -> {
                if (targetId.isNotBlank()) {
                    startConceptStudy(targetId)
                } else {
                    setStudentTab(1)
                }
            }
            "PREREQUISITE", "START_LEARNING" -> {
                if (targetId.isNotBlank()) {
                    startConceptStudy(targetId)
                } else {
                    setStudentTab(1)
                }
            }
            "PRACTICE" -> {
                if (targetId.isNotBlank()) {
                    selectConcept(targetId)
                }
                setStudentTab(3) // Practice MCQs
            }
            "TEST" -> {
                setStudentTab(6) // NEET Tests Library
            }
            else -> {
                setStudentTab(1)
            }
        }
    }

    // ============================================================
    // Phase 3E Sunday Common NEET Biology Exam Methods
    // ============================================================
    fun refreshSundayExamState() {
        viewModelScope.launch {
            try {
                val learnerId = authenticatedLearnerId() ?: return@launch
                repository.sundayExamService.recoverExpiredAttempts(learnerId)
                if (authenticatedLearnerId() != learnerId) return@launch
                val exam = repository.getOrPrepareFullNeetSundayExam()
                if (authenticatedLearnerId() != learnerId) return@launch
                _uiState.value = _uiState.value.copy(activeSundayExam = exam)
                refreshSundayExamParticipation(exam.id)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(activeSundayExam = null, activeSundayParticipation = null, toastMessage = e.message ?: "Sunday paper unavailable")
            }
        }
    }

    fun refreshSundayExamParticipation(examId: String) {
        viewModelScope.launch {
            try {
                val learnerId = authenticatedLearnerId() ?: return@launch
                val part = db.sundayExamDao().getParticipation(examId, learnerId)
                if (authenticatedLearnerId() != learnerId || _uiState.value.activeSundayExam?.id != examId) return@launch
                _uiState.value = _uiState.value.copy(activeSundayParticipation = part)
                if (part != null && (part.status == com.example.data.model.StudentExamState.SUBMITTED.name ||
                            part.status == com.example.data.model.StudentExamState.AUTO_SUBMITTED.name ||
                            part.status == com.example.data.model.StudentExamState.RESULT_PENDING.name ||
                            part.status == com.example.data.model.StudentExamState.RESULT_PUBLISHED.name)) {
                    loadSundayExamResult(examId)
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun startSundayExam(examId: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isSundayExamLaunching = true)
                val learnerId = authenticatedLearnerId()
                if (learnerId == null) {
                    _uiState.value = _uiState.value.copy(
                        isSundayExamLaunching = false,
                        toastMessage = "Please log in before starting a Sunday Exam."
                    )
                    return@launch
                }
                require(_uiState.value.learnerProfile.targetExam.startsWith("NEET")) { "This paper is for NEET learners." }
                val sessionState = repository.startSundayExam(examId, learnerId)
                val participation = db.sundayExamDao().getParticipation(examId, learnerId)
                if (authenticatedLearnerId() != learnerId) return@launch

                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = sessionState,
                    activeSundayParticipation = participation,
                    sundayExamStudentResult = null,
                    assessmentReviewMode = false,
                    isSundayExamLaunching = false,
                    studentTab = 6
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSundayExamLaunching = false,
                    toastMessage = e.message ?: "Failed to start Sunday exam"
                )
            }
        }
    }

    fun submitSundayExam(isAutoSubmit: Boolean = false) {
        val currentSession = _uiState.value.activeAssessmentSession ?: return
        if (currentSession.isSubmitting || currentSession.isFinished) return

        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = currentSession.copy(isSubmitting = true)
                )
                val learnerId = authenticatedLearnerId()
                if (learnerId == null) {
                    _uiState.value = _uiState.value.copy(
                        activeAssessmentSession = currentSession.copy(isSubmitting = false),
                        toastMessage = "Please log in before submitting a Sunday Exam."
                    )
                    return@launch
                }
                val participation = repository.submitSundayExam(
                    sessionId = currentSession.session.id,
                    studentId = learnerId,
                    isAutoSubmit = isAutoSubmit
                )
                if (authenticatedLearnerId() != learnerId) return@launch
                _uiState.value = _uiState.value.copy(
                    activeSundayParticipation = participation,
                    activeAssessmentSession = null,
                    assessmentReviewMode = false,
                    activeMixedBreakdown = null,
                    toastMessage = if (isAutoSubmit) "Time is up! Sunday Exam auto-submitted." else "Sunday Exam submitted successfully!"
                )

                loadSundayExamResult(participation.examId)
                refreshProgressSnapshot()
                refreshAdaptiveDashboard()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    activeAssessmentSession = currentSession.copy(isSubmitting = false),
                    toastMessage = "Error submitting Sunday exam: ${e.message}"
                )
            }
        }
    }

    fun loadSundayExamResult(examId: String) {
        viewModelScope.launch {
            try {
                val learnerId = authenticatedLearnerId() ?: return@launch
                val result = repository.getSundayExamResult(examId, learnerId)
                if (authenticatedLearnerId() == learnerId) _uiState.value = _uiState.value.copy(sundayExamStudentResult = result)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    // ============================================================
    // Phase 4E, 4F & 5F Unified Learning Intelligence & Hub Methods
    // ============================================================
    fun refreshUnifiedIntelligence(studentId: String? = null) {
        viewModelScope.launch {
            val learnerId = studentId ?: authenticatedLearnerId()
            if (learnerId == null) {
                _uiState.value = _uiState.value.copy(isUnifiedLoading = false)
                return@launch
            }
            try {
                _uiState.value = _uiState.value.copy(isUnifiedLoading = true)
                val combined = repository.unifiedLearningPriorityService.computeCombinedReadiness(learnerId)
                val bio = repository.unifiedLearningPriorityService.computeBiologyReadiness(learnerId)
                val chem = repository.unifiedLearningPriorityService.computeChemistryReadiness(learnerId)
                val phys = repository.unifiedLearningPriorityService.computePhysicsReadiness(learnerId)
                val neet720 = repository.unifiedLearningPriorityService.computeUnifiedNeet720Readiness(learnerId)
                val allPriorities = repository.unifiedLearningPriorityService.getRankedLearningPriorities(learnerId)
                val filter = _uiState.value.unifiedSubjectFilter
                val priorities = if (filter == com.example.data.model.SubjectType.COMBINED) {
                    allPriorities.take(10)
                } else {
                    allPriorities.filter { it.subjectType == filter }.take(10)
                }
                val plan = repository.unifiedLearningPriorityService.generateDailyStudyPlan(learnerId)
                val is720 = _uiState.value.dashboardMode == com.example.data.model.DashboardMode.NEET_720
                val chapters = if (is720) {
                    repository.unifiedLearningPriorityService.computeNeet720ChapterReadinessList(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                } else {
                    repository.unifiedLearningPriorityService.computeChapterReadinessList(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                }
                val mistakes = repository.unifiedLearningPriorityService.getCrossSubjectMistakePatterns(learnerId)
                val revisionsMap = repository.unifiedLearningPriorityService.getUnifiedRevisionSchedule(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                val revisions = revisionsMap.values.flatten()
                val trends = repository.unifiedLearningPriorityService.computeLearningTrend(learnerId)
                val streak = repository.unifiedLearningPriorityService.computeStudyStreak(learnerId)
                val cmdCenter = repository.studentCommandCenterService.getCommandCenterState(learnerId)

                _uiState.value = _uiState.value.copy(
                    unifiedCombinedReadiness = combined,
                    unifiedBiologyReadiness = bio,
                    unifiedChemistryReadiness = chem,
                    unifiedPhysicsReadiness = phys,
                    unifiedNeet720Readiness = neet720,
                    unifiedPriorities = priorities,
                    unifiedDailyPlan = plan,
                    unifiedChapterReadiness = chapters,
                    crossSubjectMistakePatterns = mistakes,
                    unifiedRevisionQueue = revisions,
                    unifiedLearningTrends = trends,
                    unifiedStudyStreak = streak,
                    commandCenterState = cmdCenter,
                    isUnifiedLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isUnifiedLoading = false)
            }
        }
    }

    fun setDashboardMode(mode: com.example.data.model.DashboardMode, studentId: String? = null) {
        _uiState.value = _uiState.value.copy(dashboardMode = mode)
        viewModelScope.launch {
            val learnerId = studentId ?: authenticatedLearnerId()
            if (learnerId == null) return@launch
            try {
                val filter = _uiState.value.unifiedSubjectFilter
                val chapters = if (mode == com.example.data.model.DashboardMode.NEET_720) {
                    repository.unifiedLearningPriorityService.computeNeet720ChapterReadinessList(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                } else {
                    repository.unifiedLearningPriorityService.computeChapterReadinessList(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                }
                _uiState.value = _uiState.value.copy(unifiedChapterReadiness = chapters)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun setUnifiedSubjectFilter(filter: com.example.data.model.SubjectType) {
        _uiState.value = _uiState.value.copy(unifiedSubjectFilter = filter)
        viewModelScope.launch {
            val learnerId = authenticatedLearnerId() ?: return@launch
            try {
                val allPriorities = repository.unifiedLearningPriorityService.getRankedLearningPriorities(learnerId)
                val priorities = if (filter == com.example.data.model.SubjectType.COMBINED) {
                    allPriorities.take(10)
                } else {
                    allPriorities.filter { it.subjectType == filter }.take(10)
                }
                val is720 = _uiState.value.dashboardMode == com.example.data.model.DashboardMode.NEET_720
                val chapters = if (is720) {
                    repository.unifiedLearningPriorityService.computeNeet720ChapterReadinessList(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                } else {
                    repository.unifiedLearningPriorityService.computeChapterReadinessList(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                }
                val revisionsMap = repository.unifiedLearningPriorityService.getUnifiedRevisionSchedule(if (filter == com.example.data.model.SubjectType.COMBINED) null else filter, learnerId)
                val revisions = revisionsMap.values.flatten()
                _uiState.value = _uiState.value.copy(
                    unifiedPriorities = priorities,
                    unifiedChapterReadiness = chapters,
                    unifiedRevisionQueue = revisions
                )
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun launchMixedBiologyChemistryAssessment(
        questionCount: Int = 20,
        studentId: String? = null
    ) {
        viewModelScope.launch {
            val learnerId = studentId ?: authenticatedLearnerId()
            if (learnerId == null) {
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    toastMessage = "Please sign in before starting an assessment."
                )
                return@launch
            }

            try {
                _uiState.value = _uiState.value.copy(isGenerating = true)
                val def = repository.unifiedLearningPriorityService.createMixedAssessment(
                    title = "NEET Biology + Chemistry Diagnostic Test ($questionCount Qs)",
                    requestedQuestionCount = questionCount,
                    studentId = learnerId
                )
                startAssessment(def.id, learnerId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    toastMessage = "Failed to create mixed test: ${e.message}"
                )
            }
        }
    }

    fun loadMixedAssessmentBreakdown(sessionId: String) {
        viewModelScope.launch {
            try {
                val learnerId = authenticatedLearnerId() ?: return@launch
                val session = db.assessmentDao().getSessionById(sessionId) ?: return@launch
                if (session.studentId != learnerId) return@launch
                val breakdown = repository.unifiedLearningPriorityService.generateAssessmentBreakdown(sessionId)
                if (authenticatedLearnerId() != learnerId) return@launch
                _uiState.value = _uiState.value.copy(
                    selectedMixedBreakdownSessionId = sessionId,
                    activeMixedBreakdown = breakdown
                )
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun dismissMixedAssessmentBreakdown() {
        _uiState.value = _uiState.value.copy(
            selectedMixedBreakdownSessionId = null,
            activeMixedBreakdown = null
        )
    }

    fun handleUnifiedPriorityAction(item: com.example.data.model.LearningPriorityItem) {
        when (item.recommendedAction) {
            "RECOVER_MISTAKE", "MISTAKE" -> {
                if (item.conceptId.isNotBlank()) {
                    selectConcept(item.conceptId)
                }
                setStudentTab(4) // Mistake Book
            }
            "LEARN_PREREQUISITE", "LEARN_CONCEPT", "PREREQUISITE" -> {
                if (item.conceptId.isNotBlank()) {
                    startConceptStudy(item.conceptId)
                } else {
                    setStudentTab(1) // Study
                }
            }
            "REVISE_OVERDUE", "GENERAL_REVISION", "REVISE" -> {
                if (item.conceptId.isNotBlank()) {
                    startConceptStudy(item.conceptId)
                } else {
                    setStudentTab(1) // Study
                }
            }
            "PRACTICE_WEAK", "RECALIBRATE_CONFIDENCE", "PRACTICE" -> {
                if (item.conceptId.isNotBlank()) {
                    selectConcept(item.conceptId)
                }
                setStudentTab(3) // Practice MCQs
            }
            "CHAPTER_TEST", "TEST" -> {
                setStudentTab(6) // Tests Library
            }
            else -> {
                if (item.conceptId.isNotBlank()) {
                    startConceptStudy(item.conceptId)
                } else {
                    setStudentTab(1)
                }
            }
        }
    }

    // ============================================================
    // Phase 5L Student Command Center Methods
    // ============================================================
    fun loadCommandCenter(studentId: String? = null) {
        viewModelScope.launch {
            val learnerId = studentId ?: authenticatedLearnerId() ?: return@launch
            try {
                val state = repository.studentCommandCenterService.getCommandCenterState(learnerId)
                _uiState.value = _uiState.value.copy(commandCenterState = state)
            } catch (e: Exception) {
                // Ignore failure gracefully
            }
        }
    }

    fun dispatchCommandMission(
        missionType: com.example.data.model.CommandMissionType,
        studentId: String? = null
    ) {
        viewModelScope.launch {
            val learnerId = studentId ?: authenticatedLearnerId() ?: return@launch
            try {
                val payload = repository.studentCommandCenterService.dispatchMission(learnerId, missionType)
                _uiState.value = _uiState.value.copy(activeTacticalMission = payload)
                when (missionType) {
                    com.example.data.model.CommandMissionType.MISTAKE_RECOVERY -> setStudentTab(4)
                    com.example.data.model.CommandMissionType.RAPID_SPACED_RECALL -> setStudentTab(1)
                    com.example.data.model.CommandMissionType.HIGH_YIELD_CONCEPT -> {
                        payload.targetConceptId?.let { selectConcept(it) }
                        setStudentTab(3)
                    }
                    com.example.data.model.CommandMissionType.SUNDAY_FULL_MOCK -> {
                        if (payload.isExecutable && !payload.targetAssessmentId.isNullOrBlank()) {
                            setStudentTab(6)
                        } else {
                            _uiState.value = _uiState.value.copy(
                                toastMessage = "Sunday full mock is not available yet. Please try again later."
                            )
                        }
                    }
                    com.example.data.model.CommandMissionType.PREREQUISITE_UNBLOCKER -> {
                        payload.targetConceptId?.let { selectConcept(it) }
                        setStudentTab(1)
                    }
                    com.example.data.model.CommandMissionType.NUMERICAL_PROBLEM_SOLVING -> {
                        payload.targetConceptId?.let { selectConcept(it) }
                        setStudentTab(3)
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun resolveCommandAlert(
        alertId: String,
        studentId: String? = null
    ) {
        viewModelScope.launch {
            val learnerId = studentId ?: authenticatedLearnerId() ?: return@launch
            try {
                repository.studentCommandCenterService.resolveAlert(learnerId, alertId)
                loadCommandCenter(learnerId)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}











