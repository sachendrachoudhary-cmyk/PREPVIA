"""ER2: owner-local diagnostic runner, not a remediation or release runner."""
import argparse, csv, hashlib, json, os, re, shutil, subprocess, sys, tempfile, uuid
from pathlib import Path, PurePosixPath
from datetime import datetime, timezone
from io import StringIO
import xml.etree.ElementTree as ET

CP = "ENG-JEE-SUNDAY.3D.8C.ER2"
ER1 = "ENG-JEE-SUNDAY-3D8C-ER1-20261224-130358-ab4ebfb0"
ER1_RECEIPT = "F4AEEB6EE2A0F3C48ECC94E37F674AC0B2A557192F8A62CA70392AF0C4201E67"
ER1_MANIFEST = "B7EE5DDFA2BBDB290CD74B571A7EE73416D94BBF41CB8AD6DE341564AA0F8D53"
INV_HASH = "06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB"
SOURCE_DIR = "ENG-JEE-SUNDAY-3D8C2-20261221-181157-796f0646"
KIT = Path(__file__).resolve().parent
F1 = "com.example.Phase4AChemistryContentAuditTest"
F2 = "com.example.Phase6A5ProductionAISecurityValidationTest"
P = "com.example.ER2RuntimeCausalProbeTest"
HIST = {F1: "test09_chemistry_assessment_core_integration_audit",
        F2: "test14_existingAssessmentEngineUntouched"}
PROBE = "observeMissingDefinitionsAfterOrdinaryInitialization"
TEST_FILE = "app/src/test/java/com/example/ER2RuntimeCausalProbeTest.kt"
PHYS = "test_phys_units_measurements_mastery:subj_phys:NEET"
PREFIX = "PREPVIA_ER2|"

def check(ok, message):
    if not ok:
        raise ValueError(message)

def sha_bytes(data): return hashlib.sha256(data).hexdigest().upper()
def hashfile(p):
    with p.open("rb") as f:
        h=hashlib.sha256()
        for chunk in iter(lambda: f.read(1024*1024),b""):h.update(chunk)
        return h.hexdigest().upper()
def load(p): return json.loads(p.read_text(encoding="utf-8-sig"))
def csvrows(p): return list(csv.DictReader(p.read_text(encoding="utf-8-sig").splitlines()))
def writejson(p, obj): p.write_text(json.dumps(obj, indent=2, ensure_ascii=False)+"\n", encoding="utf-8")
def pin(p, h):
    check(p.is_file() and hashfile(p)==h.upper(), "SHA256 mismatch or missing: "+str(p))
    return p
def safe_rel(s):
    check(bool(re.fullmatch(r"[A-Za-z0-9._/-]+",s)) and all(part not in ("",".","..") for part in s.split("/")), "Unsafe relative path: "+s)
    return PurePosixPath(s)
def reparse(p):
    return p.is_symlink() or bool(getattr(p.lstat(),"st_file_attributes",0)&0x400)
def manifest(folder, expected, receipt=None):
    mp=pin(folder/"Artifact-Inventory-SHA256.csv",expected)
    rows=csvrows(mp); expected_paths={r["RelativePath"] for r in rows}
    check(len(rows)==len(expected_paths),"Duplicate manifest paths")
    found=set()
    for p in folder.rglob("*"):
        check(not reparse(p),"Reparse point in package: "+str(p))
        if p.is_file(): found.add(p.relative_to(folder).as_posix())
    check(found==expected_paths|{"Artifact-Inventory-SHA256.csv"}|({receipt} if receipt else set()),"Package file set mismatch")
    for r in rows:
        p=folder/safe_rel(r["RelativePath"])
        check(pin(p,r["SHA256"]).stat().st_size==int(r["Bytes"]), "Size mismatch: "+str(p))
    return rows

def inventory():
    rows=csvrows(pin(KIT/"Tracked-Inventory-473.csv",INV_HASH))
    check(len(rows)==len({r["Path"].casefold() for r in rows})==473,"Tracked inventory count")
    return {str(safe_rel(r["Path"])):r["SHA256"].upper() for r in rows}
def verify_tracked(folder, inv, exact_source=False):
    for rel,h in inv.items():
        p=folder/rel
        check(not reparse(p),"Reparse point: "+str(p))
        pin(p,h)
    if exact_source:
        actual={p.relative_to(folder).as_posix() for p in (folder/"app/src").rglob("*") if p.is_file()}
        check(actual=={r for r in inv if r.startswith("app/src/")},"Unexpected or missing clone source file")
    return len(inv)

def trace_file(source, inv):
    d=load(KIT/"Trace-Delta.json")
    rel=d["Path"]
    check(inv[rel]==d["PreimageSHA256"],"Trace preimage inventory mismatch")
    data=pin(source/rel,d["PreimageSHA256"]).read_bytes()
    for op in d["Operations"]:
        old=op["Before"].encode();new=op["After"].encode()
        check(data.count(old)==1,"Non-unique trace anchor")
        data=data.replace(old,new,1)
    check(sha_bytes(data)==d["TemporaryPostimageSHA256"],"Trace postimage mismatch")
    return rel,data

def make_clones(source, work, inv):
    rel,data=trace_file(source,inv)
    traced=dict(inv);traced[rel]=sha_bytes(data);traced[TEST_FILE]=hashfile(KIT/"ER2RuntimeCausalProbeTest.kt")
    check(TEST_FILE not in inv,"New diagnostic test collides with tracked path")
    for name, expected in (("Baseline",inv),("Traced",traced)):
        dst=work/name;dst.mkdir()
        for f in inv:
            p=dst/f;p.parent.mkdir(parents=True,exist_ok=True)
            shutil.copyfile(source/f,p)
        shutil.copyfile(KIT/"Synthetic-Env-Example.txt",dst/".env.example")
        if name=="Traced":
            (dst/rel).write_bytes(data)
            shutil.copyfile(KIT/"ER2RuntimeCausalProbeTest.kt",dst/TEST_FILE)
        verify_tracked(dst,expected,True)
    return traced

def verify_er1(root, out):
    folder=root/ER1
    name="PREPVIA-ER1-Receipt-"+ER1+".json"
    r=load(pin(folder/name,ER1_RECEIPT))
    check(r["Status"]=="ER1_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE" and r["ManifestSHA256"]==ER1_MANIFEST and r["RootCause"]=="GLOBAL_ANY_PUBLISHED_ASSESSMENT_GUARD_AFTER_PHYSICS_SEED" and r["HistoricalFailures"]==2 and r["HistoricalFailuresResolved"]==0 and r["NewCapacityCredited"]==0 and r["ApprovalGatesClosed"]==0 and not r["Final7QAcceptance"],"ER1 authority binding")
    rows=manifest(folder,ER1_MANIFEST,name)
    check(len(rows)==10,"ER1 file count")
    cp=subprocess.run([sys.executable,"-B",str(folder/"Analyze-ER1.py"),"--kit",str(folder),"--official",str(root),"--out",str(out)],capture_output=True,text=True,encoding="utf-8",errors="replace")
    print(cp.stdout,flush=True)
    check(cp.returncode==0,"ER1 authority replay failed: "+cp.stderr)
    expected={x["RelativePath"][9:]:x["SHA256"] for x in rows if x["RelativePath"].startswith("Evidence/")}
    check(len(expected)==4 and {p.relative_to(out).as_posix() for p in out.rglob("*") if p.is_file()}==set(expected),"ER1 evidence set")
    for f,h in expected.items(): pin(out/f,h)
    return {"ER1Artifacts":len(rows),"ER1EvidenceRegenerated":len(expected),"ER1ReceiptSHA256":ER1_RECEIPT}

def expected_targets():
    rows=csvrows(KIT/"Expected-Definitions-31.csv")
    target={r["AssessmentID"]:(int(r["Requested"]),int(r["MaximumMarks"])) for r in rows}
    check(len(rows)==len(target)==31,"Definition count")
    check(sum(r["CanonicalSubject"]=="subj_bio" for r in rows)==13 and sum(r["CanonicalSubject"]=="subj_chem" for r in rows)==18,"Subject counts")
    check(sum(int(r["MinimumTechnicalShortfallStillOpen"]) for r in rows)==91,"Shortfall")
    check(all(r["ActualReleaseApproved"]=="False" and r["Activated"]=="False" and r["NewCapacityCredited"]=="0" for r in rows),"Hold boundary")
    return target

def parse_phase(folder, traced, gradle_exit):
    expected=dict(HIST)
    if traced: expected[P]=PROBE
    cases={}; traces={}; targets=expected_targets()
    files=list(folder.glob("TEST-*.xml"))
    check({p.name for p in files}=={"TEST-"+c+".xml" for c in expected},"Missing/unexpected JUnit XML in "+str(folder))
    check(gradle_exit==1,"Expected nonzero Gradle failure exit 1; actual "+str(gradle_exit))
    for file in files:
        tree=ET.parse(file).getroot()
        cl=file.name[5:-4]
        tests=list(tree.iter("testcase"))
        check(len(tests)==1 and tests[0].get("classname")==cl and tests[0].get("name")==expected[cl],"Exact test identity or count mismatch: "+file.name)
        tc=tests[0];fs=tc.findall("failure")
        check(not tc.findall("skipped") and not tc.findall("error"),"Skipped or errored test: "+cl)
        if cl in HIST:
            check(len(fs)==1,"Original failure not reproduced: "+cl)
            f=fs[0];msg=f.get("message","");typ=f.get("type","")
            check(typ=="java.lang.AssertionError","Wrong failure type: "+typ)
            if cl==F1: check("Must contain 18 pre-configured Chemistry assessments" in msg and "expected:<18> but was:<0>" in msg,"Chemistry assertion signature differs: "+msg)
            else: check("Biology assessments must be present" in msg,"Biology assertion signature differs: "+msg)
            cases[cl]={"Test":expected[cl],"Outcome":"EXPECTED_HISTORICAL_FAILURE_REPRODUCED","Message":msg,"XMLSHA256":hashfile(file)}
        else:
            check(not fs,"Diagnostic test failed")
            cases[cl]={"Test":expected[cl],"Outcome":"PASS_DIAGNOSTIC_ONLY","XMLSHA256":hashfile(file)}
        stdout="\n".join(x.text or "" for x in tree.iter("system-out"))
        lines=[l.strip()[len(PREFIX):] for l in stdout.splitlines() if l.strip().startswith(PREFIX)]
        if not traced:
            check(not lines,"Unexpected trace markers in baseline")
            continue
        events=[l.split("|",1)[0] for l in lines if not l.startswith(("TARGET|","PROBE_COMPLETE|"))]
        check(events==["INIT_PUBLISHED_COUNT","PHYSICS_DONE","GUARD_ROWS","GUARD_RETURN","INIT_COMPLETE"],"Missing/extra/out-of-order trace events in "+cl+": "+repr(events))
        check(lines[0]=="INIT_PUBLISHED_COUNT|0","Nonempty DB at init: "+cl)
        def get_rows(tag):
            result=[l.split("|",1)[1] for l in lines if l.startswith(tag+"|")]
            check(len(result)==1,"Trace rows count")
            raw=result[0].split(",") if result[0] else []
            check(len(raw)==len(set(raw)) and all(len(x.split(":"))==3 for x in raw),"Malformed or duplicate trace rows")
            return set(raw)
        after=get_rows("PHYSICS_DONE");guard=get_rows("GUARD_ROWS")
        check(after==guard and PHYS in guard,"Exact Physics row absent or changed before guard: "+cl)
        check(not ({x.split(":")[0] for x in guard}&set(targets)),"Held definition present at guard")
        traces[cl]={"EntryPublished":0,"PublishedAfterPhysics":sorted(after),"PublishedAtGuard":sorted(guard),"GuardReturnObserved":True,"InitCompleted":True}
        tlines=[l.split("|") for l in lines if l.startswith("TARGET|")]
        if cl==P:
            check(len(tlines)==31 and {x[1] for x in tlines}==set(targets),"31 target IDs not observed exactly")
            for x in tlines:
                check(len(x)==6 and (int(x[2]),int(x[3]))==targets[x[1]] and x[4:]==["false","false"],"Target state/count mismatch: "+repr(x))
            check(lines[-1]=="PROBE_COMPLETE|31","Missing probe completion")
            traces[cl]["TargetRows"]=[{"ID":x[1],"Requested":int(x[2]),"MaximumMarks":int(x[3]),"Present":False,"Published":False} for x in tlines]
        else: check(not tlines and not any(l.startswith("PROBE_COMPLETE|") for l in lines),"Unexpected target traces")
    return {"GradleExit":gradle_exit,"Cases":cases,"Traces":traces}

def offline_jars(cache, extra, dst):
    roots=[Path(extra)] if extra else [cache.parent,Path.home()/".m2/repository/org/robolectric",Path.home()/".gradle/caches/modules-2/files-2.1/org.robolectric"]
    jars={}
    for root in roots:
        if not root.is_dir(): continue
        for p in root.rglob("android-all*.jar"):
            if p.name.endswith(("-sources.jar","-javadoc.jar")) or not p.is_file():continue
            # Only standard Robolectric Android runtime artifacts.
            if not re.fullmatch(r"android-all(?:-instrumented)?-[A-Za-z0-9._-]+\.jar",p.name):continue
            h=hashfile(p)
            if p.name in jars: check(jars[p.name][1]==h,"Conflicting cached Robolectric JAR: "+p.name)
            else:jars[p.name]=(p,h)
    check(any(n.startswith("android-all-instrumented-") for n in jars),"Offline Robolectric runtime JAR unavailable; provide -RobolectricDependencyRoot")
    dst.mkdir()
    for name,(p,h) in jars.items(): shutil.copyfile(p,dst/name);pin(dst/name,h)
    return {name:h for name,(p,h) in sorted(jars.items())}

def run_gradle(clone, ev, phase, gradle, env, traced):
    filters=[cl+"."+name for cl,name in HIST.items()]+([P+"."+PROBE] if traced else [])
    args=[":app:testDebugUnitTest","--offline","--rerun-tasks","--console=plain","--no-configuration-cache","--no-build-cache","--no-daemon",
          "-Porg.gradle.java.installations.auto-download=false",
          "-PPREPVIA_DEV_BUILD=false","-PPREPVIA_GOOGLE_SIGN_IN_ENABLED=false",
          "-PPREPVIA_COUPON_TEST_PUBLIC_KEY=","-PPREPVIA_FIREBASE_PROJECT_ID=",
          "-PPREPVIA_GATEWAY_DEVELOPMENT_URL=http://10.0.2.2:8080/v1/ai","-PPREPVIA_GATEWAY_STAGING_URL=","-PPREPVIA_GATEWAY_PRODUCTION_URL=",
          "--init-script",str(KIT/"ER2-test.init.gradle")]
    for f in filters:args+=["--tests",f]
    e=env.copy();e["PREPVIA_ER2_GRADLE_ARGS"]=json.dumps(args);e["PREPVIA_ER2_GRADLE_EXE"]=str(gradle)
    writejson(ev/(phase+"-Command.json"),{"Gradle":str(gradle),"Arguments":args,"WorkingDirectory":str(clone)})
    results=clone/"app/build/test-results/testDebugUnitTest"
    check(not results.exists(),"Stale test result folder")
    command=["pwsh","-NoLogo","-NoProfile","-Command","$ErrorActionPreference='Continue'; $a=@(ConvertFrom-Json $env:PREPVIA_ER2_GRADLE_ARGS); & $env:PREPVIA_ER2_GRADLE_EXE @a; exit $LASTEXITCODE"]
    with (ev/(phase+"-Gradle.log")).open("w",encoding="utf-8") as log:
        with subprocess.Popen(command,cwd=clone,env=e,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,encoding="utf-8",errors="replace") as proc:
            for line in proc.stdout:
                log.write(line);log.flush();print(line,end="",flush=True)
            code=proc.wait()
    writejson(ev/(phase+"-Exit.json"),{"GradleExit":code})
    dst=ev/(phase+"-XML");dst.mkdir()
    if results.is_dir():
        for p in results.glob("TEST-*.xml"):shutil.copyfile(p,dst/p.name)
    return parse_phase(dst,traced,code)

def evidence_manifest(folder):
    f=folder/"Execution-Evidence-SHA256.csv"
    check(not f.exists(),"Execution manifest already exists")
    with f.open("w",encoding="utf-8",newline="") as fp:
        w=csv.writer(fp);w.writerow(["RelativePath","Bytes","SHA256"])
        for p in sorted(folder.rglob("*")):
            if p.is_file() and p!=f:w.writerow([p.relative_to(folder).as_posix(),p.stat().st_size,hashfile(p)])
    return hashfile(f)

def run(a):
    check(os.name=="nt","Android runtime execution is owner Windows only; no host SDK provisioned")
    check(a.expected_manifest,"Expected manifest required")
    manifest(KIT,a.expected_manifest)
    root=Path(r"D:\PREPVIA\02_Engineering_Checkpoints")
    source=root/SOURCE_DIR/"Candidate"
    inv=inventory()
    check(root.is_dir(),"Official checkpoint root unavailable")
    work=Path(tempfile.mkdtemp(prefix="PREPVIA-ER2-Run-"))
    ev=work/"Execution-Evidence";ev.mkdir()
    print("ER2 isolated work directory:",work,flush=True)
    result={"Checkpoint":CP,"Status":"ER2_EXECUTION_BLOCKED_OR_INCONCLUSIVE","PriorAcceptedReceiptSHA256":ER1_RECEIPT,
            "KitManifestSHA256":a.expected_manifest,"FreshFocusedRunAttempted":False,"FreshFocusedTestsExecuted":False,"FreshComprehensiveRegressionExecuted":False,
            "HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,"NewCapacityCredited":0,"MinimumTechnicalShortfallStillOpen":91,
            "ApprovalGatesClosed":0,"Final7QAcceptance":False,"PermanentRuntimeModified":False,"ProductionPromotion":False,"DeviceWrites":False,
            "ExecutionDirectory":str(work)}
    try:
        print("[1/5] Verifying accepted ER1 and original tracked candidate.",flush=True)
        result.update(verify_er1(root,work/"ER1-Rebuilt-Before"))
        result["OriginalTrackedBefore"]=verify_tracked(source,inv)
        traced=make_clones(source,work,inv)
        result["BaselineTrackedBefore"]=473;result["TracedTrackedBefore"]=473;result["TemporaryChangedTrackedFiles"]=1;result["AdditionalTestFiles"]=1
        local=Path(os.environ["LOCALAPPDATA"])
        cache=Path(a.gradle_home or local/"PREPVIA-C8-Restore-8d464dc4d86f/gradle-home")
        jbr=Path(a.java_home or r"C:\Program Files\Android\Android Studio\jbr")
        sdk=Path(a.sdk or local/"Android/Sdk")
        check((jbr/"bin/java.exe").is_file() and sdk.is_dir() and cache.is_dir(),"Approved local JBR/SDK/cache not found")
        gs=list((cache/"wrapper/dists/gradle-9.3.1-bin").glob("*/gradle-9.3.1/bin/gradle.bat"))
        check(len(gs)==1 and gs[0].is_file(),"Exactly one cached Gradle 9.3.1 distribution required; no download")
        gradle=gs[0]
        deps=work/"RobolectricOffline"
        jars=offline_jars(cache,a.robolectric_dependency_root,deps)
        writejson(ev/"Offline-Runtime-Inventory.json",jars)
        env=os.environ.copy()
        for key in list(env):
            if key.startswith(("PREPVIA_","ORG_GRADLE_PROJECT_","ACE_V")) or key in ("KEYSTORE_PATH","STORE_PASSWORD","KEY_ALIAS","KEY_PASSWORD","JAVA_TOOL_OPTIONS","JDK_JAVA_OPTIONS","_JAVA_OPTIONS","GRADLE_OPTS"):
                env.pop(key,None)
        env.update(JAVA_HOME=str(jbr),ANDROID_HOME=str(sdk),ANDROID_SDK_ROOT=str(sdk),GRADLE_USER_HOME=str(cache),
                   PREPVIA_ER2_ROBOLECTRIC_DIR=str(deps))
        print("[2/5] Exact two original historical tests on unchanged detached source.",flush=True)
        result["FreshFocusedRunAttempted"]=True
        baseline=run_gradle(work/"Baseline",ev,"Baseline",gradle,env,False)
        result["FreshFocusedTestsExecuted"]=True
        result["Baseline"]=baseline
        verify_tracked(work/"Baseline",inv,True)
        verify_tracked(work/"Traced",traced,True)
        verify_tracked(source,inv)
        print("[3/5] Same two tests plus one in-memory diagnostic with observation-only branch tracing.",flush=True)
        trace=run_gradle(work/"Traced",ev,"Traced",gradle,env,True)
        result["Traced"]=trace
        print("[4/5] Reverify all source hashes, exact temporary delta and accepted authorities.",flush=True)
        result["OriginalTrackedAfter"]=verify_tracked(source,inv)
        result["BaselineTrackedAfter"]=verify_tracked(work/"Baseline",inv,True)
        check(verify_tracked(work/"Traced",traced,True)==474,"Traced inventory mismatch")
        result["TracedTrackedAfter"]=473;result["TracedAddedTestAfter"]=1
        for name in ("Baseline","Traced"):pin(work/name/".env.example",hashfile(KIT/"Synthetic-Env-Example.txt"))
        verify_er1(root,work/"ER1-Rebuilt-After")
        manifest(KIT,a.expected_manifest)
        result.update(Status="ER2_RUNTIME_CAUSAL_PATH_REPRODUCED_PENDING_CTO_ACCEPTANCE",
                      FreshFocusedTestsExecuted=True,OriginalHistoricalTestsReproduced=2,
                      HistoricalFailureExecutions=4,DiagnosticTestPassed=1,GuardReturnObservations=3,
                      MissingDefinitionsFresh=31,GuardRuntimeBranchInstrumentedFresh=True,
                      OriginalSourceMismatches=0,BaselineSourceMismatches=0,TraceDeltaMismatches=0)
    except Exception as ex:
        result["Blocker"]=str(ex)
        # Preserve evidence and attempt original integrity recheck even on failure.
        try:result["OriginalTrackedAfter"]=verify_tracked(source,inv)
        except Exception as second:result["OriginalIntegrityError"]=str(second)
    writejson(ev/"Runtime-Summary.json",result)
    mh=evidence_manifest(ev)
    receipt={"Checkpoint":CP,"Status":result["Status"],"ExecutionEvidenceManifestSHA256":mh,
             "RuntimeSummarySHA256":hashfile(ev/"Runtime-Summary.json"),"AcceptedER1ReceiptSHA256":ER1_RECEIPT,
             "KitManifestSHA256":a.expected_manifest,"ExecutionEvidenceDirectory":str(ev),"CreatedUTC":datetime.now(timezone.utc).isoformat()}
    rp=work/"ER2-Run-Receipt.json";writejson(rp,receipt)
    print("[5/5] Diagnostic evidence sealed. Original regression status not changed.",flush=True)
    print(json.dumps({k:v for k,v in result.items() if k not in ("Baseline","Traced")},indent=2),flush=True)
    print("Receipt : "+str(rp));print("ReceiptSHA256 : "+hashfile(rp));print("ExecutionEvidenceManifestSHA256 : "+mh)
    return 0 if result["Status"]=="ER2_RUNTIME_CAUSAL_PATH_REPRODUCED_PENDING_CTO_ACCEPTANCE" else 2

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("--expected-manifest",required=True);parser.add_argument("--gradle-home")
    parser.add_argument("--java-home");parser.add_argument("--sdk");parser.add_argument("--robolectric-dependency-root")
    try: sys.exit(run(parser.parse_args()))
    except Exception as e: print("ER2 PRECHECK BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
