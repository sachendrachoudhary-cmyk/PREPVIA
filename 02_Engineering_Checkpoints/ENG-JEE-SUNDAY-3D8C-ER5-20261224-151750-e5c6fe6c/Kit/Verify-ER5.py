"""ER5 read-only design verification, evidence-only checkpoint installation.
No Gradle, Kotlin, Android tests, actual authority decisions, or runtime writes.
"""
import argparse,csv,hashlib,importlib.util,json,os,re,shutil,subprocess,sys,tempfile,uuid
from pathlib import Path
from datetime import datetime,timezone

CP="ENG-JEE-SUNDAY.3D.8C.ER5"
R4="ENG-JEE-SUNDAY-3D8C-ER4-20261224-150045-d6cfe660"
R4R="795763C3FA38850262C13A104B287545E81CBD1A4A056E1A26E04BC2953CFEFE"
R4M="70689EE2391B21519D7F8DB4BDEB561963C45A77E5595E32A8E987D459442B62"
R4KIT="A516E3B0CC1DC6F968D043762C767DE2A3B12AC72A501D775F7E7127DE36C65A"
R4V="DA1A64B4BB5C6CBA05710789C5F73CD822A409E19A0384CDEBE448EB2C52BA10"
R4VERIFY="DC403B5E2A024489F934DA86FB71C28D7888BCDAC6492D9D38B703F43A590440"
VERIFY="ER5_DESIGN_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE"
INSTALLED="ER5_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE"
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
    print("[1/4] ER5 native-design kit manifest and exact evidence set verified.",flush=True)
    folder=ROOT/R4;name="PREPVIA-ER4-Receipt-"+R4+".json"
    r=read(pin(folder/name,R4R));outer=manifest(folder,R4M,name)
    expected_r={"Status":"ER4_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE","Checkpoint":"ENG-JEE-SUNDAY.3D.8C.ER4",
                "OwnerCheckpointManifestSHA256":R4M,"KitManifestSHA256":R4KIT,"VerificationReceiptSHA256":R4VERIFY,
                "RealTargetsHeld":31,"RequestedCountsPreserved":31,"SyntheticScenariosPassed":41,"SyntheticScenariosFailed":0,
                "DeferredNativeScenarios":4,"FreshAndroidTestsExecuted":0,"OriginalTrackedBeforeAndAfter":473,"TrackedSourceDeltas":0,
                "VersionEvidenceRecordsVerified":508,"DistinctLogicalLineagesVerified":342,"HistoricalFailuresUnresolved":2,
                "HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,"MinimumTechnicalShortfallStillOpen":91,
                "NewCapacityCredited":0,"ApprovalGatesClosed":0,"RealWrites":0,"Activated":0,"Final7QAcceptance":False,
                "PermanentRuntimeImplementation":False,"ProductionPromotion":False}
    require(all(type(r.get(k)) is type(v) and r[k]==v for k,v in expected_r.items()),"ER4 installed receipt fields mismatch")
    er4=folder/"Kit";require(len(manifest(er4,R4KIT))==17,"ER4 inner kit count")
    vr=read(pin(folder/"Verify-Only-Receipt.json",R4VERIFY))
    require(vr["Status"]=="ER4_MODEL_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE" and vr["KitManifestSHA256"]==R4KIT,"ER4 verify-only identity")
    v=import_verified("er4_accepted",er4/"Verify-ER4.py",R4V)
    require(v.ROOT==ROOT and v.KIT==er4.resolve(),"Prior verifier root/kit binding")
    priorwork=work/"ER4-Replay";priorwork.mkdir()
    prior,m,inv,source=v.validate(R4KIT,priorwork)
    require(all(k in r and r[k]==value for k,value in prior.items() if k!="Status"),"Installed ER4 receipt drift")
    require(all(k in vr and vr[k]==value for k,value in prior.items()),"ER4 verify-only receipt drift")
    require(same_files(folder/"Owner-Rebuilt-ER4",er4/"Evidence")==8,"ER4 installed regenerated evidence mismatch")
    require(m.verify_tracked(source,inv)==473,"Original tracked source before")
    print("[2/4] Accepted ER4 installed receipt/manifest, eight regenerated ER4 files, recursive ER3/ER2/ER1/7P evidence and 473 source hashes verified.",flush=True)
    out=work/"Regenerated-ER5"
    cp=subprocess.run([sys.executable,"-B",str(KIT/"Build-ER5.py"),"--source",str(source),"--er3",str(ROOT/v.R3/"Kit"),
                       "--er4",str(er4),"--inventory",str(m.KIT/"Tracked-Inventory-473.csv"),"--out",str(out)],
                       capture_output=True,text=True,encoding="utf-8",errors="replace")
    print(cp.stdout,flush=True)
    require(cp.returncode==0,"ER5 static build failed: "+cp.stderr)
    count=same_files(KIT/"Evidence",out);require(count==10,"Expected ten regenerated ER5 artifacts")
    require(m.verify_tracked(source,inv)==473,"Original tracked source after")
    manifest(folder,R4M,name);pin(folder/name,R4R);manifest(KIT,expected)
    summary=read(out/"Design-Summary.json")
    require(summary["NewNativeTestIDsPlanned"]==41 and summary["ER3ScenarioRowsCarried"]==45 and summary["DeferredNativeScenarios"]==4 and summary["HistoricalExactTestIDs"]==1602,"Native planning count")
    require(summary["RealWrites"]==0 and summary["RealTargetsHeld"]==31 and summary["FreshAndroidTestsExecuted"]==0 and not summary["PermanentRuntimeImplementation"] and not summary["NativeTestSourcesWritten"] and not summary["ProductionPromotion"],"Scope violation")
    summary.update({"Status":VERIFY,"KitManifestSHA256":expected,"KitArtifactCount":n,
                    "AcceptedER4ReceiptSHA256":R4R,"AcceptedER4ManifestSHA256":R4M,"AcceptedER4ArtifactHashesVerified":len(outer),
                    "PriorER4EvidenceFilesRegenerated":8,"PriorER4SyntheticModelReplayed":True,
                    "PriorER3EvidenceFilesRegenerated":6,"PriorRawJUnitCasesReparsed":5,"PriorGuardReturnsReparsed":3,
                    "Prior7PArtifactsVerified":25,"RegeneratedER5EvidenceFiles":count,
                    "OriginalTrackedBeforeAndAfter":473,"FormalCTOAcceptance":False})
    print("[3/4] 45 scenario mappings, 41 new planned native IDs, 31 exact contracts, 1602 historical IDs, ten byte-identical artifacts and source integrity verified; no fresh native execution.",flush=True)
    return summary,m,inv,source
def display(receipt,path,sha,manifest_sha):
    print("Status : "+receipt["Status"])
    print("Receipt : "+str(path))
    print("ReceiptSHA256 : "+sha)
    print("ManifestSHA256 : "+manifest_sha)
    for k in ("TargetDefinitions","RequestedCountMarkDurationContractsPreserved","RealTargetsHeld","SourceAnchorRows","StaticAccessCallSiteRows","ER3ScenarioRowsCarried",
              "NewNativeTestIDsPlanned","DeferredNativeScenarios","ProposedTestOnlyFiles","OriginalFailureTestsPlanned","OriginalLegacyTestsPlanned","OriginalCompanionIsolationTestsPlanned",
              "HistoricalExactTestIDs","ExpectedFullNativeIfOnlyProposedAdditions","FreshAndroidTestsExecuted","OriginalTrackedBeforeAndAfter","TrackedSourceDeltas",
              "HistoricalFailuresUnresolved","HistoricalFailuresResolved","HistoricalFailuresWaived","MinimumTechnicalShortfallStillOpen","NewCapacityCredited","ApprovalGatesClosed","RealWrites","Activated","Final7QAcceptance"):
        print(k+" : "+str(receipt[k]))
def main(a):
    require(os.name=="nt","Owner Windows required; no simulation may create official checkpoint")
    require(ROOT.is_dir(),"Official engineering checkpoint root unavailable");assert_no_reparse(ROOT);assert_no_reparse(KIT)
    expected=a.expected_manifest.upper()
    require(not a.install or (a.verification_receipt and a.expected_verification_receipt),"Install requires exact verify-only receipt and hash")
    require(a.install or not (a.verification_receipt or a.expected_verification_receipt),"Unexpected install-only options")
    with tempfile.TemporaryDirectory(prefix="PREPVIA-ER5-Replay-") as t:
        summary,m,inv,source=validate(expected,Path(t))
        if not a.install:
            receipt={**summary,"VerifiedUTC":datetime.now(timezone.utc).isoformat(),"KitDirectory":str(KIT)}
            folder=Path(tempfile.mkdtemp(prefix="PREPVIA-ER5-Verify-"));p=folder/"Verify-Only-Receipt.json";write(p,receipt)
            print("[4/4] PASS - native design/test preparation only; no native execution, implementation, activation, waiver or release.")
            display(receipt,p,digest(p),expected);return
        prior=read(pin(a.verification_receipt,a.expected_verification_receipt))
        require(prior["KitDirectory"]==str(KIT),"Verify receipt kit directory mismatch")
        require(all(k in prior and prior[k]==v for k,v in summary.items()),"Verify receipt mismatch in current regenerated evidence")
        stamp=datetime.now().strftime("%Y%m%d-%H%M%S")+"-"+uuid.uuid4().hex[:8]
        dest=ROOT/("ENG-JEE-SUNDAY-3D8C-ER5-"+stamp);stage=ROOT/("ER5-INSTALL-INCOMPLETE-"+stamp)
        require(not dest.exists() and not stage.exists(),"Checkpoint collision")
        stage.mkdir()
        print("Staging evidence-only ER5 checkpoint: "+str(stage),flush=True)
        shutil.copytree(KIT,stage/"Kit");manifest(stage/"Kit",expected)
        shutil.copyfile(a.verification_receipt,stage/"Verify-Only-Receipt.json");pin(stage/"Verify-Only-Receipt.json",a.expected_verification_receipt)
        shutil.copytree(Path(t)/"Regenerated-ER5",stage/"Owner-Rebuilt-ER5")
        require(same_files(Path(t)/"Regenerated-ER5",stage/"Owner-Rebuilt-ER5")==10,"Evidence copy")
        write(stage/"Install-Validation.json",summary)
        require(m.verify_tracked(source,inv)==473,"Tracked source after evidence staging")
        outer=create_inventory(stage);manifest(stage,outer)
        name="PREPVIA-ER5-Receipt-"+dest.name+".json"
        receipt={**summary,"Status":INSTALLED,"OwnerCheckpointManifestSHA256":outer,"VerificationReceiptSHA256":a.expected_verification_receipt.upper(),
                 "CheckpointDirectory":str(dest),"CreatedUTC":datetime.now(timezone.utc).isoformat(),"FormalCTOAcceptance":False}
        write(stage/name,receipt);manifest(stage,outer,name);stage.rename(dest);manifest(dest,outer,name)
        print("[4/4] PASS - evidence-only ER5 checkpoint installed; no native execution, activation, waiver or release.")
        display(receipt,dest/name,digest(dest/name),outer)
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("--expected-manifest",required=True);p.add_argument("--install",action="store_true")
    p.add_argument("--verification-receipt",type=Path);p.add_argument("--expected-verification-receipt")
    try:main(p.parse_args())
    except Exception as e:print("ER5 BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
