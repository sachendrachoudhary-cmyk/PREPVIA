package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.LessonResumeStore
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAceLessonResumeTest {
    @Test fun resumePointerPersistsAndSeparatesLearnerAndExam() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val first = LessonResumeStore(context)
        assertNull(first.read("resume-a", "NEET"))
        first.save("resume-a", "NEET", "physics")
        first.save("resume-a", "JEE_MAIN", "math")
        first.save("resume-a", "JEE_ADVANCED", "advanced")
        first.save("resume-b", "NEET", "biology")
        val reopened = LessonResumeStore(context)
        assertEquals("physics", reopened.read("resume-a", "NEET"))
        assertEquals("math", reopened.read("resume-a", "JEE_MAIN"))
        assertEquals("advanced", reopened.read("resume-a", "JEE_ADVANCED"))
        assertEquals("biology", reopened.read("resume-b", "NEET"))
        assertNull(reopened.read("resume-b", "JEE_MAIN"))
        reopened.save("resume-a", "NEET", "chemistry")
        reopened.save("resume-a", "NEET", "")
        assertEquals("chemistry", first.read("resume-a", "NEET"))
        assertNull(first.read("", "NEET"))
        assertNull(first.read("resume-a", "UNKNOWN"))
    }
}
