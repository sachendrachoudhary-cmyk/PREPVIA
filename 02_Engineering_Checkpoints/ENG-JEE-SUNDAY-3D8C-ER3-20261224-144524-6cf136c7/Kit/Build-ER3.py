"""ER3: deterministic design evidence; does not run Android or modify source."""
import argparse, csv, hashlib, json, re, sys
from pathlib import Path

CP = "ENG-JEE-SUNDAY.3D.8C.ER3"
P7 = "ENG-JEE-SUNDAY-3D8C7P-20261224-123219-e01ecb57"
R2 = "ENG-JEE-SUNDAY-3D8C-ER2-20261224-142308-e01ac17b"
R2_RECEIPT = "7DA5CA104E573FA96872DDCE4EC168DA9421EAC02567CCD67A3A4B292D96310A"
R2_MANIFEST = "BFF1F9039B33E15F6D3B13DA6595F46B87E6980E4904754E43EEB30AAB7D293D"
P7_MANIFEST = "6987D5A7A68DABB4D380F32734D06D90BBA5D000302334A395FB95C4D7FFF491"
P7_RECEIPT = "551F74064D4EEFCA99E6910CB920E257BBB842104E2D7640D2C2CF2A94382421"
INVENTORY = "06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB"
ER2_KIT_MANIFEST = "A7FCE3086531010A1B124C3A898761B529A96FDB73D1D31BEB90EB4DA7A43B90"
BASE = "app/src/main/java/com/example/data/"
TEST = "app/src/test/java/com/example/"
REP = BASE+"repository/"
ANCHORS = [
    ("A01",REP+"TeachingEngineRepository.kt","// Activate NEET Physics Foundation (Batches 1, 2 and 3)","Physics seed precedes recovery call"),
    ("A02",REP+"TeachingEngineRepository.kt","// Seed Assessments if not present","Startup call site"),
    ("A03",REP+"TeachingEngineRepository.kt","internal suspend fun seedDefaultAssessmentsIfNonePublished()","Global guard helper"),
    ("A04",REP+"TeachingEngineRepository.kt","if (db.assessmentDao().getAllPublishedAssessmentsSync().isNotEmpty()) return","Defect predicate"),
    ("A05",REP+"TeachingEngineRepository.kt","val defaults = AssessmentSeedData.getDefaultAssessments()","Four providers after guard"),
    ("A06",REP+"TeachingEngineRepository.kt","val safeDefinition = definition.copy(","Count and marks adaptation"),
    ("A07",REP+"TeachingEngineRepository.kt","val insertedRowId = db.assessmentDao().insertAssessmentIfAbsent(safeDefinition)","Unsafe publication path"),
    ("A08",REP+"TeachingEngineRepository.kt","private suspend fun ensureAssessmentQuestionLinks(","Existing repair is distinct"),
    ("A09",REP+"TeachingEngineRepository.kt","definitions are not created by repair","Repair skips missing rows"),
    ("A10",REP+"TeachingEngineRepository.kt","if (selected.size != effectiveDefinition.questionCount)","Existing exact-count link repair"),
    ("A11",REP+"TeachingEngineRepository.kt",".getOrDefault(AssessmentSelectionMode.CURRICULUM)","Legacy mode fallback not acceptable for recovery"),
    ("A12",REP+"TeachingEngineRepository.kt","suspend fun getChaptersForExam(","Canonical route boundary"),
    ("A13",REP+"TeachingEngineRepository.kt","suspend fun getQuestionsForExam(","Question route boundary"),
    ("A14",REP+"TeachingEngineRepository.kt","suspend fun getAssessmentsForExam(","Assessment route boundary"),
    ("A15",REP+"TeachingEngineRepository.kt","Open Sunday exams through Weekly Challenge.","Dedicated Sunday launch"),
    ("A16",REP+"AssessmentEngineService.kt","private suspend fun paper(id: String): Paper","Snapshot or legacy paper"),
    ("A17",REP+"AssessmentEngineService.kt","suspend fun createAssessment(","Generic creation"),
    ("A18",REP+"AssessmentEngineService.kt","isPublished = !rotateForLearner","Legitimate unpublished learner paper"),
    ("A19",REP+"AssessmentEngineService.kt","suspend fun startOrResumeSession(","Direct ID launch"),
    ("A20",REP+"AssessmentEngineService.kt","This practice paper belongs to a different learner.","Learner private paper isolation"),
    ("A21",REP+"AssessmentEngineService.kt","val definition = db.assessmentDao().getAssessmentById(assessmentId)","Direct definition load"),
    ("A22",REP+"AssessmentEngineService.kt","if (linkedQuestions.isEmpty())","Empty-link guard is not release authorization"),
    ("A23",REP+"AssessmentEngineService.kt","Raw mutable mappings are not item-level source approval.","Raw mutable mappings not approved"),
    ("A24",REP+"AssessmentQuestionSelectionService.kt","private suspend fun queryFilteredQuestions(","Generic selection"),
    ("A25",REP+"AssessmentQuestionSelectionService.kt","val idToCheck = (q.conceptId +","Legacy subject fallback"),
    ("A26",REP+"AssessmentQuestionSelectionService.kt","val pyqQuestionIds = pyqMappings.map","Legacy PYQ mapping not exact authority"),
    ("A27",BASE+"local/AssessmentDao.kt","suspend fun getAllPublishedAssessmentsSync()","Published query"),
    ("A28",BASE+"local/AssessmentDao.kt","suspend fun getAssessmentById(","Direct ID lookup"),
    ("A29",BASE+"local/AssessmentDao.kt","suspend fun insertAssessmentIfAbsent(","Collision insert"),
    ("A30",BASE+"ace/AceAssessmentSnapshots.kt","suspend fun capture(id:String","Snapshot capture"),
    ("A31",BASE+"ace/AceAssessmentSnapshots.kt","suspend fun read(id:String","Snapshot read"),
    ("A32",REP+"SundayExamService.kt","val sessionState = assessmentEngineService.startOrResumeSession(","Sunday dedicated start"),
    ("A33",REP+"JeeSundayPaperContract.java","public enum Subject { PHYSICS, CHEMISTRY, MATHEMATICS }","JEE PCM contract"),
    ("A34",TEST+"Phase4AChemistryContentAuditTest.kt","fun test09_chemistry_assessment_core_integration_audit()","Historical failure"),
    ("A35",TEST+"Phase4AChemistryContentAuditTest.kt","Must contain 18 pre-configured Chemistry assessments","Published-row assertion"),
    ("A36",TEST+"Phase6A5ProductionAISecurityValidationTest.kt","fun test14_existingAssessmentEngineUntouched()","Historical failure"),
    ("A37",TEST+"Phase6A5ProductionAISecurityValidationTest.kt","Biology assessments must be present","Published-row assertion"),
    ("A38",TEST+"AssessmentSeedingDataPreservationTest.kt","fun C_missingDefaultDefinitionIsInsertedWithOnlySelectedLinks()","Legacy contract conflict"),
    ("A39",TEST+"AssessmentSeedingDataPreservationTest.kt","assertEquals(expectedQuestionIds.size, inserted.questionCount)","Legacy selected-count expectation"),
    ("A40",TEST+"AssessmentSeedingDataPreservationTest.kt","fun A_unpublishedDefaultCollisionPreservesDefinitionLinksAndLearnerHistory()","Prior history preservation")
]

def check(ok,msg):
    if not ok: raise ValueError(msg)
def digest(p):
    return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def pin(p,h):
    check(p.is_file() and digest(p)==h,"SHA256 mismatch or missing: "+str(p));return p
def read(p):return json.loads(p.read_text(encoding="utf-8-sig"))
def rows(p):return list(csv.DictReader(p.read_text(encoding="utf-8-sig").splitlines()))
def write(p,o):p.write_bytes((json.dumps(o,indent=2,ensure_ascii=False)+"\n").encode("utf-8"))
def csvwrite(p,r):
    with p.open("w",encoding="utf-8",newline="") as f:
        w=csv.DictWriter(f,fieldnames=list(r[0]));w.writeheader();w.writerows(r)
def build(source, er2, p7, design, out):
    check(not out.exists(),"Output already exists")
    pin(er2/"Artifact-Inventory-SHA256.csv",ER2_KIT_MANIFEST)
    pin(p7/"Artifact-Inventory-SHA256.csv",P7_MANIFEST)
    inv={r["Path"]:r["SHA256"].upper() for r in rows(pin(er2/"Tracked-Inventory-473.csv",INVENTORY))}
    check(len(inv)==473,"Tracked source count")
    def verify_sources():
        for path,h in inv.items():pin(source/path,h)
    verify_sources()
    def verified(folder,rel):
        entries={r["RelativePath"]:r for r in rows(folder/"Artifact-Inventory-SHA256.csv")}
        row=entries[rel];p=pin(folder/rel,row["SHA256"]);check(p.stat().st_size==int(row["Bytes"]),"Artifact length mismatch");return p
    original=rows(verified(er2,"Expected-Definitions-31.csv"))
    plans=read(verified(p7,"Evidence/Assessment-Execution-Priority-31.json"))
    gates=read(verified(p7,"Evidence/Approval-Gate-Execution-Plan-9.json"))
    prior=read(verified(p7,"Evidence/Verification-Summary.json"))
    carry={"VersionReviewerPackets":508,"LineageDecisionPackets":342,"ExceptionReviewPackets":51,
        "ConditionalResidualExistingRiskLineages":20,"HistoricalClaimRowsConsolidated":150,
        "OriginUnknownRowsCarried":101,"AssessmentDefinitions":31,"AllocationRows":862,
        "PriorConditionalConservativeResidualNotUnique":33,"MinimumTechnicalShortfallStillOpen":91,
        "NewCapacityCredited":0,"ApprovalGatesClosed":0,"TrackedCandidateFilesBeforeAndAfter":473,
        "JeeSundayStaticSubjects":["PHYSICS","CHEMISTRY","MATHEMATICS"],"HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,
        "VersionTypeCounts":{"CORRECTION_DRAFT":166,"HISTORICAL_ORIGINAL":251,"NEW_ORIGINAL_DRAFT":91}}
    check(all(prior.get(k)==v for k,v in carry.items()),"7P summary carry-forward mismatch")
    check(inv[REP+"JeeSundayPaperContract.java"]==prior["JeeSundayPaperContractSHA256"],"JEE PCM contract pin")
    planmap={x["AssessmentID"]:x for x in plans}
    check(len(original)==len(plans)==len(planmap)==31 and len({r["AssessmentID"] for r in original})==31,"Identity counts")
    check(set(planmap)=={x["AssessmentID"] for x in original},"Identity mismatch")
    check(len(gates)==9 and sum(len(g["PrerequisiteGateIDs"]) for g in gates)==11,"Gate graph")
    check(all(g["PriorGateRecord"]["GateClosed"] is False and g["PriorGateRecord"]["DecisionGranted"] is False for g in gates),"Prior gate not held")
    reg=[]
    full=[]
    for r in original:
        p=planmap[r["AssessmentID"]]
        check(p["StaticExam"]=="NEET" and p["Subject"]==r["CanonicalSubject"] and p["RequestedCountUnchanged"]==int(r["Requested"]) and int(r["MaximumMarks"])==4*int(r["Requested"]),"Definition contract "+r["AssessmentID"])
        check(p["CurrentOpenTechnicalShortfall"]==int(r["MinimumTechnicalShortfallStillOpen"]) and p["EffectiveReleaseEligibleCount"]==0 and p["CapacityCredit"]==0 and p["Activated"] is False and p["RequestedCountChanged"] is False and p["ReleaseDecisionIntake"]["DecisionGranted"] is False,"Eligibility boundary")
        check(r["ActualReleaseApproved"]=="False" and r["Activated"]=="False" and r["NewCapacityCredited"]=="0","Prior hold")
        s=p["PriorAssessmentApprovalGatePlan"]["StaticSeed"]; sp=s["SourcePath"]
        check(sp==r["SeedSourcePath"] and inv[sp]==s["SourceSHA256"],"Seed identity")
        # Bind and parse the individual constructor block, never rely on historical published flag.
        lines=(source/sp).read_text(encoding="utf-8-sig").splitlines()
        hits=[i for i,l in enumerate(lines) if l.strip()==f'id = "{r["AssessmentID"]}",']
        check(len(hits)==1,"Seed ID occurrence")
        n=hits[0];ends=[i for i in range(n+1,len(lines)) if lines[i].strip() in (")", ")," )]
        check(bool(ends) and ends[0]-n<30,"Seed block bound")
        block="\n".join(lines[n:ends[0]])
        def field(k):
            vals=re.findall(r"(?m)^\s*"+re.escape(k)+r"\s*=\s*(.+?)(?:,?\s*//.*|,?)$",block)
            check(len(vals)==1,"Seed field "+k+" "+r["AssessmentID"])
            return vals[0].rstrip(",").strip()
        check(field("questionCount")==r["Requested"] and field("maximumMarks")==r["MaximumMarks"] and field("marksPerQuestion")=="4" and field("negativeMarks")=="1" and field("examType")=='"NEET"' and field("isPublished")=="true","Seed structural contract "+r["AssessmentID"])
        check(field("selectionMode")=="AssessmentSelectionMode."+r["SelectionMode"]+".name" and field("assessmentType")==s["AssessmentType"],"Seed selection/assessment type")
        duration=int(field("durationSeconds"));check(duration>0,"Seed duration")
        # ER2 and 7P line anchors are retained separately; do not infer a remap.
        mapping=p["LegacyMappingHold"]; special=p["SpecialModeHold"]
        reg.append({**r,"StaticExam":"NEET","RequestedCountUnchanged":True,
            "MarksPerQuestion":4,"NegativeMarks":1,"DurationSeconds":duration,"SeedTitleLiteral":field("title"),"ExactSeedIDLine":n+1,"SeedSourceSHA256":s["SourceSHA256"],
            "Prior7PSeedLine":s["SourceLine"],"AssessmentType":s["AssessmentType"],"AllocationMembershipsPlanningOnly":p["AllocationMemberships"],
            "ConditionalResidualNotUnique":p["ConditionalResidualNumericForPlanningSumOnly"],
            "ExactPYQReleaseGapNotCapacity":p["ExactPYQReleaseGapNotCapacity"],
            "LegacyMappingHeld":bool(mapping),"SpecialModeHeld":bool(special),
            "SpecialModeDisposition":special["Disposition"] if special else "-",
            "GrandCoverageHolds":json.dumps(p["GrandCoverageHolds"],ensure_ascii=False,separators=(",",":")),
            "CurrentProposedCatalogState":"HELD","CatalogRegistrationIsRuntimeWrite":False,
            "TargetPresentInAcceptedER2Probe":False,"TargetPublishedInAcceptedER2Probe":False,
            "CurrentRuntimeStateFreshlyChecked":False,"ReleaseEligibleCount":0,"NewSessionAuthorized":False})
        full.append({"ER3Register":reg[-1],"Accepted7PPlanningRecord":p})
    check(sum(int(r["MinimumTechnicalShortfallStillOpen"]) for r in reg)==91,"Deficit")
    check(sum(int(r["MinimumTechnicalShortfallStillOpen"])>0 for r in reg)==10,"Deficit definitions")
    check(sum(r["CanonicalSubject"]=="subj_bio" for r in reg)==13,"Biology")
    check(sum(r["CanonicalSubject"]=="subj_chem" for r in reg)==18,"Chemistry")
    check(sum(r["LegacyMappingHeld"] for r in reg)==9 and sum(r["SpecialModeHeld"] for r in reg)==4,"Special holds")
    check(sum(r["HistoricalDispositionPreserved"]=="TECHNICAL_CAPACITY_ONLY" for r in reg)==17,"Capacity-only")
    check(sum(r["ConditionalResidualNotUnique"] for r in reg)==33 and sum(r["AllocationMembershipsPlanningOnly"] for r in reg)==862,"Membership reconciliation")
    check(sum(r["ExactPYQReleaseGapNotCapacity"] for r in reg)==20,"PYQ gap")
    ledger=[]
    for id,path,fragment,reason in ANCHORS:
        check(path in inv,"Anchor not tracked")
        lines=(source/path).read_text(encoding="utf-8-sig").splitlines()
        hits=[i+1 for i,l in enumerate(lines) if fragment in l]
        check(len(hits)==1,"Nonunique or absent anchor: "+id+" "+str(hits))
        ledger.append({"AnchorID":id,"Path":path,"SHA256":inv[path],"Line":hits[0],"ExactLine":lines[hits[0]-1].strip(),"DesignRelevance":reason})
    testrows=list(csv.DictReader((design/"Planned-Tests.tsv").read_text(encoding="utf-8").splitlines(),delimiter="\t"))
    check(len(testrows)==45 and len({r["ID"] for r in testrows})==45,"Test plan inventory")
    for x in testrows:x["ExecutionStatus"]="NOT_EXECUTED_DESIGN_ONLY"
    state=read(design/"State-Contract.json");check(state["CurrentAuthorizedWriteOperations"]==[] and not state["PermanentImplementationAuthorized"],"State contract authority")
    out.mkdir(parents=True)
    csvwrite(out/"Target-Contract-31.csv",reg)
    write(out/"Target-Contract-31.json",full)
    write(out/"Gate-Plan-9-Carried.json",gates)
    csvwrite(out/"Source-Anchor-Ledger.csv",ledger)
    csvwrite(out/"Planned-Test-Matrix-45.csv",testrows)
    verify_sources()
    summary={
        "Checkpoint":CP,"Status":"RECOVERY_ARCHITECTURE_DESIGN_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE",
        "AcceptedER2ReceiptSHA256":R2_RECEIPT,"AcceptedER2ManifestSHA256":R2_MANIFEST,"Accepted7PReceiptSHA256":P7_RECEIPT,
        "ReferenceAuthorityCopiesChecked":True,"OwnerER2RawXMLReparseRequired":True,
        "TrackedSourceHashesVerifiedBeforeAndAfter":473,"SourceAnchorCount":len(ledger),
        "TargetDefinitions":31,"ChemistryDefinitions":18,"BiologyDefinitions":13,"RequestedCountsPreserved":31,"DurationsAndMarkingSchemesVerified":31,
        "InertCatalogDescriptorsDesigned":31,"CurrentHeldDefinitions":31,"LegacyMappingHolds":9,"SpecialModeHolds":4,
        "TechnicalCapacityOnlyDefinitions":17,"DefinitionsWithBaselineDeficit":10,"MinimumTechnicalShortfallStillOpen":91,
        "ConditionalResidualNotUnique":33,"ExistingRiskLineagesInResidualDefinitions":20,"PYQReleaseGapNotCapacity":20,
        "GrandCoverageMissing":["chap_neural","chap_biodiversity"],"VersionRecordsCarried":508,"LogicalLineagesCarried":342,
        "AllocationMembershipsPlanningOnly":862,"HistoricalExceptionRows":51,"NewOriginalDraftsCarried":91,
        "HistoricalClaimsCarried":150,"UnknownOriginLineagesCarried":101,"JeeSundayPaperContractSHA256":prior["JeeSundayPaperContractSHA256"],"PlannedTests":len(testrows),"FreshTestsExecuted":0,"TargetedNativeAccepted":503,"HostAccepted":444,
        "HistoricalComprehensivePassed":1600,"HistoricalComprehensiveExpected":1602,"ComprehensiveRegressionAccepted":False,
        "HistoricalFailuresUnresolved":2,"HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,
        "ApprovalGatesCarried":9,"ApprovalGatesClosed":0,"RightsClearances":0,"TeacherApprovals":0,"AcademicReleaseApprovals":0,
        "NewCapacityCredited":0,"AssessmentCountChanged":False,"EligibilityAuthorized":False,"Activated":0,
        "PermanentRuntimeModified":False,"ProductionDatabaseModified":False,"ProductionPromotion":False,
        "Final7QAcceptance":False,"JeeSundayStaticSubjects":["PHYSICS","CHEMISTRY","MATHEMATICS"],
        "JeeSundayFreshIsolationTestExecuted":False,
        "Limit":"Read-only design and static reproduction only; no real runtime, fresh tests, implementation, reviewer assignment, decisions or release. Owner must reparse ER2 installed raw XML and verify prior authorities."
    }
    write(out/"Design-Summary.json",summary)
    return summary

if __name__=="__main__":
    p=argparse.ArgumentParser()
    for k in ("source","er2","p7","design","out"):p.add_argument("--"+k,type=Path,required=True)
    a=p.parse_args()
    try:print(json.dumps(build(a.source,a.er2,a.p7,a.design,a.out),ensure_ascii=False))
    except Exception as ex:print("ER3 BUILD BLOCKED: "+str(ex),file=sys.stderr);sys.exit(2)
