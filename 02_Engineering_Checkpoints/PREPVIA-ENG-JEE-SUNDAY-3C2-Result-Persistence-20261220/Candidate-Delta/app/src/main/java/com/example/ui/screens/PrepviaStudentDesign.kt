package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptEntity
import com.example.data.repository.JeeSundayAdmission
import com.example.ui.components.AccountHeaderMenu
import com.example.ui.viewmodel.AppRole
import com.example.ui.viewmodel.TeachingEngineViewModel
import com.example.ui.viewmodel.UiState
import kotlin.math.roundToInt

internal object StudentPage {
    const val HOME = 0
    const val LESSON = 1
    const val DIAGNOSTIC = 2
    const val QUESTIONS = 3
    const val MISTAKES = 4
    const val TUTOR = 5
    const val TESTS = 6
    const val COMMAND = 7
    const val LEARN = 8
    const val PRACTICE = 9
    const val PROGRESS = 10
    const val SEARCH = 11
    const val PROFILE = 12
    const val CHAPTER = 13
    const val READINESS = 14
    const val REVISION = 15

    val primary = listOf(HOME, LEARN, PRACTICE, PROGRESS)

    fun title(page: Int): String = when (page) {
        LESSON -> "Lesson"
        DIAGNOSTIC -> "Diagnostic"
        QUESTIONS -> "Chapter practice"
        MISTAKES -> "Mistake Book"
        TUTOR -> "AI Teacher"
        TESTS -> "Test library"
        COMMAND -> "Command Center"
        SEARCH -> "Search"
        PROFILE -> "Profile"
        CHAPTER -> "Chapter"
        READINESS -> "Detailed readiness"
        REVISION -> "Spaced revision"
        else -> "PREPVIA"
    }
}

private val Ink = Color(0xFF0F1B3D)
private val Gold = Color(0xFFF5A524)
private val Paper = Color(0xFFF7F6F2)
private val Border = Color(0xFFE6E3DA)
private val Muted = Color(0xFF515A6D)
private val SoftGold = Color(0xFFFFECD0)
private val White = Color.White
private val CardShape = RoundedCornerShape(16.dp)
private val ControlShape = RoundedCornerShape(12.dp)

@Composable
internal fun PrepviaStudentTheme(content: @Composable () -> Unit) {
    val typography = MaterialTheme.typography
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink, onPrimary = White, primaryContainer = SoftGold, onPrimaryContainer = Ink,
            secondary = Gold, onSecondary = Ink, secondaryContainer = SoftGold, onSecondaryContainer = Ink,
            tertiary = Color(0xFF126347), onTertiary = White,
            background = Paper, onBackground = Ink, surface = White, onSurface = Ink,
            surfaceVariant = Paper, onSurfaceVariant = Muted, outline = Muted, outlineVariant = Border
        ),
        typography = typography,
        shapes = Shapes(small = ControlShape, medium = CardShape, large = CardShape),
        content = content
    )
}

@Composable
internal fun StudentPortalLayout(
    page: Int,
    inAssessment: Boolean,
    modifier: Modifier,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onProfile: () -> Unit,
    accountName: String,
    onSignOut: () -> Unit,
    onNavigate: (Int) -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier.fillMaxSize().background(Paper)) {
        if (!inAssessment) StudentHeader(page, onBack, onSearch, onProfile, accountName, onSignOut)
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        if (page in StudentPage.primary) StudentBottomBar(page, onNavigate)
    }
}

@Composable
private fun StudentHeader(
    page: Int,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onProfile: () -> Unit,
    accountName: String,
    onSignOut: () -> Unit
) {
    val root = page in StudentPage.primary
    Surface(color = White) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (root) {
                Box(
                    Modifier.padding(start = 8.dp, end = 10.dp).size(34.dp).clip(ControlShape).background(Ink),
                    contentAlignment = Alignment.Center
                ) {
                    Text("P", color = Gold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                }
            } else {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
            }
            Text(
                StudentPage.title(page), Modifier.weight(1f), color = Ink,
                fontSize = 18.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold
            )
            if (root) {
                IconButton(onClick = onSearch) { Icon(Icons.Filled.Search, contentDescription = "Search", tint = Ink) }
                AccountHeaderMenu(name = accountName, onProfile = onProfile, onSignOut = onSignOut)
            }
        }
    }
}

@Composable
private fun StudentBottomBar(page: Int, onNavigate: (Int) -> Unit) {
    val tabs = listOf("Home", "Learn", "Practice", "Progress")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.MenuBook, Icons.Filled.EditNote, Icons.Filled.Insights)
    NavigationBar(containerColor = White, tonalElevation = 0.dp, windowInsets = WindowInsets(0, 0, 0, 0)) {
        StudentPage.primary.forEachIndexed { index, destination ->
            NavigationBarItem(
                modifier = Modifier.testTag("student_tab_$destination"),
                selected = page == destination, onClick = { onNavigate(destination) },
                icon = { Icon(icons[index], contentDescription = null) },
                label = { Text(tabs[index], fontFamily = FontFamily.Serif) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = SoftGold, selectedIconColor = Ink, selectedTextColor = Ink,
                    unselectedIconColor = Muted, unselectedTextColor = Muted
                )
            )
        }
    }
}

private data class StudySubject(val id: String, val title: String, val color: Color, val tint: Color)
private val Biology = StudySubject("subj_bio", "Biology", Color(0xFF1A8A5F), Color(0xFFE7F5ED))
private val Physics = StudySubject("subj_phys", "Physics", Color(0xFF2F6FED), Color(0xFFEAF0FF))
private val Chemistry = StudySubject("subj_chem", "Chemistry", Color(0xFF7A4FD6), Color(0xFFF1EAFF))
private val Mathematics = StudySubject("subj_math", "Mathematics", Color(0xFF2F8A9E), Color(0xFFE7F5F7))
private val NeetSubjects = listOf(Biology, Physics, Chemistry)
private val JeeSubjects = listOf(Mathematics, Physics.copy(id = "subj_jee_phys"), Chemistry.copy(id = "subj_jee_chem"))

@Composable
internal fun StudentDesignPage(
    page: Int,
    uiState: UiState,
    viewModel: TeachingEngineViewModel,
    examConcepts: List<ConceptEntity>,
    onNavigate: (Int) -> Unit
) {
    val exam = StudentExam.forProfile(uiState.learnerProfile.targetExam)
    val isJee = exam == StudentExam.JEE
    val subjects = if (isJee) JeeSubjects else NeetSubjects
    val chapters = remember(exam, uiState.chapters) { exam.chapters(uiState.chapters) }
    val chapterById = remember(chapters) { chapters.associateBy { it.id } }
    val topicsByChapter = remember(examConcepts) { examConcepts.groupBy { it.chapterId } }
    val chaptersBySubject = remember(chapters) { chapters.groupBy { it.subjectId } }
    val conceptById = remember(examConcepts) { examConcepts.associateBy { it.id } }
    var subjectId by rememberSaveable(isJee, uiState.learnerProfile.id) { mutableStateOf(subjects.first().id) }
    var chapterId by rememberSaveable(isJee, uiState.learnerProfile.id) { mutableStateOf<String?>(null) }
    var query by rememberSaveable(isJee, uiState.learnerProfile.id) { mutableStateOf("") }
    val subject = subjects.firstOrNull { it.id == subjectId } ?: subjects.first()
    val subjectChapters = chaptersBySubject[subject.id].orEmpty()
    val openTopic: (ConceptEntity) -> Unit = { viewModel.startConceptStudy(it.id) }
    val testLibrary: (Int) -> Unit = { category ->
        viewModel.setTestLibraryTab(category)
        onNavigate(StudentPage.TESTS)
    }

    key(page) {
        StudentList {
            when (page) {
                StudentPage.HOME -> {
                    item { Label(exam.label + " STUDY PLAN"); Heading("Ready to study?") }
                    item {
                        val saved = viewModel.savedLessonId(uiState.learnerProfile.id, uiState.learnerProfile.targetExam)
                    val candidate = saved?.let(conceptById::get)
                    val current = key(uiState.learnerProfile.id, uiState.learnerProfile.targetExam, candidate?.id) {
                        if (candidate == null) null else {
                            val eligibility = remember(candidate.id) { viewModel.observeResumeEligibility(candidate.id) }
                            val eligible by eligibility.collectAsState(initial = false)
                            candidate.takeIf { eligible }
                        }
                    }
                    val topic = current
                        Column(
                            Modifier.fillMaxWidth().clip(CardShape)
                                .background(Brush.linearGradient(listOf(Ink, Color(0xFF253A6D)))).padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(if (current != null) "CONTINUE LEARNING" else "START LEARNING", color = Gold, fontWeight = FontWeight.Bold)
                            Heading(topic?.let { chapterById[it.chapterId]?.name ?: it.name } ?: "Your syllabus", White)
                            topic?.let { Text(it.name, color = Color(0xFFE2E8F8)) }
                            Button(
                                onClick = { if (topic == null) onNavigate(StudentPage.LEARN) else openTopic(topic) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = ControlShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
                            ) { Text(if (current != null) "Resume lesson" else if (topic != null) "Start lesson" else "Browse syllabus", fontWeight = FontWeight.Bold) }
                        }
                    }
                    item { Section("Your subjects") }
                    items(subjects, key = { it.id }) { item ->
                        StudyRow(item.title.take(1), item.title, chapterCount(chaptersBySubject[item.id].orEmpty()), item.tint) {
                            subjectId = item.id
                            chapterId = null
                            onNavigate(StudentPage.LEARN)
                        }
                    }
                    item { StudyRow("R", "Spaced revision", "See topics due for review") { onNavigate(StudentPage.REVISION) } }
                    when (JeeSundayAdmission.route(uiState.learnerProfile.targetExam)) {
                        JeeSundayAdmission.Route.NEET_LEGACY ->
                            item { StudyRow("W", "Weekly Challenge", "Open the Sunday exam schedule") { testLibrary(0) } }
                        JeeSundayAdmission.Route.JEE_MAIN, JeeSundayAdmission.Route.JEE_ADVANCED ->
                            item { StudyRow("W", "Weekly Challenge", "View Sunday test status") { testLibrary(0) } }
                        else -> Unit
                    }
                }
                StudentPage.LEARN -> {
                    item { Heading("Explore your syllabus") }
                    items(subjects, key = { it.id }) { item ->
                        StudyRow(item.title.take(1), item.title, chapterCount(chaptersBySubject[item.id].orEmpty()), item.tint, item.id == subjectId) {
                            subjectId = item.id
                            chapterId = null
                        }
                    }
                    item { Section(subject.title + " chapters") }
                    if (subjectChapters.isEmpty()) item { Text("No lessons are available for this subject yet.", color = Muted) }
                    items(subjectChapters, key = { it.id }) { chapter ->
                        StudyRow(subject.title.take(1), chapter.name, chapter.levelLabel, subject.tint) {
                            chapterId = chapter.id
                            onNavigate(StudentPage.CHAPTER)
                        }
                    }
                }
                StudentPage.CHAPTER -> {
                    val chapter = chapterId?.let(chapterById::get)
                    item { Heading(chapter?.name ?: "Chapter topics") }
                    val topics = chapterId?.let(topicsByChapter::get).orEmpty().sortedBy { it.orderIndex }
                    if (topics.isEmpty()) item { Text("No topics are available for this chapter yet.", color = Muted) }
                    items(topics, key = { it.id }) { topic ->
                        StudyRow(subject.title.take(1), topic.name, "Read lesson and practise", subject.tint) { openTopic(topic) }
                    }
                }
                StudentPage.PRACTICE -> {
                    val current = uiState.selectedConceptId?.let(conceptById::get)?.takeIf { chapterById[it.chapterId]?.subjectId == subject.id }
                    val topic = current ?: subjectChapters.firstNotNullOfOrNull { topicsByChapter[it.id]?.minByOrNull { topic -> topic.orderIndex } }
                    item { Heading("Choose how to practise") }
                    item { Section("Subject") }
                    item {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            subjects.forEach { item ->
                                FilterChip(item.id == subjectId, onClick = { subjectId = item.id }, label = { Text(item.title) })
                            }
                        }
                    }
                    item {
                        StudyRow("Q", "Chapter practice", topic?.let { chapterById[it.chapterId]?.name } ?: "Browse available lessons", subject.tint) {
                            if (topic == null) onNavigate(StudentPage.LEARN)
                            else {
                                if (uiState.selectedConceptId != topic.id) viewModel.selectConcept(topic.id)
                                onNavigate(StudentPage.QUESTIONS)
                            }
                        }
                    }
                    item { StudyRow("M", "Mock test", "Open the test library") { testLibrary(if (isJee) 0 else 5) } }
                    item { StudyRow("P", "Previous year questions", if (isJee) "Find papers in the JEE test library" else "Configure a PYQ drill", Physics.tint) { testLibrary(if (isJee) 0 else 3) } }
                    if (isJee) {
                        val weakTopic = uiState.dashboardMetrics.allConceptsRanked
                            .filter { metric ->
                                metric.questionsCount > 0 &&
                                    chapterById[metric.concept.chapterId]?.subjectId == subject.id &&
                                    metric.mastery?.totalAttempts?.let { it > 0 } == true
                            }
                            .minByOrNull { it.mastery?.masteryScore ?: 0 }?.concept
                        item {
                            StudyRow("A", "Adaptive practice", weakTopic?.name ?: "Practise a topic in " + subject.title, Chemistry.tint) {
                                val nextTopic = weakTopic ?: topic
                                if (nextTopic == null) onNavigate(StudentPage.LEARN)
                                else {
                                    if (uiState.selectedConceptId != nextTopic.id) viewModel.selectConcept(nextTopic.id)
                                    onNavigate(StudentPage.QUESTIONS)
                                }
                            }
                        }
                    } else {
                        item { StudyRow("A", "Adaptive practice", "Open your personalised learning plan", Chemistry.tint) { viewModel.setRole(AppRole.ADAPTIVE_ENGINE) } }
                    }
                    item { StudyRow("D", "Quick diagnostic", topic?.name ?: "Choose a topic", subject.tint) {
                        if (topic == null) onNavigate(StudentPage.LEARN) else viewModel.startDiagnosticForConcept(topic.id)
                    } }
                    item { StudyRow("R", "Mistake Book", "Review saved mistakes", Color(0xFFFCEBEC)) { onNavigate(StudentPage.MISTAKES) } }
                }
                StudentPage.PROGRESS -> {
                    val mastery = uiState.dashboardMetrics.allConceptsRanked.mapNotNull { metric -> metric.mastery?.let { metric.concept.id to it } }.toMap()
                    item { Heading("Your progress") }
                    items(subjects, key = { it.id }) { item ->
                        val subjectTopics = chaptersBySubject[item.id].orEmpty().flatMap { topicsByChapter[it.id].orEmpty() }
                        val scores = subjectTopics.mapNotNull { mastery[it.id]?.takeIf { record -> record.totalAttempts > 0 }?.masteryScore }
                        val score = scores.takeIf { it.isNotEmpty() }?.average()?.roundToInt()?.coerceIn(0, 100)
                        Card(colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Border), shape = CardShape) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Section(item.title)
                                if (score != null) {
                                    LinearProgressIndicator(
                                        progress = { score / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp),
                                        color = item.color, trackColor = Border
                                    )
                                    Text("$score% average mastery · ${scores.size} of ${subjectTopics.size} topics practised", color = Muted)
                                } else Text("No practice recorded yet", color = Muted)
                            }
                        }
                    }
                    item { StudyRow("M", "Mistake Book", "${uiState.dashboardMetrics.unresolvedMistakesTotal} unresolved", Color(0xFFFCEBEC)) { onNavigate(StudentPage.MISTAKES) } }
                    item { StudyRow("R", "Spaced revision", "See topics due for review") { onNavigate(StudentPage.REVISION) } }
                    if (!isJee) {
                        item { StudyRow("D", "Detailed readiness", "View the full exam dashboard") { onNavigate(StudentPage.READINESS) } }
                        item { StudyRow("C", "Command Center", "Review study priorities") { onNavigate(StudentPage.COMMAND) } }
                    }
                }
                StudentPage.SEARCH -> {
                    item { Heading("Find your next topic") }
                    item {
                        OutlinedTextField(
                            query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                            label = { Text("Search topics or chapters") }, shape = ControlShape
                        )
                    }
                    val term = query.trim()
                    val matches = examConcepts.filter { topic ->
                        topic.name.contains(term, ignoreCase = true) ||
                            chapterById[topic.chapterId]?.name?.contains(term, ignoreCase = true) == true
                    }
                    item { Section(if (term.isEmpty()) "Browse topics" else "Search results") }
                    if (matches.isEmpty()) item { Text("No matching topics.", color = Muted) }
                    items(matches, key = { it.id }) { topic ->
                        val topicSubject = subjects.firstOrNull { it.id == chapterById[topic.chapterId]?.subjectId }
                        StudyRow(topicSubject?.title?.take(1) ?: "T", topic.name, chapterById[topic.chapterId]?.name.orEmpty(), topicSubject?.tint ?: SoftGold) { openTopic(topic) }
                    }
                }
                StudentPage.PROFILE -> {
                    item { Heading("Your study profile") }
                    item { Section(uiState.learnerProfile.fullName); Label(exam.label + " PREPARATION") }
                    item { StudyRow("A", "Account settings", "Manage your PREPVIA session") { viewModel.openAuthDialog(true) } }
                    item { StudyRow("T", "AI Teacher", "Open your teaching session", Chemistry.tint) { viewModel.setRole(AppRole.AI_TEACHER) } }
                    if (BuildConfig.DEBUG) {
                        item { StudyRow("C", "Content Studio", "Development tools") { viewModel.setRole(AppRole.ADMIN_CMS) } }
                        item { StudyRow("Q", "Quality Intelligence", "Development tools") { viewModel.setRole(AppRole.QUALITY_INTELLIGENCE) } }
                        item { StudyRow("U", "Usage & Cost", "Development tools") { viewModel.setRole(AppRole.AI_ANALYTICS) } }
                    }
                }
                StudentPage.REVISION -> {
                    item { Heading("Spaced revision") }
                    val due = uiState.dashboardMetrics.revisionsDueList.filter { it.concept.id in conceptById }
                    if (due.isEmpty()) item { Text("No topics are due for revision.", color = Muted) }
                    items(due, key = { it.concept.id }) { review ->
                        StudyRow("R", review.concept.name, review.chapterName) { openTopic(review.concept) }
                    }
                }
            }
        }
    }
}

private fun chapterCount(chapters: List<ChapterEntity>): String = when (chapters.size) {
    0 -> "No chapters yet"
    1 -> "1 chapter"
    else -> "${chapters.size} chapters"
}

@Composable
private fun StudentList(content: LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 600.dp).fillMaxWidth().fillMaxHeight(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
private fun Heading(text: String, color: Color = Ink) {
    Text(text, color = color, fontSize = 30.sp, lineHeight = 35.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Label(text: String) {
    Text(text, color = Muted, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
}

@Composable
private fun Section(text: String) {
    Text(text, color = Ink, fontSize = 18.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
}

@Composable
private fun StudyRow(mark: String, title: String, detail: String, tint: Color = SoftGold, selected: Boolean = false, onClick: () -> Unit) {
    Card(
        onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = CardShape,
        border = BorderStroke(1.dp, if (selected) Gold else Border),
        colors = CardDefaults.cardColors(containerColor = White, contentColor = Ink)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(ControlShape).background(tint), contentAlignment = Alignment.Center) {
                Text(mark, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, fontSize = 16.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                if (detail.isNotBlank()) Text(detail, color = Muted)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Muted)
        }
    }
}
