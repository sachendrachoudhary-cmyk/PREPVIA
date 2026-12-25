"""Rebuild ER4 evidence in a disposable clone from pinned static authorities."""
import argparse,csv,hashlib,json,os,re,shutil,subprocess,sys,tempfile
from pathlib import Path
from collections import Counter
KIT=Path(__file__).resolve().parent
INV="06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB"
ER3M="F0FD5ABDE807FE07073083CF7401AF2E6F851C1DB9A911BFC6B978C9C2DB816C"
P7M="6987D5A7A68DABB4D380F32734D06D90BBA5D000302334A395FB95C4D7FFF491"
def ck(ok,msg):
    if not ok:raise ValueError(msg)
def hashfile(p):
    h=hashlib.sha256()
    with p.open("rb") as f:
        for b in iter(lambda:f.read(1024*1024),b""):h.update(b)
    return h.hexdigest().upper()
def read(p):return json.loads(p.read_text(encoding="utf-8-sig"))
def rows(p):return list(csv.DictReader(p.read_text(encoding="utf-8-sig").splitlines()))
def write(p,o):p.write_bytes((json.dumps(o,indent=2,sort_keys=True,ensure_ascii=False)+"\n").encode())
def reparse(p):return p.is_symlink() or bool(getattr(p.lstat(),"st_file_attributes",0)&0x400)
def rel(p):
    ck(re.fullmatch(r"[A-Za-z0-9._/-]+",p) is not None and all(x not in ("",".","..") for x in p.split("/")),"Unsafe path")
    return Path(*p.split("/"))
def safe_file(root,name,h):
    p=root/rel(name)
    ck(p.is_file() and not any(reparse(q) for q in (p,*p.parents)) and hashfile(p)==h.upper(),"Missing/reparse/hash mismatch "+str(p))
    return p
def authority(root,expected,required):
    manifest=root/"Artifact-Inventory-SHA256.csv"
    ck(hashfile(manifest)==expected,"Authority manifest pin")
    rr=rows(manifest);entries={r["RelativePath"]:r for r in rr}
    ck(len(entries)==len(rr) and len({x.casefold() for x in entries})==len(rr),"Authority duplicate paths")
    for r in rr:
        p=safe_file(root,r["RelativePath"],r["SHA256"]);ck(p.stat().st_size==int(r["Bytes"]),"Authority size mismatch")
    ck(set(required)<=set(entries),"Authority required paths missing")
    return len(rr)
def clone_check(root,inv,exact=False):
    actual=set()
    for path,h in inv.items():safe_file(root,path,h)
    if exact:
        for p in root.rglob("*"):
            ck(not reparse(p),"Reparse in clone")
            if p.is_file():actual.add(p.relative_to(root).as_posix())
        ck(actual==set(inv),"Clone file set changed")
    return len(inv)
def build(source,er3,p7,inventory,out):
    ck(not out.exists(),"Existing output")
    ck(hashfile(inventory)==INV,"Tracked inventory hash")
    inv={r["Path"]:r["SHA256"].upper() for r in rows(inventory)}
    ck(len(inv)==473 and len({k.casefold() for k in inv})==473,"Inventory count")
    ck(authority(er3,ER3M,["Evidence/Target-Contract-31.json","Evidence/Planned-Test-Matrix-45.csv","Evidence/Gate-Plan-9-Carried.json","Evidence/Source-Anchor-Ledger.csv"])==15,"ER3 artifact count")
    ck(authority(p7,P7M,["Evidence/Version-Reviewer-Packets-508.json"])==25,"7P artifact count")
    v=read(p7/"Evidence/Version-Reviewer-Packets-508.json")
    flags=("OriginDecisionGranted","RightsCleared","ScopeDecisionGranted","IndependentTeacherApproved","AcademicReleaseApproved","ExactPYQLabelAuthorized","OriginalLabelAuthorized","EligibilityAuthorized")
    counts=dict(Counter(x["RecordType"] for x in v))
    ck(len(v)==len({x["EvidenceID"] for x in v})==len({x["FingerprintSHA256"] for x in v})==508 and len({x["LogicalQuestionID"] for x in v})==342 and counts=={"HISTORICAL_ORIGINAL":251,"CORRECTION_DRAFT":166,"NEW_ORIGINAL_DRAFT":91},"Prior evidence versions")
    ck(all(all(x[k] is False for k in flags) and type(x["CapacityCredit"]) is int and x["CapacityCredit"]==0 for x in v),"Version-level decision granted")
    ck(all(re.fullmatch(r"[0-9a-fA-F]{64}",x["FingerprintSHA256"]) for x in v),"Fingerprint format")
    g=read(er3/"Evidence/Gate-Plan-9-Carried.json")
    ck({x["GateID"] for x in g}=={f"G{n:02d}" for n in range(1,10)} and len(g)==9 and all(x["GateClosed"] is False and x["DecisionGranted"] is False for x in g),"Gate plan")
    ledger=rows(er3/"Evidence/Source-Anchor-Ledger.csv")
    ck(len(ledger)==40 and len({x["AnchorID"] for x in ledger})==40,"Anchor ledger")
    clone_check(source,inv)
    with tempfile.TemporaryDirectory(prefix="PREPVIA-ER4-Disposable-") as temp:
        clone=Path(temp)/"Candidate-ReadOnly-Clone";clone.mkdir()
        for name,h in inv.items():
            p=safe_file(source,name,h);dst=clone/rel(name);dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(p,dst)
        clone_check(clone,inv,True)
        for a in ledger:
            ck(inv[a["Path"]]==a["SHA256"],"Anchor source pin")
            line=(clone/rel(a["Path"])).read_text(encoding="utf-8-sig").splitlines()[int(a["Line"])-1].strip()
            ck(line==a["ExactLine"],"Anchor text mismatch "+a["AnchorID"])
        cp=subprocess.run([sys.executable,"-B",str(KIT/"Prototype/run_model_tests.py"),"--authority",str(er3/"Evidence"),"--source",str(clone),"--out",str(out)],capture_output=True,text=True,encoding="utf-8",errors="replace")
        print(cp.stdout,flush=True)
        ck(cp.returncode==0,"Model tests failed: "+cp.stderr)
        clone_check(clone,inv,True);clone_check(source,inv)
        # Explicit separate disposition for all four deferred native scenarios.
        deferred=[x for x in read(out/"Model-Test-Results-45.json") if x["Outcome"]=="DEFERRED_NATIVE_NOT_EXECUTED"]
        ck(len(deferred)==4 and {x["ID"] for x in deferred}=={"R41","R42","R43","R44"},"Native deferral wrong")
        write(out/"Deferred-Native-Contracts.json",{"Deferred":deferred,
            "SourceAnchors":[a for a in ledger if a["AnchorID"] in ("A34","A35","A36","A37","A38","A39","A40")],
            "HistoricalExactFailureIDs":["com.example.Phase4AChemistryContentAuditTest::test09_chemistry_assessment_core_integration_audit","com.example.Phase6A5ProductionAISecurityValidationTest::test14_existingAssessmentEngineUntouched"],
            "OriginalTestsModified":False,"FreshNativeExecuted":False,"HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0})
        write(out/"Authority-Hold-Summary.json",{"ER3KitManifestSHA256":ER3M,"Prior7PManifestSHA256":P7M,"VersionPacketSHA256":hashfile(p7/"Evidence/Version-Reviewer-Packets-508.json"),
            "VersionEvidenceRecords":508,"DistinctLogicalLineages":342,"VersionTypeCounts":counts,"VersionFingerprintsUnique":508,
            "GrantedDecisionCounts":{k:sum(x[k] is True for x in v) for k in flags},"NewCapacityCredited":0,"GateCount":9,"GateClosures":0,
            "GateEdges":sum(len(x["PrerequisiteGateIDs"]) for x in g),"HistoricalClaimsCarried":150,"HistoricalWithoutClaim":101})
        write(out/"Clone-Integrity.json",{"TrackedInventorySHA256":INV,"OriginalTrackedBefore":473,"OriginalTrackedAfter":473,
            "DisposableCloneTrackedBefore":473,"DisposableCloneTrackedAfter":473,"DisposableCloneExtraFiles":0,"TrackedSourceDeltas":0,
            "SourceAnchorsVerified":40,"AndroidProjectExecuted":False,"PermanentSourceModified":False,"CloneCopiedToCheckpoint":False})
    ck(not clone.exists(),"Disposable clone not removed")
    summary=read(out/"Model-Summary.json")
    ck(summary["SyntheticScenariosPassed"]==41 and summary["SyntheticScenariosFailed"]==0,"Prototype outcomes")
    authority(er3,ER3M,["Evidence/Target-Contract-31.json"]);authority(p7,P7M,["Evidence/Version-Reviewer-Packets-508.json"])
    return summary
if __name__=="__main__":
    p=argparse.ArgumentParser()
    for k in ("source","er3","p7","inventory","out"):p.add_argument("--"+k,type=Path,required=True)
    a=p.parse_args()
    try:build(a.source,a.er3,a.p7,a.inventory,a.out)
    except Exception as e:print("ER4 BUILD BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
