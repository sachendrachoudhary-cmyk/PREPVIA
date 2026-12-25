package com.example

import com.example.data.ace.AceAssessmentSnapshotStore
import com.example.data.ace.AceJeeTypedStore
import com.example.data.ace.AceJeeScoringPreview
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Actual candidate runtime boundaries, not the ER6 HeldAccess adapter.
 * All databases are isolated in-memory; reserved-ID collision rows are synthetic only.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ER7RuntimeRecoveryIntegrationTest {
    private val items = listOf(fixtureItem(1), fixtureItem(2))
    private val reserved = targets.map { it.id }.toSet()
    private val deny = RecoveryTargetPolicy.DENIED
    private suspend fun memory(block: suspend (AppDatabase) -> Unit) {
        val db=database()
        try { block(db) } finally { db.close() }
    }
    private fun collision(id:String,published:Boolean=true,exam:String="NEET",subject:String="subj_bio") =
        syntheticDefinition(FX+"collision",published=published,exam=exam,subject=subject)
            .copy(id=id,chapterId=FX+"chapter")
    private fun generated(db:AppDatabase,id:String):AssessmentEngineService {
        val prerequisite=AdaptivePrerequisiteService(db)
        return AssessmentEngineService(db,AssessmentScoringService(),AssessmentQuestionSelectionService(db),
            AdaptiveMasteryService(db),AdaptiveMistakeDiagnosisService(db,prerequisite),
            AdaptiveSpacedRepetitionService(db),assessmentIdGenerator={id})
    }

    @Test fun exact_runtime_catalog_contracts_preserved()=runBlocking {
        val a=RecoveryTargetPolicy.descriptors()
        assertEquals(31,a.size); assertEquals(reserved,a.map{it.contract.id}.toSet())
        assertEquals(18,a.count{it.contract.subject=="subj_chem"})
        assertEquals(13,a.count{it.contract.subject=="BIOLOGY"})
        assertEquals(91,a.sumOf{it.contract.technicalDeficit})
        assertEquals(9,a.count{it.contract.legacyMappingHeld})
        assertEquals(4,a.count{it.contract.specialModeHeld})
        for (d in a) {
            val t=targets.single{it.id==d.contract.id};val c=d.contract
            val seed=providerRows().single{it.definition.id==c.id}.definition
            assertEquals(t.provider,c.provider);assertEquals(t.exam,c.exam);assertEquals(t.type,c.type)
            assertEquals(t.mode,c.mode);assertEquals(t.oldChapter,c.chapter?:"-")
            assertEquals(t.count,c.count);assertEquals(t.marks,c.marks);assertEquals(t.positive,c.positive)
            assertEquals(t.negative,c.negative);assertEquals(t.duration,c.duration)
            assertEquals(t.proposedChapter,c.proposedChapterNotAuthorized)
            assertEquals(t.holds,c.holdReasons.toSet());assertEquals(t.deficit,c.technicalDeficit)
            assertEquals(seed.title,d.title);assertEquals(seed.description,d.description)
            assertEquals(seed.topicId,d.topic);assertEquals(seed.conceptId,d.concept)
            assertEquals(seed.shuffleQuestions,d.shuffleQuestions);assertEquals(seed.shuffleOptions,d.shuffleOptions)
            assertEquals(seed.allowNavigation,d.allowNavigation);assertEquals(seed.allowBackNavigation,d.allowBackNavigation)
            assertEquals(seed.autoSubmitOnTimeout,d.autoSubmitOnTimeout)
            assertEquals(seed.startTime,d.startTime);assertEquals(seed.endTime,d.endTime)
            assertEquals(seed.resultReleaseTime,d.resultReleaseTime);assertTrue(d.historicalPublishedFlag)
        }
        assertEquals(a,RecoveryTargetPolicy.descriptors())
    }
    @Test fun startup_with_physics_published_registers_without_insert()=runBlocking {
        memory { db ->
            val repo=TeachingEngineRepository(db)
            repo.initializeSeedDataIfNeeded()
            assertTrue(db.assessmentDao().getAllPublishedAssessmentsSync().any{it.id.startsWith("test_phys_")})
            val catalog=repo.inspectRecoveryCatalog()
            assertEquals(reserved,catalog.map{it.descriptor.contract.id}.toSet())
            assertTrue(catalog.all{it.state==RecoveryTargetPolicy.State.HELD})
            assertHeldAbsent(db)
            val before=dump(db)
            repo.seedDefaultAssessmentsIfNonePublished()
            assertEquals(before,dump(db));assertEquals(catalog,repo.inspectRecoveryCatalog())
        }
    }
    @Test fun empty_database_and_no_published_rows_never_materialize_targets()=runBlocking {
        memory { db ->
            val repo=TeachingEngineRepository(db)
            val before=dump(db)
            repeat(2){ repo.seedDefaultAssessmentsIfNonePublished() }
            assertEquals(before,dump(db));assertHeldAbsent(db)
            assertEquals(31,repo.inspectRecoveryCatalog().size)
            assertTrue(db.assessmentDao().getAllPublishedAssessmentsSync().isEmpty())
            seedQuestions(db,items)
            val noPublished=dump(db)
            repo.seedDefaultAssessmentsIfNonePublished()
            assertEquals(noPublished,dump(db));assertHeldAbsent(db)
        }
    }
    @Test fun all_reserved_collisions_hidden_from_actual_libraries()=runBlocking {
        memory { db ->
            val dao=db.assessmentDao()
            val fake=reserved.sorted().mapIndexed{idx,id ->
                val ex=listOf("NEET","JEE_MAIN","JEE_ADVANCED")[idx%3]
                collision(id,exam=ex,subject=if(ex=="NEET")"subj_bio" else "subj_math")
            }
            dao.insertAssessments(fake)
            val visible=listOf(collision(FX+"visible_neet"),collision(FX+"visible_main",exam="JEE_MAIN",subject="subj_math"),
                collision(FX+"visible_advanced",exam="JEE_ADVANCED",subject="subj_math"))
            dao.insertAssessments(visible)
            val before=dump(db);val repo=TeachingEngineRepository(db)
            val visibleIds=visible.map{it.id}.toSet()
            assertEquals(visibleIds,dao.getAllPublishedAssessmentsSync().map{it.id}.toSet())
            assertEquals(visibleIds,dao.getAllPublishedAssessments().first().map{it.id}.toSet())
            assertEquals(visibleIds,repo.allAssessments.first().map{it.id}.toSet())
            assertEquals(visibleIds,dao.getAssessmentsForChapter(FX+"chapter").first().map{it.id}.toSet())
            assertEquals(visibleIds,repo.getAssessmentsForChapter(FX+"chapter").first().map{it.id}.toSet())
            assertEquals(setOf(visible.first().id),dao.getAssessmentsForSubject("subj_bio").first().map{it.id}.toSet())
            assertEquals(visibleIds, listOf("NEET","JEE_MAIN","JEE_ADVANCED").flatMap{repo.getAssessmentsForExam(it)}.map{it.id}.toSet())
            assertTrue(repo.inspectRecoveryCatalog().all{it.state==RecoveryTargetPolicy.State.CONFLICT_HOLD})
            repo.seedDefaultAssessmentsIfNonePublished()
            fake.forEach{assertEquals(it,dao.getAssessmentById(it.id))}
            assertEquals(before,dump(db))
        }
    }
    @Test fun all_reserved_ids_deny_direct_and_repository_start_when_absent()=runBlocking {
        memory { db ->
            val before=dump(db);val repo=TeachingEngineRepository(db);val e=engine(db)
            for(id in reserved) {
                rejected(deny){e.startOrResumeSession(id,LEARNER_A,NOW)}
                rejected(deny){repo.startAssessment(id,LEARNER_A)}
            }
            assertEquals(before,dump(db));assertHeldAbsent(db)
        }
    }
    @Test fun linked_published_collision_denies_start_without_session_or_timer()=runBlocking {
        memory { db ->
            seedQuestions(db,items)
            val e=engine(db);val repo=TeachingEngineRepository(db)
            for(id in reserved) insertPaper(db,collision(id),items,freeze=false)
            val before=dump(db)
            for(id in reserved) {
                rejected(deny){e.startOrResumeSession(id,LEARNER_A,NOW)}
                rejected(deny){repo.startAssessment(id,LEARNER_A)}
            }
            assertEquals(before,dump(db));assertTrue(rows(db,"assessment_sessions").isEmpty())
        }
    }
    @Test fun generic_creation_cannot_claim_reserved_id_even_when_absent()=runBlocking {
        memory { db ->
            seedQuestions(db,items)
            val before=dump(db)
            for(id in reserved) rejected(deny) {
                generated(db,id).createAssessment("Synthetic probe",subjectId="ALL",questionCount=2,selectionMode=AssessmentSelectionMode.FIXED,
                    fixedQuestionIds=items.map{it.id})
            }
            assertEquals(before,dump(db));assertHeldAbsent(db)
            val d=generated(db,FX+"safe_create").createAssessment("Synthetic probe",subjectId="ALL",questionCount=2,
                selectionMode=AssessmentSelectionMode.FIXED,fixedQuestionIds=items.map{it.id})
            assertEquals(FX+"safe_create",d.id);assertEquals(2,d.questionCount)
            assertNotNull(AceAssessmentSnapshotStore(db).read(d.id))
        }
    }
    @Test fun held_history_is_preserved_without_resume_answer_or_rescore()=runBlocking {
        memory { db ->
            seedQuestions(db,items)
            val id=reserved.sorted().first()
            insertPaper(db,collision(id,published=false),items,freeze=false);history(db,id,items)
            val sid=id+"_session";val before=dump(db);val e=engine(db);val repo=TeachingEngineRepository(db)
            rejected(deny){e.startOrResumeSession(id,LEARNER_A,NOW+1000)}
            rejected(deny){e.saveAnswer(sid,items[0].id,items[0].id+"_B")}
            rejected(deny){e.submitAssessment(sid)}
            rejected(deny){repo.unifiedLearningPriorityService.generateAssessmentBreakdown(sid)}
            rejected(deny){repo.generateNeet720AssessmentBreakdown(sid)}
            assertNull(repo.getAssessmentResult(sid))
            assertTrue(repo.studentAssessmentResults(LEARNER_A).first().isEmpty())
            assertTrue(repo.studentAssessmentSessions(LEARNER_A).first().isEmpty())
            assertNotNull(db.assessmentDao().getResultForSessionSync(sid))
            assertNotNull(db.assessmentDao().getSessionById(sid));assertEquals(before,dump(db))
        }
    }
    @Test fun legacy_snapshot_capture_and_read_deny_reserved_ids()=runBlocking {
        memory { db ->
            seedQuestions(db,items);val id=reserved.sorted().first()
            insertPaper(db,collision(id),items,freeze=false)
            val before=dump(db);val store=AceAssessmentSnapshotStore(db)
            rejected(deny){store.capture(id,NOW)};rejected(deny){store.read(id)}
            assertEquals(before,dump(db));assertNull(db.aceAssessmentSnapshotDao().header(id))
        }
    }
    @Test fun dedicated_sunday_collision_does_not_create_participation()=runBlocking {
        memory { db ->
            seedQuestions(db,items);val id=reserved.sorted().first()
            insertPaper(db,collision(id),items,freeze=false)
            val exam=SundayExamDefinitionEntity(id=FX+"held_sunday",title="Synthetic collision",
                scheduledStartTime=NOW,durationSeconds=600,resultReleaseTime=NOW+1200000L,
                questionCount=2,assessmentDefinitionId=id)
            db.sundayExamDao().insertExam(exam)
            val before=dump(db);val repo=TeachingEngineRepository(db)
            rejected(deny){repo.startSundayExam(exam.id,LEARNER_A,NOW+1000L)}
            assertEquals(before,dump(db));assertTrue(rows(db,"sunday_exam_participations").isEmpty())
            history(db,id,items)
            db.sundayExamDao().insertOrUpdateParticipation(SundayExamParticipationEntity(
                examId=exam.id,studentId=LEARNER_A,sessionId=id+"_session"))
            val heldHistory=dump(db)
            rejected(deny){repo.submitSundayExam(id+"_session",LEARNER_A,true,NOW+1200000L)}
            rejected(deny){repo.recalculateSundayExamRanking(exam.id,NOW+1200000L)}
            assertNull(repo.getSundayExamResult(exam.id,LEARNER_A,NOW+1200000L))
            assertEquals(heldHistory,dump(db))

        }
    }
    @Test fun typed_jee_staging_access_and_preview_deny_recovery_id()=runBlocking {
        memory { db ->
            val id=reserved.sorted().first()
            val slot=JeeSundayPaperContract.mainSlot(LocalDate.of(2026,12,27))
            val before=dump(db)
            rejected(deny){AceJeeTypedStore(db).openStagedSession(id,slot,"0".repeat(64),LEARNER_A,"JEE_MAIN",slot.opens)}
            rejected(deny){AceJeeScoringPreview(db).paper(AceJeeScoringPreview.Request(id,slot,"0".repeat(64),FX+"absent"),LEARNER_A,"JEE_MAIN",slot.opens)}
            assertEquals(before,dump(db));assertEquals(0,db.aceJeeTypedDao().paperCount(id))
        }
    }
    @Test fun non_target_frozen_unpublished_learner_paper_still_resumes()=runBlocking {
        memory { db ->
            seedQuestions(db,items)
            val definition=syntheticDefinition(learnerPaperId(LEARNER_A))
            insertPaper(db,definition,items)
            val e=engine(db);val first=e.startOrResumeSession(definition.id,LEARNER_A,NOW)
            val before=dump(db)
            rejected("different learner"){e.startOrResumeSession(definition.id,LEARNER_B,NOW+1000)}
            val second=e.startOrResumeSession(definition.id,LEARNER_A,NOW+1000)
            assertEquals(first.session,second.session);assertEquals(599L,second.remainingTimeSeconds)
            assertEquals(items.map{it.prompt},second.questions.map{it.question.prompt})
            assertEquals(before,dump(db));assertHeldAbsent(db)
        }
    }
}
