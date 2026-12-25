package com.example

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ER6RecoveryCatalogContractTest {
    @Test fun catalog_empty_database_is_inert()=runBlocking {
        val db=database()
        try {
            val before=dump(db)
            assertTrue(before.values.all {it.isEmpty()})
            val c=catalog()
            assertEquals(31,c.size);assertEquals(18,c.count{it.meta.subject=="subj_chem"});assertEquals(13,c.count{it.meta.subject=="subj_bio"})
            assertEquals(targets.map{it.id}.toSet(),c.map{it.meta.id}.toSet())
            assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun catalog_ignores_published_physics()=runBlocking {
        val db=database()
        try {
            val reference=catalogDigest(catalog())
            repeat(20) { db.assessmentDao().insertAssessment(syntheticDefinition(FX+"physics_"+it,subject="PHYSICS",published=true)) }
            assertEquals(20,db.assessmentDao().getAllPublishedAssessmentsSync().size)
            val before=dump(db)
            assertEquals(reference,catalogDigest(catalog()));assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun catalog_ignores_unrelated_and_learner_rows()=runBlocking {
        val db=database()
        try {
            val reference=catalogDigest(catalog())
            val items=listOf(fixtureItem(1),fixtureItem(2));seedQuestions(db,items)
            db.assessmentDao().insertAssessment(syntheticDefinition(FX+"unrelated",subject="MATHEMATICS",exam="JEE_MAIN",published=true))
            val d=syntheticDefinition(learnerPaperId(LEARNER_A));insertPaper(db,d,items);history(db,d.id,items)
            val before=dump(db)
            assertTrue(before.getValue("assessment_attempts").isNotEmpty())
            assertEquals(reference,catalogDigest(catalog()));assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun catalog_rejects_missing_and_duplicate_ids()=runBlocking {
        val original=providerRows();val baseline=catalogDigest(catalog(original))
        rejected { catalog(original.drop(1)) }
        rejected { catalog(original.drop(1)+original.last()) }
        assertEquals(baseline,catalogDigest(catalog(original)))
    }
    @Test fun catalog_rejects_changed_contract_fields()=runBlocking {
        val base=providerRows();val original=base.first()
        val d=original.definition
        val mutations=listOf(d.copy(questionCount=d.questionCount+1),d.copy(maximumMarks=d.maximumMarks+1),
            d.copy(marksPerQuestion=d.marksPerQuestion+1),d.copy(negativeMarks=d.negativeMarks+1),
            d.copy(durationSeconds=d.durationSeconds+1),d.copy(selectionMode="FIXED"),d.copy(examType="JEE_MAIN"),
            d.copy(subjectId="BIOLOGY_EXTRA"),d.copy(chapterId=FX+"unapproved"),d.copy(assessmentType="OTHER"))
        for(m in mutations) rejected { catalog(listOf(original.copy(definition=m))+base.drop(1)) }
        assertEquals(catalogDigest(catalog(base)),catalogDigest(catalog(base.reversed())))
    }
    @Test fun catalog_is_deterministic_without_writes()=runBlocking {
        val db=database()
        try {
            val before=dump(db)
            val one=catalog();val two=catalog(providerRows().reversed())
            assertEquals(one,two);assertEquals(catalogDigest(one),catalogDigest(two))
            assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
}
