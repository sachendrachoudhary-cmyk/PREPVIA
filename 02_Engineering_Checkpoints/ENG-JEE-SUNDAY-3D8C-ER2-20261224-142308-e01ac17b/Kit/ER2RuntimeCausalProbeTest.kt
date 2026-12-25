package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.TeachingEngineRepository
import com.example.data.seed.AssessmentSeedData
import com.example.data.seed.ChemistryBatch1SeedData
import com.example.data.seed.ChemistryBatch2SeedData
import com.example.data.seed.ChemistryBatch3SeedData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** ER2 disposable diagnostic only. No release, eligibility or recovery logic. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ER2RuntimeCausalProbeTest {
    @Test
    fun observeMissingDefinitionsAfterOrdinaryInitialization() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java
        ).allowMainThreadQueries().build()
        try {
            val dao = db.assessmentDao()
            val definitions = AssessmentSeedData.getDefaultAssessments() +
                ChemistryBatch1SeedData.getDefaultAssessments() +
                ChemistryBatch2SeedData.getDefaultAssessments() +
                ChemistryBatch3SeedData.getDefaultAssessments()
            assertEquals(31, definitions.size)
            assertEquals(31, definitions.map { it.id }.toSet().size)
            assertTrue(dao.getAllPublishedAssessmentsSync().isEmpty())
            for (d in definitions) assertNull(dao.getAssessmentById(d.id))
            TeachingEngineRepository(db).initializeSeedDataIfNeeded()
            val publishedBefore = dao.getAllPublishedAssessmentsSync().associateBy { it.id }
            val observed = definitions.sortedBy { it.id }.map { d ->
                val row = dao.getAssessmentById(d.id)
                println("PREPVIA_ER2|TARGET|${d.id}|${d.questionCount}|${d.maximumMarks}|${row != null}|${row?.isPublished == true}")
                row
            }
            assertEquals(publishedBefore, dao.getAllPublishedAssessmentsSync().associateBy { it.id })
            assertTrue("Expected actual Physics seed row", publishedBefore.containsKey("test_phys_units_measurements_mastery"))
            assertTrue("Historical missing definition effect", observed.all { it == null })
            println("PREPVIA_ER2|PROBE_COMPLETE|31")
        } finally { db.close() }
    }
}
