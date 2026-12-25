package com.example

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ER6RecoveryEligibilityContractTest {
    private val req=Request(FX+"policy")
    private val items=listOf(fixtureItem(1),fixtureItem(2))
    @Test fun all_real_records_stay_held()=runBlocking {
        val c=catalog();assertEquals(31,c.size)
        c.forEach {assertHeld(realHold(it.meta,it.meta.count-it.meta.deficit),it.meta)}
        assertEquals(0,c.sumOf {realHold(it.meta,it.meta.count).eligible})
    }
    @Test fun technical_capacity_does_not_grant_approval()=runBlocking {
        val t=targets.filter {it.disposition=="TECHNICAL_CAPACITY_ONLY"}
        assertEquals(17,t.size)
        t.forEach {assertHeld(realHold(it,it.count+10),it)}
    }
    @Test fun baseline_deficits_preserve_counts()=runBlocking {
        val t=targets.filter {it.deficit>0};assertEquals(10,t.size)
        assertEquals(91,t.sumOf {it.deficit})
        assertEquals(86,t.filter {it.subject=="subj_bio"}.sumOf {it.deficit})
        assertEquals(5,t.filter {it.subject=="subj_chem"}.sumOf {it.deficit})
        t.forEach {assertHeld(realHold(it,it.count-it.deficit),it)}
    }
    @Test fun batch_two_drafts_do_not_credit_capacity()=runBlocking {
        val t=targets.single {it.id=="test_chem_batch2_grand_assessment"}
        assertEquals(25,t.count)
        val old=20;val unapproved=5
        assertEquals(t.count,old+unapproved)
        assertEquals(5,realHold(t,old+unapproved).deficit)
        assertHeld(realHold(t,old+unapproved),t)
    }
    @Test fun one_version_per_lineage()=runBlocking {
        val original=items[0]
        val revision=original.copy(id=FX+"rev1",version=2,prompt="Synthetic revised")
        val replacement=original.copy(id=FX+"alt1",version=3,prompt="Synthetic replacement")
        for(v in listOf(revision,replacement)) {
            val dup=listOf(original,v);rejected("lineage") {plan(req,dup,approvals(req,dup))}
            val chosen=listOf(v,items[1]);val p=plan(req,chosen,approvals(req,chosen))
            assertEquals(2,p.items.map{it.lineage}.distinct().size);assertFalse(p.items.any {it.id==original.id})
        }
    }
    @Test fun every_approval_required()=runBlocking {
        val e=approvals(req,items);assertEquals(2,plan(req,items,e).items.size)
        for(role in requiredDecisions) {
            val bad=e.copy(decisions=e.decisions.mapIndexed { idx,d -> if(idx==0)d.copy(granted=d.granted-role) else d })
            rejected("item approval"){plan(req,items,bad)}
        }
        rejected("decision set"){plan(req,items,e.copy(decisions=e.decisions.drop(1)))}
    }
    @Test fun fingerprint_mismatch_rejects_decision()=runBlocking {
        val e=approvals(req,items);val i=items.first()
        val changed=listOf(i.copy(prompt="altered"),i.copy(explanation="altered explanation"),
            i.copy(options=i.options.mapIndexed {idx,o->if(idx==0)o.copy(text="changed alpha")else o}),
            i.copy(options=i.options.map {it.copy(key=it.label=="B")}))
        for(x in changed) {
            val list=listOf(x,items[1])
            // A current plan token alone cannot refresh an item-level decision.
            val fresh=approvals(req,list)
            rejected("item approval"){plan(req,list,fresh.copy(decisions=e.decisions))}
        }
        rejected("item approval"){plan(req,items,e.copy(decisions=e.decisions.mapIndexed {idx,d->if(idx==0)d.copy(lineage=FX+"wrong")else d}))}
    }
    @Test fun invalid_mcq_rejected_before_commit()=runBlocking {
        val i=items.first();val o=i.options
        val mutations=listOf(
            i.copy(options=o.mapIndexed{idx,x->if(idx==1)x.copy(text=" alpha ")else x}),
            i.copy(options=o.mapIndexed{idx,x->if(idx==1)x.copy(label="A")else x}),
            i.copy(options=o.map {it.copy(key=false)}),
            i.copy(options=o.map {it.copy(key=it.label in setOf("A","B"))}),
            i.copy(explanation=" "))
        for(m in mutations){val changed=listOf(m,items[1]);rejected("MCQ"){plan(req,changed,approvals(req,changed))}}
    }
    @Test fun legacy_aliases_remain_held()=runBlocking {
        val t=targets.filter{it.legacy};assertEquals(9,t.size)
        for(m in t) {
            assertNotEquals(m.oldChapter,m.proposedChapter)
            for(alias in listOf(m.proposedChapter,"-")) {
                val h=realHold(m,m.count,alias)
                assertHeld(h,m);assertTrue("UNAUTHORIZED_MAPPING" in h.reasons)
            }
        }
    }
    @Test fun canonical_identity_not_substring()=runBlocking {
        val mutations=listOf(items[0].copy(subject="prefix_CHEMISTRY_suffix"),items[0].copy(concept=FX+"concept_alias"),
            items[0].copy(concept="unknown"),items[0].copy(chapter=FX+"chapter_alias"))
        for(i in mutations){val a=listOf(i,items[1]);rejected("exact scope"){plan(req,a,approvals(req,a))}}
    }
    @Test fun excluded_chemistry_route_stays_held()=runBlocking {
        val t=targets.single{it.id=="test_chem_states_of_matter_mastery"}
        assertEquals("HOLD_ROUTE",t.disposition);assertHeld(realHold(t,99),t);assertTrue(t.holds.any {it.contains("ROUTE")})
    }
    @Test fun grand_batch_exact_membership()=runBlocking {
        val batchIds=listOf("test_chem_batch1_grand_assessment","test_chem_batch2_grand_assessment","test_chem_class12_batch1_grand_diagnostic")
        assertEquals(listOf(20,25,16),batchIds.map {id->targets.single{it.id==id}.count})
        for((index,id) in batchIds.withIndex()) {
            val count=targets.single{it.id==id}.count
            val r=req.copy(requested=count,batch=FX+"batch"+index)
            val good=(1..count).map {fixtureItem(it,batch=r.batch)}
            assertEquals(count,plan(r,good,approvals(r,good)).items.size)
            val foreign=good.dropLast(1)+good.last().copy(batch=FX+"batch"+((index+1)%3))
            rejected("exact scope"){plan(r,foreign,approvals(r,foreign))}
        }
    }
    @Test fun pyq_requires_bound_primary_and_rights()=runBlocking {
        val t=targets.single{it.id=="asmt_pyq_special_sprint"};assertEquals(20,t.pyqGap);assertHeld(realHold(t,20),t)
        val item=hashFields("synthetic item");val paper=hashFields("synthetic paper")
        val complete=PyqEvidence(true,"NEET","fixture-edition","fixture-1",paper,item,"synthetic licence",true)
        assertTrue(pyqBound(complete,"NEET","fixture-edition","fixture-1",item))
        for(p in listOf(complete.copy(edition=null),complete.copy(locator=null),complete.copy(paperSha=null),complete.copy(itemSha=null),complete.copy(licence=null)))
            assertFalse(pyqBound(p,"NEET","fixture-edition","fixture-1",item))
    }
    @Test fun pyq_wrong_exam_or_nonexact_rejected()=runBlocking {
        val item=hashFields("synthetic item")
        val complete=PyqEvidence(true,"NEET","fixture-edition","fixture-1",hashFields("paper"),item,"synthetic licence",true)
        for(p in listOf(complete.copy(exam="JEE_MAIN"),complete.copy(edition="other"),complete.copy(locator="other"),complete.copy(exact=false),complete.copy(itemSha=hashFields("other"))))
            assertFalse(pyqBound(p,"NEET","fixture-edition","fixture-1",item))
        assertEquals("NEET",complete.exam);assertTrue(complete.exact)
    }
    @Test fun adaptive_requires_learner_evidence()=runBlocking {
        val r=req.copy(mode="ADAPTIVE")
        val e=approvals(r,items)
        rejected("learner evidence"){plan(r,items,e)}
        rejected("learner evidence"){plan(r,items,e.copy(adaptiveOwner=LEARNER_A,mastery=true))}
        rejected("fixture/exam scope"){
            val default=r.copy(learner="default_learner");plan(default,items,approvals(default,items))
        }
        assertEquals(2,plan(r,items,e.copy(adaptiveOwner=LEARNER_A,mastery=true,mistake=true)).items.size)
    }
    @Test fun adaptive_rejects_other_learner()=runBlocking {
        val r=req.copy(mode="MISTAKE_BASED")
        val e=approvals(r,items).copy(adaptiveOwner=LEARNER_B,mastery=true,mistake=true)
        rejected("learner evidence"){plan(r,items,e)}
        assertEquals(LEARNER_B,e.adaptiveOwner)
    }
    @Test fun grand_requires_all_chapters()=runBlocking {
        val chapters=setOf(FX+"chapter",FX+"neural",FX+"biodiversity")
        val r=req.copy(subject="BIOLOGY",requested=45,exactChapters=chapters,coverage=chapters)
        for(missing in listOf(FX+"neural",FX+"biodiversity")) {
            val other=(chapters-missing).toList()
            val a=(1..45).map{fixtureItem(it,subject="BIOLOGY",chapter=other[it%other.size])}
            rejected("coverage"){plan(r,a,approvals(r,a))}
        }
        val all=chapters.toList()
        val a=(1..45).map{fixtureItem(it,subject="BIOLOGY",chapter=all[it%all.size])}
        assertEquals(45,plan(r,a,approvals(r,a)).items.size)
        val t=targets.single{it.id=="asmt_neet_biology_grand_simulation"};assertHeld(realHold(t,45),t)
    }
    @Test fun mixed_mode_has_no_generic_fallback()=runBlocking {
        val r=req.copy(mode="MIXED");val e=approvals(r,items)
        rejected("mixed authority"){plan(r,items,e)}
        assertEquals(2,plan(r,items,e.copy(mixedAuthority=true)).items.size)
    }
    @Test fun stale_revoked_reused_authority_rejected()=runBlocking {
        val e=approvals(req,items)
        for(t in listOf(e.token.copy(validUntil=NOW),e.token.copy(revoked=true),e.token.copy(revision=0),e.token.copy(requestDigest=hashFields("another plan"))))
            rejected("authority"){plan(req,items,e.copy(token=t))}
        rejected("authority"){plan(req,items.reversed(),e)}
    }
    @Test fun synthetic_exact_plan_is_pure()=runBlocking {
        val db=database()
        try {
            val before=dump(db);val e=approvals(req,items)
            val p=plan(req,items,e);assertEquals(p,plan(req,items,e))
            assertEquals(items.map{it.id},p.items.map{it.id});assertEquals(2,p.request.requested)
            assertEquals(8,p.request.requested*p.request.positive);assertEquals(600,p.request.duration);assertEquals(1,p.request.negative)
            assertEquals(before,dump(db));assertHeldAbsent(db)
        } finally {db.close()}
    }
    @Test fun partial_gate_or_receipt_cannot_release()=runBlocking {
        assertFalse(releaseControl(emptySet(),true))
        assertFalse(releaseControl(requiredGates,false))
        for(g in requiredGates) {
            val partial=requiredGates-g
            assertFalse(releaseControl(partial,true))
            rejected("gate"){plan(req,items,approvals(req,items).copy(gates=partial))}
        }
        rejected("gate"){plan(req,items,approvals(req,items).copy(publicationPermission=false))}
        assertTrue(releaseControl(requiredGates,true))
        targets.forEach {assertHeld(realHold(it,it.count),it)}
    }
}
