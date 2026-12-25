package com.example.data.repository

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.components.JeeSundaySubmissionPreview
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
class JeeSundayStudentSubmissionComposeTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var state: androidx.compose.runtime.MutableState<JeeSundayStudentSubmission.State>
    private fun sample(): JeeSundayStudentTimerRecovery.Sample {
        val timer=state.value.timer
        return JeeSundayStudentTimerRecovery.Sample(timer.epoch,timer.lastObservedMillis)
    }
    private fun show(initial:JeeSundayStudentSubmission.State=JeeSundayStudentSubmissionChecks.mainState()){
        state=mutableStateOf(initial)
        compose.setContent { PrepviaStudentTheme {
            JeeSundaySubmissionPreview(state.value,
                onEdit={ state.value=JeeSundayStudentSubmission.edit(state.value,it,sample()) },
                onRequest={ state.value=JeeSundayStudentSubmission.request(state.value,sample()) },
                onConfirm={ state.value=JeeSundayStudentSubmission.confirm(state.value,it,sample()) },
                onCancel={ state.value=JeeSundayStudentSubmission.cancel(state.value,it,sample()) })
        } }
    }
    @Test fun requestThenCancelRestoresEditor(){
        show()
        compose.onNodeWithTag("jee_submission_request").performClick()
        compose.onNodeWithTag("jee_submission_confirmation").assertIsDisplayed()
        compose.onNodeWithTag("jee_interaction_list").assertDoesNotExist()
        compose.onNodeWithTag("jee_submission_cancel").performClick()
        compose.onNodeWithTag("jee_interaction_list").assertIsDisplayed()
        compose.runOnIdle { assertEquals(JeeSundayStudentSubmission.Phase.EDITING,state.value.phase) }
    }
    @Test fun manualConfirmationLocksEditing(){
        show()
        compose.onNodeWithTag("jee_submission_request").performClick()
        compose.onNodeWithTag("jee_submission_confirm").performClick()
        compose.onNodeWithTag("jee_submission_finalized").assertIsDisplayed()
        compose.onNodeWithTag("jee_interaction_list").assertDoesNotExist()
        compose.onNodeWithTag("jee_submission_request").assertDoesNotExist()
        compose.runOnIdle { assertEquals(JeeSundayStudentSubmission.Origin.MANUAL_CONFIRMED,state.value.submission.origin) }
    }
    @Test fun invalidDraftBlocksConfirmation(){
        show()
        compose.runOnIdle {
            val s=state.value
            state.value=JeeSundayStudentSubmission.edit(state.value,JeeSundayStudentInteraction.navigate(s.timer.interaction,20),sample())
            state.value=JeeSundayStudentSubmission.edit(state.value,JeeSundayStudentInteraction.number(state.value.timer.interaction,"12.5"),sample())
        }
        compose.onNodeWithTag("jee_submission_request").performClick()
        compose.onNodeWithTag("jee_submission_invalid").assertIsDisplayed()
        compose.onNodeWithTag("jee_submission_confirmation").assertDoesNotExist()
    }
    @Test fun deadlineFinalizesWithoutApproval(){
        show()
        compose.runOnIdle { state.value=JeeSundayStudentSubmissionChecks.expire(state.value) }
        compose.onNodeWithTag("jee_submission_finalized").assertIsDisplayed()
        compose.onNodeWithText("Time ended - automatically finalized").assertIsDisplayed()
        compose.onNodeWithTag("jee_submission_confirm").assertDoesNotExist()
    }
    @Test fun clockUncertainShowsNoSubmission(){
        show()
        compose.runOnIdle {
            state.value=JeeSundayStudentSubmission.observe(state.value,
                JeeSundayStudentTimerRecovery.Sample("synthetic_changed_epoch",1000L))
        }
        compose.onNodeWithTag("jee_submission_clock_locked").assertIsDisplayed()
        compose.onNodeWithTag("jee_submission_finalized").assertDoesNotExist()
        compose.runOnIdle { assertNull(state.value.submission) }
    }
    @Test fun deadlineWhileConfirmingAutoFinalizes(){
        show()
        compose.onNodeWithTag("jee_submission_request").performClick()
        compose.onNodeWithTag("jee_submission_confirmation").assertIsDisplayed()
        compose.runOnIdle { state.value=JeeSundayStudentSubmissionChecks.expire(state.value) }
        compose.onNodeWithTag("jee_submission_finalized").assertIsDisplayed()
        compose.onNodeWithTag("jee_submission_confirmation").assertDoesNotExist()
        compose.runOnIdle { assertEquals(JeeSundayStudentSubmission.Origin.DEADLINE_AUTO,state.value.submission.origin) }
    }
}

