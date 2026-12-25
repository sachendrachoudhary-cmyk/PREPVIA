package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.model.LearnerProfileEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAceGovernanceTest {
    @Test fun stagingPolicyAndMembership() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        try {
            val dao = db.aceGovernanceDao()
            val policy = AceGovernancePolicy(db)
            val role = AceGovernancePolicy.Role.REVIEWER
            assertFalse(policy.hasLocalAssignment("test_reviewer", "subj_chem", role))
            dao.insertReviewer(AceAcademicReviewerEntity("test_reviewer", "subj_chem", role.name, true))
            dao.insertReviewer(AceAcademicReviewerEntity("disabled", "subj_chem", role.name, false))
            assertTrue(policy.hasLocalAssignment("test_reviewer", "subj_chem", role))
            assertFalse(policy.hasLocalAssignment("test_reviewer", "subj_bio", role))
            assertFalse(policy.hasLocalAssignment("test_reviewer", "subj_chem", AceGovernancePolicy.Role.PUBLISHER))
            assertFalse(policy.hasLocalAssignment("disabled", "subj_chem", role))
            val statuses = AceGovernancePolicy.Status.values()
            for (from in statuses) for (to in statuses) for (r in AceGovernancePolicy.Role.values()) {
                val expected = (from.name == "DRAFT" && to.name == "AI_REVIEWED" && r.name == "AI_VALIDATOR") || (from.name == "AI_REVIEWED" && to.name == "REVIEW_PENDING" && r.name == "AUTHOR")
                assertEquals(expected, policy.permitsStagingTransition(from, to, r))
            }
            val member = AcePackageMembershipEntity("question", "ace_test_q", "ace_test_package")
            dao.insertMembership(member)
            var rejected = false
            try { dao.insertMembership(member.copy(packageId = "ace_other")) } catch (_: android.database.sqlite.SQLiteConstraintException) { rejected = true }
            assertTrue(rejected)
            assertEquals(member, dao.membership("question", "ace_test_q"))
        } finally { db.close() }
    }
    @Test fun actualV11MigrationAndReopen() = runBlocking {
        val fixture = File(requireNotNull(System.getenv("ACE_V11_FIXTURE")))
        val copy = File.createTempFile("ace_v12_", ".db")
        fixture.copyTo(copy, overwrite = true)
        try {
            val old = SQLiteDatabase.openDatabase(copy.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            val count = try { assertEquals(11, old.version); old.rawQuery("SELECT COUNT(*) FROM questions", null).use { it.moveToFirst(); it.getInt(0) } } finally { old.close() }
            val ctx = ApplicationProvider.getApplicationContext<Context>()
            fun open() = Room.databaseBuilder(ctx, AppDatabase::class.java, copy.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
            val row = AceAcademicReviewerEntity("synthetic", "subj_chem", "REVIEWER", true)
            val member = AcePackageMembershipEntity("question", "ace_probe", "ace_v11_probe")
            val db = open()
            try {
                assertEquals(17, db.openHelper.writableDatabase.version)
                assertEquals(count, db.questionDao().getAllQuestionsSync().size)
                assertEquals(LearnerProfileEntity(id="ace_v11_fixture", createdAt=123L), db.learnerProfileDao().getProfileSync("ace_v11_fixture"))
                assertEquals("fixture", db.acePackageRevisionDao().latest("ace_v11_probe")?.changeSummary)
                assertNull(db.aceGovernanceDao().activeReviewer(row.reviewerId, row.subjectId, row.role))
                db.aceGovernanceDao().insertReviewer(row)
                db.aceGovernanceDao().insertMembership(member)
                var rejected = false
                try { AceGovernancePolicy(db) } catch (_: IllegalArgumentException) { rejected = true }
                assertTrue(rejected)
            } finally { db.close() }
            val reopened = open()
            try {
                assertEquals(row, reopened.aceGovernanceDao().activeReviewer(row.reviewerId, row.subjectId, row.role))
                assertEquals(member, reopened.aceGovernanceDao().membership(member.recordType, member.recordId))
                assertEquals(count, reopened.questionDao().getAllQuestionsSync().size)
            } finally { reopened.close() }
        } finally { SQLiteDatabase.deleteDatabase(copy) }
    }
}
