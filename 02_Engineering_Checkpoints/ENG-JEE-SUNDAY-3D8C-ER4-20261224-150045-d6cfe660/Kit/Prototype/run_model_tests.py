"""Deterministic ER4 synthetic model tests, never runs Android or existing test IDs."""
import argparse, csv, json, sys, threading, copy
from dataclasses import replace, asdict
from pathlib import Path
from recovery_model import *

def read(p):return json.loads(p.read_text(encoding="utf-8-sig"))
def write(p,obj):p.write_bytes((json.dumps(obj,indent=2,ensure_ascii=False,sort_keys=True)+"\n").encode())
def check(x,msg="Assertion failed"):
    if not x:raise AssertionError(msg)
def denied(bp,items,ev,code):
    p,r=make_plan(bp,items,ev);check(p is None and code in r,(code,r))
def must_raise(fn):
    try:fn()
    except ValueError:return
    raise AssertionError("Expected fail-closed exception")
def bp_fixture(**kw):
    defaults=dict(id="SYNTH:paper",exam="NEET",subject="subj_chem",mode="CURRICULUM",count=3,
                  marks=4,negative=1,duration=120,chapters=("SYNTH:chap",),concepts=("SYNTH:concept",))
    defaults.update(kw);return Blueprint(**defaults)
def item_fixture(bp,n,**kw):
    defaults=dict(id=f"SYNTH:item{n}",lineage=f"SYNTH:lineage{n}",version=f"SYNTH:version{n}",
                  exam=bp.exam,subject=bp.subject,chapter=bp.chapters[0],concept=bp.concepts[0],
                  batch=bp.batch,stem=f"Synthetic scenario {n}",options=("one","two","three","four"),keys=(0,))
    defaults.update(kw);return Item(**defaults)
def items_fixture(bp):return tuple(item_fixture(bp,n) for n in range(bp.count))
def evidence_fixture(bp,items,history=(),**kw):
    defaults=dict(rights=True,teacher=True,scope=True,academic=True,origin=True,expires=20,revoked=False)
    defaults.update(kw)
    ds=tuple(Decision(id=f"SYNTH:decision{n}",item_hash=item_hash(i),blueprint_hash=bp_hash(bp),
                      learner=bp.learner,exact_pyq=i.pyq_exact,source_item=i.source_item,**defaults) for n,i in enumerate(items))
    return FixtureEvidence(ds,history=history)
def valid(bp=None,items=None):
    bp=bp or bp_fixture();items=items or items_fixture(bp)
    ev=evidence_fixture(bp,items);p,r=make_plan(bp,items,ev);check(p is not None and not r)
    return bp,items,ev,p
def published(bp=None,items=None):
    b,it,e,p=valid(bp,items);s=FixtureStore()
    check(s.commit(b,it,e,p)=="SYNTHETIC_COMMITTED");return s,b,it,e,p
def concurrent(functions):
    barrier=threading.Barrier(len(functions));results=[];errors=[]
    lock=threading.Lock()
    def worker(fn):
        try:
            barrier.wait(timeout=10);r=fn()
            with lock:results.append(r)
        except BaseException as ex:
            with lock:errors.append(str(ex))
    ts=[threading.Thread(target=worker,args=(f,)) for f in functions]
    for t in ts:t.start()
    for t in ts:t.join(15)
    check(not any(t.is_alive() for t in ts) and not errors and len(results)==len(functions),"Concurrent fixture error")
    return sorted(results)

def main(root,source,out):
    payload=read(root/"Target-Contract-31.json")
    matrix=list(csv.DictReader((root/"Planned-Test-Matrix-45.csv").read_text(encoding="utf-8-sig").splitlines()))
    check(len(matrix)==45 and {x["ID"] for x in matrix}=={f"R{i:02d}" for i in range(1,46)})
    provider={}
    for x in payload:provider.setdefault(x["ER3Register"]["SeedSourcePath"],[]).append(x)
    real={r["ER3Register"]["AssessmentID"]:r for r in payload}
    reserved=set(real);base=catalog_register(provider,payload);held=[real_held(real[k]) for k in sorted(real)]
    hmap={x["AssessmentID"]:x for x in held}
    results=[];executed=set()
    def case(num,fn):
        tid=f"R{num:02d}";check(tid not in executed);executed.add(tid)
        try:
            detail=fn()
            check(isinstance(detail,str) and bool(detail),"Missing observation")
            results.append({"ID":tid,"Outcome":"PASS_SYNTHETIC_MODEL","Observed":detail})
        except Exception as ex:
            results.append({"ID":tid,"Outcome":"FAIL","Observed":str(ex)})
    def r01():
        s=FixtureStore(reserved);before=s.fingerprint();t,h=catalog_register(provider,payload)
        check(len(t)==31 and len(provider)==4 and h==base[1] and s.fingerprint()==before and all(not x for x in s.snapshot().values()))
        return "31 immutable descriptors from four source-provider groups; 18 Chemistry + 13 Biology; all six fixture tables empty."
    def r02():
        s=FixtureStore(reserved)
        for n in range(20):s.state["definitions"][f"SYNTH:phys{n}"]={"exam":"NEET","subject":"subj_phys","published":True}
        before=s.fingerprint();check(catalog_register(provider,payload)==base and s.fingerprint()==before)
        return "20 pre-existing NEET Physics fixture rows unchanged; catalog digest identical."
    def r03():
        s=FixtureStore(reserved);s.state["definitions"]={"SYNTH:math":{"exam":"JEE","published":True},"SYNTH:private":{"private":True,"owner":"SYNTH:learner","published":False}}
        before=s.fingerprint();check(catalog_register(provider,payload)==base and s.fingerprint()==before)
        return "JEE Mathematics and unpublished learner fixture unchanged; catalog independent of publication."
    def r04():
        path=next(iter(provider));q=copy.deepcopy(provider);q[path].append(q[path][0]);must_raise(lambda:catalog_register(q,payload))
        q=copy.deepcopy(provider);q[path].pop();must_raise(lambda:catalog_register(q,payload))
        q=copy.deepcopy(provider);q.pop(path);must_raise(lambda:catalog_register(q,payload))
        return "Duplicate ID, absent ID, and absent provider rejected; no catalog accepted."
    def r05():
        for field,v in (("Requested","999"),("MaximumMarks","1"),("SelectionMode","FALLBACK"),("StaticExam","JEE"),("DurationSeconds",1)):
            q=copy.deepcopy(provider);q[next(iter(q))][0]["ER3Register"][field]=v;must_raise(lambda:catalog_register(q,payload))
        return "All five descriptor alterations rejected against authority."
    def r06():
        s=FixtureStore(reserved);before=s.fingerprint();q={k:list(reversed(v)) for k,v in reversed(tuple(provider.items()))}
        check(catalog_register(q,payload)==base and catalog_register(provider,payload)==base and s.fingerprint()==before)
        return "Reversed provider/item order and repeated initialization reproduce identical digest; zero writes."
    def r07():
        check(len(held)==31 and all(x["State"]=="HELD" and x["Eligible"]==x["CapacityCredit"]==x["Writes"]==0 and not x["Activated"] for x in held))
        # Cannot force a real ID through synthetic planner or even fabricated synthetic plan.
        b,it,e,p=valid();b=replace(b,id=next(iter(sorted(reserved))))
        denied(b,it,e,"PUBLICATION_NOT_AUTHORIZED");s=FixtureStore(reserved);h=s.fingerprint()
        check(s.commit(b,it,e,p)=="DENIED_REAL_TARGET" and s.fingerprint()==h)
        return "All 31 real metadata rows held; synthetic planner and transaction deny a real reserved ID; zero eligibility/capacity/writes."
    def r08():
        r=[hmap[k] for k,x in real.items() if x["ER3Register"]["HistoricalDispositionPreserved"]=="TECHNICAL_CAPACITY_ONLY"]
        check(len(r)==17 and all(x["Eligible"]==0 and x["TechnicalCountPlanningOnly"]>=x["Requested"] and "TEACHER_APPROVAL_HOLD" in x["ReasonCodes"] for x in r))
        return "17 capacity-only descriptors remain held despite sufficient planning count."
    def r09():
        r=[x for x in held if x["MinimumTechnicalShortfallStillOpen"]>0]
        check(len(r)==10 and sum(x["MinimumTechnicalShortfallStillOpen"] for x in r)==91 and sum(real[x["AssessmentID"]]["ER3Register"]["CanonicalSubject"]=="subj_bio" for x in r)==9)
        check(all(x["Requested"]-x["TechnicalCountPlanningOnly"]==x["MinimumTechnicalShortfallStillOpen"] and x["MaximumMarks"]==x["Requested"]*4 for x in r))
        return "Ten deficit definitions: nine Biology, one Chemistry; 91 open; exact counts/marks unchanged."
    def r10():
        k="test_chem_batch2_grand_assessment";x=hmap[k];plan=real[k]["Accepted7PPlanningRecord"]
        p=plan["PriorAssessmentApprovalGatePlan"]
        check(p["OriginalScopeCount"]==20 and p["DirectNewDraftCount"]==5 and len(set(plan["LineagePacketIDs"]))==25 and x["Requested"]==25 and x["TechnicalCountPlanningOnly"]==20 and x["MinimumTechnicalShortfallStillOpen"]==5 and x["Eligible"]==0 and x["CapacityCredit"]==0)
        return "Batch2: 20 historical + 5 draft lineage memberships = 25 planning slots; 5 technical shortfall, 0 eligible/credited."
    def r11():
        b=bp_fixture();it=items_fixture(b);it=(it[0],replace(it[1],lineage=it[0].lineage,kind="REVISION"),replace(it[2],lineage=it[0].lineage,kind="REPLACEMENT"))
        denied(b,it,evidence_fixture(b,it),"DUPLICATE_LINEAGE")
        check(sum(x["CapacityCredit"] for x in held)==0)
        return "Original, revision, replacement of one lineage rejected as duplicate; no real capacity credit."
    def r12():
        b=bp_fixture();it=items_fixture(b)
        for kw,code in (({"rights":False},"ORIGIN_RIGHTS_HOLD"),({"origin":False},"ORIGIN_RIGHTS_HOLD"),({"teacher":False},"TEACHER_APPROVAL_HOLD"),({"academic":False},"ACADEMIC_RELEASE_HOLD"),({"scope":False},"SCOPE_HOLD")):
            denied(b,it,evidence_fixture(b,it,**kw),code)
        denied(b,it,FixtureEvidence(()),"AUTHORITY_MISSING_OR_STALE")
        return "Rights/origin, teacher, academic, scope and absent decision evidence each deny."
    def r13():
        b,it,e,p=valid();mut=(replace(it[0],stem="changed synthetic stem"),*it[1:]);denied(b,mut,e,"VERSION_FINGERPRINT_MISMATCH")
        return "Changed exact version bytes invalidate existing fingerprint-bound synthetic decision."
    def r14():
        b=bp_fixture();it=items_fixture(b)
        for kw in ({"options":("one"," ONE ","three","four")},{"keys":()},{"keys":(0,1)},{"keys":(4,)}):
            q=(replace(it[0],**kw),*it[1:]);denied(b,q,evidence_fixture(b,q),"INVALID_OPTIONS_OR_KEY")
        return "Normalized duplicate options, zero/two/out-of-range answer keys rejected."
    def r15():
        r=[x for x in payload if x["ER3Register"]["LegacyMappingHeld"]];check(len(r)==9 and all("MAPPING_HOLD" in hmap[x["ER3Register"]["AssessmentID"]]["ReasonCodes"] for x in r))
        b=bp_fixture(mapping_approved=False);it=items_fixture(b);denied(b,it,evidence_fixture(b,it),"MAPPING_HOLD")
        return "All nine real mapping holds retained; even synthetic otherwise-valid unapproved mapping denied."
    def r16():
        b=bp_fixture();it=items_fixture(b)
        for kw,reason in (({"concept":""},"SCOPE_HOLD"),({"subject":"subj_chem_fake"},"EXAM_ROUTE_HOLD"),({"chapter":"SYNTH:other"},"SCOPE_HOLD")):
            q=(replace(it[0],**kw),*it[1:]);denied(b,q,evidence_fixture(b,q),reason)
        return "Unknown concept, subject substring imitation, foreign chapter denied."
    def r17():
        check("EXAM_ROUTE_HOLD" in hmap["test_chem_states_of_matter_mastery"]["ReasonCodes"])
        b=bp_fixture(route_open=False);it=items_fixture(b);denied(b,it,evidence_fixture(b,it),"EXAM_ROUTE_HOLD")
        return "States of Matter real route held; synthetic route closed remains denied."
    def r18():
        for key,n in (("test_chem_batch1_grand_assessment",20),("test_chem_batch2_grand_assessment",25),("test_chem_class12_batch1_grand_diagnostic",16)):
            check(hmap[key]["Requested"]==n and hmap[key]["Eligible"]==0)
            b=bp_fixture(count=n,batch="SYNTH:"+key);it=items_fixture(b);q=(replace(it[0],batch="SYNTH:foreign"),*it[1:])
            denied(b,q,evidence_fixture(b,q),"EXACT_BATCH_SCOPE_HOLD")
        return "All three Chemistry grand counts 20/25/16 preserved; one same-subject foreign-batch item denies each plan."
    def r19():
        k="asmt_pyq_special_sprint";check(hmap[k]["Requested"]==20 and hmap[k]["Eligible"]==0 and real[k]["ER3Register"]["ExactPYQReleaseGapNotCapacity"]==20)
        b=bp_fixture(mode="PYQ");q=tuple(replace(x,pyq_exact=True) for x in items_fixture(b))
        denied(b,q,evidence_fixture(b,q,rights=False),"PYQ_EXACT_AUTHENTICATION_HOLD")
        return "PYQ sprint actual release gap 20; Boolean without exact source/item and rights cannot satisfy synthetic gate."
    def r20():
        b=bp_fixture(mode="PYQ");it=tuple(replace(x,pyq_exact=True,pyq_exam="JEE",source_item="SYNTH:source"+x.id) for x in items_fixture(b))
        denied(b,it,evidence_fixture(b,it),"PYQ_EXACT_AUTHENTICATION_HOLD")
        q=tuple(replace(x,pyq_exam="NEET",pyq_exact=False) for x in it);denied(b,q,evidence_fixture(b,q),"PYQ_EXACT_AUTHENTICATION_HOLD")
        return "Wrong exam and nonexact PYQ independently rejected; labels/keys not transferred."
    def r21():
        b=bp_fixture(mode="MISTAKE_BASED",learner="SYNTH:learner");it=items_fixture(b)
        denied(b,it,evidence_fixture(b,it),"PERSONALIZED_MODE_HOLD")
        check("PERSONALIZED_MODE_HOLD" in hmap["asmt_adaptive_mastery_recovery"]["ReasonCodes"])
        return "No learner-specific history denies despite all other synthetic approvals; actual personalized hold retained."
    def r22():
        b=bp_fixture(mode="MISTAKE_BASED",learner="SYNTH:learner");it=items_fixture(b)
        denied(b,it,evidence_fixture(b,it,history=(("SYNTH:other","SYNTH:concept","MISTAKE"),)),"PERSONALIZED_MODE_HOLD")
        good=evidence_fixture(b,it,history=(("SYNTH:learner","SYNTH:concept","MISTAKE"),));check(make_plan(b,it,good)[0] is not None)
        return "Other learner history denied; matching synthetic learner evidence permits nonmutating fixture plan only."
    def r23():
        k="asmt_neet_biology_grand_simulation";check(hmap[k]["Requested"]==45 and "GRAND_COVERAGE_HOLD" in hmap[k]["ReasonCodes"])
        actual=json.loads(real[k]["ER3Register"]["GrandCoverageHolds"]);check({x["MissingCanonicalChapterID"] for x in actual}=={"chap_neural","chap_biodiversity"} and all(not x["ReserveApproved"] for x in actual))
        b=bp_fixture(subject="subj_bio",mode="MIXED",count=45,chapters=("SYNTH:chap","SYNTH:neural","SYNTH:biodiversity"),coverage=("SYNTH:chap","SYNTH:neural","SYNTH:biodiversity"))
        it=items_fixture(b)
        for ch in ("SYNTH:neural","SYNTH:biodiversity"):
            q=(replace(it[0],chapter=ch),*it[1:]);denied(b,q,evidence_fixture(b,q),"GRAND_COVERAGE_HOLD")
        return "45 synthetic items with either required chapter missing deny; two real coverage holds unchanged."
    def r24():
        b=bp_fixture(mode="MIXED");it=items_fixture(b);denied(b,it,evidence_fixture(b,it),"GRAND_COVERAGE_HOLD")
        return "Mixed mode with no approved coverage blueprint denied; no generic fallback."
    def r25():
        b,it,e,p=valid()
        for d in (replace(e.decisions[0],expires=10),replace(e.decisions[0],revoked=True)):
            denied(b,it,FixtureEvidence((d,*e.decisions[1:])),"AUTHORITY_MISSING_OR_STALE")
        denied(b,it,FixtureEvidence((*e.decisions,e.decisions[0])),"AUTHORITY_MISSING_OR_STALE")
        return "Expired, revoked and duplicate/replayed decision row independently denied."
    def r26():
        b,it,e,p=valid();s=FixtureStore();before=s.fingerprint()
        check(make_plan(b,tuple(reversed(it)),e)[0]==p and p.requested==3 and p.maximum_marks==12 and p.writes==0 and s.fingerprint()==before)
        return "Complete synthetic prerequisites yield deterministic ordered plan 3/12; no writes and no real approval."
    def r27():
        b,it,e,p=valid()
        for table,value in (("definitions",{"published":False}),("definitions",{"published":True,"plan":"different"}),("links",["partial"]),("sessions",{"historical":True}),("results",{"historical":True})):
            s=FixtureStore();s.state[table][b.id]=value;before=s.fingerprint()
            check(s.commit(b,it,e,p)=="CONFLICT_HOLD" and s.fingerprint()==before)
        return "Five collision/partial/history fixtures conflict without modifying any records."
    def r28():
        s,b,it,e,p=published();d=s.snapshot();check(len(d["definitions"])==len(d["links"])==len(d["snapshots"])==len(d["auth"])==1 and len(d["links"][b.id])==b.count and d["definitions"][b.id]["maximumMarks"]==12 and not d["sessions"] and not d["results"])
        return "Synthetic-only four-table atomic commit; exact count/marks, no session/result."
    def r29():
        b,it,e,p=valid();s=FixtureStore();r=concurrent([lambda:s.commit(b,it,e,p),lambda:s.commit(b,it,e,p)])
        check(r==["IDEMPOTENT_NOOP","SYNTHETIC_COMMITTED"] and len(s.state["links"][b.id])==b.count)
        return "Two concurrent identical requests: one synthetic commit + one idempotent no-op, exact links."
    def r30():
        b,it,e,p=valid();q=(replace(it[0],stem="alternate fixture"),*it[1:]);e2=evidence_fixture(b,q);p2=make_plan(b,q,e2)[0];check(p2 and p2!=p)
        s=FixtureStore();r=concurrent([lambda:s.commit(b,it,e,p),lambda:s.commit(b,q,e2,p2)])
        winner=s.state["definitions"][b.id]["plan"];check(r==["CONFLICT_HOLD","SYNTHETIC_COMMITTED"] and winner in (p.fingerprint,p2.fingerprint) and s._coherent(b.id,winner))
        # Revision with same ID must also conflict even with a valid revision-specific synthetic plan.
        b2=replace(b,revision=2);e3=evidence_fixture(b2,it);p3=make_plan(b2,it,e3)[0];h=s.fingerprint()
        check(s.commit(b2,it,e3,p3)=="CONFLICT_HOLD" and s.fingerprint()==h)
        return "Competing plans yield one winner and one conflict; later changed catalog revision preserves winner."
    def r31():
        b,it,e,p=valid();s=FixtureStore();before=s.fingerprint();check(s.commit(b,it,e,p,inject="link")=="ROLLED_BACK" and s.fingerprint()==before)
        return "Injected link failure rolls back all six fixture tables."
    def r32():
        b,it,e,p=valid()
        for stage in ("snapshot","auth"):
            s=FixtureStore();before=s.fingerprint();check(s.commit(b,it,e,p,inject=stage)=="ROLLED_BACK" and s.fingerprint()==before)
        return "Snapshot and authority-store fault injections each roll back full fixture transaction."
    def r33():
        b,it,e,p=valid();mut=(replace(it[0],stem="changed after plan"),*it[1:])
        s=FixtureStore();before=s.fingerprint();check(s.commit(b,mut,e,p)=="STALE_OR_INVALID_PLAN" and s.fingerprint()==before)
        e2=FixtureEvidence((replace(e.decisions[0],revoked=True),*e.decisions[1:]))
        check(s.commit(b,it,e2,p)=="STALE_OR_INVALID_PLAN" and s.fingerprint()==before)
        return "Recomputed plan denies changed item and revoked decision between plan and commit."
    def r34():
        s=FixtureStore(reserved);h=s.fingerprint()
        for k in reserved:
            for op in ("start","list","deep_link","generic_create"):
                check(s.access(k,"NEET","SYNTH:learner",op)=="DENIED_HELD_OR_UNKNOWN")
        check(s.fingerprint()==h)
        return "31 real reserved IDs × four access paths = 124 denials, zero content/session writes."
    def r35():
        s=FixtureStore();s.state["definitions"]["SYNTH:practice"]={"exam":"NEET","private":True,"owner":"SYNTH:one","published":False};before=s.fingerprint()
        check(s.access("SYNTH:practice","NEET","SYNTH:one")=="SYNTHETIC_OWNER_ACCESS" and s.access("SYNTH:practice","NEET","SYNTH:two")=="DENIED_LEARNER" and s.fingerprint()==before)
        return "Private unpublished synthetic paper owner access retained; other learner denied."
    def r36():
        s,b,it,e,p=published(bp_fixture(exam="JEE",sunday=True));h=s.fingerprint()
        check(s.access(b.id,"JEE","SYNTH:learner")=="DENIED_CHANNEL" and s.access(b.id,"JEE","SYNTH:learner",sunday=True)=="SYNTHETIC_ACCESS_ALLOWED" and s.fingerprint()==h)
        return "Sunday-linked synthetic ID cannot start via generic route; dedicated route fixture intact."
    def r37():
        s,b,it,e,p=published();s.state["sessions"][b.id]={"learner":"SYNTH:learner","snapshot":s.state["snapshots"][b.id]["hash"],"remaining":93,"attempts":[1]}
        before=s.fingerprint();check(s.access(b.id,"NEET","SYNTH:learner","resume")=="SYNTHETIC_RESUME_UNCHANGED" and s.fingerprint()==before)
        check(s.access(b.id,"NEET","SYNTH:other","resume")=="DENIED_SESSION")
        return "Authorized synthetic frozen session resumes without changing timer/attempts/snapshot; other learner denied."
    def r38():
        for corrupt in ("snapshot","revocation"):
            s,b,it,e,p=published();s.state["sessions"][b.id]={"learner":"SYNTH:learner","snapshot":s.state["snapshots"][b.id]["hash"],"remaining":93,"attempts":[1]}
            if corrupt=="snapshot":s.state["snapshots"][b.id]["payload"]["items"][0]="bad"
            else:s.state["auth"][b.id]["revoked"]=True
            before=s.fingerprint();check(s.access(b.id,"NEET","SYNTH:learner")=="DENIED_COHERENCE_OR_REVOCATION" and s.access(b.id,"NEET","SYNTH:learner","resume")=="DENIED_COHERENCE_OR_REVOCATION" and s.fingerprint()==before)
        return "Corrupt snapshot or revoked synthetic authority denies new access/resume while preserving history."
    def r39():
        b=bp_fixture(exam="JEE",subject="subj_bio",sunday=True);it=items_fixture(b);denied(b,it,evidence_fixture(b,it),"EXAM_ROUTE_HOLD")
        for sub in ("subj_phys","subj_chem","subj_math"):
            b=bp_fixture(exam="JEE",subject=sub,sunday=True);it=items_fixture(b);check(make_plan(b,it,evidence_fixture(b,it))[0] is not None)
        source_p=source/"app/src/main/java/com/example/data/repository/JeeSundayPaperContract.java"
        check(sha256(source_p.read_bytes()).hexdigest().upper()=="81B9ADDA663A63E44CDEC222FA4F5A88E5A29661E35F57B63D5C21AFFFA8EE4F")
        return "Synthetic JEE Sunday rejects Biology; PCM fixtures pass nonmutating plan; static JEE PCM source pin preserved. Not fresh Android isolation."
    def r40():
        b=bp_fixture(exam="JEE");it=items_fixture(b);q=(replace(it[0],exam="NEET"),*it[1:]);denied(b,q,evidence_fixture(b,q),"EXAM_ROUTE_HOLD")
        b=bp_fixture(exam="NEET");it=items_fixture(b);q=(replace(it[0],exam="JEE"),*it[1:]);denied(b,q,evidence_fixture(b,q),"EXAM_ROUTE_HOLD")
        check(all(x["ER3Register"]["StaticExam"]=="NEET" for x in payload))
        return "Bidirectional NEET/JEE Chemistry cross-assignment rejected in fixture; all 31 real descriptors NEET only and held."
    def r45():
        b,it,e,p=valid()
        for evidence in ({"owner_receipt":True},{"regression_pass":True},{"gates_closed":8},{"all_synthetic":True},p):
            check(release_gate(evidence)=="DENIED_REAL_RELEASE")
        return "Owner receipt, regression flag, partial gates, synthetic gate flags and synthetic plan all deny real release."
    for n in tuple(range(1,41))+(45,):
        case(n,locals()[f"r{n:02d}"])
    for n,reason in ((41,"Original Chemistry test09 unchanged; historical failure carried; no fresh native execution."),
                     (42,"Original security test14 unchanged; historical failure carried; no fresh native execution."),
                     (43,"Legacy A-O test suite unchanged; incompatible C assertion remains a contract risk; not freshly executed."),
                     (44,"Full original 1602 + new native/host/Android isolation tests explicitly deferred; no waiver or skip claim.")):
        results.append({"ID":f"R{n:02d}","Outcome":"DEFERRED_NATIVE_NOT_EXECUTED","Observed":reason})
    results.sort(key=lambda x:x["ID"]);check(len(results)==45)
    rows=[{**{k:v for k,v in m.items() if k!="ExecutionStatus"},"PriorER3ExecutionStatus":m["ExecutionStatus"],**r} for m,r in zip(matrix,results) if m["ID"]==r["ID"]];check(len(rows)==45,"matrix order")
    out.mkdir(parents=True,exist_ok=False)
    write(out/"Model-Test-Results-45.json",rows)
    with (out/"Model-Test-Results-45.csv").open("w",encoding="utf-8",newline="") as f:
        w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
    write(out/"Real-Held-Decisions-31.json",held)
    write(out/"Catalog-Digest.json",{"Descriptors":31,"Providers":4,"DigestSHA256":base[1],"NoLiveRows":True})
    passed=sum(r["Outcome"]=="PASS_SYNTHETIC_MODEL" for r in rows);failed=sum(r["Outcome"]=="FAIL" for r in rows)
    summary={"Checkpoint":"ENG-JEE-SUNDAY.3D.8C.ER4","PrototypeKind":"ISOLATED_PYTHON_REFERENCE_MODEL_AND_IN_MEMORY_FIXTURE_STORE",
             "CatalogDescriptors":31,"CatalogProviders":4,"ChemistryDefinitions":18,"BiologyDefinitions":13,
             "RealTargetsHeld":31,"RealReleaseEligible":0,"RealWrites":0,"RequestedCountsPreserved":31,
             "SyntheticScenariosExecuted":passed+failed,"SyntheticScenariosPassed":passed,"SyntheticScenariosFailed":failed,
             "DeferredNativeScenarios":4,"FreshAndroidTestsExecuted":0,"FreshGradleExecuted":False,"FullRegressionAccepted":False,
             "HistoricalPassed":1600,"HistoricalExpected":1602,"HistoricalFailuresUnresolved":2,"HistoricalFailuresResolved":0,
             "HistoricalFailuresWaived":0,"TargetedNativePreviouslyAccepted":503,"HostPreviouslyAccepted":444,
             "MinimumTechnicalShortfallStillOpen":91,"ConditionalResidualNotUnique":33,"PYQReleaseGapNotCapacity":20,
             "LegacyMappingHolds":9,"SpecialModeHolds":4,"NewCapacityCredited":0,"ApprovalGatesClosed":0,
             "ActualReviewerAssignments":0,"RightsClearances":0,"TeacherApprovals":0,"AcademicReleaseApprovals":0,
             "Activated":0,"ProductionPromotion":False,"PermanentRuntimeImplementation":False,"Final7QAcceptance":False}
    write(out/"Model-Summary.json",summary)
    print(json.dumps(summary,sort_keys=True))
    for r in rows:
        if r["Outcome"]=="FAIL":print(r)
    if failed or passed!=41:raise SystemExit(2)
if __name__=="__main__":
    p=argparse.ArgumentParser()
    for k in ("authority","source","out"):p.add_argument("--"+k,type=Path,required=True)
    a=p.parse_args();main(a.authority,a.source,a.out)
