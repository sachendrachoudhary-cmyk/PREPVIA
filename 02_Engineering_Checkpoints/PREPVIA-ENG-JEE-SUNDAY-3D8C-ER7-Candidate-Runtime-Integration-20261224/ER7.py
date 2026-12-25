"""ER7 candidate runtime trial. Owner-only native execution. Never installs/promotes."""
import argparse, csv, hashlib, importlib.util, json, os, re, shutil, sys, tempfile
import xml.etree.ElementTree as ET
from pathlib import Path
from datetime import datetime, timezone

sys.dont_write_bytecode = True
KIT = Path(__file__).resolve().parent
ROOT = Path(r"D:\PREPVIA\02_Engineering_Checkpoints")
CP = "ENG-JEE-SUNDAY.3D.8C.ER7"
ER6 = "ENG-JEE-SUNDAY-3D8C-ER6-20261224-161346-e1c4faf3"
ER6_RECEIPT = "A3DCA4F1262BA6B4EF8D77D28DDF9D11B4F7EEE0D2FF4E140EF4FCC3406C49B1"
ER6_MANIFEST = "24922B9A436A037BBF515CDC0DBE6AF7B34BEA220BEFE5649E1F1A7B5EBCAC41"
ER6_INSTALLER = "735C4B0C487CC41CDAECF54C69B2FF2DAC2ACBA78D575E453E2B66B63A72D0D7"
C = "com.example.AssessmentSeedingDataPreservationTest::C_missingDefaultDefinitionIsInsertedWithOnlySelectedLinks"
PASS = "ER7_CANDIDATE_CONTRACT_EVIDENCE_READY_WITH_LEGACY_CONFLICT_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE"
BLOCKED = "ER7_EXECUTION_BLOCKED_OR_INCONCLUSIVE"
BASE = "app/src/main/java/com/example/"
TEST = "app/src/test/java/com/example/ER7RuntimeRecoveryIntegrationTest.kt"
ALLOWED = {BASE+p for p in [
    "data/ace/AceAssessmentSnapshots.kt", "data/ace/AceJeeScoringPreview.kt", "data/ace/AceJeeTypedPersistence.kt",
    "data/local/AssessmentDao.kt", "data/repository/AssessmentEngineService.kt", "data/repository/RecoveryTargetPolicy.kt",
    "data/repository/SundayExamService.kt","data/repository/TeachingEngineRepository.kt", "data/repository/UnifiedLearningPriorityService.kt"]}
ADD = BASE+"data/repository/RecoveryTargetPolicy.kt"

def require(ok,msg):
    if not ok: raise ValueError(msg)
def load_module(path,name):
    spec=importlib.util.spec_from_file_location(name,path)
    m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
def sha(p):
    h=hashlib.sha256()
    with p.open("rb") as f:
        for b in iter(lambda:f.read(1048576),b""): h.update(b)
    return h.hexdigest().upper()
def read(p): return json.loads(p.read_text(encoding="utf-8-sig"))

def authority(work):
    # Pin BEFORE importing any archived script. No dependency on old Downloads/Temp.
    folder=ROOT/ER6
    rp=folder/("PREPVIA-ER6-Receipt-"+ER6+".json")
    require(rp.is_file() and sha(rp)==ER6_RECEIPT,"ER6 installed receipt mismatch")
    require(sha(folder/"Artifact-Inventory-SHA256.csv")==ER6_MANIFEST,"ER6 installed manifest mismatch")
    ip=folder/"Install-ER6-Evidence-20261224.py"
    require(sha(ip)==ER6_INSTALLER,"ER6 archived installer mismatch")
    # Installer import is read-only: main is not invoked.
    i=load_module(ip,"accepted_er6_installer")
    m=i.import_runner(folder/"Kit")
    m.no_reparse(ROOT)
    outer=m.manifest(folder,ER6_MANIFEST,rp.name)
    r=m.read(rp)
    i.exact(r,{"Status":i.OWNER_STATUS,"Checkpoint":i.CP,"OwnerCheckpointManifestSHA256":ER6_MANIFEST,
        "RunReceiptSHA256":i.RUN_RECEIPT,"ExecutionEvidenceManifestSHA256":i.RUN_MANIFEST,
        "FinalER6CheckpointCreated":True,"FocusedNativePassed":61,"FocusedNativeFailed":2,
        "RawJUnitCasesReparsed":63,"RawJUnitXMLReportsReparsed":9,
        "OriginalTrackedAfter":473,"NewCloneTrackedAfter":478,"BaselineCloneTrackedAfter":473,
        "UnexpectedNativeFailures":0,"FocusedNativeSkipped":0,"HistoricalFailuresWaived":0,
        "NewCapacityCredited":0,"Final7QAcceptance":False},"ER6 installed receipt")
    rr=m.read(m.pin(folder/"ER6-Run-Receipt.json",i.RUN_RECEIPT))
    ev=folder/"Execution-Evidence"
    added,new,old=m.plan()
    i.verify_evidence(m,ev,i.evidence_set(new,old))
    s=m.read(m.pin(ev/"Runtime-Summary.json",rr["RuntimeSummarySHA256"]))
    i.exact(s,i.expected_summary(m),"ER6 runtime summary")
    require(all(k in rr and type(rr[k]) is type(v) and rr[k]==v for k,v in s.items()),"ER6 run/summary divergence")
    i.exact(r,{**{k:v for k,v in s.items() if k!="Status"}},"ER6 installed/run summary")
    require(m.read(ev/"Allowed-Test-Additions.json")==added,"ER6 test file additions")
    require(m.read(ev/"Exact-Execution-Plan.json")=={"New":new,"Original":old,"ExpectedHistoricalFailures":[m.F1,m.F2]},"ER6 plan")
    # Archived command bytes were checked by the pinned ER6 installer. Reparse exact raw reports
    # without resolving paths to old ephemeral clones/Downloads aliases.
    for label,ids,hist,code,passes in [("New",new,[],0,41),("Original",old,[m.F1,m.F2],1,20)]:
        res=m.parse_phase(ev/(label+"-XML"),ids,set(hist),code)
        require(res==m.read(ev/(label+"-Results.json")) and res["ExactOutcomeAccepted"] and res["Passed"]==passes,"ER6 raw reports")
        cmd=m.read(ev/(label+"-Command.json"))["Arguments"]
        require("--offline" in cmd and [cmd[j+1] for j,x in enumerate(cmd) if x=="--tests"]==[x.replace("::",".") for x in ids],"Archived ER6 command filters")
    prior,inv,source,auth=m.authority(work)
    require(inv==m.inventory() and prior.verify_tracked(source,inv,True)==473,"Original source authority")
    canonical=ROOT/m.R5/"Kit/Evidence"
    for p in ("ER5-Rebuilt-Before","ER5-Rebuilt-After","ER5-Install-Replay"):
        i.compare_tree(m,canonical,folder/p)
    i.compare_tree(m,canonical,work/"Regenerated-ER5")
    m.pin(KIT/"Authority/Target-ReadOnly-Contract-31.json",m.digest(canonical/"Target-ReadOnly-Contract-31.json"))
    return m,prior,inv,source,added,new,old,{**auth,
        "AcceptedER6ReceiptSHA256":ER6_RECEIPT,"AcceptedER6ManifestSHA256":ER6_MANIFEST,
        "AcceptedER6OuterArtifactsVerified":len(outer),"ER6RawCasesReparsed":63,
        "ER6RawReportsReparsed":9,"ER6HistoricalFailuresReparsed":2,"ER5RegeneratedFiles":10}

def exact_plan(m,inv,added):
    delta=m.csvrows(KIT/"Authority/Runtime-Delta.csv")
    require(len(delta)==9 and {d["Path"] for d in delta}==ALLOWED,"Runtime delta whitelist")
    require(set(m.scan(KIT/"Runtime"))=={Path(x).name for x in ALLOWED},"Exact runtime replacement payload")
    want={**inv,**added}
    for d in delta:
        n=d["Path"]
        expected=inv.get(n,"-")
        require(d["OriginalSHA256"]==expected and d["Change"]==("ADD" if n==ADD else "REPLACE"),"Delta preimage or disposition "+n)
        p=m.pin(KIT/"Runtime"/Path(n).name,d["CandidateSHA256"])
        require(d["CandidateSHA256"]!=expected,"No-op delta")
        want[n]=m.digest(p)
    test=KIT/"TestSources"/Path(TEST).name
    require(TEST not in want and set(m.scan(KIT/"TestSources"))=={test.name},"Test file whitelist")
    want[TEST]=m.digest(test)
    methods=re.findall(r"@Test\s+fun\s+(\w+)\s*\(",test.read_text(encoding="utf8"))
    ids=["com.example.ER7RuntimeRecoveryIntegrationTest::"+name for name in methods]
    require(len(ids)==len(set(ids))==12 and "@Ignore" not in test.read_text(encoding="utf8"),
            "Exact 12 new IDs")
    require(ids==m.read(KIT/"Authority/ER7-New-Test-IDs.json"),"New test ledger")
    require(len(want)==480 and len(added)==5 and len(inv)==473,"Candidate count")
    return delta,want,ids

def prepare_clone(m,source,clone,inv,added,delta,want):
    m.make_clone(source,clone,inv,added)
    for r in delta:
        n=r["Path"];p=clone/m.rel(n)
        if n==ADD: require(not p.exists(),"Unexpected added path")
        else: m.pin(p,r["OriginalSHA256"])
        q=m.pin(KIT/"Runtime"/p.name,r["CandidateSHA256"])
        # Destination is inside this disposable verified clone only.
        require(clone.resolve() in p.resolve().parents,"Escaped clone")
        if n==ADD: m.copy_pin(q,p,r["CandidateSHA256"])
        else: shutil.copyfile(q,p);m.pin(p,r["CandidateSHA256"])
    m.copy_pin(KIT/"TestSources"/Path(TEST).name,clone/m.rel(TEST),want[TEST])
    require(set(m.scan(clone))==set(want)|{".env.example"},"Initial clone file set")
    require(m.check_clone(clone,want)==480,"Candidate post-delta verification")

def classify_legacy(m,ev,res,ids):
    # Never turn the incompatible original test into a pass. Require its original
    # requireNotNull assertion path, not arbitrary setup/compilation errors.
    require(res["GradleExit"]==1 and res["Executed"]==22 and res["ObservedIDs"]==sorted(ids),"Legacy case/exit drift")
    require(res["Passed"]==19 and res["ExpectedHistoricalFailures"]==2,"Legacy outcome counts")
    require(res["Errors"]==[C+": expected PASS, actual FAIL"],"Additional/unexpected original outcomes: "+repr(res["Errors"]))
    c=res["Cases"][C]
    require(c["Outcome"]=="FAIL" and c["FailureType"]=="java.lang.IllegalArgumentException" and
        "Required value was null" in c["Message"],"Legacy C failure is not the expected requireNotNull conflict")
    xml=ev/"Legacy-XML"/("TEST-"+C.split("::")[0]+".xml")
    tc=next(t for t in ET.parse(xml).getroot().iter("testcase") if t.get("name")==C.split("::")[1])
    failure=tc.find("failure")
    require(failure is not None and "C_missingDefaultDefinitionIsInsertedWithOnlySelectedLinks" in (failure.text or "") and
        "AssessmentSeedingDataPreservationTest.kt:70" in (failure.text or ""),"Legacy C failure location differs")
    require({k for k,v in res["Cases"].items() if v["Outcome"]!="PASS"}=={m.F1,m.F2,C},"Original failure set")
    return {"OriginalTestsPassed":19,"OriginalHistoricalFailuresReproduced":2,"NewUnresolvedLegacyContractConflicts":1,
        "LegacyConflictID":C,"LegacyConflictFailureType":c["FailureType"],"LegacyConflictFailureMessage":c["Message"],
        "LegacyConflictRawXMLSHA256":c["XMLSHA256"],"LegacyConflictWaived":False,"OriginalAssertionModified":False,
        "UnexpectedNativeFailures":0,"OriginalNativeFailures":3,"FullRegressionAccepted":False}

def run(a):
    require(os.name=="nt","Owner Windows native execution required")
    work=Path(tempfile.mkdtemp(prefix="PREPVIA-ER7-Run-"))
    ev=work/"Execution-Evidence";ev.mkdir()
    print("ER7 disposable work: "+str(work),flush=True)
    result={"Checkpoint":CP,"Status":BLOCKED,"KitManifestSHA256":a.expected_manifest.upper(),"ExecutionDirectory":str(work),
        "CandidateRuntimeFilesReplaced":8,"CandidateRuntimeFilesAdded":1,"ER6TestFilesCarried":5,"ER7TestFilesAdded":1,
        "PlannedER7Native":12,"PlannedER6ReferenceNative":41,"PlannedOriginalNative":22,
        "HistoricalComprehensivePassed":1600,"HistoricalComprehensiveExpected":1602,"HistoricalFailuresUnresolved":2,
        "HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,"MinimumTechnicalShortfallStillOpen":91,
        "NewCapacityCredited":0,"ApprovalGatesClosed":0,"ActualReviewerAssignments":0,
        "AcademicReleaseApprovals":0,"RightsClearances":0,"IndependentTeacherApprovals":0,
        "AuthenticatedExactPYQ":0,"RealTargetsHeld":31,"RealTargetsActivated":0,"RealReleaseEligible":0,
        "PermanentRuntimeImplementation":False,"ProductionDatabaseModified":False,"ProductionPromotion":False,
        "DeviceWrites":False,"FreshComprehensiveRegressionExecuted":False,"FullRegressionAccepted":False,
        "FreshJeeEndToEndIsolationTestExecuted":False,"Final7QAcceptance":False,
        "Limits":"Candidate-only inert registration and reserved-ID runtime access; no publication coordinator or release grant. Raw DAO reads for preservation remain internal. No comprehensive/host/E2E acceptance."}
    m=prior=source=clone=want=inv=None
    try:
        print("[1/6] Verify installed ER6 evidence and recursive approved authority.",flush=True)
        m,prior,inv,source,added,reference,old,auth=authority(work/"ER5-Replay")
        m.manifest(KIT,a.expected_manifest)
        result.update(auth)
        result["OriginalTrackedBefore"]=prior.verify_tracked(source,inv,True)
        delta,want,new=exact_plan(m,inv,added)
        require(not (set(new)&set(reference+old)) and len(set(reference+old+new))==75,"Exact focused IDs")
        clone=work/"Candidate"
        print("[2/6] Construct disposable clone, verify exact eight replacements, seven additions and offline toolchain.",flush=True)
        prepare_clone(m,source,clone,inv,added,delta,want)
        m.write(ev/"Candidate-Inventory.json",want);m.write(ev/"Original-Inventory.json",inv)
        m.write(ev/"Runtime-Delta.json",delta)
        m.write(ev/"Exact-Execution-Plan.json",{"Integration":new,"Reference":reference,"Legacy":old,"HistoricalFailures":[m.F1,m.F2],"AnticipatedAdditionalUnresolvedConflict":C})
        result["CandidateTrackedBefore"]=m.check_clone(clone,want)
        tools=m.offline_tools(a,work,ev,prior)
        for idx,(label,ids,hist) in enumerate([("Integration",new,[]),("Reference",reference,[]),("Legacy",old,[m.F1,m.F2])],3):
            print("[%d/6] Execute %s (%d exact native test methods)."%(idx,label,len(ids)),flush=True)
            rr=m.phase(clone,ev,work,label,ids,hist,tools)
            result.update({label+"Executed":rr["Executed"],label+"Passed":rr["Passed"],label+"GradleExit":rr["GradleExit"],label+"ParseErrors":rr["Errors"]})
            # All actual original results retained. Classification is separate.
            if label=="Legacy":
                conflict=classify_legacy(m,ev,rr,old)
                m.write(ev/"Legacy-Contract-Conflict.json",conflict);result.update(conflict)
            else: require(rr["ExactOutcomeAccepted"],label+" not accepted; inspect sealed output")
            require(m.check_clone(clone,want)==480 and prior.verify_tracked(source,inv,True)==473,"Source drift")
            # Clear only generated JUnit output INSIDE the new clone; raw reports already sealed in ev.
            # Each phase has its own test home and exact filters. Leave last generated directory intact.
            if label!="Legacy":
                p=clone/"app/build/test-results/testDebugUnitTest"
                m.no_reparse(p);require(clone.resolve() in p.resolve().parents,"Results escape")
                # Move rather than delete; preserve binary & raw results in disposable work.
                p.rename(work/(label+"-Unfiltered-Generated-Test-Results"))
        require(m.check_clone(clone,want)==480,"Candidate post-run drift")
        m.manifest(KIT,a.expected_manifest)
        _,_,afterinv,aftersource,_,_,_,afterauth=authority(work/"ER5-PostExecution-Replay")
        require(afterinv==inv and aftersource==source and afterauth==auth,"Authority changed")
        result.update(Status=PASS,OriginalTrackedAfter=473,CandidateTrackedAfter=480,UnexpectedCandidateSourceChanges=0,
            FocusedNativeExecuted=75,FocusedNativePassed=72,FocusedNativeFailed=3,
            NewRuntimeIntegrationPassed=12,HistoricalFailuresResolved=0,
            ActualRecoveryGateClosures=0,AcceptedER6ReverifiedAfter=True)
    except Exception as e:
        result["Blocker"]=str(e);print("ER7 BLOCKED: "+str(e),flush=True)
    finally:
        if prior is not None and source is not None:
            try:result["OriginalTrackedAfter"]=prior.verify_tracked(source,inv,True)
            except Exception as e:result["OriginalIntegrityError"]=str(e);result["Status"]=BLOCKED
        if m is not None and clone is not None and clone.exists():
            try:result["CandidateTrackedAfter"]=m.check_clone(clone,want)
            except Exception as e:result["CandidateIntegrityError"]=str(e);result["Status"]=BLOCKED
        if m is not None:
            try:m.manifest(KIT,a.expected_manifest)
            except Exception as e:result["KitIntegrityError"]=str(e);result["Status"]=BLOCKED
    # Even a blocked compile/execution leaves an honest sealed receipt. No install here.
    if m is None:
        print(json.dumps(result,indent=2));return 2
    m.write(ev/"Runtime-Summary.json",result)
    mh=m.create_manifest(ev,"Execution-Evidence-SHA256.csv")
    rr=m.csvrows(ev/"Execution-Evidence-SHA256.csv")
    require(set(m.scan(ev))=={x["RelativePath"] for x in rr}|{"Execution-Evidence-SHA256.csv"},"Evidence set")
    for x in rr: require(m.pin(ev/m.rel(x["RelativePath"]),x["SHA256"]).stat().st_size==int(x["Bytes"]),"Evidence bytes")
    rp=work/"ER7-Run-Receipt.json"
    m.write(rp,{**result,"CreatedUTC":datetime.now(timezone.utc).isoformat(),"ExecutionEvidenceDirectory":str(ev),
        "ExecutionEvidenceManifestSHA256":mh,"RuntimeSummarySHA256":m.digest(ev/"Runtime-Summary.json"),"FinalER7CheckpointCreated":False})
    print("[6/6] Sealed candidate-only evidence; no official checkpoint installed.",flush=True)
    for k,v in result.items(): print(k+" : "+str(v))
    print("Receipt : "+str(rp));print("ReceiptSHA256 : "+m.digest(rp));print("ExecutionEvidenceManifestSHA256 : "+mh)
    return 0 if result["Status"]==PASS else 2

if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("--expected-manifest",required=True)
    p.add_argument("--gradle-home");p.add_argument("--java-home");p.add_argument("--sdk");p.add_argument("--robolectric-dependency-root")
    try: sys.exit(run(p.parse_args()))
    except Exception as e: print("ER7 PREFLIGHT BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
