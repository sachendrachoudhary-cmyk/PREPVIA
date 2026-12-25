package com.example

import android.database.sqlite.SQLiteDatabase
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Checks historical fixture provenance markers locally; no row data printed or exported. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaHistoricalFixtureSafetyTest {
    @Test fun historicalFixturesHaveSyntheticMarkersAndNoUnexpectedLearnerIdentifiers() {
        val allowed = (10..14).map { "ace_v${it}_fixture" }.toSet() +
            setOf("default_learner", "synthetic-fixture-learner")
        for (version in 10..14) {
            val file = File(requireNotNull(System.getenv("ACE_V${version}_FIXTURE")))
            assertTrue("v$version historical file missing", file.isFile)
            assertFalse("v$version WAL present", File(file.path + "-wal").exists())
            assertFalse("v$version SHM present", File(file.path + "-shm").exists())
            SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY).use { db ->
                fun count(sql: String, vararg args: String): Int =
                    db.rawQuery(sql, args).use { c -> check(c.moveToFirst()); c.getInt(0) }
                assertEquals("v$version header", version, db.version)
                db.rawQuery("PRAGMA quick_check", null).use { c ->
                    assertTrue("v$version quick_check missing", c.moveToFirst())
                    assertTrue("v$version integrity check failed", c.getString(0) == "ok")
                }
                val learner = "ace_v${version}_fixture"
                assertEquals("v$version version-specific synthetic learner missing", 1,
                    count("SELECT COUNT(*) FROM learner_profile WHERE id=? AND createdAt=123 AND fullName='NEET Aspirant'", learner))
                db.rawQuery("SELECT id, fullName FROM learner_profile", null).use { c ->
                    while (c.moveToNext()) {
                        assertTrue("v$version unexpected learner identifier", c.getString(0) in allowed)
                        assertTrue("v$version unexpected profile name", c.getString(1) in setOf("NEET Aspirant", "Aspirant Rahul", "Synthetic Learner", "Synthetic Learner Fixture", "Synthetic Fixture Learner"))
                    }
                }
                // Refuse unknown learner/student IDs in all tables containing those columns.
                val tables = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                for (table in tables) {
                    assertTrue("v$version unexpected table identifier", table.matches(Regex("[A-Za-z0-9_]+")))
                    val columns = db.rawQuery("PRAGMA table_info(\"$table\")", null).use { c ->
                        buildList { while (c.moveToNext()) add(c.getString(1)) }
                    }
                    for (column in columns.filter { it == "studentId" || it == "learnerId" }) {
                        db.rawQuery("SELECT DISTINCT \"$column\" FROM \"$table\"", null).use { c ->
                            while (c.moveToNext()) {
                                assertTrue("v$version unexpected learner-linked identity", !c.isNull(0) && c.getString(0) in allowed)
                            }
                        }
                    }
                }
                if (version in 11..13) {
                    assertEquals("v$version package marker missing", 1, count(
                        "SELECT COUNT(*) FROM ace_package_revisions WHERE packageId=? AND changeSummary='fixture'",
                        "ace_v${version}_probe"))
                }
                if (version in 12..13) {
                    assertEquals("v$version reviewer marker missing", 1, count(
                        "SELECT COUNT(*) FROM ace_reviewers WHERE reviewerId=? AND subjectId='subj_chem' AND role='REVIEWER' AND enabled=1",
                        "synthetic_v$version"))
                }
                if (version == 14) {
                    assertEquals("v14 assessment marker missing", 1, count(
                        "SELECT COUNT(*) FROM assessment_definitions WHERE id='ace_v14_paper' AND title='Synthetic historical fixture'"))
                    assertEquals("v14 session marker missing", 1, count(
                        "SELECT COUNT(*) FROM assessment_sessions WHERE id='ace_v14_session' AND studentId='ace_v14_fixture'"))
                }
            }
        }
    }
}
