package com.example

import com.example.data.ace.AceAssessmentSnapshotStore
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ER6RecoveryRoomTransactionContractTest {
    private val items=listOf(fixtureItem(1),fixtureItem(2))
    private val req=Request(FX+"transaction")
    private fun valid(items:List<ItemEvidence> = this.items)=plan(req,items,approvals(req,items))

    @Test fun divergent_existing_id_conflicts()=runBlocking {
        for(kind in listOf("partial","published","unrelated")) {
            val db=database()
            try {
                seedQuestions(db,items)
                val p=valid();val a=FixtureCommit(db);a.grant(p)
                val d=syntheticDefinition(req.id,published=kind=="published")
                if(kind=="partial") {
                    db.assessmentDao().insertAssessment(d)
                    db.assessmentDao().insertAssessmentQuestions(links(d.id,items).take(1))
                } else {
                    insertPaper(db,if(kind=="unrelated") d.copy(subjectId="MATHEMATICS",examType="JEE_MAIN") else d,items)
                    history(db,d.id,items)
                }
                val before=dump(db)
                rejected("conflict"){a.commit(p)}
                assertEquals(kind,before,dump(db));assertHeldAbsent(db)
            } finally {db.close()}
        }
    }
    @Test fun exact_synthetic_plan_commits_atomically()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val p=valid();val a=FixtureCommit(db);a.grant(p)
            assertNull(db.assessmentDao().getAssessmentById(req.id))
            assertEquals(Commit.INSERTED,a.commit(p))
            val d=requireNotNull(db.assessmentDao().getAssessmentById(req.id))
            assertEquals(2,d.questionCount);assertEquals(8,d.maximumMarks);assertEquals(600,d.durationSeconds)
            assertFalse(d.isPublished)
            assertEquals(links(req.id,items),db.assessmentDao().getQuestionsForAssessment(req.id))
            val snap=requireNotNull(AceAssessmentSnapshotStore(db).read(req.id))
            assertEquals(items.map{it.id},snap.questions.map{it.questionId})
            assertEquals(8,snap.options.size);assertEquals(8,snap.header.maximumMarks)
            assertEquals(64,snap.header.sha256.length)
            assertEquals(1,rows(db,"er6_fixture_commit_authority").size)
            assertTrue(rows(db,"assessment_sessions").isEmpty())
            assertTrue(db.assessmentDao().getAllPublishedAssessmentsSync().isEmpty());assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun concurrent_identical_commits_once()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val p=valid();val a=FixtureCommit(db);a.grant(p)
            val result=withTimeout(30000L) {
                coroutineScope {
                    val gate=CompletableDeferred<Unit>()
                    val ready1=CompletableDeferred<Unit>();val ready2=CompletableDeferred<Unit>()
                    val one=async(Dispatchers.IO){ready1.complete(Unit);gate.await();a.commit(p)}
                    val two=async(Dispatchers.IO){ready2.complete(Unit);gate.await();a.commit(p)}
                    ready1.await();ready2.await();gate.complete(Unit)
                    listOf(one.await(),two.await())
                }
            }
            assertEquals(1,result.count{it==Commit.INSERTED});assertEquals(1,result.count{it==Commit.EXACT_NOOP})
            assertEquals(links(req.id,items),db.assessmentDao().getQuestionsForAssessment(req.id))
            assertEquals(1,rows(db,"assessment_definitions").size);assertEquals(1,rows(db,"ace_assessment_snapshots").size)
            assertEquals(1,rows(db,"er6_fixture_commit_authority").size)
            val before=dump(db);assertEquals(Commit.EXACT_NOOP,a.commit(p));assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun concurrent_divergent_commit_conflicts()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val a=FixtureCommit(db);val p=valid();val q=valid(items.reversed())
            a.grant(p);a.grant(q)
            suspend fun attempt(x:Plan):String=try {a.commit(x).name} catch(e:IllegalArgumentException) {
                assertTrue(e.message?.contains("conflict")==true);"CONFLICT"
            }
            val result=withTimeout(30000L) {
                coroutineScope {
                    val gate=CompletableDeferred<Unit>();val r1=CompletableDeferred<Unit>();val r2=CompletableDeferred<Unit>()
                    val one=async(Dispatchers.IO){r1.complete(Unit);gate.await();attempt(p)}
                    val two=async(Dispatchers.IO){r2.complete(Unit);gate.await();attempt(q)}
                    r1.await();r2.await();gate.complete(Unit);listOf(one.await(),two.await())
                }
            }
            assertEquals(1,result.count{it=="INSERTED"});assertEquals(1,result.count{it=="CONFLICT"})
            val winner=if(result.first()=="INSERTED") p else q
            assertEquals(links(req.id,winner.items),db.assessmentDao().getQuestionsForAssessment(req.id))
            val snap=requireNotNull(AceAssessmentSnapshotStore(db).read(req.id))
            assertEquals(winner.items.map{it.id},snap.questions.map{it.questionId})
            assertEquals(1,rows(db,"assessment_definitions").size);assertEquals(2,rows(db,"assessment_questions").size)
            assertEquals(1,rows(db,"ace_assessment_snapshots").size);assertEquals(2,rows(db,"ace_assessment_question_snapshots").size)
            assertEquals(8,rows(db,"ace_assessment_option_snapshots").size);assertEquals(1,rows(db,"er6_fixture_commit_authority").size)
            val before=dump(db);assertEquals(Commit.EXACT_NOOP,a.commit(winner));assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun link_error_or_ignored_link_rolls_back()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val old=syntheticDefinition(FX+"prior");insertPaper(db,old,items);history(db,old.id,items)
            val p=valid();val a=FixtureCommit(db);a.grant(p)
            val before=dump(db)
            for((fault,msg) in listOf(Fault.LINK_THROW to "injected link throw",Fault.LINK_IGNORE to "link readback")) {
                rejected(msg){a.commit(p,fault)}
                assertNull(db.assessmentDao().getAssessmentById(req.id));assertEquals(fault.name,before,dump(db))
            }
            assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun snapshot_or_authorization_error_rolls_back()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val old=syntheticDefinition(FX+"prior");insertPaper(db,old,items);history(db,old.id,items)
            val p=valid();val a=FixtureCommit(db);a.grant(p);val before=dump(db)
            for((fault,msg) in listOf(Fault.SNAPSHOT_THROW to "injected snapshot throw",Fault.AUTH_THROW to "injected authorization throw",Fault.BAD_OPTIONS to null)) {
                rejected(msg){a.commit(p,fault)}
                assertNull(db.assessmentDao().getAssessmentById(req.id));assertEquals(fault.name,before,dump(db))
            }
            assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun stale_plan_aborts_inside_transaction()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val p=valid();val a=FixtureCommit(db);a.grant(p)
            val approved=dump(db);a.revise(p);val revised=dump(db);assertNotEquals(approved,revised)
            rejected("stale authority"){a.commit(p)}
            assertNull(db.assessmentDao().getAssessmentById(req.id));assertEquals(revised,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
}
