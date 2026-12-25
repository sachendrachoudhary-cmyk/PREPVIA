"""Deterministic native test-preparation artifacts only. Does not compile or execute Android."""
import argparse,csv,hashlib,json,re,sys
from pathlib import Path
from collections import Counter
KIT=Path(__file__).resolve().parent
CP="ENG-JEE-SUNDAY.3D.8C.ER5"
R3M="F0FD5ABDE807FE07073083CF7401AF2E6F851C1DB9A911BFC6B978C9C2DB816C"
R4M="A516E3B0CC1DC6F968D043762C767DE2A3B12AC72A501D775F7E7127DE36C65A"
INVM="06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB"
D="app/src/main/java/com/example/"
T="app/src/test/java/com/example/"
F1="com.example.Phase4AChemistryContentAuditTest::test09_chemistry_assessment_core_integration_audit"
F2="com.example.Phase6A5ProductionAISecurityValidationTest::test14_existingAssessmentEngineUntouched"
MAN="Artifact-Inventory-SHA256.csv"
def need(x,msg):
    if not x: raise ValueError(msg)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def read(p):return json.loads(p.read_text(encoding="utf-8-sig"))
def rows(p,delim=","):return list(csv.DictReader(p.read_text(encoding="utf-8-sig").splitlines(),delimiter=delim))
def jp(p,o):p.write_bytes((json.dumps(o,indent=2,sort_keys=True,ensure_ascii=False)+"\n").encode())
def cp(p,rs):
    need(bool(rs),"Empty CSV "+str(p))
    with p.open("x",encoding="utf-8",newline="") as f:
        w=csv.DictWriter(f,fieldnames=list(rs[0]));w.writeheader();w.writerows(rs)
def pin(p,s):need(p.is_file() and sha(p)==s,"Hash mismatch "+str(p))
def safe(s):
    need(re.fullmatch(r"[A-Za-z0-9._/-]+",s) and all(t not in ("",".","..") for t in s.split("/")),"Unsafe path "+s);return Path(*s.split("/"))
def checkkit(root,h):
    pin(root/MAN,h)
    rs=rows(root/MAN)
    paths={x["RelativePath"] for x in rs}
    need(len(paths)==len(rs)==len({x.casefold() for x in paths}),"Duplicate manifest path")
    # Exact set, with read-only local preparation copies as inputs.
    need({x.relative_to(root).as_posix() for x in root.rglob("*") if x.is_file()}==paths|{MAN},"Kit set mismatch "+str(root))
    for r in rs:
        p=root/safe(r["RelativePath"])
        need(not p.is_symlink() and p.stat().st_size==int(r["Bytes"]),"Invalid kit file "+str(p))
        pin(p,r["SHA256"])
    return len(rs)
def verify_source(src,inv):
    pin(inv,INVM)
    rr=rows(inv); idx={x["Path"]:x["SHA256"].upper() for x in rr}
    need(len(idx)==len(rr)==473 and len({k.casefold() for k in idx})==473,"Tracked inventory size")
    for k,h in idx.items():pin(src/safe(k),h)
    return idx
def lines(src,p):return (src/p).read_text(encoding="utf-8-sig").splitlines()
# Anchors are deliberately specific; all matches retained, no claims that this scan is exhaustive.
repo=D+"data/repository/TeachingEngineRepository.kt"
eng=D+"data/repository/AssessmentEngineService.kt"
sel=D+"data/repository/AssessmentQuestionSelectionService.kt"
dao=D+"data/local/AssessmentDao.kt"
models=D+"data/model/AssessmentModels.kt"
snap=D+"data/ace/AceAssessmentSnapshots.kt"
sunday=D+"data/repository/SundayExamService.kt"
jee=D+"data/repository/JeeSundayPaperContract.java"
view=D+"ui/viewmodel/TeachingEngineViewModel.kt"
db=D+"data/local/AppDatabase.kt"
seedproviders=[D+"data/seed/"+name+".kt" for name in ("AssessmentSeedData","ChemistryBatch1SeedData","ChemistryBatch2SeedData","ChemistryBatch3SeedData")]
anchors=[
(repo,"seedDefaultAssessmentsIfNonePublished()","startup call and original seed guard entry"),
(repo,"getAllPublishedAssessmentsSync().isNotEmpty()","global guard defect; leave unmodified in test-only step"),
(repo,"questionCount = count,","legacy shrink risk"),
(repo,"insertAssessmentIfAbsent(safeDefinition)","existing collision behavior"),
(repo,"fun startAssessment(","generic route entry"),
(repo,"getExamForAssessment(assessmentId) == null","dedicated Sunday route guard"),
(repo,"fun createAssessment(","repository generic creation"),
(eng,"private suspend fun paper(","snapshot or live fallback"),
(eng,"snapshotStore.read(id)","snapshot validation entry"),
(eng,"fun createAssessment(","generic creation entry"),
(eng,"val actualCount = selectedQuestions.size","generic actual-count behavior retained for non-target"),
(eng,"db.assessmentDao().insertAssessment(definition)","ABORT definition in transaction"),
(eng,"snapshotStore.capture(assessmentId, definition.createdAt)","existing snapshot capture"),
(eng,"fun startOrResumeSession(","direct ID engine entry"),
(eng,"learnerAssessmentPrefix(studentId)","learner ownership prefix"),
(eng,"getAssessmentById(assessmentId)","direct ID lookup (not publication check)"),
(eng,"val loadedPaper = paper(assessmentId)","load before creating session"),
(eng,"db.assessmentDao().insertSession(newSession)","session write"),
(sel,"fun selectQuestions(","generic selector"),
(sel,"idToCheck.contains(","substring inference forbidden in recovery"),
(sel,".take(targetCount)","existing bounded selection not strict proof"),
(dao,"getAllPublishedAssessmentsSync()","visible listing only"),
(dao,"getAssessmentById(assessmentId:","direct ID DAO"),
(dao,"OnConflictStrategy.ABORT","strict definition/session insert"),
(dao,"OnConflictStrategy.IGNORE","conditional definition and link insert; readback mandatory"),
(dao,"deleteQuestionsForAssessment(","destructive link delete prohibited for recovery"),
(models,'tableName = "assessment_definitions"',"Room definition schema"),
(models,'Index(value = ["assessmentId", "questionId"], unique = true)',"unique membership pair"),
(models,"val isPublished: Boolean = true","explicit false in synthetic transaction fixture"),
(snap,"suspend fun capture(","actual snapshot store capture"),
(snap,"getEligiblePublishedQuestionsSync()","snapshot eligibility query (synthetic fixtures only)"),
(snap,"Existing sessions cannot be retroactively certified","no history recertification"),
(snap,"Snapshot fingerprint mismatch","actual snapshot digest readback"),
(snap,"Dedicated JEE V2 paper cannot enter legacy snapshot engine","typed isolation"),
(snap,"opts.count { it.isCorrect }==1","unique option text/labels/key"),
(db,"version = 17,","current schema 17, no migration in test-only work"),
(db,"fun getDatabase(context: Context)","production singleton prohibited in recovery fixtures"),
(sunday,"assessmentEngineService.createAssessment(","dedicated existing Sunday creation"),
(sunday,"assessmentEngineService.startOrResumeSession(","dedicated existing Sunday start"),
(jee,"public enum Subject { PHYSICS, CHEMISTRY, MATHEMATICS }","static JEE typed PCM contract"),
(jee,"public static int validateStructure(","native typed validator"),
(view,"repository.startAssessment(","view-model launch/resume callers"),
(view,"repository.createAssessment(","view-model generic create callers"),
(D+"data/local/Daos.kt","getEligiblePublishedQuestionsSync()","native MCQ eligibility lookup"),
("app/build.gradle.kts","testOptions { unitTests","native Android resources in host unit test"),
(T+"PrepviaMissingAssessmentRecoveryPlanProbeTest.kt","Room.inMemoryDatabaseBuilder","existing in-memory Room pattern"),
(T+"PrepviaMissingAssessmentRecoveryPlanProbeTest.kt","@Config(sdk = [34])","existing API 34 fixture config"),
(T+"AssessmentSeedingDataPreservationTest.kt","@Config(sdk = [36])","historical API 36 fixture config"),
(T+"AssessmentSeedingDataPreservationTest.kt","assertEquals(expectedQuestionIds.size, inserted.questionCount)","legacy C contract conflict"),
(T+"Phase4AChemistryContentAuditTest.kt","18, assessments.size","exact original test09 assertion"),
(T+"Phase6A5ProductionAISecurityValidationTest.kt","Biology assessments must be present","exact original test14 assertion")
]+[(p,"fun getDefaultAssessments()","actual seed metadata provider (read-only)") for p in seedproviders]
def build(source,er3,er4,inventory,out):
    inv=verify_source(source,inventory)
    n3=checkkit(er3,R3M);n4=checkkit(er4,R4M)
    base3=read(er3/"Evidence/Design-Summary.json");base4=read(er4/"Evidence/Model-Summary.json")
    held=read(er4/"Evidence/Real-Held-Decisions-31.json")
    targets=read(er3/"Evidence/Target-Contract-31.json")
    result=read(er4/"Evidence/Model-Test-Results-45.json")
    gates=read(er3/"Evidence/Gate-Plan-9-Carried.json")
    auth=read(er4/"Evidence/Authority-Hold-Summary.json")
    gateids={x["GateID"] for x in gates}
    need(len(gates)==9 and gateids=={f"G{i:02d}" for i in range(1,10)},"Gate identity")
    edges=[(x["GateID"],d) for x in gates for d in x["PrerequisiteGateIDs"]]
    need(len(edges)==len(set(edges))==11 and all(a!=b and b in gateids for a,b in edges),"Gate prerequisite edges")
    need(all(x["GateClosed"] is False and x["DecisionGranted"] is False and x["ClosureDecisionIntake"]["DecisionGranted"] is False for x in gates),"Gate unexpectedly closed")
    need(auth["GateClosures"]==0 and auth["GateCount"]==9 and auth["GateEdges"]==11 and all(v==0 for v in auth["GrantedDecisionCounts"].values()),"ER4 actual authority hold")
    need(auth["VersionEvidenceRecords"]==508 and auth["DistinctLogicalLineages"]==342 and auth["HistoricalClaimsCarried"]==150 and auth["NewCapacityCredited"]==0,"ER4 evidence record counts")
    orig=rows(er3/"Evidence/Planned-Test-Matrix-45.csv")
    ids=[f"R{i:02d}" for i in range(1,46)]
    need([x["ID"] for x in orig]==ids and [x["ID"] for x in result]==ids,"Scenario ordering")
    defer={"R41","R42","R43","R44"}
    need(all(r["Outcome"]==("DEFERRED_NATIVE_NOT_EXECUTED" if r["ID"] in defer else "PASS_SYNTHETIC_MODEL") for r in result),"ER4 model scope")
    need(base4["SyntheticScenariosPassed"]==41 and base4["RealTargetsHeld"]==31 and base4["RealWrites"]==0 and base4["FreshAndroidTestsExecuted"]==0,"ER4 evidence")
    reg=[x["ER3Register"] for x in targets];hidx={x["AssessmentID"]:x for x in held}
    need(len(reg)==len(hidx)==len(held)==31 and {x["AssessmentID"] for x in reg}==set(hidx),"Target identities")
    contracts=[]
    for r in reg:
        h=hidx[r["AssessmentID"]]
        need(h["State"]=="HELD" and h["Eligible"]==h["Writes"]==h["CapacityCredit"]==0 and h["Activated"] is False,"Unheld target")
        need(int(r["Requested"])==h["Requested"] and int(r["MaximumMarks"])==h["MaximumMarks"] and r["DurationSeconds"]==h["DurationSeconds"],"Target contract mismatch")
        need(int(r["Requested"])*r["MarksPerQuestion"]==int(r["MaximumMarks"]) and r["StaticExam"]=="NEET","Count/mark/exam")
        contracts.append({**r,"ER4HoldReasons":h["ReasonCodes"],"ER5NativePlanOnly":True,"Eligible":0,"RuntimeWriteAuthorized":False})
    need(sum(x["MinimumTechnicalShortfallStillOpen"] for x in held)==91 and sum(x["MinimumTechnicalShortfallStillOpen"]>0 for x in held)==10,"Deficit carry")
    hist=KIT/"Plan/Historical-Expected-Comprehensive-Test-IDs.csv";actual=KIT/"Plan/Historical-Verified-Test-Results.csv"
    pin(hist,"CAF126D58D89574CBEF809C5A44BF466276FE3906C91C9325CE7F14E7122035A")
    pin(actual,"87BA5A46C33291B5455FA650F1DE08F1946C08101AE7500969935EADA0CDB873")
    historical=lambda x:x["Class"]+"::"+x["Test"]
    hr=rows(hist);ar=rows(actual);hids={historical(x) for x in hr}
    need(len(hids)==len(hr)==len(ar)==1602 and {historical(x) for x in ar}==hids,"Historical exact IDs")
    need(Counter(x["Outcome"] for x in ar)=={"PASS":1600,"FAIL":2} and {historical(x) for x in ar if x["Outcome"]=="FAIL"}=={F1,F2},"Historical failures")
    need(sum(x["TargetedNative"]=="YES" for x in hr)==503,"Targeted native exact membership")
    native=rows(KIT/"Plan/Native-Cases.tsv","\t")
    plan={x["ID"]:x for x in native}
    need(len(native)==len(plan)==41 and set(plan)==set(ids)-defer,"Native plan completeness")
    newids={f"com.example.{x['Class']}::{x['Method']}" for x in native}
    need(len(newids)==41 and not newids&hids,"Native ID collision")
    cl=sorted({x["Class"] for x in native})
    need(len(cl)==4,"Test classes")
    whitelist=[]
    for name in cl+["ER6RecoveryTestSupport"]:
        p=T+name+".kt"
        need(p not in inv and not (source/p).exists(),"Reserved test path collision: "+p)
        whitelist.append({"Path":p,"AllowedChange":"ADD_ONLY_AFTER_SEPARATE_CTO_AUTHORIZATION","Contents":"Test-only helpers/fixtures; never main/runtime" if name.endswith("Support") else "Only explicitly registered native test cases","Scope":"DISPOSABLE_CLONE_ONLY","CurrentExists":False})
    # Extract exact original legacy/companion methods from pinned source (no tests may be edited).
    suites=["AssessmentSeedingDataPreservationTest","PrepviaAssessmentExamRoutingRegressionTest","PrepviaNeetBiologyIsolationRegressionTest"]
    legacy={}
    for s in suites:
        p=T+s+".kt";need(p in inv,"Missing suite")
        pattern=r"\bfun\s+([A-O]_[A-Za-z0-9_]+)\s*\(" if s==suites[0] else r"@Test\s+fun\s+([A-Za-z0-9_]+)\s*\("
        methods=re.findall(pattern,"\n".join(lines(source,p)))
        legacy[s]=["com.example."+s+"::"+m for m in methods]
    need(len(legacy[suites[0]])==15 and [x.split("::")[1][0] for x in legacy[suites[0]]]==list("ABCDEFGHIJKLMNO"),"Legacy exact A-O")
    need(sum(len(legacy[x]) for x in suites[1:])==5,"Existing isolation suite membership")
    need({k for v in legacy.values() for k in v}<=hids,"Historical companion IDs")
    merged=[]
    for o,p in zip(orig,result):
        i=o["ID"]; row={"ID":i,"PriorStage":o["Stage"],"PriorScenario":o["Scenario"],"PriorRequiredOutcome":o["Required outcome"],"ER4Outcome":p["Outcome"]}
        if i in plan:
            a=plan[i];row.update({"ExactPlannedTestIDs":"com.example."+a["Class"]+"::"+a["Method"],"Layer":a["Layer"],"FixtureOperation":a["Fixture and operation"],"NativeOracle":a["Additional native oracle"],"ExecutionStatus":"PLANNED_TEST_NOT_WRITTEN_NOT_EXECUTED"})
        else:
            tests={ "R41":F1,"R42":F2,"R43":";".join(legacy[suites[0]]),"R44":"Pinned 1602 historical exact IDs + 41 proposed IDs; separate host ledger 444"}[i]
            row.update({"ExactPlannedTestIDs":tests,"Layer":"BASELINE_CHARACTERIZATION" if i!="R44" else "FULL_REGRESSION_LATER","FixtureOperation":"Original source untouched; run in separately authorized clone; inspect raw XML. R43 companion suites listed separately." if i!="R44" else "Native exact ID set comparison; host separately using accepted authority; no exclusions; no fresh execution in ER5.","NativeOracle":o["Required outcome"],"ExecutionStatus":"DEFERRED_EXISTING_NATIVE_NOT_EXECUTED"})
        merged.append(row)
    anchorrows=[]
    for i,(p,needle,purpose) in enumerate(anchors,1):
        need(p in inv,"Anchor not tracked "+p)
        matches=[(n,x.strip()) for n,x in enumerate(lines(source,p),1) if needle in x]
        need(matches,"Missing anchor "+p+" : "+needle)
        for n,x in matches:anchorrows.append({"AnchorID":f"N{i:02d}","Path":p,"SHA256":inv[p],"Line":n,"ExactLine":x,"DesignRelevance":purpose})
    callrows=[]
    tokens=re.compile(r"\b(?:seedDefaultAssessmentsIfNonePublished|startOrResumeSession|startAssessment|createAssessment|getAssessmentById|getAllPublishedAssessmentsSync|getAllPublishedAssessments|getAssessmentsForSubject|getAssessmentsForChapter)\s*\(")
    for p,h in sorted(inv.items()):
        if p.startswith(D) and p.endswith((".kt",".java")):
            for n,x in enumerate(lines(source,p),1):
                if tokens.search(x):callrows.append({"Path":p,"SHA256":h,"Line":n,"ExactLine":x.strip(),"Scope":"STATIC_LITERAL_MATCH_NOT_COMPLETE_CALL_GRAPH"})
    need(len(callrows)>30,"Access scan too small")
    future=[repo,eng,sel,dao,models,snap,db,sunday,jee,view]
    boundary=[{"Path":p,"SHA256":inv[p],"ER5Action":"READ_ONLY","ER6InitialAction":"NO_MAIN_SOURCE_CHANGES","LaterIntegrationScope":"Separate authorization required; review corresponding source anchors and call sites"} for p in future]
    # Future execution only, no script provided that can launch it now.
    filters=[k.replace("::",".") for k in sorted(newids)]
    basefilters=[k.replace("::",".") for k in [F1,F2,*legacy[suites[0]],*legacy[suites[1]],*legacy[suites[2]]]]
    args=[":app:testDebugUnitTest","--offline","--rerun-tasks","--console=plain","--no-configuration-cache","--no-build-cache","--no-daemon","-Porg.gradle.java.installations.auto-download=false","-PPREPVIA_DEV_BUILD=false","-PPREPVIA_GOOGLE_SIGN_IN_ENABLED=false","-PPREPVIA_COUPON_TEST_PUBLIC_KEY=","-PPREPVIA_FIREBASE_PROJECT_ID=","-PPREPVIA_GATEWAY_DEVELOPMENT_URL=http://10.0.2.2:8080/v1/ai","-PPREPVIA_GATEWAY_STAGING_URL=","-PPREPVIA_GATEWAY_PRODUCTION_URL=","--init-script","<verified future absolute path to ER6-test.init.gradle>"]
    cmd={"Status":"PLANNING_ONLY_NOT_EXECUTABLE_AUTHORITY","Gradle":"Explicit verified local Gradle 9.3.1 executable; no wrapper downloads","WorkingDirectory":"Fresh isolated disposable clone; never original or production","BaseArguments":args,"OriginalCharacterizationFilters":basefilters,"ProposedNativeExactFilters":filters,"Invocation":"For each filter append --tests <exact class.method>. Separate run and XML directory for each batch; no filters for full ledger later.","ExpectedFullNativeCountIfOnly41Additions":1643,"OriginalCount":1602,"OriginalTargetedSubset":503,"HostCountSeparate":444,"ExpectedReport":"Actual cases and XML hashes, exact ID comparisons, exit codes; never mask failures; no build/install/device task","OfflineDependencyEnv":"PREPVIA_ER6_ROBOLECTRIC_DIR points to verified local SDK jars; use disposable GRADLE_USER_HOME and sanitized environment; no real credentials"}
    out.mkdir()
    jp(out/"Target-ReadOnly-Contract-31.json",contracts)
    jp(out/"Gate-Execution-Holds-9.json",{"PriorGateRecords":gates,"PriorER4AuthorityHoldSummary":auth,"ER5GateClosuresGranted":0,"ER5Scope":"Engineering design only; no approval or gate closure.","ER5NativeTestSupport":"R45 planned, not executed; actual decisions required independently."})
    cp(out/"Native-Test-Execution-Matrix-45.csv",merged)
    cp(out/"Source-Anchor-Ledger.csv",anchorrows)
    cp(out/"Static-Access-Call-Site-Ledger.csv",callrows)
    cp(out/"Future-Clone-AddOnly-Whitelist.csv",whitelist)
    cp(out/"Runtime-Change-Prohibition-Ledger.csv",boundary)
    jp(out/"Existing-Test-Characterization-Register.json",{"HistoricalFailureIDs":[F1,F2],"Legacy15":legacy[suites[0]],"CompanionIsolation5":{s:legacy[s] for s in suites[1:]},"FreshNativeExecuted":False,"CharacterizationExactCount":22,"HistoricalNativePass":1600,"HistoricalNativeTotal":1602,"HistoricalTargetedExactIDs":503,"HostCountSeparate":444,"FixtureLimit":"Existing tests may use temporary on-disk databases; isolate and never touch owner data."})
    jp(out/"Future-Native-Command-Plan.json",cmd)
    need(verify_source(source,inventory)==inv,"Tracked source drift after")
    checkkit(er3,R3M);checkkit(er4,R4M)
    summary={"Checkpoint":CP,"Status":"NATIVE_INTEGRATION_DESIGN_AND_TEST_PREPARATION_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE",
             "ER3ReferenceManifestRows":n3,"ER4ReferenceManifestRows":n4,"TrackedSourcesBeforeAndAfter":473,"TrackedSourceDeltas":0,
             "SourceAnchorRows":len(anchorrows),"StaticAccessCallSiteRows":len(callrows),"RuntimeBoundariesReadOnly":len(boundary),
             "TargetDefinitions":31,"RequestedCountMarkDurationContractsPreserved":31,"RealTargetsHeld":31,"ChemistryDefinitions":18,"BiologyDefinitions":13,
             "PriorER4SyntheticPassed":41,"PriorER4SyntheticFailed":0,"ER3ScenarioRowsCarried":45,"NewNativeTestIDsPlanned":41,"DeferredNativeScenarios":4,"ProposedTestOnlyFiles":5,"ProposedTestClasses":4,"ProposedTestIDsColliding":0,
             "OriginalLegacyTestsPlanned":15,"OriginalFailureTestsPlanned":2,"OriginalCompanionIsolationTestsPlanned":5,"HistoricalExactTestIDs":1602,"ExpectedFullNativeIfOnlyProposedAdditions":1643,
             "TargetedNativePreviouslyAccepted":503,"HostPreviouslyAccepted":444,"HistoricalPassed":1600,"HistoricalExpected":1602,"HistoricalFailuresUnresolved":2,"HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,"HistoricalFailureIDs":[F1,F2],
             "FreshAndroidTestsExecuted":0,"FreshGradleExecuted":False,"FreshNativeRegressionExecuted":False,"FullRegressionAccepted":False,
             "VersionEvidenceRecordsCarried":508,"LogicalLineagesCarried":342,"AllocationRowsCarried":862,"HistoricalClaimsCarried":150,"OriginalDraftsCarried":91,"LegacyMappingHolds":9,"SpecialModeHolds":4,"BaselineDeficitDefinitions":10,"MinimumTechnicalShortfallStillOpen":91,"ConditionalResidualNotUnique":33,"PYQReleaseGapNotCapacity":20,"GrandCoverageMissing":base3["GrandCoverageMissing"],
             "NewCapacityCredited":0,"ApprovalGatesCarried":9,"GatePrerequisiteEdgesCarried":11,"ApprovalGatesClosed":0,"RightsClearances":0,"TeacherApprovals":0,"AcademicReleaseApprovals":0,"ActualReviewerAssignments":0,"AuthenticatedExactPYQ":0,"RealReleaseEligible":0,"RealWrites":0,
             "JeeSundayStaticSubjects":base3["JeeSundayStaticSubjects"],"JeeSundayPaperContractSHA256":inv[jee],"JeeSundayFreshEndToEndIsolationTestExecuted":False,"NewDraftsAssignedToJeeSunday":0,
             "PermanentRuntimeImplementation":False,"NativeTestSourcesWritten":False,"ProductionDatabaseModified":False,"AssessmentCountChanged":False,"Activated":0,"ProductionPromotion":False,"Final7QAcceptance":False,
             "Limits":"Static design and planned exact test identities only. No Kotlin or Android tests implemented or run. Prior model passes are not native passes. Native adapter test-only, not production route enforcement. Owner must replay ER4/earlier authority and verify receipts; no permanent implementation, release or approval."}
    jp(out/"Design-Summary.json",summary);print(json.dumps(summary,sort_keys=True))
if __name__=="__main__":
    p=argparse.ArgumentParser()
    for k in ("source","er3","er4","inventory","out"):p.add_argument("--"+k,type=Path,required=True)
    a=p.parse_args()
    try:build(a.source,a.er3,a.er4,a.inventory,a.out)
    except Exception as e:print("ER5 PREPARATION BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
