package com.example

import com.example.data.ace.AceAssessmentSnapshotStore
import com.example.data.model.SundayExamDefinitionEntity
import com.example.data.repository.JeeSundayPaperContract
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ER6RecoveryAccessIsolationContractTest {
    private val items=listOf(fixtureItem(1),fixtureItem(2))
    @Test fun held_access_paths_fail_closed()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items)
            val collision=syntheticDefinition(FX+"reserved_collision");insertPaper(db,collision,items)
            val visible=syntheticDefinition(FX+"visible",published=true);insertPaper(db,visible,items)
            val real=targets.first().id
            val adapter=HeldAccess(db,targets.map{it.id}.toSet()+collision.id)
            val before=dump(db)
            assertEquals(listOf(visible.id),adapter.list().map{it.id})
            for(id in listOf(real,collision.id)) {
                rejected("held target"){adapter.get(id)}
                rejected("held target"){adapter.start(id)}
                rejected("held target"){adapter.deepLink(id)}
                rejected("held target"){adapter.create(collision.copy(id=id))}
            }
            assertEquals(before,dump(db));assertHeldAbsent(db)
            assertTrue(rows(db,"assessment_sessions").isEmpty())
        } finally {db.close()}
    }
    @Test fun rotated_paper_owner_is_preserved()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val d=syntheticDefinition(learnerPaperId(LEARNER_A));insertPaper(db,d,items)
            assertFalse(d.isPublished)
            val e=engine(db);val started=e.startOrResumeSession(d.id,LEARNER_A,NOW)
            assertEquals(LEARNER_A,started.session.studentId);assertEquals(2,started.questions.size)
            val before=dump(db);rejected("different learner"){e.startOrResumeSession(d.id,LEARNER_B,NOW+1000L)}
            val resumed=e.startOrResumeSession(d.id,LEARNER_A,NOW+1000L)
            assertEquals(started.session,resumed.session);assertEquals(599L,resumed.remainingTimeSeconds)
            assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun generic_sunday_start_is_denied()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val d=syntheticDefinition(FX+"sunday");insertPaper(db,d,items)
            db.sundayExamDao().insertExam(SundayExamDefinitionEntity(id=FX+"sunday_link",title="Synthetic Sunday fixture",
                scheduledStartTime=NOW,resultReleaseTime=NOW+1200000L,questionCount=2,assessmentDefinitionId=d.id))
            val before=dump(db)
            rejected("Open Sunday exams through Weekly Challenge."){TeachingEngineRepository(db).startAssessment(d.id,LEARNER_A)}
            assertEquals(before,dump(db));assertTrue(rows(db,"assessment_sessions").isEmpty());assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun frozen_session_resume_retains_history()=runBlocking {
        val db=database()
        try {
            seedQuestions(db,items);val d=syntheticDefinition(FX+"frozen");insertPaper(db,d,items);history(db,d.id,items)
            val snap=requireNotNull(AceAssessmentSnapshotStore(db).read(d.id))
            db.openHelper.writableDatabase.execSQL("UPDATE questions SET prompt='changed live fixture' WHERE id=?",arrayOf<Any>(items.first().id))
            db.openHelper.writableDatabase.execSQL("UPDATE question_options SET text='changed live option' WHERE id=?",arrayOf<Any>(items.first().id+"_A"))
            val before=dump(db);val state=engine(db).startOrResumeSession(d.id,LEARNER_A,NOW+10000L)
            assertEquals(d.id+"_session",state.session.id);assertEquals(NOW+600000L,state.session.expiresAt)
            assertEquals(600,state.session.durationSeconds);assertEquals(590L,state.remainingTimeSeconds)
            val first=state.questions.first();assertEquals(items.first().prompt,first.question.prompt)
            assertEquals(items.first().id+"_A",first.selectedOptionId)
            assertEquals("alpha",first.options.single{it.label=="A"}.text)
            assertEquals(snap.header,requireNotNull(AceAssessmentSnapshotStore(db).read(d.id)).header)
            assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun corrupt_or_revoked_snapshot_fails_closed()=runBlocking {
        for(corrupt in listOf(true,false)) {
            val db=database()
            try {
                seedQuestions(db,items);val prior=syntheticDefinition(FX+"prior");insertPaper(db,prior,items);history(db,prior.id,items)
                val r=Request(FX+"access");val p=plan(r,items,approvals(r,items));val a=FixtureCommit(db);a.grant(p)
                assertEquals(Commit.INSERTED,a.commit(p))
                if(corrupt) db.openHelper.writableDatabase.execSQL("UPDATE ace_assessment_snapshots SET sha256=? WHERE assessmentId=?",arrayOf<Any>("0".repeat(64),r.id))
                else a.revoke(p)
                val before=dump(db)
                rejected(if(corrupt) "Snapshot fingerprint mismatch" else "revoked or stale authority"){a.startAuthorized(p,LEARNER_A)}
                assertEquals(before,dump(db));assertEquals(1,rows(db,"assessment_sessions").size);assertHeldAbsent(db)
            } finally {db.close()}
        }
    }
    @Test fun jee_contract_rejects_biology()=runBlocking {
        val db=database()
        try {
            val before=dump(db)
            val ex=JeeSundayPaperContract.Exam.JEE_MAIN
            val sections=JeeSundayPaperContract.main2027Sections()
            assertEquals(setOf("PHYSICS","CHEMISTRY","MATHEMATICS"),JeeSundayPaperContract.Subject.values().map{it.name}.toSet())
            val cells=sections.flatMapIndexed { idx,s -> (0 until s.count).map{j->
                JeeSundayPaperContract.Item(FX+"jee_"+idx+"_"+j,hashFields("synthetic",idx,j),ex,s.subject,s.kind,idx)
            }}
            assertEquals(75,cells.size);assertEquals(300,JeeSundayPaperContract.validateStructure(ex,sections,cells))
            rejected{JeeSundayPaperContract.Subject.valueOf("BIOLOGY")}
            val c=cells.first()
            val foreign=JeeSundayPaperContract.Item(c.id,c.revisionSha256,JeeSundayPaperContract.Exam.JEE_ADVANCED,c.subject,c.kind,c.sectionIndex)
            rejected("Wrong examination scope"){JeeSundayPaperContract.validateStructure(ex,sections,listOf(foreign)+cells.drop(1))}
            val wrong=JeeSundayPaperContract.Item(c.id,c.revisionSha256,ex,JeeSundayPaperContract.Subject.MATHEMATICS,c.kind,c.sectionIndex)
            rejected("does not match"){JeeSundayPaperContract.validateStructure(ex,sections,listOf(wrong)+cells.drop(1))}
            assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun neet_recovery_not_assigned_to_jee()=runBlocking {
        val db=database()
        try {
            val before=dump(db)
            assertTrue(exactRoute("NEET","BIOLOGY"));assertTrue(exactRoute("NEET","CHEMISTRY"))
            for(ex in listOf("JEE_MAIN","JEE_ADVANCED")) for(sub in listOf("BIOLOGY","CHEMISTRY")) {
                assertFalse(exactRoute(ex,sub))
                val r=Request(FX+"wrong",exam=ex,subject=sub);val q=listOf(fixtureItem(1,subject=sub,exam=ex),fixtureItem(2,subject=sub,exam=ex))
                rejected("fixture/exam scope"){plan(r,q,approvals(r,q))}
            }
            assertFalse(exactRoute("NEET","PHYSICS"))
            val r=Request(FX+"wrong_subject",subject="BIOLOGY")
            rejected("exact scope"){plan(r,items,approvals(r,items))}
            assertTrue(catalog().all{it.meta.exam=="NEET"})
            assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
}
