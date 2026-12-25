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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.ConceptEntity
import com.example.ui.components.ContentQueueSection
import com.example.ui.components.CurriculumExplorerSection
import com.example.ui.components.StatusBadge
import com.example.ui.components.VisualSpecDiagramViewer
import com.example.ui.viewmodel.TeachingEngineViewModel
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContentStudioScreen(
    viewModel: TeachingEngineViewModel,
    uiState: UiState,
    modifier: Modifier = Modifier
) {
    val selectedConcept = uiState.currentConceptDetails
    var reviewTab by remember { mutableIntStateOf(0) }
    var useHighThinking by remember { mutableStateOf(true) }
    var showCreateConceptDialog by remember { mutableStateOf(false) }

    // Editable states for current content
    var editSimple by remember { mutableStateOf("") }
    var editStandard by remember { mutableStateOf("") }
    var editAdvanced by remember { mutableStateOf("") }
    var editAnalogy by remember { mutableStateOf("") }
    var editSourceNotes by remember { mutableStateOf("") }
    var editExamplesText by remember { mutableStateOf("") }
    var editKeyPointsText by remember { mutableStateOf("") }
    var editMisconceptionsText by remember { mutableStateOf("") }
    var editMistakesText by remember { mutableStateOf("") }

    // Update local states when content loads/changes
    LaunchedEffect(selectedConcept?.content) {
        val c = selectedConcept?.content
        if (c != null) {
            editSimple = c.explanationSimple
            editStandard = c.explanationStandard
            editAdvanced = c.explanationAdvanced
            editAnalogy = c.analogy
            editSourceNotes = c.sourceNotes
            editExamplesText = c.examples.joinToString("\n")
            editKeyPointsText = c.keyPoints.joinToString("\n")
            editMisconceptionsText = c.misconceptions.joinToString("\n")
            editMistakesText = c.commonMistakes.joinToString("\n")
        } else {
            editSimple = ""
            editStandard = ""
            editAdvanced = ""
            editAnalogy = ""
            editSourceNotes = ""
            editExamplesText = ""
            editKeyPointsText = ""
            editMisconceptionsText = ""
            editMistakesText = ""
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("content_studio_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Admin Module Switcher Tabs
            val adminTabs = listOf("Content Studio", "Curriculum Explorer (32 Chapters)", "Generation Queue (${uiState.contentQueue.size})")
            SecondaryTabRow(
                selectedTabIndex = uiState.adminStudioTab,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).testTag("admin_studio_tab_row")
            ) {
                adminTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.adminStudioTab == index,
                        onClick = { viewModel.setAdminStudioTab(index) },
                        modifier = Modifier.testTag("tab_admin_studio_$index"),
                        text = { Text(title, fontSize = 12.sp, fontWeight = if (uiState.adminStudioTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        if (uiState.adminStudioTab == 1) {
            item {
                CurriculumExplorerSection(viewModel = viewModel, uiState = uiState)
            }
        } else if (uiState.adminStudioTab == 2) {
            item {
                ContentQueueSection(viewModel = viewModel, uiState = uiState)
            }
        } else {
            item {
                // Studio Header & Concept Picker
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
                                    text = "Content Management Studio",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Generate, Review, Inline-Edit, Verify and Publish concept packages",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = { showCreateConceptDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("btn_add_concept")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Concept", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Select Concept from Syllabus:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Horizontal concept pills with status badges
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.concepts.forEach { concept ->
                                val isSelected = concept.id == uiState.selectedConceptId
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { viewModel.selectConcept(concept.id) }
                                        .testTag("concept_chip_${concept.id}"),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = if (isSelected) CardDefaults.outlinedCardBorder() else null,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${concept.orderIndex}. ${concept.name}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }


        // Active Concept Details Card
        if (selectedConcept != null) {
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
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = selectedConcept.concept.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${selectedConcept.courseName} • ${selectedConcept.subjectName} • ${selectedConcept.chapterName} • Difficulty: ${selectedConcept.concept.difficulty}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            StatusBadge(
                                status = selectedConcept.content?.status ?: "draft"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(14.dp))

                        // Step 1: Authoritative Context & Google Search Grounding
                        Text(
                            text = "1. Authoritative Source Context & Grounding:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = editSourceNotes,
                            onValueChange = { editSourceNotes = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_source_notes"),
                            placeholder = { Text("Paste authoritative textbook notes or syllabus guidelines here...") },
                            maxLines = 3,
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.searchGroundingNotes() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_search_grounding"),
                                shape = RoundedCornerShape(10.dp),
                                enabled = !uiState.isSearchingNotes && !uiState.isGenerating
                            ) {
                                if (uiState.isSearchingNotes) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Grounding...", fontSize = 12.sp)
                                } else {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ground with Search Data", fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Step 2: AI Generation Trigger
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (useHighThinking) "Gemini 3.1 Pro (High Thinking Mode)" else "Gemini 3.5 Flash",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = if (useHighThinking) "Deep cognitive reasoning for complex concept packages" else "Fast generation mode",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "High Thinking",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = useHighThinking,
                                    onCheckedChange = { useHighThinking = it },
                                    modifier = Modifier.testTag("switch_high_thinking")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.generateConceptPackage(
                                    useHighThinking = useHighThinking,
                                    sourceNotes = editSourceNotes
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_generate_package"),
                            shape = RoundedCornerShape(10.dp),
                            enabled = !uiState.isGenerating
                        ) {
                            if (uiState.isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Synthesizing Learning Package with Gemini...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Complete Learning Package")
                            }
                        }

                        if (uiState.statusMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Review & Inline Edit Section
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
                                text = "2. Review & Inline-Edit Package",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (selectedConcept.content != null) {
                                Text(
                                    text = "v${selectedConcept.content.version} • ${selectedConcept.content.aiProvider}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Secondary Tabs for Content Breakdown
                        val reviewTabs = listOf("Explanations", "Analogy & Examples", "Key Rules", "Visual Diagram", "Questions (${selectedConcept.questions.size})")
                        SecondaryTabRow(
                            selectedTabIndex = reviewTab,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ) {
                            reviewTabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = reviewTab == index,
                                    onClick = { reviewTab = index },
                                    modifier = Modifier.testTag("tab_review_$index"),
                                    text = { Text(title, fontSize = 11.sp, fontWeight = if (reviewTab == index) FontWeight.Bold else FontWeight.Normal) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tab 0: Explanations
                        if (reviewTab == 0) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Simple Explanation (Beginner/Intuitive):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editSimple,
                                    onValueChange = { editSimple = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_simple"),
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Text("Standard Explanation (Exam-Standard & Scientific Mechanisms):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editStandard,
                                    onValueChange = { editStandard = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_standard"),
                                    minLines = 3,
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Text("Advanced Explanation (Thermodynamic/Clinical Insight):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editAdvanced,
                                    onValueChange = { editAdvanced = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_advanced"),
                                    minLines = 2,
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        // Tab 1: Analogy & Examples
                        if (reviewTab == 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Everyday Cognitive Analogy:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editAnalogy,
                                    onValueChange = { editAnalogy = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_analogy"),
                                    minLines = 2,
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Text("Real-World & Clinical Examples (one per line):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editExamplesText,
                                    onValueChange = { editExamplesText = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_examples"),
                                    minLines = 3,
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        // Tab 2: Key Rules & Misconceptions
                        if (reviewTab == 2) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Key Exam Takeaways (one per line):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editKeyPointsText,
                                    onValueChange = { editKeyPointsText = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_keypoints"),
                                    minLines = 3,
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Text("Misconceptions & Realities (one per line):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editMisconceptionsText,
                                    onValueChange = { editMisconceptionsText = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_misconceptions"),
                                    minLines = 2,
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Text("Common Student Mistakes (one per line):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = editMistakesText,
                                    onValueChange = { editMistakesText = it },
                                    modifier = Modifier.fillMaxWidth().testTag("input_edit_mistakes"),
                                    minLines = 2,
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        // Tab 3: Visual Diagram Specification
                        if (reviewTab == 3) {
                            VisualSpecDiagramViewer(visualSpecJson = selectedConcept.content?.visualSpec)
                        }

                        // Tab 4: Questions Review
                        if (reviewTab == 4) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (selectedConcept.questions.isEmpty()) {
                                    Text("No questions generated yet. Click 'Generate Complete Learning Package' above.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    selectedConcept.questions.forEachIndexed { qIndex, qWithOpt ->
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            border = CardDefaults.outlinedCardBorder()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Q${qIndex + 1} (${qWithOpt.question.difficulty})",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    StatusBadge(status = qWithOpt.question.status)
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = qWithOpt.question.prompt,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))
                                                qWithOpt.options.forEach { opt ->
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(vertical = 2.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(20.dp)
                                                                .clip(CircleShape)
                                                                .background(if (opt.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = opt.label,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (opt.isCorrect) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = opt.text,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (opt.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                            fontWeight = if (opt.isCorrect) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "Rationale: ${qWithOpt.question.explanation}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(
                                                        onClick = { viewModel.updateQuestionStatus(qWithOpt.question.id, "verified") },
                                                        shape = RoundedCornerShape(8.dp),
                                                        modifier = Modifier.testTag("btn_verify_q_${qWithOpt.question.id}")
                                                    ) {
                                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Verify", fontSize = 11.sp)
                                                    }

                                                    OutlinedButton(
                                                        onClick = { viewModel.updateQuestionStatus(qWithOpt.question.id, "rejected") },
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                        modifier = Modifier.testTag("btn_reject_q_${qWithOpt.question.id}")
                                                    ) {
                                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Reject", fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(16.dp))

                        // Studio Action Toolbar: Save, Approve, Publish
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.saveContentEdits(
                                        explanationSimple = editSimple,
                                        explanationStandard = editStandard,
                                        explanationAdvanced = editAdvanced,
                                        analogy = editAnalogy,
                                        examples = editExamplesText.lines().filter { it.isNotBlank() },
                                        keyPoints = editKeyPointsText.lines().filter { it.isNotBlank() },
                                        commonMistakes = editMistakesText.lines().filter { it.isNotBlank() },
                                        misconceptions = editMisconceptionsText.lines().filter { it.isNotBlank() },
                                        sourceNotes = editSourceNotes
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_save_edits"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save Edits", fontSize = 12.sp)
                            }

                            Button(
                                onClick = { viewModel.approveContent("Lead Academic Editor") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_approve_content"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve", fontSize = 12.sp)
                            }

                            Button(
                                onClick = { viewModel.publishContent() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_publish_content"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Publish", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }


    // Create Concept Dialog
    if (showCreateConceptDialog) {
        var newName by remember { mutableStateOf("") }
        var newDifficulty by remember { mutableStateOf("Medium") }
        val chapterId = uiState.chapters.firstOrNull()?.id ?: "chap_plant_phys"

        AlertDialog(
            onDismissRequest = { showCreateConceptDialog = false },
            title = { Text("Add New Concept to Curriculum") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enter the name of the new concept:", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = { Text("e.g. Calvin Cycle & Sugar Synthesis") },
                        modifier = Modifier.fillMaxWidth().testTag("input_new_concept_name")
                    )

                    Text("Select Difficulty:", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Easy", "Medium", "Hard").forEach { diff ->
                            FilterChip(
                                selected = newDifficulty == diff,
                                onClick = { newDifficulty = diff },
                                label = { Text(diff) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            viewModel.createNewConcept(chapterId, newName, newDifficulty)
                            showCreateConceptDialog = false
                        }
                    },
                    modifier = Modifier.testTag("btn_confirm_add_concept")
                ) {
                    Text("Add & Open")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateConceptDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
