"""ER4 owner verification and evidence-only checkpoint installation.
No Gradle/Android/app code/device/database is executed. Only synthetic Python fixtures.
"""
import argparse,csv,hashlib,importlib.util,json,os,re,shutil,subprocess,sys,tempfile,uuid
from pathlib import Path
from datetime import datetime,timezone

CP="ENG-JEE-SUNDAY.3D.8C.ER4"
R3="ENG-JEE-SUNDAY-3D8C-ER3-20261224-144524-6cf136c7"
R3R="6A8F81966B8EB9685E255E08E4D291D876691F9B3D22263B33DF6B75867BD4B1"
R3M="CAF99C38B5D0D1E92CCEA1AADEF6F47BA5E9DF57FC3049B7F8100420CA4019FD"
R3KIT="F0FD5ABDE807FE07073083CF7401AF2E6F851C1DB9A911BFC6B978C9C2DB816C"
R3V="5EFA65249515E6BA83C78F6ACE4B947CE4583210807CB417C1343A2D3E600DD2"
R3VERIFY="2D3C52B3B27840195A6A1D9943CDD767F74AA490D9D870FD48C3F0651482F6DE"
VERIFY="ER4_MODEL_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE"
INSTALLED="ER4_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE"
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
def validate(expected,work):
    n=len(manifest(KIT,expected))
    print("[1/4] ER4 manifest, prototype files and exact evidence set verified.",flush=True)
    folder=ROOT/R3;name="PREPVIA-ER3-Receipt-"+R3+".json"
    r=read(pin(folder/name,R3R));outer=manifest(folder,R3M,name)
    expected_r={"Status":"ER3_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE","Checkpoint":"ENG-JEE-SUNDAY.3D.8C.ER3",
                "OwnerCheckpointManifestSHA256":R3M,"KitManifestSHA256":R3KIT,"VerificationReceiptSHA256":R3VERIFY,
                "TargetDefinitions":31,"RequestedCountsPreserved":31,"SourceAnchorCount":40,"PlannedTests":45,
                "FreshTestsExecuted":0,"ER2RawJUnitCasesReparsed":5,"GuardReturnObservationsReparsed":3,
                "HistoricalFailuresUnresolved":2,"HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,
                "MinimumTechnicalShortfallStillOpen":91,"NewCapacityCredited":0,"ApprovalGatesClosed":0,
                "Activated":0,"Final7QAcceptance":False,"PermanentRuntimeModified":False,"ProductionPromotion":False}
    require(all(type(r.get(k)) is type(v) and r[k]==v for k,v in expected_r.items()),"ER3 accepted checkpoint fields mismatch")
    er3=folder/"Kit";require(len(manifest(er3,R3KIT))==15,"ER3 inner kit count")
    pin(folder/"Verify-Only-Receipt.json",R3VERIFY)
    v=import_verified("er3_accepted",er3/"Verify-ER3.py",R3V)
    require(v.ROOT==ROOT,"Prior verifier root binding")
    priorwork=work/"ER3-Replay";priorwork.mkdir()
    prior,m,inv,source=v.validate(er3,R3KIT,priorwork)
    require(all(r[k]==value for k,value in prior.items() if k!="Status"),"Installed ER3 receipt drift")
    require(m.verify_tracked(source,inv)==473,"Original tracked source before")
    print("[2/4] Accepted ER3 receipt/manifest, six regenerated ER3 files, prior ER2/ER1/7P authority and 473 source hashes verified.",flush=True)
    out=work/"Regenerated-ER4"
    cp=subprocess.run([sys.executable,"-B",str(KIT/"Build-ER4.py"),"--source",str(source),"--er3",str(er3),
        "--p7",str(ROOT/v.P7),"--inventory",str(ROOT/v.R2/"Kit"/"Tracked-Inventory-473.csv"),"--out",str(out)],
        capture_output=True,text=True,encoding="utf-8",errors="replace")
    print(cp.stdout,flush=True)
    require(cp.returncode==0,"ER4 model/clone build failed: "+cp.stderr)
    count=same_files(KIT/"Evidence",out);require(count==8,"Expected eight regenerated ER4 artifacts")
    require(m.verify_tracked(source,inv)==473,"Original tracked source after")
    manifest(folder,R3M,name);pin(folder/name,R3R);manifest(KIT,expected)
    summary=read(out/"Model-Summary.json")
    require(summary["SyntheticScenariosPassed"]==41 and summary["SyntheticScenariosFailed"]==0 and summary["DeferredNativeScenarios"]==4,"Model scenario outcome")
    require(summary["RealWrites"]==0 and summary["RealTargetsHeld"]==31 and not summary["PermanentRuntimeImplementation"] and not summary["ProductionPromotion"],"Scope violation")
    summary.update({"Status":VERIFY,"KitManifestSHA256":expected,"KitArtifactCount":n,
                    "AcceptedER3ReceiptSHA256":R3R,"AcceptedER3ManifestSHA256":R3M,"AcceptedER3ArtifactHashesVerified":len(outer),
                    "PriorER3EvidenceFilesRegenerated":6,"PriorRawJUnitCasesReparsed":5,"PriorGuardReturnsReparsed":3,
                    "Prior7PArtifactsVerified":25,"RegeneratedER4EvidenceFiles":count,
                    "OriginalTrackedBeforeAndAfter":473,"DisposableCloneTrackedBeforeAndAfter":473,"TrackedSourceDeltas":0,
                    "SourceAnchorsVerified":40,"VersionEvidenceRecordsVerified":508,"DistinctLogicalLineagesVerified":342,
                    "ApprovalGatesCarried":9,"FormalCTOAcceptance":False,"FreshNativeRegressionExecuted":False,
                    "CloneRemoved":True})
    print("[3/4] 41/41 synthetic model scenarios passed, four native scenarios deferred; eight regenerated evidence files byte-identical; sources and temporary clone verified.",flush=True)
    return summary,m,inv,source
def display(receipt,path,sha,manifest_sha):
    print("Status : "+receipt["Status"])
    print("Receipt : "+str(path))
    print("ReceiptSHA256 : "+sha)
    print("ManifestSHA256 : "+manifest_sha)
    for k in ("RealTargetsHeld","RequestedCountsPreserved","SyntheticScenariosExecuted","SyntheticScenariosPassed","SyntheticScenariosFailed",
           "DeferredNativeScenarios","FreshAndroidTestsExecuted","OriginalTrackedBeforeAndAfter","DisposableCloneTrackedBeforeAndAfter",
           "TrackedSourceDeltas","VersionEvidenceRecordsVerified","DistinctLogicalLineagesVerified","HistoricalFailuresUnresolved",
           "HistoricalFailuresResolved","HistoricalFailuresWaived","MinimumTechnicalShortfallStillOpen","NewCapacityCredited",
           "ApprovalGatesClosed","RealWrites","Activated","Final7QAcceptance"):
        print(k+" : "+str(receipt[k]))
def main(a):
    require(os.name=="nt","Owner Windows required; no simulation may create official checkpoint")
    require(ROOT.is_dir(),"Official engineering checkpoint root unavailable");assert_no_reparse(ROOT);assert_no_reparse(KIT)
    expected=a.expected_manifest.upper()
    require(not a.install or (a.verification_receipt and a.expected_verification_receipt),"Install requires exact verify-only receipt and hash")
    require(a.install or not (a.verification_receipt or a.expected_verification_receipt),"Unexpected install-only options")
    with tempfile.TemporaryDirectory(prefix="PREPVIA-ER4-Replay-") as t:
        summary,m,inv,source=validate(expected,Path(t))
        if not a.install:
            receipt={**summary,"VerifiedUTC":datetime.now(timezone.utc).isoformat(),"KitDirectory":str(KIT)}
            folder=Path(tempfile.mkdtemp(prefix="PREPVIA-ER4-Verify-"));p=folder/"Verify-Only-Receipt.json";write(p,receipt)
            print("[4/4] PASS - isolated model evidence only; no real writes, implementation, activation, waiver or release.")
            display(receipt,p,digest(p),expected);return
        prior=read(pin(a.verification_receipt,a.expected_verification_receipt))
        require(prior["KitDirectory"]==str(KIT),"Verify receipt kit directory mismatch")
        require(all(k in prior and prior[k]==v for k,v in summary.items()),"Verify receipt mismatch in current regenerated evidence")
        stamp=datetime.now().strftime("%Y%m%d-%H%M%S")+"-"+uuid.uuid4().hex[:8]
        dest=ROOT/("ENG-JEE-SUNDAY-3D8C-ER4-"+stamp);stage=ROOT/("ER4-INSTALL-INCOMPLETE-"+stamp)
        require(not dest.exists() and not stage.exists(),"Checkpoint collision")
        stage.mkdir()
        print("Staging evidence-only ER4 checkpoint: "+str(stage),flush=True)
        shutil.copytree(KIT,stage/"Kit");manifest(stage/"Kit",expected)
        shutil.copyfile(a.verification_receipt,stage/"Verify-Only-Receipt.json");pin(stage/"Verify-Only-Receipt.json",a.expected_verification_receipt)
        shutil.copytree(Path(t)/"Regenerated-ER4",stage/"Owner-Rebuilt-ER4")
        require(same_files(Path(t)/"Regenerated-ER4",stage/"Owner-Rebuilt-ER4")==8,"Evidence copy")
        write(stage/"Install-Validation.json",summary)
        require(m.verify_tracked(source,inv)==473,"Tracked source after evidence staging")
        outer=create_inventory(stage);manifest(stage,outer)
        name="PREPVIA-ER4-Receipt-"+dest.name+".json"
        receipt={**summary,"Status":INSTALLED,"OwnerCheckpointManifestSHA256":outer,"VerificationReceiptSHA256":a.expected_verification_receipt.upper(),
                 "CheckpointDirectory":str(dest),"CreatedUTC":datetime.now(timezone.utc).isoformat(),"FormalCTOAcceptance":False}
        write(stage/name,receipt);manifest(stage,outer,name);stage.rename(dest);manifest(dest,outer,name)
        print("[4/4] PASS - evidence-only ER4 checkpoint installed; no real activation, waiver or release.")
        display(receipt,dest/name,digest(dest/name),outer)
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("--expected-manifest",required=True);p.add_argument("--install",action="store_true")
    p.add_argument("--verification-receipt",type=Path);p.add_argument("--expected-verification-receipt")
    try:main(p.parse_args())
    except Exception as e:print("ER4 BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
