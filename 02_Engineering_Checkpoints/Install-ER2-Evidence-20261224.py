"""Evidence-only installation for the successful, pinned ER2 owner run.
No Android/Gradle executions; no activation, patching, or acceptance.
"""
import argparse, csv, hashlib, importlib.util, json, os, shutil, sys, tempfile, uuid
from pathlib import Path
from datetime import datetime, timezone

KIT_MANIFEST = "A7FCE3086531010A1B124C3A898761B529A96FDB73D1D31BEB90EB4DA7A43B90"
RUNNER_HASH = "8C3A8CB4FCEFDC3720FBC7A05945FFCCD53D9DBBE011709409495E2BF2E078AA"
RUN_RECEIPT = "AB5396A3BFB07CA083F14F486D738C0B17D12BBCA48D06FAD408BFCFFE95F44B"
RUN_MANIFEST = "9628A62EE31EB7BE0B91511EC2D4BC7A9CCD33CA5E76C1DDC097557E91DEB1E7"
RUN_STATUS = "ER2_RUNTIME_CAUSAL_PATH_REPRODUCED_PENDING_CTO_ACCEPTANCE"
OWNER_STATUS = "ER2_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE"

def require(ok, message):
    if not ok: raise ValueError(message)

def digest(path):
    h=hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda:f.read(1024*1024),b""):h.update(block)
    return h.hexdigest().upper()

def import_runner(kit):
    require(digest(kit/"ER2.py")==RUNNER_HASH,"Pinned ER2.py mismatch")
    sys.dont_write_bytecode=True
    spec=importlib.util.spec_from_file_location("er2_accepted",kit/"ER2.py")
    m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
    require(len(m.manifest(kit,KIT_MANIFEST))==12,"ER2 kit artifact count")
    return m

def verify_execution(m, folder, manifest_hash):
    manifest=folder/"Execution-Evidence-SHA256.csv"
    rows=m.csvrows(m.pin(manifest,manifest_hash))
    expected={r["RelativePath"] for r in rows}
    require(len(rows)==len(expected)==13,"Execution evidence count / duplicate")
    found=set()
    for p in folder.rglob("*"):
        require(not m.reparse(p),"Reparse point: "+str(p))
        if p.is_file():found.add(p.relative_to(folder).as_posix())
    require(found==expected|{manifest.name},"Execution evidence file set mismatch")
    for r in rows:
        p=folder/m.safe_rel(r["RelativePath"])
        require(m.pin(p,r["SHA256"]).stat().st_size==int(r["Bytes"]),"Execution evidence size mismatch")
    return rows

def reparse_results(m, ev, summary):
    base=m.parse_phase(ev/"Baseline-XML",False,m.load(ev/"Baseline-Exit.json")["GradleExit"])
    trace=m.parse_phase(ev/"Traced-XML",True,m.load(ev/"Traced-Exit.json")["GradleExit"])
    require(base==summary["Baseline"] and trace==summary["Traced"],"Raw XML / sealed summary divergence")
    sets=[tuple(t["PublishedAtGuard"]) for t in trace["Traces"].values()]
    require(len(sets)==3 and all(s==sets[0] for s in sets),"Guard row identity mismatch across tests")
    require(len(sets[0])==20 and all(x.endswith(":subj_phys:NEET") for x in sets[0]),"Expected observed 20 NEET Physics rows")
    return base,trace

def verify_rebuild(m, original, rebuilt):
    require(rebuilt.is_dir(),"Missing ER1 replay directory: "+str(rebuilt))
    expected={x.relative_to(original).as_posix():digest(x) for x in original.rglob("*") if x.is_file()}
    require(len(expected)==4,"ER1 replay inventory")
    found=set()
    for p in rebuilt.rglob("*"):
        require(not m.reparse(p),"ER1 replay reparse point")
        if p.is_file():found.add(p.relative_to(rebuilt).as_posix())
    require(found==set(expected),"ER1 replay file set mismatch")
    for name,h in expected.items():m.pin(rebuilt/name,h)

def write_inventory(m, folder):
    p=folder/"Artifact-Inventory-SHA256.csv"
    require(not p.exists(),"Manifest exists")
    with p.open("x",encoding="utf-8",newline="") as f:
        w=csv.writer(f);w.writerow(["RelativePath","Bytes","SHA256"])
        for item in sorted(folder.rglob("*")):
            if item.is_file() and item!=p:
                w.writerow([item.relative_to(folder).as_posix(),item.stat().st_size,digest(item)])
    return digest(p)

def main(kit, run):
    require(os.name=="nt","Owner Windows execution required")
    root=Path(r"D:\PREPVIA\02_Engineering_Checkpoints")
    require(root.is_dir(),"Checkpoint root unavailable")
    m=import_runner(kit)
    print("[1/4] Original ER2 package and exact owner execution receipt pinned.",flush=True)
    run_receipt=run/"ER2-Run-Receipt.json"
    r=m.load(m.pin(run_receipt,RUN_RECEIPT))
    ev=run/"Execution-Evidence"
    require(r["Checkpoint"]==m.CP and r["Status"]==RUN_STATUS and r["AcceptedER1ReceiptSHA256"]==m.ER1_RECEIPT and r["KitManifestSHA256"]==KIT_MANIFEST and r["ExecutionEvidenceManifestSHA256"]==RUN_MANIFEST,"Owner run receipt authority mismatch")
    require(Path(r["ExecutionEvidenceDirectory"]).resolve()==ev.resolve(),"Receipt execution directory mismatch")
    verify_execution(m,ev,RUN_MANIFEST)
    s=m.load(m.pin(ev/"Runtime-Summary.json",r["RuntimeSummarySHA256"]))
    require(Path(s["ExecutionDirectory"]).resolve()==run.resolve(),"Summary execution directory mismatch")
    expected={"Checkpoint":m.CP,"Status":RUN_STATUS,"PriorAcceptedReceiptSHA256":m.ER1_RECEIPT,
        "ER1ReceiptSHA256":m.ER1_RECEIPT,"KitManifestSHA256":KIT_MANIFEST,
        "FreshFocusedRunAttempted":True,"FreshFocusedTestsExecuted":True,
        "FreshComprehensiveRegressionExecuted":False,"HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,
        "NewCapacityCredited":0,"MinimumTechnicalShortfallStillOpen":91,"ApprovalGatesClosed":0,
        "Final7QAcceptance":False,"PermanentRuntimeModified":False,"ProductionPromotion":False,"DeviceWrites":False,
        "ER1Artifacts":10,"ER1EvidenceRegenerated":4,
        "OriginalTrackedBefore":473,"BaselineTrackedBefore":473,"TracedTrackedBefore":473,
        "TemporaryChangedTrackedFiles":1,"AdditionalTestFiles":1,
        "OriginalTrackedAfter":473,"BaselineTrackedAfter":473,"TracedTrackedAfter":473,"TracedAddedTestAfter":1,
        "OriginalHistoricalTestsReproduced":2,"HistoricalFailureExecutions":4,
        "DiagnosticTestPassed":1,"GuardReturnObservations":3,"MissingDefinitionsFresh":31,
        "GuardRuntimeBranchInstrumentedFresh":True,"OriginalSourceMismatches":0,
        "BaselineSourceMismatches":0,"TraceDeltaMismatches":0}
    require(all(type(s.get(k)) is type(v) and s.get(k)==v for k,v in expected.items()),"Runtime summary limits or counts mismatch")
    base,trace=reparse_results(m,ev,s)
    print("[2/4] All 13 evidence artifacts, five raw XML cases, two historical signatures, three guard returns, and 31 exact missing definitions independently reparsed.",flush=True)
    inv=m.inventory();source=root/m.SOURCE_DIR/"Candidate"
    rel,data=m.trace_file(source,inv)
    traced=dict(inv);traced[rel]=m.sha_bytes(data);traced[m.TEST_FILE]=digest(kit/"ER2RuntimeCausalProbeTest.kt")
    def verify_sources():
        require(m.verify_tracked(source,inv)==473,"Original tracked source count")
        require(m.verify_tracked(run/"Baseline",inv,True)==473,"Baseline clone count")
        require(m.verify_tracked(run/"Traced",traced,True)==474,"Traced clone count")
        for n in ("Baseline","Traced"):
            m.pin(run/n/".env.example",digest(kit/"Synthetic-Env-Example.txt"))
    verify_sources()
    original_er1=root/m.ER1/"Evidence"
    for n in ("ER1-Rebuilt-Before","ER1-Rebuilt-After"):
        verify_rebuild(m,original_er1,run/n)
    with tempfile.TemporaryDirectory(prefix="PREPVIA-ER2-Install-Replay-") as td:
        fresh=Path(td)/"Fresh-ER1-Replay"
        m.verify_er1(root,fresh)
        verify_rebuild(m,original_er1,fresh)
        print("[3/4] 473 original and baseline hashes, exact traced delta and test, and accepted ER1 authority reverified.",flush=True)
        stamp=datetime.now().strftime("%Y%m%d-%H%M%S")+"-"+uuid.uuid4().hex[:8]
        dest=root/("ENG-JEE-SUNDAY-3D8C-ER2-"+stamp)
        stage=root/("ER2-INSTALL-INCOMPLETE-"+stamp)
        require(not dest.exists() and not stage.exists(),"Checkpoint already exists")
        stage.mkdir()
        print("Staging evidence-only checkpoint:",stage,flush=True)
        # Copy audited inputs only. Never copy the disposable application clones or Gradle cache.
        shutil.copytree(kit,stage/"Kit")
        shutil.copytree(ev,stage/"Execution-Evidence")
        for n in ("ER1-Rebuilt-Before","ER1-Rebuilt-After"):
            shutil.copytree(run/n,stage/n)
        shutil.copytree(fresh,stage/"ER1-Install-Replay")
        shutil.copyfile(run_receipt,stage/run_receipt.name)
        shutil.copyfile(Path(__file__).resolve(),stage/Path(__file__).name)
        m.manifest(stage/"Kit",KIT_MANIFEST)
        verify_execution(m,stage/"Execution-Evidence",RUN_MANIFEST)
        m.pin(stage/run_receipt.name,RUN_RECEIPT)
        m.pin(stage/Path(__file__).name,digest(Path(__file__).resolve()))
        for n in ("ER1-Rebuilt-Before","ER1-Rebuilt-After","ER1-Install-Replay"):
            verify_rebuild(m,original_er1,stage/n)
        reparse_results(m,stage/"Execution-Evidence",s)
        verify_sources()
        m.manifest(kit,KIT_MANIFEST)
        verify_execution(m,ev,RUN_MANIFEST)
        m.pin(run_receipt,RUN_RECEIPT)
        validation={**expected,"ActualNEETPhysicsRowsAtEachGuard":20,"RawJUnitXMLCasesReparsed":5,
                    "ExecutionEvidenceArtifactsVerified":13,"InstalledER2KitArtifacts":12,"ER1ReplayedAtInstall":True,
                    "BaselineGradleExit":base["GradleExit"],"TracedGradleExit":trace["GradleExit"],
                    "SourceAndDisposableCloneIntegrityRechecked":True,"BuildRerunDuringInstallation":False,
                    "DisposableRuntimeClonesCopied":False,"NewRemediationAuthorized":False}
        m.writejson(stage/"Install-Validation.json",validation)
        artifact_manifest=write_inventory(m,stage);m.manifest(stage,artifact_manifest)
        receipt_name="PREPVIA-ER2-Receipt-"+dest.name+".json"
        receipt={**validation,"Status":OWNER_STATUS,"RunReceiptSHA256":RUN_RECEIPT,
                 "ExecutionEvidenceManifestSHA256":RUN_MANIFEST,"RuntimeSummarySHA256":r["RuntimeSummarySHA256"],
                 "OwnerCheckpointManifestSHA256":artifact_manifest,"CheckpointDirectory":str(dest),
                 "CreatedUTC":datetime.now(timezone.utc).isoformat(),"FormalCTOAcceptance":False}
        m.writejson(stage/receipt_name,receipt)
        m.manifest(stage,artifact_manifest,receipt_name)
        stage.rename(dest)
        m.manifest(dest,artifact_manifest,receipt_name)
        rp=dest/receipt_name
        print("[4/4] Evidence-only ER2 checkpoint installed. No runtime remediation, activation, regression waiver or release.")
        print("Status : "+OWNER_STATUS)
        print("Receipt : "+str(rp))
        print("ReceiptSHA256 : "+digest(rp))
        print("ManifestSHA256 : "+artifact_manifest)
        for k in ("OriginalTrackedAfter","OriginalHistoricalTestsReproduced","HistoricalFailureExecutions","DiagnosticTestPassed","GuardReturnObservations","ActualNEETPhysicsRowsAtEachGuard","MissingDefinitionsFresh","HistoricalFailuresResolved","HistoricalFailuresWaived","NewCapacityCredited","MinimumTechnicalShortfallStillOpen","ApprovalGatesClosed","Final7QAcceptance"):
            print(k+" : "+str(receipt[k]))
    return 0

if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--kit",type=Path,required=True)
    p.add_argument("--run",type=Path,required=True)
    a=p.parse_args()
    try:sys.exit(main(a.kit.resolve(),a.run.resolve()))
    except Exception as ex:
        print("ER2 INSTALLATION BLOCKED: "+str(ex),file=sys.stderr)
        sys.exit(2)
