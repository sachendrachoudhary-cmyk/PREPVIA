package com.example.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.repository.JeeSundayAdmission
import com.example.ui.screens.PrepviaStudentTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class JeeSundayLibraryComposeTest {
    @get:Rule val compose = createComposeRule()

    private fun row(id: String, title: String, scope: String="JEE_MAIN", type: String="CHAPTER_TEST",
                    published: Boolean=true, opens: Long?=null) =
        AssessmentDefinitionEntity(id=id, title=title, examType=scope, assessmentType=type,
            isPublished=published, startTime=opens)

    @Test fun mainStatusNeverOffersAnExamStart() {
        var launches=0
        compose.setContent {
            PrepviaStudentTheme {
                JeeTestLibraryView("JEE_MAIN", emptyList(), { launches++ },
                    sundayAuth=JeeSundayAdmission.Auth.ONLINE_ACTIVE)
            }
        }
        compose.onNodeWithText("JEE Main Sunday test").assertIsDisplayed()
        compose.onNodeWithTag("jee_sunday_unavailable").assertIsDisplayed()
        compose.onNodeWithText("Planned format: 75 questions · 300 marks · 180 min").assertIsDisplayed()
        compose.onNodeWithText("Start Test").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0, launches) }
    }

    @Test fun advancedShowsBothPapersAndOfflineState() {
        compose.setContent {
            PrepviaStudentTheme { JeeTestLibraryView("JEE_ADVANCED", emptyList(), {},
                sundayAuth=JeeSundayAdmission.Auth.OFFLINE) }
        }
        compose.onNodeWithText("JEE Advanced Sunday test").assertIsDisplayed()
        compose.onNodeWithText("Planned format: Paper 1 and Paper 2 · 180 min each").assertIsDisplayed()
        compose.onNodeWithText("An online connection is required to verify eligibility.").assertIsDisplayed()
        compose.onNodeWithText("Start Test").assertDoesNotExist()
    }

    @Test fun unknownProfileDoesNotFallBackToAnotherExam() {
        compose.setContent {
            PrepviaStudentTheme { JeeTestLibraryView("JEE", listOf(row("sample","Synthetic practice")), {}) }
        }
        compose.onNodeWithTag("test_library_scope_unavailable").assertIsDisplayed()
        compose.onNodeWithTag("jee_sunday_status_card").assertDoesNotExist()
        compose.onNodeWithText("Start Test").assertDoesNotExist()
    }

    @Test fun onlyOrdinaryExactPracticeCanLaunchAndHeldRowWins() {
        var selected: String? = null
        val rows=listOf(
            row("held","Held local chapter",published=false),
            row("held","Stale seed chapter"),
            row("reserved","Synthetic reserved paper",type="JEE_SUNDAY_V2"),
            row("scheduled","Synthetic scheduled paper",opens=1L),
            row("advanced","Other exam",scope="JEE_ADVANCED"),
            row("valid","Published chapter test")
        )
        compose.setContent {
            PrepviaStudentTheme { JeeTestLibraryView("JEE_MAIN", rows, { selected=it }) }
        }
        compose.onNodeWithTag("jee_library_list").performScrollToNode(hasTestTag("jee_practice_start_valid"))
        compose.onNodeWithTag("jee_practice_start_valid").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("valid",selected) }
        for(id in listOf("held","reserved","scheduled","advanced")) {
            compose.onNodeWithTag("jee_practice_start_$id").assertDoesNotExist()
        }
    }
}
