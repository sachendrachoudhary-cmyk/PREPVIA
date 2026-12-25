"""ER6 owner-side execution only. Fail closed; no official checkpoint installation."""
import argparse,csv,hashlib,importlib.util,json,os,re,shutil,subprocess,sys,tempfile
import xml.etree.ElementTree as ET
from pathlib import Path,PurePosixPath
from datetime import datetime,timezone

CP="ENG-JEE-SUNDAY.3D.8C.ER6"
ROOT=Path(r"D:\PREPVIA\02_Engineering_Checkpoints")
R5="ENG-JEE-SUNDAY-3D8C-ER5-20261224-151750-e5c6fe6c"
R5R="713B5863982757448F72E8175A520FB48E94DBD07132247E1151446637677322"
R5M="FA774B4075810C482FB1BF7CDEF64F7A8236F8E21C8844E81CC76EC5AB4AF953"
R5K="B0951656AF879A2E19FF6F0FD5BC743A7142420465DD8BB72FC1EF31CC58C840"
R5V="A4CA843479FC79D158BC4B81BC9068A115CC4570E616902EFCE895EB99F2E66B"
R5PY="EF2E9CA8818B1701455DF8B08EC82285A92972B31D84763FC1608515E5506079"
IH="06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB"
KIT=Path(__file__).resolve().parent
MANIFEST="Artifact-Inventory-SHA256.csv"
PASS="ER6_NATIVE_CONTRACT_EXECUTION_EVIDENCE_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE"
BLOCKED="ER6_EXECUTION_BLOCKED_OR_INCONCLUSIVE"
F1="com.example.Phase4AChemistryContentAuditTest::test09_chemistry_assessment_core_integration_audit"
F2="com.example.Phase6A5ProductionAISecurityValidationTest::test14_existingAssessmentEngineUntouched"

def require(ok,msg):
    if not ok: raise ValueError(msg)
def digest(p):
    h=hashlib.sha256()
    with p.open("rb") as f:
        for b in iter(lambda:f.read(1024*1024),b""):h.update(b)
    return h.hexdigest().upper()
def reparse(p):
    return p.is_symlink() or bool(getattr(p.lstat(),"st_file_attributes",0)&0x400)
def no_reparse(p):
    for x in (p,*p.parents):require(not reparse(x),"Reparse path: "+str(x))
def pin(p,h):
    require(re.fullmatch(r"[0-9a-fA-F]{64}",h) is not None,"Invalid SHA256")
    require(p.is_file() and not reparse(p) and digest(p)==h.upper(),"Hash/path mismatch: "+str(p))
    return p
def read(p):return json.loads(p.read_text(encoding="utf-8-sig"))
def csvrows(p):return list(csv.DictReader(p.read_text(encoding="utf-8-sig").splitlines()))
def write(p,obj):
    with p.open("x",encoding="utf-8",newline="\n") as f:json.dump(obj,f,indent=2,ensure_ascii=False);f.write("\n")
def rel(s):
    require(re.fullmatch(r"[A-Za-z0-9._/-]+",s) and all(t not in ("",".","..") for t in s.split("/")),"Unsafe path: "+s)
    return PurePosixPath(s)
def scan(folder):
    out={}
    for p in folder.rglob("*"):
        require(not reparse(p),"Reparse entry: "+str(p))
        if p.is_file():out[p.relative_to(folder).as_posix()]=p
    return out
def manifest(folder,h,receipt=None):
    no_reparse(folder)
    mp=pin(folder/MANIFEST,h);rr=csvrows(mp)
    names={r["RelativePath"] for r in rr}
    require(len(rr)==len(names)==len({s.casefold() for s in names}),"Duplicate manifest paths")
    require(set(scan(folder))==names|{MANIFEST}|({receipt} if receipt else set()),"File-set mismatch: "+str(folder))
    for r in rr:require(pin(folder/rel(r["RelativePath"]),r["SHA256"]).stat().st_size==int(r["Bytes"]),"Size mismatch")
    return rr
def create_manifest(folder,name):
    with (folder/name).open("x",encoding="utf-8",newline="") as f:
        w=csv.writer(f);w.writerow(["RelativePath","Bytes","SHA256"])
        for n,p in sorted(scan(folder).items()):
            if n!=name:w.writerow([n,p.stat().st_size,digest(p)])
    return digest(folder/name)
def copy_pin(src,dst,h):
    pin(src,h);dst.parent.mkdir(parents=True,exist_ok=True)
    require(not dst.exists(),"Unexpected destination: "+str(dst))
    shutil.copyfile(src,dst);pin(dst,h)
def authority(work):
    folder=ROOT/R5;name="PREPVIA-ER5-Receipt-"+R5+".json"
    r=read(pin(folder/name,R5R));outer=manifest(folder,R5M,name)
    require(r["Status"]=="ER5_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE" and r["Checkpoint"]=="ENG-JEE-SUNDAY.3D.8C.ER5" and r["OwnerCheckpointManifestSHA256"]==R5M and r["KitManifestSHA256"]==R5K and r["VerificationReceiptSHA256"]==R5V,"ER5 identity")
    rkit=folder/"Kit";inner=manifest(rkit,R5K)
    vr=read(pin(folder/"Verify-Only-Receipt.json",R5V))
    p=pin(rkit/"Verify-ER5.py",R5PY)
    sys.dont_write_bytecode=True
    spec=importlib.util.spec_from_file_location("er5_accepted",p);v=importlib.util.module_from_spec(spec);spec.loader.exec_module(v)
    require(v.ROOT==ROOT and v.KIT==rkit.resolve(),"ER5 verifier path")
    work.mkdir()
    s,m,inv,source=v.validate(R5K,work)
    require(all(k in r and r[k]==val for k,val in s.items() if k!="Status"),"ER5 installed summary drift")
    require(all(k in vr and vr[k]==val for k,val in s.items()),"ER5 verification summary drift")
    require(v.same_files(folder/"Owner-Rebuilt-ER5",rkit/"Evidence")==10,"ER5 evidence drift")
    for p in (KIT/"Authority").iterdir():
        if p.name=="Tracked-Inventory-473.csv":pin(p,IH);require(digest(m.KIT/p.name)==IH,"Inventory drift")
        else:require(digest(p)==digest(rkit/"Evidence"/p.name),"ER5 pin mismatch: "+p.name)
    require(len(inv)==473 and m.verify_tracked(source,inv,True)==473,"Original source integrity")
    return m,inv,source,{"AcceptedER5ReceiptSHA256":R5R,"AcceptedER5OuterManifestSHA256":R5M,"AcceptedER5InnerManifestSHA256":R5K,"ER5OuterArtifactsVerified":len(outer),"ER5InnerArtifactsVerified":len(inner),"ER5EvidenceRegenerated":10}
def plan():
    au=KIT/"Authority"
    wl=csvrows(au/"Future-Clone-AddOnly-Whitelist.csv")
    require(len(wl)==5 and len({x["Path"] for x in wl})==5,"Five-file whitelist")
    added={}
    for x in wl:
        p=x["Path"]
        require(re.fullmatch(r"app/src/test/java/com/example/ER6Recovery[A-Za-z]+\.kt",p) and x["CurrentExists"]=="False" and x["Scope"]=="DISPOSABLE_CLONE_ONLY" and x["AllowedChange"]=="ADD_ONLY_AFTER_SEPARATE_CTO_AUTHORIZATION","Invalid whitelist")
        added[p]=digest(KIT/"TestSources"/Path(p).name)
    require(set(scan(KIT/"TestSources"))=={Path(p).name for p in added},"Test-only source set mismatch")
    matrix=csvrows(au/"Native-Test-Execution-Matrix-45.csv")
    require(len(matrix)==45 and {x["ID"] for x in matrix}=={"R%02d"%n for n in range(1,46)},"Matrix coverage")
    new=[x["ExactPlannedTestIDs"] for x in matrix if x["ExecutionStatus"]=="PLANNED_TEST_NOT_WRITTEN_NOT_EXECUTED"]
    actual=[]
    for f in (KIT/"TestSources").glob("*.kt"):
        t=f.read_text()
        require(t.startswith("package com.example\n") and "@Ignore" not in t,"Invalid source annotation")
        methods=re.findall(r"@Test\s+fun\s+([A-Za-z0-9_]+)\s*\(",t)
        actual.extend("com.example."+f.stem+"::"+x for x in methods)
    require(len(new)==len(set(new))==len(actual)==len(set(actual))==41 and set(new)==set(actual),"41 exact planned identities mismatch")
    old=read(au/"Existing-Test-Characterization-Register.json")
    hist=old["HistoricalFailureIDs"]
    require(hist==[F1,F2],"Historical ID drift")
    legacy=old["Legacy15"];iso=[x for rows in old["CompanionIsolation5"].values() for x in rows]
    originals=hist+legacy+iso
    require(len(legacy)==15 and len(iso)==5 and len(originals)==len(set(originals))==22 and not set(originals)&set(new),"Original ID set")
    return added,sorted(new),originals
def inventory():
    rows=csvrows(pin(KIT/"Authority/Tracked-Inventory-473.csv",IH))
    inv={str(rel(x["Path"])):x["SHA256"].upper() for x in rows}
    require(len(rows)==len(inv)==473,"Inventory")
    return inv
def check_clone(folder,want):
    require(folder.is_dir(),"Clone absent")
    for n,h in want.items():pin(folder/rel(n),h)
    sources=set("app/src/"+n for n in scan(folder/"app/src"))
    require(sources=={n for n in want if n.startswith("app/src/")},"Clone source additions/deltas beyond whitelist")
    pin(folder/".env.example",digest(KIT/"Synthetic-Env-Example.txt"))
    require(not (folder/".env").exists() and not (folder/"app/google-services.json").exists(),"Unexpected local credentials file")
    return len(want)
def make_clone(source,folder,inv,additions):
    folder.mkdir()
    for n,h in inv.items():copy_pin(source/rel(n),folder/rel(n),h)
    for n,h in additions.items():
        require(n not in inv and n.startswith("app/src/test/java/com/example/"),"Not an add-only path")
        copy_pin(KIT/"TestSources"/Path(n).name,folder/rel(n),h)
    copy_pin(KIT/"Synthetic-Env-Example.txt",folder/".env.example",digest(KIT/"Synthetic-Env-Example.txt"))
    require(set(scan(folder))==set(inv)|set(additions)|{".env.example"},"Initial clone file set")
    return check_clone(folder,{**inv,**additions})
def copy_tree_verified(src,dst,exclude=lambda p:False):
    require(src.is_dir(),"Unavailable cache directory: "+str(src));no_reparse(src)
    dst.mkdir(parents=True)
    out=[]
    for root,dirs,files in os.walk(src,followlinks=False):
        root=Path(root)
        for d in dirs:require(not reparse(root/d),"Toolchain reparse directory")
        for file in files:
            p=root/file
            if exclude(p):continue
            require(not reparse(p),"Toolchain reparse file")
            h=digest(p);q=dst/p.relative_to(src);copy_pin(p,q,h)
            out.append({"RelativePath":p.relative_to(src).as_posix(),"SHA256":h,"Bytes":p.stat().st_size})
    require(out,"Empty dependency copy");return out
def offline_tools(a,work,ev,m):
    local=Path(os.environ["LOCALAPPDATA"])
    cache=Path(a.gradle_home or local/"PREPVIA-C8-Restore-8d464dc4d86f/gradle-home").resolve()
    java=Path(a.java_home or r"C:\Program Files\Android\Android Studio\jbr").resolve()
    sdk=Path(a.sdk or local/"Android/Sdk").resolve()
    sdk36=sdk/"platforms/android-36.1/android.jar"
    require((java/"bin/java.exe").is_file() and sdk36.is_file() and (sdk/"build-tools").is_dir(),"Approved JBR/compile SDK 36.1 unavailable (no download)")
    no_reparse(java);no_reparse(sdk);no_reparse(cache)
    gs=list((cache/"wrapper/dists/gradle-9.3.1-bin").glob("*/gradle-9.3.1/bin/gradle.bat"))
    require(len(gs)==1 and gs[0].is_file(),"Exactly one local Gradle 9.3.1 required; no download")
    dist=work/"Toolchain/gradle-9.3.1"
    distrows=copy_tree_verified(gs[0].parent.parent,dist)
    gh=work/"GradleHome"
    src=cache/"caches/modules-2"
    require((src/"files-2.1").is_dir(),"Offline module files missing")
    # Only artifact files and binary dependency metadata. No gradle.properties/init scripts/credentials.
    good=[src/"files-2.1"]+sorted(p for p in src.glob("metadata-*") if p.is_dir())
    require(len(good)>1,"Offline module metadata missing")
    module={}
    for subtree in good:
        module[subtree.name]=copy_tree_verified(subtree,gh/"caches/modules-2"/subtree.name,lambda p:p.name.endswith((".lock",".lck")) or p.name=="gc.properties")
    # If approved source cache already contains a provisioned JVM, keep a local copy, without downloading.
    jdk=[]
    if (cache/"jdks").is_dir() and any((cache/"jdks").iterdir()):
        jdk=copy_tree_verified(cache/"jdks",gh/"jdks",lambda p:p.name.endswith((".lock",".lck")))
    rb=work/"RobolectricOffline"
    jars=m.offline_jars(cache,a.robolectric_dependency_root,rb)
    write(ev/"Toolchain-Copy-Inventory.json",{"GradleDistribution":distrows,"DependencyCache":module,"CachedJDKs":jdk,"Robolectric":jars,
        "JavaExeSHA256":digest(java/"bin/java.exe"),"JavaReleaseSHA256":digest(java/"release") if (java/"release").is_file() else None,
        "SDK36AndroidJarSHA256":digest(sdk36),"InputGradleHome":str(cache),"InputJavaHome":str(java),"InputSDK":str(sdk)})
    return dist/"bin/gradle.bat",gh,java,sdk,rb

def parse_phase(xml,ids,hist,code):
    """Always retain exact observed identities and outcomes, not just passing counts."""
    expected=set(ids);cases={};errors=[]
    files=sorted(xml.glob("TEST-*.xml"))
    expected_files={"TEST-"+x.split("::")[0]+".xml" for x in ids}
    if {p.name for p in files}!=expected_files:errors.append("Missing/unexpected XML files")
    for p in files:
        try:
            root=ET.parse(p).getroot()
            tests=list(root.iter("testcase"))
            if root.tag!="testsuite" or root.get("name")!=p.name[5:-4]:errors.append("Unexpected suite identity "+p.name)
            expected_counts={"tests":len(tests),"failures":sum(bool(t.findall("failure")) for t in tests),"errors":sum(bool(t.findall("error")) for t in tests),"skipped":sum(bool(t.findall("skipped")) for t in tests)}
            for k,n in expected_counts.items():
                if int(root.get(k,"-1"))!=n:errors.append("Suite count mismatch "+p.name+" "+k)
            for tc in tests:
                ident=str(tc.get("classname"))+"::"+str(tc.get("name"))
                if tc.get("classname")!=p.name[5:-4]:errors.append("Class mismatch "+ident)
                if ident in cases:errors.append("Duplicate ID "+ident);continue
                fs=tc.findall("failure")
                outcome="PASS";msg="";typ=""
                if tc.findall("skipped"):outcome="SKIPPED"
                elif tc.findall("error"):outcome="ERROR"
                elif fs:
                    outcome="FAIL";msg=fs[0].get("message","");typ=fs[0].get("type","")
                    correct=(ident==F1 and "Must contain 18 pre-configured Chemistry assessments" in msg and "expected:<18> but was:<0>" in msg) or (ident==F2 and "Biology assessments must be present" in msg)
                    if ident in hist and len(fs)==1 and typ=="java.lang.AssertionError" and correct:outcome="EXPECTED_HISTORICAL_FAILURE"
                cases[ident]={"Outcome":outcome,"Message":msg,"FailureType":typ,"XMLSHA256":digest(p)}
                wanted="EXPECTED_HISTORICAL_FAILURE" if ident in hist else "PASS"
                if outcome!=wanted:errors.append(ident+": expected "+wanted+", actual "+outcome)
        except Exception as e:errors.append("Could not parse "+p.name+": "+str(e))
    if set(cases)!=expected:errors.append("Exact case set mismatch")
    if code!=(1 if hist else 0):errors.append("Unexpected Gradle exit "+str(code))
    return {"GradleExit":code,"ExpectedIDs":ids,"ObservedIDs":sorted(cases),"MissingIDs":sorted(expected-set(cases)),"UnexpectedIDs":sorted(set(cases)-expected),
        "Cases":cases,"Expected":len(ids),"Executed":len(cases),"Passed":sum(x["Outcome"]=="PASS" for x in cases.values()),
        "ExpectedHistoricalFailures":sum(x["Outcome"]=="EXPECTED_HISTORICAL_FAILURE" for x in cases.values()),"Errors":errors,"ExactOutcomeAccepted":not errors}
def phase(clone,ev,work,label,ids,hist,tools):
    gradle,gh,java,sdk,rb=tools
    h=work/(label+"-UserHome");h.mkdir()
    temp=h/"Temp";temp.mkdir();android=h/"Android";android.mkdir()
    args=[":app:testDebugUnitTest","--offline","--rerun-tasks","--console=plain","--no-configuration-cache","--no-build-cache","--no-daemon",
        "-Porg.gradle.java.installations.auto-download=false","-Dorg.gradle.java.installations.auto-download=false","-Pandroid.builder.sdkDownload=false",
        "-Duser.home="+str(h),"-Djava.io.tmpdir="+str(temp),
        "-PPREPVIA_DEV_BUILD=false","-PPREPVIA_GOOGLE_SIGN_IN_ENABLED=false","-PPREPVIA_COUPON_TEST_PUBLIC_KEY=","-PPREPVIA_FIREBASE_PROJECT_ID=",
        "-PPREPVIA_GATEWAY_DEVELOPMENT_URL=http://10.0.2.2:8080/v1/ai","-PPREPVIA_GATEWAY_STAGING_URL=","-PPREPVIA_GATEWAY_PRODUCTION_URL=",
        "--init-script",str(KIT/"ER6-test.init.gradle")]
    for x in ids:args+=["--tests",x.replace("::",".")]
    # Inherit only basic Windows process environment; never inherit project or service credentials.
    allowed={"SYSTEMROOT","WINDIR","SYSTEMDRIVE","COMSPEC","PATH","PATHEXT","OS","PROCESSOR_ARCHITECTURE",
        "PROCESSOR_IDENTIFIER","PROCESSOR_LEVEL","PROCESSOR_REVISION","NUMBER_OF_PROCESSORS","USERNAME"}
    env={k:v for k,v in os.environ.items() if k.upper() in allowed}
    appdata=h/"AppData/Roaming";localdata=h/"AppData/Local"
    appdata.mkdir(parents=True);localdata.mkdir(parents=True)
    shell=shutil.which("pwsh")
    require(shell is not None,"Approved PowerShell 7 executable unavailable")
    env.update(JAVA_HOME=str(java),ANDROID_HOME=str(sdk),ANDROID_SDK_ROOT=str(sdk),GRADLE_USER_HOME=str(gh),
        ANDROID_USER_HOME=str(android),HOME=str(h),USERPROFILE=str(h),APPDATA=str(appdata),LOCALAPPDATA=str(localdata),TEMP=str(temp),TMP=str(temp),
        PREPVIA_ER6_ROBOLECTRIC_DIR=str(rb),PREPVIA_ER6_TEST_HOME=str(h),PREPVIA_ER6_TEST_TEMP=str(temp),
        PREPVIA_ER6_GRADLE_ARGS=json.dumps(args),PREPVIA_ER6_GRADLE_EXE=str(gradle))
    results=clone/"app/build/test-results/testDebugUnitTest";require(not results.exists(),"Stale result directory")
    write(ev/(label+"-Command.json"),{"Gradle":str(gradle),"Arguments":args,"WorkingDirectory":str(clone),"GradleHome":str(gh),"TestUserHome":str(h)})
    cmd=[shell,"-NoLogo","-NoProfile","-Command","$ErrorActionPreference='Continue'; $a=@(ConvertFrom-Json $env:PREPVIA_ER6_GRADLE_ARGS); & $env:PREPVIA_ER6_GRADLE_EXE @a; exit $LASTEXITCODE"]
    with (ev/(label+"-Gradle.log")).open("x",encoding="utf-8") as log:
        with subprocess.Popen(cmd,cwd=clone,env=env,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,encoding="utf-8",errors="replace") as proc:
            for line in proc.stdout:log.write(line);log.flush();print(line,end="",flush=True)
            code=proc.wait()
    dst=ev/(label+"-XML");dst.mkdir()
    if results.is_dir():
        for p in results.glob("TEST-*.xml"):copy_pin(p,dst/p.name,digest(p))
    res=parse_phase(dst,ids,set(hist),code);write(ev/(label+"-Results.json"),res)
    return res
def run(a):
    require(os.name=="nt","Owner Windows native tooling required; no simulated execution receipt")
    no_reparse(ROOT);manifest(KIT,a.expected_manifest)
    inv=inventory();add,new,old=plan()
    work=Path(tempfile.mkdtemp(prefix="PREPVIA-ER6-Run-"));ev=work/"Execution-Evidence";ev.mkdir()
    print("ER6 disposable work directory: "+str(work),flush=True)
    result={"Checkpoint":CP,"Status":BLOCKED,"KitManifestSHA256":a.expected_manifest.upper(),"ExecutionDirectory":str(work),
        "PlannedNewNativeTests":41,"PlannedOriginalCharacterizationTests":22,"NewNativePassed":0,"OriginalNativePassed":0,"OriginalHistoricalFailuresReproduced":0,
        "HistoricalFailuresUnresolved":2,"HistoricalFailuresResolved":0,"HistoricalFailuresWaived":0,"HistoricalComprehensivePassed":1600,"HistoricalComprehensiveExpected":1602,
        "FreshComprehensiveRegressionExecuted":False,"FullRegressionAccepted":False,"Final7QAcceptance":False,"PermanentRuntimeImplementation":False,
        "ProductionPromotion":False,"ProductionDatabaseModified":False,"DeviceWrites":False,"Activated":0,"NewCapacityCredited":0,"MinimumTechnicalShortfallStillOpen":91,
        "RealTargetsHeld":31,"RealWrites":0,"ApprovalGatesClosed":0,"RightsClearances":0,"IndependentTeacherApprovals":0,"AcademicReleaseApprovals":0,"FreshJeeEndToEndIsolationTestExecuted":False,
        "NativeAdapterScope":"Test-only policy and synthetic Room integration. No production routing or academic authorization."}
    source=None;m=None;clones={}
    try:
        print("[1/5] Verify accepted ER5 and recursively replay its authority.",flush=True)
        m,ownerinv,source,auth=authority(work/"ER5-Replay")
        require(ownerinv==inv,"Accepted original inventory differs");result.update(auth)
        result["OriginalTrackedBefore"]=m.verify_tracked(source,inv,True)
        newclone=work/"New";baseclone=work/"Baseline"
        print("[2/5] Create independently verified disposable clones and offline toolchain copy.",flush=True)
        clones[newclone]={**inv,**add};clones[baseclone]=inv
        result["NewCloneTrackedBefore"]=make_clone(source,newclone,inv,add)
        result["BaselineCloneTrackedBefore"]=make_clone(source,baseclone,inv,{})
        write(ev/"Allowed-Test-Additions.json",add);write(ev/"Exact-Execution-Plan.json",{"New":new,"Original":old,"ExpectedHistoricalFailures":[F1,F2]})
        tools=offline_tools(a,work,ev,m)
        print("[3/5] Execute 41 new native test-only methods.",flush=True)
        rr=phase(newclone,ev,work,"New",new,[],tools)
        result.update(NewNativeExecuted=rr["Executed"],NewNativePassed=rr["Passed"],NewGradleExit=rr["GradleExit"],NewOutcomeErrors=rr["Errors"])
        require(rr["ExactOutcomeAccepted"],"New native contract execution not accepted; inspect New-Results.json and log")
        for cl,want in clones.items():check_clone(cl,want)
        require(m.verify_tracked(source,inv,True)==473,"Original source drift")
        print("[4/5] Execute 22 unchanged original methods in a separate baseline clone.",flush=True)
        rr=phase(baseclone,ev,work,"Original",old,[F1,F2],tools)
        result.update(OriginalNativeExecuted=rr["Executed"],OriginalNativePassed=rr["Passed"],OriginalHistoricalFailuresReproduced=rr["ExpectedHistoricalFailures"],OriginalGradleExit=rr["GradleExit"],OriginalOutcomeErrors=rr["Errors"])
        require(rr["ExactOutcomeAccepted"],"Original characterization outcome differs; inspect Original-Results.json and log")
        result["OriginalTrackedAfter"]=m.verify_tracked(source,inv,True)
        result["NewCloneTrackedAfter"]=check_clone(newclone,clones[newclone])
        result["BaselineCloneTrackedAfter"]=check_clone(baseclone,clones[baseclone])
        require(manifest(KIT,a.expected_manifest),"Kit drift")
        manifest(ROOT/R5,R5M,"PREPVIA-ER5-Receipt-"+R5+".json")
        pin(ROOT/R5/("PREPVIA-ER5-Receipt-"+R5+".json"),R5R)
        print("Replaying accepted authority again after execution.",flush=True)
        _,afterinv,aftersource,afterauth=authority(work/"ER5-PostExecution-Replay")
        require(afterinv==inv and aftersource==source and afterauth==auth,"Accepted authority changed after execution")
        result["AcceptedAuthorityReverifiedAfter"]=True
        result.update(Status=PASS,OriginalSourceMismatches=0,NewCloneOriginalSourceMismatches=0,BaselineSourceMismatches=0,NewTestOnlyAdditions=5,UnexpectedCloneSourceChanges=0)
    except Exception as e:
        result["Blocker"]=str(e)
        print("ER6 BLOCKED: "+str(e),flush=True)
    finally:
        # Even on a blocked/partial run, attempt rechecks before sealing any evidence.
        if source is not None:
            try:result["OriginalTrackedAfter"]=m.verify_tracked(source,inv,True)
            except Exception as e:result["OriginalIntegrityError"]=str(e);result["Status"]=BLOCKED
        for cl,want in clones.items():
            if cl.exists():
                try:result[cl.name+"CloneIntegrityAfter"]=check_clone(cl,want)
                except Exception as e:result[cl.name+"CloneIntegrityError"]=str(e);result["Status"]=BLOCKED
        try:manifest(KIT,a.expected_manifest)
        except Exception as e:result["KitIntegrityError"]=str(e);result["Status"]=BLOCKED
    write(ev/"Runtime-Summary.json",result)
    mh=create_manifest(ev,"Execution-Evidence-SHA256.csv")
    pin(ev/"Execution-Evidence-SHA256.csv",mh)
    rows=csvrows(ev/"Execution-Evidence-SHA256.csv")
    require(len(rows)==len({r["RelativePath"] for r in rows}) and set(scan(ev))=={r["RelativePath"] for r in rows}|{"Execution-Evidence-SHA256.csv"},"Sealed evidence file set")
    for r in rows:
        require(pin(ev/rel(r["RelativePath"]),r["SHA256"]).stat().st_size==int(r["Bytes"]),"Sealed evidence size")
    receipt={**result,"CreatedUTC":datetime.now(timezone.utc).isoformat(),"ExecutionEvidenceDirectory":str(ev),
        "ExecutionEvidenceManifestSHA256":mh,"RuntimeSummarySHA256":digest(ev/"Runtime-Summary.json"),"FinalER6CheckpointCreated":False}
    rp=work/"ER6-Run-Receipt.json";write(rp,receipt)
    print("[5/5] Execution evidence sealed. No installation, waiver, activation or release.",flush=True)
    for k,val in result.items():print(k+" : "+str(val),flush=True)
    print("Receipt : "+str(rp));print("ReceiptSHA256 : "+digest(rp));print("ExecutionEvidenceManifestSHA256 : "+mh)
    return 0 if result["Status"]==PASS else 2
if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--expected-manifest",required=True);p.add_argument("--gradle-home");p.add_argument("--java-home");p.add_argument("--sdk");p.add_argument("--robolectric-dependency-root")
    try:sys.exit(run(p.parse_args()))
    except Exception as e:print("ER6 PREFLIGHT BLOCKED: "+str(e),file=sys.stderr);sys.exit(2)
