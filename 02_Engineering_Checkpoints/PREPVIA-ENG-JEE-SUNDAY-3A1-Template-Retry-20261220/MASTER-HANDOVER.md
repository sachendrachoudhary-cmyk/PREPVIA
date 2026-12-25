# Master engineering handover — ENG-JEE-SUNDAY.3A
**2026-12-20 IST. Candidate-only; host checks complete, actual native tests pending.**

## Previous accepted state
ENG-RESUME-PREFLIGHT.1S: owner-reported source-only seal (403 members), 1106/1108 historical native tests passed, 2 known academic holds. Room v15. Original earlier 88/88 checkpoint remains historical, not the latest regression. Accepted seal SHA-256: `5B2DB4C37DB9B71754B65E57F197B3128FB1B619840BF5F3D1829A37CA133C78`. 401 available source bytes independently rehashed, two owner-only entries known by hash only; the local verification must rehash all 403. All five input manifests (511 listed entries, overlaps intentional) verified. Prior .1 paper contract, .2 frozen snapshot and ACAD-REVIEW-INTAKE.5 retain their scope.

## Candidate changes
- Add typed answer canonicalization (single choice, multiple choice, integer/numeric, blank) tied to immutable question and option IDs.
- Preserve prior six Java contract/snapshot files byte-for-byte.
- Proposed Room schema 16 introduces frozen V2 paper records, typed sessions and typed responses. Unique slot and learner/paper constraints, retained foreign keys, additive 15→16 migration. Existing V1 and legacy rows are not rewritten.
- Store stages an unpublished Main paper or atomic pair of Advanced papers; validates external expected digest, exact slot, definition metadata, immutable bytes, answer kind and ownership; one session per learner/paper. Resume retains original deadline. Save uses a transaction and guarded touch. Submit records closure once; no score/ranking/release.
- V1 capture/read rejects reserved V2 assessment type or V2 record; existing V1 digest format unchanged. No live routing caller, no new assessment activated.
- Eleven existing candidate replacements: three runtime files (AppDatabase, DatabaseMigrations, AceAssessmentSnapshots) and eight test files with schema/version/registration expectation adjustments only. Four added files; cumulative delta 21 files (10 additions, 11 replacements) from accepted 1S, 413 expected tracked members.
- Six new Robolectric tests prepared: fresh Room schema, reopen/expiry, typed response/owner checks, tamper/missing rejection, atomic Advanced pair, historical synthetic migration. Targeted runner also includes existing compatibility and prior JEE domain tests. The migration test constructs an intermediate v15 by applying actual v14→15 SQL to the verified v14 synthetic fixture; not a generated historical v15 Room binary.

## Verification
- 12/12 new Java response host checks.
- 30/30 V2 snapshot + 20/20 earlier JEE contract host checks.
- 10/10 SQLite rehearsal checks on exact candidate DDL/query strings, synthetic parent shells and V1 tables. No Android Room schema compiler or real-device evaluation here.
- Prior 11 SQL snapshot rehearsal checks remain separate historical evidence.
- Exact 63 targeted JUnit/Robolectric test IDs scheduled; not executed yet. 12 standalone Java host checks run separately (no JUnit adapter).
- Android Gradle, Kotlin/Room code generation, and PowerShell execution not available in this workspace. Candidate is not native-compile verified; script needs owner environment. No full native regression run, test APK or release build resulting from this milestone.

## Explicit limitations and safeguards
Store is staging-only. Caller-supplied learner identity, target exam, slot, trusted digest and monotonic clock are not yet bound to independently authenticated production authority. Internal DAO is not an independent authorization boundary; direct inserts and raw DB writes are not a security mechanism. Canonical byte validation does not replace content governance. No live dispatcher/UI, typed scoring persistence, result release, ranking, reminders, or assessment activation. Do not use this store with real learners. Local test uses offline Gradle, no signing task, and synthetic fixtures in a unique clone; credentials are not supplied. No production DB migration. Proposed v16 does not change installed Room v15.

## Academic and release boundary
Historical: 107 chapters, 353 topics, 565 eligible MCQs (not reverified live). Drafts: 122 topics and 1,220 MCQs; 25 canonical assessment blueprints and 749 allocations; 31 missing/held assessment definitions; 110 remaining priority reviews. Zero newly independently approved or published items. Owner launch-first decision does not constitute independent approval or evidence for individual items. V1 release may include only verified and eligible material; held material stays isolated. Ten distinct practice sets per topic remains an open capacity/rotation requirement; this milestone does not address it. Main paper contract follows previously verified 2027 bulletin (75 questions / 300 marks / 180 minutes). Advanced historical format policy is configurable; do not assert an unreleased official 2027 section blueprint. Existing Sunday NEET route/history must remain preserved.

## Next exact step
Owner runs START-HERE targeted native script; upload receipt JSON only. If verification fails, repair .3A on a new candidate only; do not promote. If all 63 native IDs pass, validate receipt against this kit, then ENG-JEE-SUNDAY.3B (trusted identity/clock/eligibility and separate dispatch/UI contract), followed by scoring/results and full regression with release gate checks. No deployment or Play upload until separate release authorization and acceptance.

## 3A1 configuration retry — 20 December 2026 IST
First owner run exit 1, 0/63 tests executed, all 63 IDs missing; reported hashes/source/fixtures unchanged. Exact console failure: missing .env.example during :app Gradle configuration. Prior 1R1 procedure separately copied this template. Source-only 1S seal excluded it; .3A procedure omitted it. This is our test-kit packaging omission, not a Room failure. No change to 21 candidate delta files or test expectations. Create a fixed non-secret synthetic comment-only template in fresh clone and verify before/after hash D74E8133981759C7D09B756C9776DED52C2D21D4DE47E5D866B7DC07CF71CA63. No original template or secrets copied. PowerShell and native Gradle remain unexecuted here. Continue only after fresh receipt confirms 63/63 and every protection gate.
