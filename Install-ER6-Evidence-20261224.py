"""Pin and independently reparse the successful ER6 owner run, then archive evidence only.

No Gradle, Android, APK, device, database, runtime source edits, activation or formal acceptance.
Runs on the owner workstation; all previous authorities are replayed read-only.
"""
import argparse
import hashlib
import importlib.util
import json
import os
import re
import shutil
import sys
import tempfile
import uuid
from datetime import datetime, timezone
from pathlib import Path

KIT_MANIFEST = "127066302A6332F9280B72ED9B75AFE3AA3DE8AE77F599B0ABA6B4446583220D"
RUNNER_HASH = "9394E02292BD1344F8FBFCACD176D43AB514ACEA0E072256751A0AB29B3784C1"
RUN_RECEIPT = "42C9D2EC0E0FA2C26CF22C1EB56C21DB1F84E4037A133C913D789A4F47EF5AF6"
RUN_MANIFEST = "7DC6CD4DC8B22A9E774B9F7C066A55016F907B91DA1C6658D7F49303C6F34F01"
RUN_STATUS = "ER6_NATIVE_CONTRACT_EXECUTION_EVIDENCE_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE"
OWNER_STATUS = "ER6_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE"
CP = "ENG-JEE-SUNDAY.3D.8C.ER6"

def require(ok, msg):
    if not ok:
        raise ValueError(msg)

def digest(p):
    h = hashlib.sha256()
    with p.open("rb") as f:
        for b in iter(lambda: f.read(1024 * 1024), b""):
            h.update(b)
    return h.hexdigest().upper()

def import_runner(kit):
    p = kit / "ER6.py"
    require(p.is_file() and digest(p) == RUNNER_HASH, "Pinned ER6.py mismatch")
    sys.dont_write_bytecode = True
    spec = importlib.util.spec_from_file_location("er6_accepted", p)
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    require(m.KIT == kit.resolve() and m.CP == CP and m.PASS == RUN_STATUS, "Runner identity")
    require(len(m.manifest(kit, KIT_MANIFEST)) == 18, "ER6 manifest artifact count")
    return m

def exact(record, expected, label):
    for k, v in expected.items():
        require(k in record and type(record[k]) is type(v) and record[k] == v, label + " mismatch: " + k)

def evidence_set(new, old):
    names = {"Allowed-Test-Additions.json", "Exact-Execution-Plan.json", "Toolchain-Copy-Inventory.json", "Runtime-Summary.json"}
    for phase, ids in (("New", new), ("Original", old)):
        names.update(phase + x for x in ("-Command.json", "-Gradle.log", "-Results.json"))
        names.update(phase + "-XML/TEST-" + ident.split("::")[0] + ".xml" for ident in ids)
    require(len(names) == 19, "Expected 19 execution artifacts")
    return names

def verify_evidence(m, ev, names):
    m.no_reparse(ev)
    mf = m.pin(ev / "Execution-Evidence-SHA256.csv", RUN_MANIFEST)
    rows = m.csvrows(mf)
    paths = [r["RelativePath"] for r in rows]
    require(len(rows) == len(set(paths)) == len({p.casefold() for p in paths}) == 19, "Execution artifact count/duplicate path")
    require(set(paths) == names, "Execution manifest exact file set")
    require(set(m.scan(ev)) == names | {mf.name}, "Actual execution evidence file set differs")
    for row in rows:
        p = m.pin(ev / m.rel(row["RelativePath"]), row["SHA256"])
        require(p.stat().st_size == int(row["Bytes"]), "Execution artifact length mismatch")
    return rows

def check_command(m, ev, run, kit, label, ids):
    cmd = m.read(ev / (label + "-Command.json"))
    clone = run / ("New" if label == "New" else "Baseline")
    home = run / (label + "-UserHome")
    require(Path(cmd["Gradle"]).resolve() == (run / "Toolchain/gradle-9.3.1/bin/gradle.bat").resolve(), label + " Gradle path")
    require(Path(cmd["WorkingDirectory"]).resolve() == clone.resolve(), label + " clone path")
    require(Path(cmd["GradleHome"]).resolve() == (run / "GradleHome").resolve(), label + " Gradle home")
    require(Path(cmd["TestUserHome"]).resolve() == home.resolve(), label + " test user home")
    a = cmd["Arguments"]
    require(isinstance(a, list) and all(isinstance(x, str) for x in a), label + " arguments")
    prefix = [":app:testDebugUnitTest", "--offline", "--rerun-tasks", "--console=plain",
              "--no-configuration-cache", "--no-build-cache", "--no-daemon",
              "-Porg.gradle.java.installations.auto-download=false", "-Dorg.gradle.java.installations.auto-download=false",
              "-Pandroid.builder.sdkDownload=false"]
    require(a[:len(prefix)] == prefix, label + " command offline scope")
    j = len(prefix)
    for opt, expected in (("-Duser.home=", home), ("-Djava.io.tmpdir=", home / "Temp")):
        require(a[j].startswith(opt) and Path(a[j][len(opt):]).resolve() == expected.resolve(), label + " isolated home")
        j += 1
    flags = ["-PPREPVIA_DEV_BUILD=false", "-PPREPVIA_GOOGLE_SIGN_IN_ENABLED=false", "-PPREPVIA_COUPON_TEST_PUBLIC_KEY=",
             "-PPREPVIA_FIREBASE_PROJECT_ID=", "-PPREPVIA_GATEWAY_DEVELOPMENT_URL=http://10.0.2.2:8080/v1/ai",
             "-PPREPVIA_GATEWAY_STAGING_URL=", "-PPREPVIA_GATEWAY_PRODUCTION_URL=", "--init-script"]
    require(a[j:j+len(flags)] == flags, label + " safe build flags")
    j += len(flags)
    require(Path(a[j]).resolve() == (kit / "ER6-test.init.gradle").resolve(), label + " init script path")
    j += 1
    filters = [v for ident in ids for v in ("--tests", ident.replace("::", "."))]
    require(a[j:] == filters, label + " exact test filters")

def reparse(m, ev, run, kit, added, new, old, s):
    require(m.read(ev / "Allowed-Test-Additions.json") == added, "Five-file whitelist differs")
    require(m.read(ev / "Exact-Execution-Plan.json") == {"New": new, "Original": old, "ExpectedHistoricalFailures": [m.F1, m.F2]}, "Sealed plan differs")
    actual = {}
    for label, ids, hist, code, passed in (("New", new, set(), 0, 41), ("Original", old, {m.F1, m.F2}, 1, 20)):
        check_command(m, ev, run, kit, label, ids)
        res = m.parse_phase(ev / (label + "-XML"), ids, hist, code)
        require(res == m.read(ev / (label + "-Results.json")), label + " raw XML / sealed results divergence")
        exact(res, {"GradleExit": code, "Expected": len(ids), "Executed": len(ids), "Passed": passed,
                    "ExpectedHistoricalFailures": len(hist), "MissingIDs": [], "UnexpectedIDs": [], "Errors": [],
                    "ExactOutcomeAccepted": True}, label + " reparse")
        observed_fail = {k for k,v in res["Cases"].items() if v["Outcome"] != "PASS"}
        require(observed_fail == hist, label + " unexpected failure identities")
        log = (ev / (label + "-Gradle.log")).read_text(encoding="utf-8")
        if label == "New":
            require("BUILD SUCCESSFUL" in log and "BUILD FAILED" not in log, "New Gradle log outcome")
        else:
            require("22 tests completed, 2 failed" in log and "BUILD FAILED" in log, "Original Gradle log outcome")
            require(all(c.split("::")[1] + " FAILED" in log for c in hist), "Historical failed method missing from log")
        actual[label] = res
    require(s["NewNativeExecuted"] == actual["New"]["Executed"] and s["NewNativePassed"] == actual["New"]["Passed"], "New summary counts")
    require(s["OriginalNativeExecuted"] == actual["Original"]["Executed"] and s["OriginalNativePassed"] == actual["Original"]["Passed"]
            and s["OriginalHistoricalFailuresReproduced"] == actual["Original"]["ExpectedHistoricalFailures"], "Original summary counts")
    return actual

def compare_tree(m, canonical, other):
    m.no_reparse(canonical)
    m.no_reparse(other)
    a = {n: digest(p) for n,p in m.scan(canonical).items()}
    b = {n: digest(p) for n,p in m.scan(other).items()}
    require(len(a) == len(b) == 10 and a == b, "Regenerated ER5 evidence differs: " + str(other))

def expected_summary(m):
    return {
        "Checkpoint": CP, "Status": RUN_STATUS, "KitManifestSHA256": KIT_MANIFEST,
        "PlannedNewNativeTests": 41, "PlannedOriginalCharacterizationTests": 22,
        "NewNativePassed": 41, "OriginalNativePassed": 20, "OriginalHistoricalFailuresReproduced": 2,
        "HistoricalFailuresUnresolved": 2, "HistoricalFailuresResolved": 0, "HistoricalFailuresWaived": 0,
        "HistoricalComprehensivePassed": 1600, "HistoricalComprehensiveExpected": 1602,
        "FreshComprehensiveRegressionExecuted": False, "FullRegressionAccepted": False, "Final7QAcceptance": False,
        "PermanentRuntimeImplementation": False, "ProductionPromotion": False, "ProductionDatabaseModified": False,
        "DeviceWrites": False, "Activated": 0, "NewCapacityCredited": 0, "MinimumTechnicalShortfallStillOpen": 91,
        "RealTargetsHeld": 31, "RealWrites": 0, "ApprovalGatesClosed": 0, "RightsClearances": 0,
        "IndependentTeacherApprovals": 0, "AcademicReleaseApprovals": 0, "FreshJeeEndToEndIsolationTestExecuted": False,
        "NativeAdapterScope": "Test-only policy and synthetic Room integration. No production routing or academic authorization.",
        "AcceptedER5ReceiptSHA256": m.R5R, "AcceptedER5OuterManifestSHA256": m.R5M, "AcceptedER5InnerManifestSHA256": m.R5K,
        "ER5OuterArtifactsVerified": 34, "ER5InnerArtifactsVerified": 21, "ER5EvidenceRegenerated": 10,
        "OriginalTrackedBefore": 473, "NewCloneTrackedBefore": 478, "BaselineCloneTrackedBefore": 473,
        "NewNativeExecuted": 41, "NewGradleExit": 0, "NewOutcomeErrors": [],
        "OriginalNativeExecuted": 22, "OriginalGradleExit": 1, "OriginalOutcomeErrors": [],
        "OriginalTrackedAfter": 473, "NewCloneTrackedAfter": 478, "BaselineCloneTrackedAfter": 473,
        "AcceptedAuthorityReverifiedAfter": True, "OriginalSourceMismatches": 0, "NewCloneOriginalSourceMismatches": 0,
        "BaselineSourceMismatches": 0, "NewTestOnlyAdditions": 5, "UnexpectedCloneSourceChanges": 0,
        "NewCloneIntegrityAfter": 478, "BaselineCloneIntegrityAfter": 473
    }

def main(kit, run):
    require(os.name == "nt", "Owner Windows execution required")
    require(kit.is_dir() and run.is_dir(), "Original ER6 kit/run unavailable")
    require(run.name == "PREPVIA-ER6-Run-w2w4_f_u", "Unexpected run directory")
    m = import_runner(kit)
    root = m.ROOT
    require(root.is_dir(), "Official checkpoint root unavailable")
    for p in (root, kit, run):
        m.no_reparse(p)
    rp = m.pin(run / "ER6-Run-Receipt.json", RUN_RECEIPT)
    r = m.read(rp)
    ev = run / "Execution-Evidence"
    exact(r, {"Checkpoint": CP, "Status": RUN_STATUS, "ExecutionEvidenceManifestSHA256": RUN_MANIFEST,
              "KitManifestSHA256": KIT_MANIFEST, "FinalER6CheckpointCreated": False}, "Execution receipt")
    require(Path(r["ExecutionDirectory"]).resolve() == run.resolve(), "Receipt run directory mismatch")
    require(Path(r["ExecutionEvidenceDirectory"]).resolve() == ev.resolve(), "Receipt evidence path mismatch")
    print("[1/4] Pinned original ER6 kit and successful owner execution receipt verified.", flush=True)
    added, new, old = m.plan()
    names = evidence_set(new, old)
    rows = verify_evidence(m, ev, names)
    s = m.read(m.pin(ev / "Runtime-Summary.json", r["RuntimeSummarySHA256"]))
    ex = expected_summary(m)
    exact(s, ex, "Runtime summary")
    require(set(s) == set(ex) | {"ExecutionDirectory"}, "Unexpected summary fields")
    require(Path(s["ExecutionDirectory"]).resolve() == run.resolve(), "Summary run directory mismatch")
    require(all(k in r and type(r[k]) is type(v) and r[k] == v for k,v in s.items()), "Receipt / summary mismatch")
    require(set(r) == set(s) | {"CreatedUTC", "ExecutionEvidenceDirectory", "ExecutionEvidenceManifestSHA256",
                              "RuntimeSummarySHA256", "FinalER6CheckpointCreated"}, "Unexpected receipt fields")
    results = reparse(m, ev, run, kit, added, new, old, s)
    print("[2/4] 19 sealed artifacts, nine raw XML reports, 63 exact test identities, 61 passes and two unchanged assertion failures independently reparsed.", flush=True)
    canonical = root / m.R5 / "Kit/Evidence"
    pre = run / "ER5-Replay/Regenerated-ER5"
    post = run / "ER5-PostExecution-Replay/Regenerated-ER5"
    compare_tree(m, canonical, pre)
    compare_tree(m, canonical, post)
    with tempfile.TemporaryDirectory(prefix="PREPVIA-ER6-Install-Replay-") as t:
        replay = Path(t) / "Fresh"
        prior, inv, source, auth = m.authority(replay)
        require(inv == m.inventory() and len(inv) == 473 and set(inv).isdisjoint(added), "Accepted source inventory/whitelist")
        exact(auth, {k: s[k] for k in auth}, "Fresh ER5 authority")
        fresh = replay / "Regenerated-ER5"
        compare_tree(m, canonical, fresh)
        def sources():
            require(prior.verify_tracked(source, inv, True) == 473, "Original tracked source drift")
            require(m.check_clone(run / "New", {**inv, **added}) == 478, "New disposable clone drift")
            require(m.check_clone(run / "Baseline", inv) == 473, "Baseline clone drift")
        sources()
        print("[3/4] Recursive ER5/ER4/ER3/ER2/ER1/7P replay, 473 original and both clone inventories, and all ten regenerated ER5 files verified.", flush=True)
        stamp = datetime.now().strftime("%Y%m%d-%H%M%S") + "-" + uuid.uuid4().hex[:8]
        dest = root / ("ENG-JEE-SUNDAY-3D8C-ER6-" + stamp)
        stage = root / ("ER6-INSTALL-INCOMPLETE-" + stamp)
        require(not dest.exists() and not stage.exists(), "Unique checkpoint collision")
        stage.mkdir()
        print("Staging evidence-only checkpoint: " + str(stage), flush=True)
        # Include only sealed evidence, not candidate clones, build outputs outside evidence, caches, or credentials.
        shutil.copytree(kit, stage / "Kit")
        shutil.copytree(ev, stage / "Execution-Evidence")
        for d,p in (("ER5-Rebuilt-Before", pre), ("ER5-Rebuilt-After", post), ("ER5-Install-Replay", fresh)):
            shutil.copytree(p, stage / d)
            compare_tree(m, canonical, stage / d)
        shutil.copyfile(rp, stage / rp.name)
        installer = Path(__file__).resolve()
        shutil.copyfile(installer, stage / installer.name)
        m.pin(stage / installer.name, digest(installer))
        m.manifest(stage / "Kit", KIT_MANIFEST)
        m.pin(stage / rp.name, RUN_RECEIPT)
        verify_evidence(m, stage / "Execution-Evidence", names)
        require(reparse(m, stage / "Execution-Evidence", run, kit, added, new, old, s) == results, "Staged raw XML divergence")
        sources()
        m.manifest(kit, KIT_MANIFEST)
        verify_evidence(m, ev, names)
        m.pin(rp, RUN_RECEIPT)
        validation = {
            **s, "ExecutionEvidenceArtifactsVerified": len(rows), "RawJUnitXMLReportsReparsed": 9,
            "RawJUnitCasesReparsed": 63, "FocusedNativePassed": 61, "FocusedNativeFailed": 2,
            "UnexpectedNativeFailures": 0, "FocusedNativeSkipped": 0, "FocusedNativeErrors": 0,
            "OriginalFailureTestsReproduced": 2, "FreshER5ReplayEvidenceFiles": 10,
            "ER5PrePostInstallEvidenceCopiesVerified": 3, "NoClonesOrToolchainInstalled": True,
            "FreshTestsExecutedDuringInstallation": 0, "FormalCTOAcceptance": False
        }
        m.write(stage / "Install-Validation.json", validation)
        outer = m.create_manifest(stage, m.MANIFEST)
        m.manifest(stage, outer)
        name = "PREPVIA-ER6-Receipt-" + dest.name + ".json"
        receipt = {**validation, "Status": OWNER_STATUS, "RunReceiptSHA256": RUN_RECEIPT,
                   "ExecutionEvidenceManifestSHA256": RUN_MANIFEST, "RuntimeSummarySHA256": r["RuntimeSummarySHA256"],
                   "OwnerCheckpointManifestSHA256": outer, "CheckpointDirectory": str(dest),
                   "CreatedUTC": datetime.now(timezone.utc).isoformat(), "FinalER6CheckpointCreated": True,
                   "FormalCTOAcceptance": False}
        m.write(stage / name, receipt)
        m.manifest(stage, outer, name)
        stage.rename(dest)
        m.manifest(dest, outer, name)
        print("[4/4] PASS - evidence-only ER6 checkpoint installed; no permanent implementation, activation, regression waiver or release.", flush=True)
        print("Status : " + OWNER_STATUS)
        print("Receipt : " + str(dest / name))
        print("ReceiptSHA256 : " + digest(dest / name))
        print("ManifestSHA256 : " + outer)
        for key in ("NewNativeExecuted", "NewNativePassed", "OriginalNativeExecuted", "OriginalNativePassed",
                    "OriginalHistoricalFailuresReproduced", "RawJUnitXMLReportsReparsed", "RawJUnitCasesReparsed",
                    "FocusedNativePassed", "FocusedNativeFailed", "UnexpectedNativeFailures", "FocusedNativeSkipped",
                    "OriginalTrackedAfter", "NewCloneTrackedAfter", "BaselineCloneTrackedAfter", "UnexpectedCloneSourceChanges",
                    "HistoricalFailuresUnresolved", "HistoricalFailuresResolved", "HistoricalFailuresWaived",
                    "MinimumTechnicalShortfallStillOpen", "NewCapacityCredited", "ApprovalGatesClosed", "Final7QAcceptance"):
            print(key + " : " + str(receipt[key]))
    return 0

if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--kit", type=Path, required=True)
    p.add_argument("--run", type=Path, required=True)
    args = p.parse_args()
    try:
        sys.exit(main(args.kit.resolve(), args.run.resolve()))
    except Exception as exc:
        print("ER6 INSTALLATION BLOCKED: " + str(exc), file=sys.stderr)
        sys.exit(2)
