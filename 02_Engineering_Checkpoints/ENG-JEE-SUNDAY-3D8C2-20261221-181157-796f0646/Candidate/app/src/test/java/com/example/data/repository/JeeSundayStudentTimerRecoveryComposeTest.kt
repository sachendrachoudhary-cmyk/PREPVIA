package com.example.data.repository

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.components.JeeSundayTimedInteractionPreview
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
class JeeSundayStudentTimerRecoveryComposeTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var state: androidx.compose.runtime.MutableState<JeeSundayStudentTimerRecovery.State>
    private fun show(initial: JeeSundayStudentTimerRecovery.State) {
        state = mutableStateOf(initial)
        compose.setContent { PrepviaStudentTheme {
            JeeSundayTimedInteractionPreview(state.value, { event ->
                val current=state.value
                state.value=JeeSundayStudentTimerRecovery.reduce(current,event,
                    JeeSundayStudentTimerRecovery.Sample(current.epoch,current.lastObservedMillis))
            })
        } }
    }
    private fun tick(offset: Long) {
        compose.runOnIdle { state.value=JeeSundayStudentTimerRecoveryChecks.at(state.value, offset) }
        compose.waitForIdle()
    }
    @Test fun initialCountdownAndInteraction() {
        show(JeeSundayStudentTimerRecoveryChecks.mainTimed())
        compose.onNodeWithText("03:00:00").assertIsDisplayed()
        compose.onNodeWithTag("jee_interaction_list").assertIsDisplayed()
    }
    @Test fun sampleAdvanceChangesCountdown() {
        show(JeeSundayStudentTimerRecoveryChecks.mainTimed())
        tick(60_000L)
        compose.onNodeWithText("02:59:00").assertIsDisplayed()
    }
    @Test fun deadlineLocksControls() {
        show(JeeSundayStudentTimerRecoveryChecks.mainTimed())
        tick(JeeSundayStudentTimerRecovery.PAPER_DURATION_MS)
        compose.onNodeWithText("00:00:00").assertIsDisplayed()
        compose.onNodeWithTag("jee_timed_ended").assertIsDisplayed()
        compose.onNodeWithTag("jee_interaction_list").assertDoesNotExist()
        compose.onNodeWithText("Submit").assertDoesNotExist()
    }
    @Test fun clockChangeLocksControls() {
        show(JeeSundayStudentTimerRecoveryChecks.mainTimed())
        compose.runOnIdle {
            state.value=JeeSundayStudentTimerRecovery.observe(state.value,
                JeeSundayStudentTimerRecovery.Sample("synthetic_new_epoch", 1000L))
        }
        compose.onNodeWithText("--:--:--").assertIsDisplayed()
        compose.onNodeWithTag("jee_timed_uncertain").assertIsDisplayed()
        compose.onNodeWithTag("jee_interaction_list").assertDoesNotExist()
    }
    @Test fun restoredDraftAndTimeRemain() {
        show(JeeSundayStudentTimerRecoveryChecks.mainTimed())
        compose.onNodeWithTag("jee_interaction_list").performScrollToNode(hasTestTag("jee_interaction_option_A"))
        compose.onNodeWithTag("jee_interaction_option_A").performClick()
        compose.runOnIdle {
            val prior=state.value
            state.value=JeeSundayStudentTimerRecovery.recover(
                JeeSundayStudentPresentationChecks.mainPreview(),prior.sessionId,prior.openingMillis,
                prior.revision,JeeSundayStudentTimerRecovery.checkpoint(prior),
                JeeSundayStudentTimerRecovery.Sample(prior.epoch,prior.openingMillis+120_000L))
            assertEquals(1,state.value.interaction.summary().answered)
        }
        compose.onNodeWithText("02:58:00").assertIsDisplayed()
    }
}

