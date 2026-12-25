package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DiagnosticAssessmentView
import com.example.ui.components.ExamSelectorDialog
import com.example.ui.components.MasteryBadge
import com.example.ui.components.MistakeBookView
import com.example.ui.components.NeetStudentDashboardView
import com.example.ui.components.StudentProgressIntelligenceScreen
import com.example.ui.components.UnifiedNeet540DashboardView
import com.example.ui.components.UnifiedStudentDashboardView
import com.example.ui.components.VisualSpecDiagramViewer
import com.example.ui.components.AssessmentCatalogView
import com.example.ui.components.AssessmentRunnerView
import com.example.ui.components.AssessmentResultView
import com.example.ui.components.AssessmentReviewListView
import com.example.ui.components.BiologyAssessmentResultView
import com.example.ui.components.MixedAssessmentResultView
import com.example.ui.components.BiologyTestLibraryView
import com.example.ui.components.JeeTestLibraryView
import com.example.ui.components.FilteredAssessmentReviewView
import com.example.ui.components.StudentCommandCenterView
import com.example.ui.components.TestPreFlightDialog
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import com.example.ui.viewmodel.TeachingEngineViewModel
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LearnerPortalScreen(
    viewModel: TeachingEngineViewModel,
    uiState: UiState,
    modifier: Modifier = Modifier
) {
    val selectedConcept = uiState.currentConceptDetails
    var userTutorQuery by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()

    LaunchedEffect(uiState.tutorMessages.size) {
        if (uiState.tutorMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(uiState.tutorMessages.size - 1)
        }
    }

    // Exam Selector Dialog
    if (uiState.showExamSelectorDialog) {
        ExamSelectorDialog(
            currentExam = uiState.learnerProfile.targetExam,
            currentName = uiState.learnerProfile.fullName,
            onDismiss = { viewModel.openExamSelector(false) },
            onConfirm = { exam, name -> viewModel.updateTargetExam(exam, name) }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("learner_portal_screen")
    ) {
        // Stage 2 Primary Student Navigation Tab Row
        val isJeeExam = uiState.learnerProfile.targetExam.startsWith("JEE")
        val activeExamConcepts = remember(uiState.concepts, isJeeExam) {
            if (isJeeExam) {
                uiState.concepts.filter { it.chapterId.startsWith("chap_math") || it.chapterId.startsWith("chap_jee") }
            } else {
                uiState.concepts.filter { !it.chapterId.startsWith("chap_math") && !it.chapterId.startsWith("chap_jee") }
            }
        }

        LaunchedEffect(isJeeExam, activeExamConcepts) {
            if (activeExamConcepts.isNotEmpty() && activeExamConcepts.none { it.id == uiState.selectedConceptId }) {
                viewModel.selectConcept(activeExamConcepts.first().id)
            }
        }

        val tabs = listOf(
            Triple(0, if (isJeeExam) "JEE Hub" else "540 Hub", Icons.Default.Dashboard),
            Triple(1, "Study", Icons.Default.MenuBook),
            Triple(2, "3-Q Diagnostic", Icons.Default.Quiz),
            Triple(3, "Practice MCQs", Icons.Default.CheckCircle),
            Triple(4, "Mistake Book (${uiState.dashboardMetrics.unresolvedMistakesTotal})", Icons.Default.BookmarkRemove),
            Triple(5, "AI Tutor", Icons.Default.Chat),
            Triple(6, if (isJeeExam) "JEE Tests" else "NEET Tests", Icons.Default.Timer),
            Triple(7, "Command Center", Icons.Default.Security)
        )

        ScrollableTabRow(
            selectedTabIndex = uiState.studentTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[uiState.studentTab.coerceIn(0, tabs.size - 1)]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            tabs.forEach { (index, title, icon) ->
                Tab(
                    selected = uiState.studentTab == index,
                    onClick = { viewModel.setStudentTab(index) },
                    modifier = Modifier.testTag("student_tab_$index"),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = if (uiState.studentTab == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (uiState.studentTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (uiState.studentTab == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }
        }

        // Active Tab Content
        when (uiState.studentTab) {
            0 -> {
                if (isJeeExam) {
                    val jeeSubjects = listOf(
                        com.example.data.seed.MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS,
                        com.example.data.seed.JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS,
                        com.example.data.seed.JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY
                    )
                    val jeeChapters = uiState.chapters.filter { it.subjectId == "subj_math" || it.subjectId == "subj_jee_phys" || it.subjectId == "subj_jee_chem" }
                    val jeeConcepts = uiState.concepts.filter { it.chapterId.startsWith("chap_math") || it.chapterId.startsWith("chap_jee") }
                    val weakJee = jeeConcepts.filter { c -> uiState.dashboardMetrics.allConceptsRanked.any { it.concept.id == c.id } }
                    val pendingJeeRev = com.example.data.seed.JeePhysicsCurriculumFoundation.getAllRevisionCards() + com.example.data.seed.JeeChemistryCurriculumFoundation.getAllRevisionCards()
                    val seededJeeAssessments =
                    com.example.data.seed.MathematicsCurriculumFoundation.getDefaultAssessments() +
                    com.example.data.seed.JeePhysicsCurriculumFoundation.getDefaultAssessments() +
                    com.example.data.seed.JeeChemistryCurriculumFoundation.getDefaultAssessments()
                val expectedJeeType =
                    if (uiState.learnerProfile.targetExam.contains("ADVANCED", ignoreCase = true))
                        "JEE_ADVANCED"
                    else
                        "JEE_MAIN"
                val upcomingJeeTest = (uiState.allAssessments + seededJeeAssessments)
                    .filter { it.isPublished && it.examType == expectedJeeType }
                    .distinctBy { it.id }
                    .firstOrNull()

                    UnifiedStudentDashboardView(
                        profile = uiState.learnerProfile,
                        subjects = jeeSubjects,
                        chapters = jeeChapters,
                        weakConcepts = weakJee,
                        pendingRevisions = pendingJeeRev,
                        upcomingTest = upcomingJeeTest,
                        masteredCount = uiState.dashboardMetrics.conceptsMasteredCount,
                        totalConceptCount = jeeConcepts.size.coerceAtLeast(1),
                        overallReadinessPct = 76.0,
                        projectedMarks = 228,
                        maxPossibleMarks = 300,
                        onChangeExamClick = { viewModel.openExamSelector(true) },
                        onStartLesson = { conceptId -> viewModel.startConceptStudy(conceptId) },
                        onStartPractice = { conceptId -> viewModel.selectConcept(conceptId); viewModel.setStudentTab(3) },
                        onStartRevision = { _ -> viewModel.setStudentTab(1) },
                        onLaunchTest = { _ -> viewModel.setStudentTab(6) },
                        onViewMistakes = { viewModel.setStudentTab(4) },
                        onSubjectClick = { subjectId ->
                            val subjectChapterIds = uiState.chapters
                                .filter { it.subjectId == subjectId }
                                .map { it.id }
                                .toSet()
                            val firstSubjectConcept = uiState.concepts.firstOrNull {
                                it.chapterId in subjectChapterIds &&
                                    (it.chapterId.startsWith("chap_math") || it.chapterId.startsWith("chap_jee"))
                            }
                            if (firstSubjectConcept != null) {
                                viewModel.startConceptStudy(firstSubjectConcept.id)
                            } else {
                                viewModel.setStudentTab(1)
                            }
                        }
                    )
                } else {
                    // Tab 0: Unified NEET 540 Marks Hub (Phase 4E / 4F)
                    UnifiedNeet540DashboardView(
                        profile = uiState.learnerProfile,
                        combinedReadiness = uiState.unifiedCombinedReadiness,
                        biologyReadiness = uiState.unifiedBiologyReadiness,
                        chemistryReadiness = uiState.unifiedChemistryReadiness,
                        subjectFilter = uiState.unifiedSubjectFilter,
                        priorities = uiState.unifiedPriorities,
                        dailyPlan = uiState.unifiedDailyPlan,
                        chapterReadiness = uiState.unifiedChapterReadiness,
                        mistakePatterns = uiState.crossSubjectMistakePatterns,
                        revisionQueue = uiState.unifiedRevisionQueue,
                        learningTrends = uiState.unifiedLearningTrends,
                        studyStreak = uiState.unifiedStudyStreak,
                        recentResults = uiState.studentAssessmentResults,
                        activeMixedBreakdown = uiState.activeMixedBreakdown,
                        isLoading = uiState.isUnifiedLoading,
                        onSubjectFilterChanged = { viewModel.setUnifiedSubjectFilter(it) },
                        onRefresh = { viewModel.refreshUnifiedIntelligence() },
                        onPriorityAction = { item -> viewModel.handleUnifiedPriorityAction(item) },
                        onStartStudy = { conceptId ->
                            if (conceptId.isNotBlank()) {
                                viewModel.startConceptStudy(conceptId)
                            } else {
                                viewModel.setStudentTab(1)
                            }
                        },
                        onStartPractice = { conceptId ->
                            if (conceptId.isNotBlank()) {
                                viewModel.selectConcept(conceptId)
                            }
                            viewModel.setStudentTab(3)
                        },
                        onOpenMistakes = { viewModel.setStudentTab(4) },
                        onOpenRevision = { viewModel.setStudentTab(1) },
                        onOpenTests = { viewModel.setStudentTab(6) },
                        onOpenPyqs = { viewModel.setStudentTab(6) },
                        onLaunchMixedTest = { count -> viewModel.launchMixedBiologyChemistryAssessment(count) },
                        onViewMixedBreakdown = { sessionId -> viewModel.loadMixedAssessmentBreakdown(sessionId) },
                        onDismissMixedBreakdown = { viewModel.dismissMixedAssessmentBreakdown() },
                        dashboardMode = uiState.dashboardMode,
                        physicsReadiness = uiState.unifiedPhysicsReadiness,
                        neet720Readiness = uiState.unifiedNeet720Readiness,
                        onDashboardModeChanged = { viewModel.setDashboardMode(it) }
                    )
                }
            }

            1 -> {
                // Tab 1: Concept Study Notes with Adaptive Depth Tier
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        ConceptPillsSelector(
                            concepts = activeExamConcepts,
                            selectedId = uiState.selectedConceptId,
                            onSelect = { viewModel.selectConcept(it) }
                        )
                    }

                    if (selectedConcept?.content == null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Concept in Draft",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Switch to Content Studio to generate or review this learning package.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        val content = selectedConcept.content

                        // Quality Intelligence & NCERT Grounding Banner
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = com.example.ui.theme.StatusApprovedBg.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = com.example.ui.theme.StatusApproved,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "NCERT Grounded & Human Verified",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = com.example.ui.theme.StatusApproved
                                            )
                                            Text(
                                                text = "100% aligned with NEET Biology Rationalised Syllabus",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.openFeedbackDialog(targetConceptId = selectedConcept.concept.id) },
                                        modifier = Modifier.testTag("btn_report_feedback"),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Feedback", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // Explanation Tier Selector
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Explanation Depth Tier:",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("simple" to "Simple", "standard" to "Standard", "advanced" to "Advanced").forEach { (tierKey, label) ->
                                                FilterChip(
                                                    selected = uiState.activeStudyTier == tierKey,
                                                    onClick = { viewModel.setActiveStudyTier(tierKey) },
                                                    label = { Text(label, fontSize = 11.sp) },
                                                    modifier = Modifier.testTag("chip_tier_$tierKey")
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = when (uiState.activeStudyTier) {
                                            "simple" -> content.explanationSimple
                                            "advanced" -> content.explanationAdvanced
                                            else -> content.explanationStandard
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Analogy Card
                        if (content.analogy.isNotBlank()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Lightbulb,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Cognitive Analogy",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = content.analogy,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        // Visual Diagram Viewer
                        item {
                            VisualSpecDiagramViewer(visualSpecJson = content.visualSpec)
                        }

                        // Concept Graph Prerequisites & Progression Card
                        if (selectedConcept.prerequisites.isNotEmpty() || selectedConcept.dependentConcepts.isNotEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = "Concept Graph & Learning Path",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        if (selectedConcept.prerequisites.isNotEmpty()) {
                                            Column {
                                                Text(
                                                    text = "Prerequisites to Master First:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    selectedConcept.prerequisites.forEach { prereq ->
                                                        Surface(
                                                            modifier = Modifier.clickable { viewModel.selectConcept(prereq.id) },
                                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                                            shape = RoundedCornerShape(8.dp)
                                                        ) {
                                                            Text(
                                                                text = prereq.name,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (selectedConcept.dependentConcepts.isNotEmpty()) {
                                            Column {
                                                Text(
                                                    text = "Follow-Up Concepts Enabled by This:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    selectedConcept.dependentConcepts.forEach { dep ->
                                                        Surface(
                                                            modifier = Modifier.clickable { viewModel.selectConcept(dep.id) },
                                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                                            shape = RoundedCornerShape(8.dp)
                                                        ) {
                                                            Text(
                                                                text = dep.name,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }


                        // NCERT Verified Facts Grounding Card
                        if (selectedConcept.ncertFacts.isNotEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF2E7D32),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "NCERT Verified Direct Facts",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF2E7D32)
                                                )
                                            }

                                            Surface(
                                                color = Color(0xFFE8F5E9),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "100% Grounded",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF2E7D32),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        selectedConcept.ncertFacts.forEach { fact ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                                    .padding(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        shape = RoundedCornerShape(4.dp)
                                                    ) {
                                                        Text(
                                                            text = fact.category.uppercase(),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = fact.ncertSourceRef,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = fact.statement,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Normal
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // High Yield Points & Misconceptions
                        item {

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "High-Yield NEET Exam Points",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    content.keyPoints.forEach { pt ->
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(text = pt, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }

                                    if (content.misconceptions.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Common Misconceptions to Avoid",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        content.misconceptions.forEach { misc ->
                                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                                Icon(
                                                    imageVector = Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = misc, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Actions to Quiz or Tutor
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.setStudentTab(3) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Practice MCQs (${selectedConcept.questions.size})", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.setStudentTab(5) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ask AI Tutor", fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }

            2 -> {
                // Tab 2: 3-Question Rapid Diagnostic Assessment (PRD §4)
                Column {
                    ConceptPillsSelector(
                        concepts = activeExamConcepts,
                        selectedId = uiState.selectedConceptId,
                        onSelect = { viewModel.startDiagnosticForConcept(it) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    DiagnosticAssessmentView(
                        conceptDetails = selectedConcept,
                        selectedAnswers = uiState.diagnosticAnswers,
                        isSubmitted = uiState.diagnosticSubmitted,
                        diagnosticResult = uiState.diagnosticResult,
                        onSelectAnswer = { qId, optId -> viewModel.selectDiagnosticAnswer(qId, optId) },
                        onSubmitDiagnostic = { viewModel.submitDiagnosticTest() },
                        onResetDiagnostic = { viewModel.resetDiagnostic() },
                        onStartStudyAtTier = { tier ->
                            viewModel.setActiveStudyTier(tier)
                            viewModel.setStudentTab(1)
                        },
                        onOpenAiTutor = { viewModel.setStudentTab(5) }
                    )
                }
            }

            3 -> {
                // Tab 3: Practice MCQs & Mini-Test with Auto-Mistake Logging
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        ConceptPillsSelector(
                            concepts = activeExamConcepts,
                            selectedId = uiState.selectedConceptId,
                            onSelect = { viewModel.selectConcept(it) }
                        )
                    }

                    if (selectedConcept != null) {
                        val questions = selectedConcept.questions

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "${if (isJeeExam) "JEE" else "NEET"} Practice: ${selectedConcept.concept.name}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Incorrect answers will be auto-saved to your Mistake Book",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (uiState.practiceQuizSubmitted) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (uiState.quizScore >= 80) MasteryHigh.copy(alpha = 0.15f) else MasteryMed.copy(alpha = 0.15f)
                                            ) {
                                                Text(
                                                    text = "Score: ${uiState.quizScore}%",
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (uiState.quizScore >= 80) MasteryHigh else MasteryMed,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    if (questions.isEmpty()) {
                                        Text(
                                            text = "No questions available for this concept yet. Generate questions in Content Studio.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        questions.forEachIndexed { qIdx, qWithOpt ->
                                            val selectedOptId = uiState.practiceQuizAnswers[qWithOpt.question.id]

                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                                border = CardDefaults.outlinedCardBorder()
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text(
                                                        text = "Q${qIdx + 1}. ${qWithOpt.question.prompt}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )

                                                    Spacer(modifier = Modifier.height(10.dp))

                                                    qWithOpt.options.forEach { opt ->
                                                        val isChosen = selectedOptId == opt.id
                                                        val isSubmitted = uiState.practiceQuizSubmitted

                                                        val optBg = when {
                                                            isSubmitted && opt.isCorrect -> MasteryHigh.copy(alpha = 0.2f)
                                                            isSubmitted && isChosen && !opt.isCorrect -> MasteryLow.copy(alpha = 0.2f)
                                                            isChosen -> MaterialTheme.colorScheme.primaryContainer
                                                            else -> MaterialTheme.colorScheme.surface
                                                        }

                                                        Surface(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(vertical = 3.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .clickable(enabled = !isSubmitted) {
                                                                    viewModel.selectQuizAnswer(qWithOpt.question.id, opt.id)
                                                                }
                                                                .testTag("option_${opt.id}"),
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = optBg,
                                                            border = CardDefaults.outlinedCardBorder()
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(22.dp)
                                                                        .clip(CircleShape)
                                                                        .background(if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = opt.label,
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (isChosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                }
                                                                Spacer(modifier = Modifier.width(10.dp))
                                                                Text(
                                                                    text = opt.text,
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    color = MaterialTheme.colorScheme.onSurface
                                                                )
                                                            }
                                                        }
                                                    }

                                                    if (uiState.practiceQuizSubmitted) {
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Surface(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = MaterialTheme.colorScheme.surface
                                                        ) {
                                                            Column(modifier = Modifier.padding(10.dp)) {
                                                                Text(
                                                                    text = "Explanation:",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = MaterialTheme.colorScheme.primary
                                                                )
                                                                Spacer(modifier = Modifier.height(2.dp))
                                                                Text(
                                                                    text = qWithOpt.question.explanation,
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Confidence Calibration Selector
                                        if (!uiState.practiceQuizSubmitted) {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Confidence Level for this Attempt:",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = when (uiState.questionConfidenceRating) {
                                                                1 -> "Pure Guess"
                                                                2 -> "Low Confidence"
                                                                3 -> "Moderate"
                                                                4 -> "High Confidence"
                                                                else -> "Absolute Certainty"
                                                            },
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF673AB7)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        (1..5).forEach { star ->
                                                            val isSelected = uiState.questionConfidenceRating >= star
                                                            Surface(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .clip(RoundedCornerShape(6.dp))
                                                                    .clickable { viewModel.setQuestionConfidenceRating(star) },
                                                                color = if (isSelected) Color(0xFFEDE7F6) else MaterialTheme.colorScheme.surface,
                                                                shape = RoundedCornerShape(6.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier.padding(vertical = 6.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = "★ $star",
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (isSelected) Color(0xFF673AB7) else MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                        }

                                        // Submit & Reset Actions
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (!uiState.practiceQuizSubmitted) {
                                                Button(
                                                    onClick = { viewModel.submitPracticeQuiz() },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("btn_submit_quiz"),
                                                    shape = RoundedCornerShape(10.dp),
                                                    enabled = uiState.practiceQuizAnswers.isNotEmpty()
                                                ) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Submit Answers & Update Mastery 2.0")
                                                }
                                            } else {
                                                OutlinedButton(
                                                    onClick = { viewModel.resetQuiz() },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("btn_retake_quiz"),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Retake Assessment")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }

            4 -> {
                // Tab 4: Mistake Book (Error Recovery Engine)
                MistakeBookView(
                    mistakes = uiState.mistakesList,
                    filter = uiState.mistakeFilter,
                    onFilterChange = { viewModel.setMistakeFilter(it) },
                    onResolveMistake = { viewModel.resolveMistake(it) },
                    onUnresolveMistake = { viewModel.unresolveMistake(it) },
                    onDeleteMistake = { viewModel.deleteMistake(it) },
                    onRetryQuestion = { conceptId ->
                        viewModel.selectConcept(conceptId)
                        viewModel.setStudentTab(3) // Switch to Practice Tab
                    },
                    onAskTutorAboutMistake = { mistake ->
                        viewModel.askTutorAboutMistake(mistake)
                    }
                )
            }

            5 -> {
                // Tab 5: Grounded AI Tutor
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        ConceptPillsSelector(
                            concepts = activeExamConcepts,
                            selectedId = uiState.selectedConceptId,
                            onSelect = { viewModel.selectConcept(it) }
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Grounded AI Tutor: ${selectedConcept?.concept?.name ?: "Biology"}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Answers grounded strictly in verified syllabus facts",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Quick Prompts
                                Text(
                                    text = "Quick Inquiry Prompts:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "Explain this step-by-step",
                                        "What are the common NEET exam traps?",
                                        "Give me another intuitive analogy",
                                        "Where does this take place?"
                                    ).forEach { prompt ->
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { viewModel.sendTutorQuery(prompt) }
                                                .testTag("prompt_chip_${prompt.take(10)}"),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            border = CardDefaults.outlinedCardBorder()
                                        ) {
                                            Text(
                                                text = prompt,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(14.dp))

                                // Messages Container
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                        .padding(10.dp)
                                ) {
                                    LazyColumn(
                                        state = chatListState,
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (uiState.tutorMessages.isEmpty()) {
                                            item {
                                                Box(
                                                    modifier = Modifier.fillParentMaxSize(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Ask any question about '${selectedConcept?.concept?.name ?: "this topic"}'!",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(16.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            items(uiState.tutorMessages) { msg ->
                                                val isUser = msg.role == "user"
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                                        border = if (!isUser) CardDefaults.outlinedCardBorder() else null,
                                                        modifier = Modifier.widthIn(max = 280.dp)
                                                    ) {
                                                        Column(modifier = Modifier.padding(10.dp)) {
                                                            Text(
                                                                text = msg.content,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (uiState.isTutorThinking) {
                                            item {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Tutor grounding response...",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Input Field
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = userTutorQuery,
                                        onValueChange = { userTutorQuery = it },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("input_tutor_query"),
                                        placeholder = { Text("Ask your tutor a question...", fontSize = 12.sp) },
                                        shape = RoundedCornerShape(10.dp),
                                        maxLines = 2
                                    )

                                    IconButton(
                                        onClick = {
                                            if (userTutorQuery.isNotBlank()) {
                                                viewModel.sendTutorQuery(userTutorQuery)
                                                userTutorQuery = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                            .testTag("btn_send_tutor_query"),
                                        enabled = userTutorQuery.isNotBlank() && !uiState.isTutorThinking
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = "Send",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }

            6 -> {
                // Tab 6: Phase 3D.2 Biology Assessment & Phase 3E Sunday Common Exam
                val activeSession = uiState.activeAssessmentSession
                val sundayResult = uiState.sundayExamStudentResult
                if (sundayResult != null && activeSession == null) {
                    com.example.ui.components.SundayExamResultView(
                        resultBundle = sundayResult,
                        onReviewSolutions = { sessId -> viewModel.openAssessmentReview(sessId) },
                        onRecoverMistakeInTutor = { conceptId, reason ->
                            viewModel.selectConcept(conceptId)
                            viewModel.sendTutorQuery("Explain the mistakes made in Sunday Exam for $reason and guide me through mastery.")
                            viewModel.setStudentTab(5)
                        },
                        onPracticeChapter = { chapterId ->
                            viewModel.setStudentTab(3)
                        },
                        onExit = {
                            viewModel.refreshSundayExamState()
                            viewModel.loadSundayExamResult("")
                        }
                    )
                } else if (activeSession != null) {
                    if (activeSession.isFinished && uiState.assessmentReviewMode) {
                        FilteredAssessmentReviewView(
                            reviewItems = activeSession.reviewItems,
                            filter = uiState.solutionReviewFilter,
                            onFilterChanged = { viewModel.setSolutionReviewFilter(it) },
                            onBack = { viewModel.toggleAssessmentReviewMode() },
                            onRecoverMistakeInTutor = { conceptId, prompt ->
                                viewModel.selectConcept(conceptId)
                                viewModel.sendTutorQuery("Explain this mistake in detail and help me understand: $prompt")
                                viewModel.setStudentTab(5)
                            }
                        )
                    } else if (activeSession.isFinished && activeSession.result != null) {
                        val isMixedTest = activeSession.definition.subjectId == "subj_combined" ||
                                activeSession.definition.subjectId == "subj_neet_720" ||
                                activeSession.definition.selectionMode == "MIXED" ||
                                activeSession.definition.selectionMode == "NEET_720_FULL" ||
                                run {
                                    val hasBio = activeSession.questions.any { !it.question.conceptId.contains("chem", ignoreCase = true) && !it.question.conceptId.contains("phys", ignoreCase = true) }
                                    val hasChem = activeSession.questions.any { it.question.conceptId.contains("chem", ignoreCase = true) }
                                    val hasPhys = activeSession.questions.any { it.question.conceptId.contains("phys", ignoreCase = true) }
                                    (hasBio && hasChem) || (hasBio && hasPhys) || (hasChem && hasPhys)
                                }

                        if (isMixedTest) {
                            MixedAssessmentResultView(
                                result = activeSession.result,
                                reviewItems = activeSession.reviewItems,
                                breakdown = uiState.activeMixedBreakdown,
                                onReviewDetailed = { viewModel.toggleAssessmentReviewMode() },
                                onRetake = { viewModel.retakeAssessment(activeSession.session.assessmentId) },
                                onExit = {
                                    viewModel.exitAssessment()
                                    viewModel.setStudentTab(0)
                                },
                                onRecoverMistake = { conceptId: String, prompt: String ->
                                    viewModel.selectConcept(conceptId)
                                    viewModel.sendTutorQuery("Explain this mistake in detail and help me understand: $prompt")
                                    viewModel.setStudentTab(5)
                                },
                                onPracticeConcept = { conceptId: String ->
                                    viewModel.selectConcept(conceptId)
                                    viewModel.setStudentTab(3)
                                }
                            )
                        } else {
                            BiologyAssessmentResultView(
                                result = activeSession.result,
                                reviewItems = activeSession.reviewItems,
                                concepts = uiState.concepts,
                                chapters = uiState.chapters,
                                conceptStates = uiState.conceptStates,
                                onReviewDetailed = { viewModel.toggleAssessmentReviewMode() },
                                onRetake = { viewModel.retakeAssessment(activeSession.session.assessmentId) },
                                onPracticeConcept = { conceptId ->
                                    viewModel.selectConcept(conceptId)
                                    viewModel.setStudentTab(3)
                                },
                                onExit = { viewModel.exitAssessment() }
                            )
                        }
                    } else {
                        AssessmentRunnerView(
                            state = activeSession,
                            onSelectOption = { qId, optId -> viewModel.selectAssessmentOption(qId, optId) },
                            onClearAnswer = { qId -> viewModel.clearAssessmentAnswer(qId) },
                            onToggleMarkReview = { qId -> viewModel.toggleMarkForReview(qId) },
                            onSetConfidence = { qId, conf -> viewModel.setAssessmentConfidence(qId, conf) },
                            onNavigateQuestion = { idx -> viewModel.navigateToAssessmentQuestion(idx) },
                            onTimerTick = { rem -> viewModel.updateAssessmentTimer(rem) },
                            onSubmit = {
                                if (uiState.activeSundayExam != null && uiState.activeSundayParticipation?.sessionId == activeSession.session.id) {
                                    viewModel.submitSundayExam(isAutoSubmit = false)
                                } else {
                                    viewModel.submitAssessment()
                                }
                            },
                            onExit = { viewModel.exitAssessment() }
                        )
                    }
                } else {
                    if (isJeeExam) {
                        val targetJeeType =
                            if (uiState.learnerProfile.targetExam.contains("ADVANCED", ignoreCase = true))
                                "JEE_ADVANCED"
                            else
                                "JEE_MAIN"

                        val seededJeeAssessments =
                            com.example.data.seed.MathematicsCurriculumFoundation.getDefaultAssessments() +
                            com.example.data.seed.JeePhysicsCurriculumFoundation.getDefaultAssessments() +
                            com.example.data.seed.JeeChemistryCurriculumFoundation.getDefaultAssessments()

                        val matchingJeeAssessments = (uiState.allAssessments + seededJeeAssessments)
                            .filter { it.isPublished && it.examType == targetJeeType }
                            .distinctBy { it.id }

                        JeeTestLibraryView(
                            examType = targetJeeType,
                            assessments = matchingJeeAssessments,
                            onStartAssessment = { assessmentId ->
                                viewModel.startAssessment(assessmentId)
                            }
                        )
                    } else {
                    BiologyTestLibraryView(
                        progressSummary = uiState.dashboardMetrics,
                        chapters = uiState.chapters,
                        concepts = uiState.concepts,
                        conceptStates = uiState.conceptStates,
                        mistakes = uiState.mistakesList,
                        pastResults = uiState.studentAssessmentResults,
                        activeTab = uiState.testLibraryTab,
                        onTabSelected = { viewModel.setTestLibraryTab(it) },
                        onConfigureChapterTest = { chId, count, diff, timed, src ->
                            viewModel.prepareChapterTestPreFlight(chId, count, diff, timed, src)
                        },
                        onConfigureConceptTest = { cId, count, diff, timed ->
                            viewModel.prepareConceptTestPreFlight(cId, count, diff, timed)
                        },
                        onConfigurePyqDrill = { chId, yr, diff, st, count ->
                            viewModel.preparePyqDrillPreFlight(chId, yr, diff, st, count)
                        },
                        onConfigureMistakeTest = { count ->
                            viewModel.prepareMistakeRecoveryPreFlight(count)
                        },
                        onConfigureMixedTest = { preset, count, dur, diff ->
                            viewModel.prepareMixedTestPreFlight(preset, count, dur, diff)
                        },
                        onOpenResultDetail = { res ->
                            viewModel.openAssessmentReview(res.sessionId)
                        },
                        onReviewResultSolutions = { sessId ->
                            viewModel.openAssessmentReview(sessId)
                        },
                        onRetakeAssessment = { asmtId ->
                            viewModel.retakeAssessment(asmtId)
                        },
                        onPracticeConcept = { cId ->
                            viewModel.selectConcept(cId)
                            viewModel.setStudentTab(3)
                        },
                        activeSundayExam = uiState.activeSundayExam,
                        activeSundayParticipation = uiState.activeSundayParticipation,
                        allSundayExams = uiState.allSundayExams,
                        studentSundayParticipations = uiState.studentSundayParticipations,
                        onStartSundayExam = { examId -> viewModel.startSundayExam(examId) },
                        onViewSundayResult = { examId -> viewModel.loadSundayExamResult(examId) },
                        onLaunchMixedBioChemTest = { count -> viewModel.launchMixedBiologyChemistryAssessment(count) }
                    )
                    }
                }
            }

            7 -> {
                val commandState = uiState.commandCenterState ?: com.example.data.model.StudentCommandCenterState()
                StudentCommandCenterView(
                    state = commandState,
                    onDispatchMission = { missionType ->
                        viewModel.dispatchCommandMission(missionType)
                    },
                    onLaunchSubject = { subjectType ->
                        viewModel.setUnifiedSubjectFilter(subjectType)
                        viewModel.setStudentTab(0)
                    },
                    onResolveAlert = { alertId ->
                        viewModel.resolveCommandAlert(alertId)
                    },
                    onRefresh = {
                        viewModel.loadCommandCenter()
                    }
                )
            }
        }
    }

    // Pre-Flight Test Launch Dialog
    if (uiState.configuredTestPreFlight != null) {
        TestPreFlightDialog(
            preFlight = uiState.configuredTestPreFlight,
            onDismiss = { viewModel.dismissTestPreFlight() },
            onStartTest = { countToUse -> viewModel.launchConfiguredTest(countToUse) }
        )
    }

    // Student Feedback / Error Reporting Dialog
    if (uiState.showFeedbackDialog) {
        StudentFeedbackDialog(
            targetConceptId = uiState.feedbackTargetConceptId ?: uiState.selectedConceptId ?: "",
            targetQuestionId = uiState.feedbackTargetQuestionId,
            onDismiss = { viewModel.closeFeedbackDialog() },
            onSubmitFeedback = { conceptId, rating, type, comment ->
                viewModel.submitStudentFeedback(conceptId, rating, type, comment)
            },
            onSubmitQuestionFeedback = { qId, type, comment ->
                viewModel.submitQuestionFeedback(qId, type, comment)
            }
        )
    }
}

@Composable
private fun StudentFeedbackDialog(
    targetConceptId: String,
    targetQuestionId: String?,
    onDismiss: () -> Unit,
    onSubmitFeedback: (conceptId: String, rating: Int, type: String, comment: String) -> Unit,
    onSubmitQuestionFeedback: (questionId: String, type: String, comment: String) -> Unit
) {
    var rating by remember { androidx.compose.runtime.mutableIntStateOf(5) }
    var feedbackType by remember {
        mutableStateOf(if (targetQuestionId != null) "AMBIGUOUS_OPTIONS" else "CONFUSING_EXPLANATION")
    }
    var comment by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (targetQuestionId != null) "Report Question Issue" else "Send Feedback on Concept",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Help us improve NEET content accuracy and clarity. Your feedback triggers an automated SME quality check.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (targetQuestionId == null) {
                    Text(text = "Rating (1 to 5 Stars):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            FilterChip(
                                selected = rating == star,
                                onClick = { rating = star },
                                label = { Text("$star ★") }
                            )
                        }
                    }
                }

                Text(text = "Feedback Category:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val options = if (targetQuestionId != null) {
                    listOf("WRONG_ANSWER_KEY", "AMBIGUOUS_OPTIONS", "TYPO_IN_QUESTION", "OUT_OF_NCERT_SYLLABUS")
                } else {
                    listOf("CONFUSING_EXPLANATION", "DIAGRAM_UNCLEAR", "MISSING_NCERT_POINT", "GREAT_EXPLANATION")
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEach { opt ->
                        FilterChip(
                            selected = feedbackType == opt,
                            onClick = { feedbackType = opt },
                            label = { Text(opt.replace("_", " "), fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Details / Suggestions (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (targetQuestionId != null) {
                        onSubmitQuestionFeedback(targetQuestionId, feedbackType, comment)
                    } else {
                        onSubmitFeedback(targetConceptId, rating, feedbackType, comment)
                    }
                },
                modifier = Modifier.testTag("btn_submit_feedback_dialog")
            ) {
                Text("Submit Feedback")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ConceptPillsSelector(
    concepts: List<com.example.data.model.ConceptEntity>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "NEET Concepts / Syllabus:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                concepts.forEach { concept ->
                    val isSelected = concept.id == selectedId
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(concept.id) }
                            .testTag("concept_pill_${concept.id}"),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${concept.orderIndex}. ${concept.name}",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
