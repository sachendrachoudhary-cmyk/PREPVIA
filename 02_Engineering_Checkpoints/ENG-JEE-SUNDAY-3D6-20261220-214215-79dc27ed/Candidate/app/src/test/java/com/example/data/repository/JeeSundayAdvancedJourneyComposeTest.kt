package com.example.data.repository
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.components.JeeSundayAdvancedJourneyPreview
import com.example.ui.screens.PrepviaStudentTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class JeeSundayAdvancedJourneyComposeTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var state: androidx.compose.runtime.MutableState<JeeSundayAdvancedJourney.State>
    private fun sample() = JeeSundayAdvancedJourneyChecks.at(state.value.lastObservedMillis)
    private fun show(initial: JeeSundayAdvancedJourney.State) {
        state=mutableStateOf(initial)
        compose.setContent { PrepviaStudentTheme {
            JeeSundayAdvancedJourneyPreview(state.value,
                onStart={state.value=JeeSundayAdvancedJourney.start(state.value,it,sample())},
                onEdit={p,e->state.value=JeeSundayAdvancedJourney.edit(state.value,p,e,sample())},
                onRequest={state.value=JeeSundayAdvancedJourney.request(state.value,it,sample())},
                onConfirm={p,c->state.value=JeeSundayAdvancedJourney.confirm(state.value,p,c,sample())},
                onCancel={p,c->state.value=JeeSundayAdvancedJourney.cancel(state.value,p,c,sample())})
        } }
    }
    private fun advance(t:Long){compose.runOnIdle {state.value=JeeSundayAdvancedJourney.observe(state.value,JeeSundayAdvancedJourneyChecks.at(t))}}
    @Test fun upcomingNoPaperAccess(){
        show(JeeSundayAdvancedJourneyChecks.initial(0))
        compose.onNodeWithTag("jee_advanced_upcoming").assertIsDisplayed()
        compose.onNodeWithTag("jee_advanced_start_p1").assertDoesNotExist()
        compose.onNodeWithTag("jee_interaction_list").assertDoesNotExist()
    }
    @Test fun paper1StartAndFinalizeWaits(){
        show(JeeSundayAdvancedJourneyChecks.initial(JeeSundayAdvancedJourneyChecks.OPEN))
        compose.onNodeWithTag("jee_advanced_start_p1").performClick()
        compose.onNodeWithTag("jee_submission_request").performClick()
        compose.onNodeWithTag("jee_submission_confirm").performClick()
        compose.onNodeWithTag("jee_advanced_break").assertIsDisplayed()
        compose.onNodeWithTag("jee_advanced_start_p2").assertDoesNotExist()
        compose.onNodeWithTag("jee_interaction_list").assertDoesNotExist()
    }
    @Test fun secondPaperOpensOnlyAfterBreak(){
        show(JeeSundayAdvancedJourneyChecks.breakState())
        advance(JeeSundayAdvancedJourneyChecks.OPEN2)
        compose.onNodeWithTag("jee_advanced_start_p2").performClick()
        compose.onNodeWithTag("jee_interaction_list").assertIsDisplayed()
        compose.onNodeWithTag("jee_advanced_start_p1").assertDoesNotExist()
    }
    @Test fun bothFinalizedNoResultOrEditing(){
        show(JeeSundayAdvancedJourneyChecks.second())
        advance(JeeSundayAdvancedJourneyChecks.END2)
        compose.onNodeWithTag("jee_advanced_complete").assertIsDisplayed()
        compose.onNodeWithTag("jee_interaction_list").assertDoesNotExist()
        compose.onNodeWithTag("jee_submission_request").assertDoesNotExist()
    }
    @Test fun missedSecondShowsIncomplete(){
        show(JeeSundayAdvancedJourneyChecks.breakState())
        advance(JeeSundayAdvancedJourneyChecks.END2)
        compose.onNodeWithTag("jee_advanced_missed").assertIsDisplayed()
        compose.onNodeWithTag("jee_advanced_complete").assertDoesNotExist()
    }
    @Test fun clockLockHidesControls(){
        show(JeeSundayAdvancedJourneyChecks.second())
        compose.runOnIdle {state.value=JeeSundayAdvancedJourney.observe(state.value,JeeSundayStudentTimerRecovery.Sample("synthetic_other_epoch",JeeSundayAdvancedJourneyChecks.OPEN2))}
        compose.onNodeWithTag("jee_advanced_locked").assertIsDisplayed()
        compose.onNodeWithTag("jee_submission_request").assertDoesNotExist()
    }
}
