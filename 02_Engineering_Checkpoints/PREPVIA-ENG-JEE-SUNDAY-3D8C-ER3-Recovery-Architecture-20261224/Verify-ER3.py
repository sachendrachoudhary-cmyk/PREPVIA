"""Owner-only verification and optional evidence-only installation of ER3.
Never executes Gradle, Android, app code, database, or a runtime correction.
"""
import argparse,csv,hashlib,importlib.util,json,os,re,shutil,subprocess,sys,tempfile,uuid
from pathlib import Path
from datetime import datetime,timezone

CP="ENG-JEE-SUNDAY.3D.8C.ER3"
R2="ENG-JEE-SUNDAY-3D8C-ER2-20261224-142308-e01ac17b"
R2R="7DA5CA104E573FA96872DDCE4EC168DA9421EAC02567CCD67A3A4B292D96310A"
R2M="BFF1F9039B33E15F6D3B13DA6595F46B87E6980E4904754E43EEB30AAB7D293D"
R2KIT="A7FCE3086531010A1B124C3A898761B529A96FDB73D1D31BEB90EB4DA7A43B90"
RUNNER="8C3A8CB4FCEFDC3720FBC7A05945FFCCD53D9DBBE011709409495E2BF2E078AA"
INSTALLER="CB05DF5EFEEECE76101BE3097F0EDC88907E32CABCA19F3CBCBA24E1CF6F55EA"
P7="ENG-JEE-SUNDAY-3D8C7P-20261224-123219-e01ecb57"
P7R="551F74064D4EEFCA99E6910CB920E257BBB842104E2D7640D2C2CF2A94382421"
P7M="6987D5A7A68DABB4D380F32734D06D90BBA5D000302334A395FB95C4D7FFF491"
RUNR="AB5396A3BFB07CA083F14F486D738C0B17D12BBCA48D06FAD408BFCFFE95F44B"
RUNM="9628A62EE31EB7BE0B91511EC2D4BC7A9CCD33CA5E76C1DDC097557E91DEB1E7"
VERIFY="ER3_DESIGN_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE"
INSTALLED="ER3_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE"
KIT=Path(__file__).resolve().parent
ROOT=Path(r"D:\PREPVIA\02_Engineering_Checkpoints")
MANIFEST="Artifact-Inventory-SHA256.csv"
def require(ok,msg):
    if not ok: raise ValueError(msg)
def digest(p):
    h=hashlib.sha256()
    with p.open("rb") as f:
        for b in iter(lambda:f.read(1024*1024),b""):h.update(b)
    return h.hexdigest().upper()
def reparse(p):
    return p.is_symlink() or bool(getattr(p.lstat(),"st_file_attributes",0)&0x400)
def assert_no_reparse(p):
    for q in (p,*p.parents):
        require(not reparse(q),"Reparse/symlink: "+str(q))
def pin(p,h):
    require(re.fullmatch(r"[0-9A-Fa-f]{64}",h) is not None,"Malformed SHA256")
    require(p.is_file() and not reparse(p) and digest(p)==h.upper(),"SHA256 mismatch or missing: "+str(p));return p
def read(p):return json.loads(p.read_text(encoding="utf-8-sig"))
def write(p,o):
    with p.open("xb") as f:f.write((json.dumps(o,indent=2,ensure_ascii=False)+"\n").encode("utf-8"))
def rel(s):
    require(re.fullmatch(r"[A-Za-z0-9._/-]+",s) and all(t not in ("",".","..") for t in s.split("/")),"Unsafe relative path: "+s)
    return Path(*s.split("/"))
def manifest(folder,h,receipt=None):
    require(folder.is_dir(),"Missing folder: "+str(folder));assert_no_reparse(folder)
    mp=pin(folder/MANIFEST,h)
    rr=list(csv.DictReader(mp.read_text(encoding="utf-8-sig").splitlines()))
    expected={r["RelativePath"] for r in rr}
    require(len(rr)==len(expected)==len({s.casefold() for s in expected}),"Manifest duplicate paths")
    found=set()
    for p in folder.rglob("*"):
        require(not reparse(p),"Reparse entry "+str(p))
        if p.is_file():found.add(p.relative_to(folder).as_posix())
    require(found==expected|{MANIFEST}|({receipt} if receipt else set()),"Manifest file-set mismatch "+str(folder))
    for r in rr:require(pin(folder/rel(r["RelativePath"]),r["SHA256"]).stat().st_size==int(r["Bytes"]),"Byte length mismatch")
    return rr
def import_verified(name,p,h):
    pin(p,h);sys.dont_write_bytecode=True
    spec=importlib.util.spec_from_file_location(name,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
def same_files(a,b):
    def data(d):
        require(d.is_dir(),"Missing evidence directory")
        out={}
        for p in d.rglob("*"):
            require(not reparse(p),"Reparse in evidence")
            if p.is_file():out[p.relative_to(d).as_posix()]=digest(p)
        return out
    x=data(a);y=data(b);require(x==y,"Regenerated evidence mismatch");return len(x)
def create_inventory(folder):
    p=folder/MANIFEST
    paths=sorted((x for x in folder.rglob("*") if x.is_file()),key=lambda x:x.relative_to(folder).as_posix())
    with p.open("x",encoding="utf-8",newline="") as f:
        w=csv.writer(f);w.writerow(["RelativePath","Bytes","SHA256"])
        for x in paths:w.writerow([x.relative_to(folder).as_posix(),x.stat().st_size,digest(x)])
    return digest(p)
def authority(work):
    rfolder=ROOT/R2; rname="PREPVIA-ER2-Receipt-"+R2+".json"
    receipt=read(pin(rfolder/rname,R2R));rows=manifest(rfolder,R2M,rname)
    expected={"Status":"ER2_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE",
              "OwnerCheckpointManifestSHA256":R2M,"RunReceiptSHA256":RUNR,
              "ExecutionEvidenceManifestSHA256":RUNM,"OriginalTrackedAfter":473,
              "OriginalHistoricalTestsReproduced":2,"HistoricalFailureExecutions":4,"DiagnosticTestPassed":1,
              "GuardReturnObservations":3,"ActualNEETPhysicsRowsAtEachGuard":20,"MissingDefinitionsFresh":31,
              "HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,"NewCapacityCredited":0,
              "MinimumTechnicalShortfallStillOpen":91,"ApprovalGatesClosed":0,"Final7QAcceptance":False,
              "PermanentRuntimeModified":False,"ProductionPromotion":False,"FreshComprehensiveRegressionExecuted":False}
    require(all(type(receipt.get(k)) is type(v) and receipt[k]==v for k,v in expected.items()),"ER2 owner receipt status/limits changed")
    er2=rfolder/"Kit";require(len(manifest(er2,R2KIT))==12,"ER2 kit artifact count")
    # Import only exact accepted code already bound by outer and inner manifests.
    i=import_verified("accepted_er2_installer",rfolder/"Install-ER2-Evidence-20261224.py",INSTALLER)
    m=i.import_runner(er2)
    pin(er2/"ER2.py",RUNNER)
    r=read(pin(rfolder/"ER2-Run-Receipt.json",RUNR))
    ev=rfolder/"Execution-Evidence"
    require(len(i.verify_execution(m,ev,RUNM))==13,"Execution evidence count")
    s=read(pin(ev/"Runtime-Summary.json",r["RuntimeSummarySHA256"]))
    require(receipt["RuntimeSummarySHA256"]==r["RuntimeSummarySHA256"] and r["Status"]==i.RUN_STATUS and r["Checkpoint"]==m.CP and r["KitManifestSHA256"]==R2KIT and r["ExecutionEvidenceManifestSHA256"]==RUNM and r["AcceptedER1ReceiptSHA256"]==m.ER1_RECEIPT,"Run authority mismatch")
    base,trace=i.reparse_results(m,ev,s)
    require(len(base["Cases"])==2 and len(trace["Cases"])==3 and len(trace["Traces"])==3,"Exact five cases and three traces")
    target_rows=trace["Traces"][m.P]["TargetRows"]
    require(len(target_rows)==31 and all(x["Present"] is False and x["Published"] is False for x in target_rows),"Historical absent target observation")
    source=ROOT/m.SOURCE_DIR/"Candidate";assert_no_reparse(source)
    inv=m.inventory();require(m.verify_tracked(source,inv)==473,"Tracked source before")
    # Replay read-only ER1 inside the new temp folder, not in accepted checkpoint.
    origin=ROOT/m.ER1/"Evidence"
    for name in ("ER1-Rebuilt-Before","ER1-Rebuilt-After","ER1-Install-Replay"):
        i.verify_rebuild(m,origin,rfolder/name)
    replay=work/"ER1-Fresh-ReadOnly-Replay"
    prev=m.verify_er1(ROOT,replay);i.verify_rebuild(m,origin,replay)
    p7=ROOT/P7;name="PREPVIA-3D8C7P-Receipt-"+P7+".json"
    p=read(pin(p7/name,P7R))
    require(p["Status"]=="OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE" and p["ManifestSHA256"]==P7M,"7P status")
    require(len(manifest(p7,P7M,name))==25,"7P manifest rows")
    print("[2/4] Pinned ER2 installed checkpoint, 13 runtime artifacts, five raw XML cases, three returns, 31 absent IDs, ER1 replay and 25 7P artifacts verified.",flush=True)
    return m,inv,source,er2,p7,rfolder,rname,len(rows),target_rows

def validate(kit,expected,work):
    count=len(manifest(kit,expected))
    print("[1/4] ER3 design kit manifest and exact file set verified.",flush=True)
    m,inv,source,er2,p7,rfolder,rname,n,targets=authority(work)
    out=work/"Regenerated-ER3"
    cp=subprocess.run([sys.executable,"-B",str(kit/"Build-ER3.py"),"--source",str(source),
        "--er2",str(er2),"--p7",str(p7),"--design",str(kit),"--out",str(out)],
        capture_output=True,text=True,encoding="utf-8",errors="replace")
    require(cp.returncode==0,"Design generator failed: "+cp.stderr)
    files=same_files(kit/"Evidence",out)
    require(files==6,"Expected six generated evidence files")
    ledger=read(out/"Target-Contract-31.json")
    expected_ids={x["ER3Register"]["AssessmentID"]:(int(x["ER3Register"]["Requested"]),int(x["ER3Register"]["MaximumMarks"])) for x in ledger}
    require(expected_ids=={x["ID"]:(x["Requested"],x["MaximumMarks"]) for x in targets},"ER2 observed target identity/count reconciliation")
    require(m.verify_tracked(source,inv)==473,"Tracked source after")
    manifest(rfolder,R2M,rname);pin(rfolder/rname,R2R)
    manifest(kit,expected)
    summary=read(out/"Design-Summary.json")
    summary.update({"OwnerER2RawXMLReparsed":True,"ER2InstalledArtifactHashesVerified":n,
        "ER2RuntimeEvidenceArtifactsVerified":13,"ER2RawJUnitCasesReparsed":5,
        "HistoricalFailureExecutionsReparsed":4,"PriorDiagnosticTestsPassed":1,
        "GuardReturnObservationsReparsed":3,"NEETPhysicsRowsEachGuard":20,
        "MissingDefinitionsObservedInAcceptedER2":31,"PriorER1EvidenceFilesRegenerated":4,
        "Prior7PArtifactsVerified":25,"RegeneratedER3EvidenceFiles":files,
        "ER3KitArtifactCount":count,"TrackedSourceHashesVerifiedBeforeAndAfter":473,
        "FreshRuntimeExecuted":False,"FormalCTOAcceptance":False,"KitManifestSHA256":expected,
        "Status":VERIFY})
    print("[3/4] Six design evidence files regenerated byte-identically; 31 exact count/mark pairs and 473 source hashes verified.",flush=True)
    return summary,m,inv,source
def display(receipt,p,sha,manifest_sha):
    print("Status : "+receipt["Status"])
    print("Receipt : "+str(p))
    print("ReceiptSHA256 : "+sha)
    print("ManifestSHA256 : "+manifest_sha)
    for k in ("TargetDefinitions","RequestedCountsPreserved","SourceAnchorCount","PlannedTests","FreshTestsExecuted",
              "ER2RawJUnitCasesReparsed","GuardReturnObservationsReparsed","HistoricalFailuresUnresolved",
              "HistoricalFailuresResolved","HistoricalFailuresWaived","MinimumTechnicalShortfallStillOpen",
              "NewCapacityCredited","ApprovalGatesClosed","Activated","Final7QAcceptance"):
        print(k+" : "+str(receipt[k]))
def main(a):
    require(os.name=="nt","Owner Windows required; no simulation may create an official checkpoint")
    require(ROOT.is_dir(),"Official engineering checkpoint root unavailable")
    assert_no_reparse(ROOT);assert_no_reparse(KIT)
    expected=a.expected_manifest.upper()
    require(not a.install or (a.verification_receipt and a.expected_verification_receipt),"Install requires exact verify-only receipt and hash")
    require(a.install or not (a.verification_receipt or a.expected_verification_receipt),"Unexpected install-only options")
    with tempfile.TemporaryDirectory(prefix="PREPVIA-ER3-Replay-") as t:
        summary,m,inv,source=validate(KIT,expected,Path(t))
        if not a.install:
            receipt={**summary,"VerifiedUTC":datetime.now(timezone.utc).isoformat(),"KitDirectory":str(KIT)}
            folder=Path(tempfile.mkdtemp(prefix="PREPVIA-ER3-Verify-"))
            p=folder/"Verify-Only-Receipt.json";write(p,receipt)
            print("[4/4] PASS - design evidence only; no runtime remediation or release.")
            display(receipt,p,digest(p),expected);return
        prior=read(pin(a.verification_receipt,a.expected_verification_receipt))
        require(prior["KitDirectory"]==str(KIT),"Verify receipt kit directory mismatch")
        require(all(k in prior and prior[k]==v for k,v in summary.items()),"Verify receipt does not match current regenerated evidence")
        stamp=datetime.now().strftime("%Y%m%d-%H%M%S")+"-"+uuid.uuid4().hex[:8]
        dest=ROOT/("ENG-JEE-SUNDAY-3D8C-ER3-"+stamp)
        stage=ROOT/("ER3-INSTALL-INCOMPLETE-"+stamp)
        require(not dest.exists() and not stage.exists(),"Checkpoint collision")
        stage.mkdir()
        print("Staging evidence-only checkpoint: "+str(stage),flush=True)
        shutil.copytree(KIT,stage/"Kit")
        manifest(stage/"Kit",expected)
        shutil.copyfile(a.verification_receipt,stage/"Verify-Only-Receipt.json")
        pin(stage/"Verify-Only-Receipt.json",a.expected_verification_receipt)
        shutil.copytree(Path(t)/"ER1-Fresh-ReadOnly-Replay",stage/"ER1-ReadOnly-Replay")
        same_files(Path(t)/"ER1-Fresh-ReadOnly-Replay",stage/"ER1-ReadOnly-Replay")
        write(stage/"Install-Validation.json",summary)
        require(m.verify_tracked(source,inv)==473,"Tracked source after evidence staging")
        outer=create_inventory(stage);manifest(stage,outer)
        name="PREPVIA-ER3-Receipt-"+dest.name+".json"
        receipt={**summary,"Status":INSTALLED,"OwnerCheckpointManifestSHA256":outer,
                 "VerificationReceiptSHA256":a.expected_verification_receipt.upper(),
                 "CheckpointDirectory":str(dest),"CreatedUTC":datetime.now(timezone.utc).isoformat(),
                 "FormalCTOAcceptance":False}
        write(stage/name,receipt);manifest(stage,outer,name)
        stage.rename(dest);manifest(dest,outer,name)
        print("[4/4] PASS - evidence-only checkpoint installed; no runtime implementation, activation, waiver or release.")
        display(receipt,dest/name,digest(dest/name),outer)
if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--expected-manifest",required=True)
    p.add_argument("--install",action="store_true")
    p.add_argument("--verification-receipt",type=Path)
    p.add_argument("--expected-verification-receipt")
    try:main(p.parse_args())
    except Exception as e:print("ER3 BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
