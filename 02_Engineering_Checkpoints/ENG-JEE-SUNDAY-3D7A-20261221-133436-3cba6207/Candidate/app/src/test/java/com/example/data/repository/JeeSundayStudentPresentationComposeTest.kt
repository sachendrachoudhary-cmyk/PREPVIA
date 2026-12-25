package com.example.data.repository

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.ui.components.JeeSundayStudentPreview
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
class JeeSundayStudentPresentationComposeTest {
    @get:Rule val compose = createComposeRule()
    @Test fun unavailableNeverShowsQuestionOrLaunch() {
        compose.setContent { PrepviaStudentTheme {
            JeeSundayStudentPreview(JeeSundayStudentPresentation.unavailable("JEE_MAIN"))
        } }
        compose.onNodeWithTag("jee_student_blocked").assertIsDisplayed()
        compose.onNodeWithTag("jee_student_question").assertDoesNotExist()
        compose.onNodeWithText("Start Test").assertDoesNotExist()
    }
    @Test fun mainReadOnlyQuestionAndOptions() {
        compose.setContent { PrepviaStudentTheme {
            JeeSundayStudentPreview(JeeSundayStudentPresentationChecks.mainPreview())
        } }
        compose.onNodeWithText("JEE Main").assertIsDisplayed()
        compose.onNodeWithTag("jee_student_read_only").assertIsDisplayed()
        compose.onNodeWithText("75 questions  |  300 maximum marks").assertIsDisplayed()
        compose.onNodeWithTag("jee_student_question").assertIsDisplayed()
        compose.onNodeWithTag("jee_student_option_A").assertIsDisplayed()
        compose.onNodeWithText("Submit").assertDoesNotExist()
    }
    @Test fun advancedPaperTwoIsExplicit() {
        compose.setContent { PrepviaStudentTheme {
            JeeSundayStudentPreview(JeeSundayStudentPresentationChecks.advancedPreview(2))
        } }
        compose.onNodeWithText("JEE Advanced - Paper 2").assertIsDisplayed()
        compose.onNodeWithText("Question 1 of 9").assertIsDisplayed()
        compose.onNodeWithTag("jee_student_read_only").assertIsDisplayed()
    }
    @Test fun unknownRouteRemainsBlocked() {
        compose.setContent { PrepviaStudentTheme {
            JeeSundayStudentPreview(JeeSundayStudentPresentation.unavailable("JEE"))
        } }
        compose.onNodeWithText("Examination unavailable").assertIsDisplayed()
        compose.onNodeWithTag("jee_student_question").assertDoesNotExist()
        compose.onNodeWithTag("jee_student_read_only").assertDoesNotExist()
    }
}

