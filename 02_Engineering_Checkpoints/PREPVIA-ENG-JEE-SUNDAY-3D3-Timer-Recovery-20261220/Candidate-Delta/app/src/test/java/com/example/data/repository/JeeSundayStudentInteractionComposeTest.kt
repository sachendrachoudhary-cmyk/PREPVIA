package com.example.data.repository

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.components.JeeSundayStudentInteractionPreview
import com.example.ui.screens.PrepviaStudentTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class JeeSundayStudentInteractionComposeTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var state: androidx.compose.runtime.MutableState<JeeSundayStudentInteraction.State>
    private fun show(initial: JeeSundayStudentInteraction.State) {
        state = mutableStateOf(initial)
        compose.setContent { PrepviaStudentTheme {
            JeeSundayStudentInteractionPreview(state.value, { event ->
                state.value = JeeSundayStudentInteraction.reduce(state.value, event)
            })
        } }
    }
    private fun click(tag: String) {
        compose.onNodeWithTag("jee_interaction_list").performScrollToNode(hasTestTag(tag))
        compose.onNodeWithTag(tag).assertIsDisplayed().performClick()
        compose.waitForIdle()
    }
    private fun go(index: Int) {
        compose.runOnIdle { state.value = JeeSundayStudentInteraction.reduce(state.value,
            JeeSundayStudentInteraction.navigate(state.value,index)) }
        compose.waitForIdle()
    }
    @Test fun mainNavigationRetainsSelection() {
        show(JeeSundayStudentInteraction.begin(JeeSundayStudentPresentationChecks.mainPreview()))
        click("jee_interaction_option_B")
        click("jee_interaction_next")
        compose.runOnIdle { assertEquals(1, state.value.currentIndex) }
        click("jee_interaction_previous")
        compose.runOnIdle {
            assertEquals(0,state.value.currentIndex)
            assertEquals(listOf(state.value.current().options[1].id),state.value.currentDraft().selectedIds)
        }
    }
    @Test fun singleChoiceReplacement() {
        show(JeeSundayStudentInteraction.begin(JeeSundayStudentPresentationChecks.mainPreview()))
        click("jee_interaction_option_A")
        click("jee_interaction_option_C")
        compose.runOnIdle { assertEquals(listOf(state.value.current().options[2].id),state.value.currentDraft().selectedIds) }
    }
    @Test fun advancedMultipleSelectionAndReview() {
        show(JeeSundayStudentInteraction.begin(JeeSundayStudentPresentationChecks.advancedPreview(2)))
        go(1)
        click("jee_interaction_option_D")
        click("jee_interaction_option_A")
        click("jee_interaction_review")
        compose.runOnIdle {
            assertEquals(2,state.value.paper.paperNumber)
            assertEquals(2,state.value.currentDraft().selectedIds.size)
            assertEquals(JeeSundayStudentInteraction.Status.MARKED_ANSWERED,state.value.statusAt(1))
        }
    }
    @Test fun numericInvalidDraftIsNotAnswered() {
        show(JeeSundayStudentInteraction.begin(JeeSundayStudentPresentationChecks.mainPreview()))
        go(20)
        compose.onNodeWithTag("jee_interaction_list").performScrollToNode(hasTestTag("jee_interaction_numeric"))
        compose.onNodeWithTag("jee_interaction_numeric").performTextInput("12.5")
        compose.waitForIdle()
        compose.onNodeWithTag("jee_interaction_invalid").assertExists()
        compose.runOnIdle {
            assertEquals(1,state.value.summary().invalid)
            assertEquals(0,state.value.summary().answered)
        }
        compose.onNodeWithTag("jee_interaction_numeric").performTextReplacement("12")
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(1,state.value.summary().answered) }
    }
    @Test fun paletteAndClearRetainReview() {
        show(JeeSundayStudentInteraction.begin(JeeSundayStudentPresentationChecks.advancedPreview(1)))
        click("jee_interaction_palette_2")
        click("jee_interaction_option_A")
        click("jee_interaction_review")
        click("jee_interaction_clear")
        compose.runOnIdle {
            assertEquals(1,state.value.currentIndex)
            assertEquals(JeeSundayStudentInteraction.Status.MARKED_UNANSWERED,state.value.statusAt(1))
        }
    }
    @Test fun noLiveSubmissionOrResultAction() {
        show(JeeSundayStudentInteraction.begin(JeeSundayStudentPresentationChecks.advancedPreview(1)))
        compose.onNodeWithText("Synthetic interaction preview - drafts are not saved").assertIsDisplayed()
        compose.onNodeWithText("Submit").assertDoesNotExist()
        compose.onNodeWithText("View result").assertDoesNotExist()
    }
}

