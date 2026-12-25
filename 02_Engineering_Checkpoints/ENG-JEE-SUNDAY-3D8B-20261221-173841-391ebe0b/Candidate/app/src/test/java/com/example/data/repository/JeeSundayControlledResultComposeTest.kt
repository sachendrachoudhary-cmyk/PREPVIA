package com.example.data.repository

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.components.JeeSundayControlledResultInterface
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
class JeeSundayControlledResultComposeTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var state: androidx.compose.runtime.MutableState<JeeSundayControlledResultPreview.State>
    private fun show(initial: JeeSundayControlledResultPreview.State){
        state=mutableStateOf(initial)
        compose.setContent { PrepviaStudentTheme { JeeSundayControlledResultInterface(state.value) } }
    }
    @Test fun mainMarksAndSubjectBreakdown(){
        show(JeeSundayControlledResultChecks.mainVisible())
        compose.onNodeWithTag("jee_result_marks").assertTextEquals("7 / 300")
        compose.onNodeWithTag("jee_result_subject_PHYSICS").assertExists()
        compose.onNodeWithTag("jee_result_hidden").assertDoesNotExist()
    }
    @Test fun advancedShowsBothPapersAfterCombined(){
        show(JeeSundayControlledResultChecks.advancedVisible())
        compose.onNodeWithTag("jee_result_marks").assertExists()
        compose.onNodeWithTag("jee_controlled_result").performScrollToNode(hasTestTag("jee_result_paper_1"))
        compose.onNodeWithTag("jee_result_paper_1").assertExists()
        compose.onNodeWithTag("jee_controlled_result").performScrollToNode(hasTestTag("jee_result_paper_2"))
        compose.onNodeWithTag("jee_result_paper_2").assertExists()
    }
    @Test fun releasePendingNeverDisplaysMarks(){
        show(JeeSundayControlledResultChecks.mainPending())
        compose.onNodeWithTag("jee_result_status_BEFORE_RELEASE").assertIsDisplayed()
        compose.onNodeWithTag("jee_result_marks").assertDoesNotExist()
    }
    @Test fun incompletePairHidesAllPaperMarks(){
        show(JeeSundayControlledResultChecks.advancedIncomplete())
        compose.onNodeWithTag("jee_result_status_INCOMPLETE").assertIsDisplayed()
        compose.onNodeWithTag("jee_result_marks").assertDoesNotExist()
        compose.onNodeWithTag("jee_result_paper_1").assertDoesNotExist()
        compose.onNodeWithTag("jee_result_paper_2").assertDoesNotExist()
    }
    @Test fun unavailableAuthorityNeverDisplaysMarks(){
        show(JeeSundayControlledResultChecks.mainNoAuthority())
        compose.onNodeWithTag("jee_result_status_AUTHORITY_UNAVAILABLE").assertIsDisplayed()
        compose.onNodeWithTag("jee_result_marks").assertDoesNotExist()
    }
    @Test fun newDeniedStateRemovesPreviouslyVisibleMarks(){
        show(JeeSundayControlledResultChecks.mainVisible())
        compose.onNodeWithTag("jee_result_marks").assertIsDisplayed()
        compose.runOnIdle { state.value=JeeSundayControlledResultChecks.mainDenied() }
        compose.onNodeWithTag("jee_result_status_DENIED").assertIsDisplayed()
        compose.onNodeWithTag("jee_result_marks").assertDoesNotExist()
        compose.onNodeWithTag("jee_result_subject_PHYSICS").assertDoesNotExist()
    }
}
