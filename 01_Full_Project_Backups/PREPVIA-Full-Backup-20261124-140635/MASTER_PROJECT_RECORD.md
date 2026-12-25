# NEET AI Teaching Engine — Master Project Record

## 1. Project Overview & Historical Ledger

The NEET AI Teaching Engine is an Android application engineered to deliver complete NEET 720 curriculum mastery across Biology, Chemistry, and Physics.

This master record preserves the architectural ledger, security choices, test outcomes, and operational decisions from Phase 1 through Phase 7G-D.

---

## 2. Chronological Phase History & Architecture Decisions

### Phases 1 – 5N: Curriculum, Diagnostic & Socratic AI Engine
- **NEET 720 Syllabus**: Full question banks covering Botany, Zoology, Organic Chemistry, Inorganic Chemistry, Physical Chemistry, and Class 11/12 Physics.
- **Room Database Architecture**: Progressive schema evolution from v1 to v8 with idempotent migration triggers preserving learner sessions, mistake book records, and diagnostic progress.
- **Socratic AI Tutoring**: AI Teacher Session interface providing step-by-step guidance without direct answer leaking.
- **Sunday Mock Exams**: Full 3-hour 20-minute timed simulation following NTA NEET guidelines.
- **Student Command Center**: Personalized diagnostic radar, readiness score, and revision timetable.

### Phases 6A – 6D: Release Hardening & Data Migration Safeguards
- **Database Migrations**: Tested and verified migrations with automatic fallback and schema fixture tests.
- **ProGuard / R8 Optimization**: Obfuscation and shrinking configured in release builds.
- **Network Security**: Strict TLS 1.3 enforcement with zero cleartext traffic.

### Phase 7A: Authentication & Identity Architecture
- **Decision**: Strictly decouple student identity from commercial billing.
- **Models**: `UserIdentity` and `UserSession` contain zero payment, tier, or plan fields.
- **Security**: Zero plaintext credentials; Encrypted private storage for sessions; Room learning data permanently preserved upon user logout.
- **Tests**: 20/20 invariant tests passed.

### Phase 7B: Entitlement & Access Control
- **Decision**: Client Non-Authority Rule. The local device cannot self-authorize paid access.
- **Models**: `UserEntitlement` with `AccessDecision` engine (`FREE`, `PAID`, `ADMIN`).
- **Tests**: 20/20 invariant tests passed.

### Phase 7C: Backend Security Contracts & Boundary Classification
- **Decision**: Formal distinction between `LOCALLY_VERIFIABLE` and `REQUIRES_EXTERNAL_VERIFICATION`.
- **Security**: Began transition away from symmetric client secrets toward zero-secret asymmetric signing.
- **Tests**: 20/20 invariant tests passed.

### Phase 7D: Google Play Billing Commercial Integration
- **Decision**: Catalog definition with Indian Rupee (INR) pricing.
- **Catalog**: Monthly Pro (₹499/mo), Annual Pro (₹3,999/yr), Crash Course 2026 (₹1,499).
- **Architecture**: `MockBillingManager` local test harness with connection state machine.
- **Tests**: 20/20 invariant tests passed.

### Phase 7E: Asymmetric Cryptography Architecture
- **Decision**: **Complete elimination of client-held shared signing secrets**.
- **Implementation**: RSA-2048 / ECDSA P-256 digital signature validation. The Android app stores only the server `PublicKey`. Private signing keys reside strictly on the server or Cloud KMS.
- **Tests**: 20/20 invariant tests passed.

### Phase 7F: Subscription Lifecycle & RTDN Processing
- **Decision**: Authoritative server-side lifecycle state machine.
- **States**: `ACTIVE`, `IN_GRACE_PERIOD` (14 days access + banner), `ON_HOLD` (30 days suspension), `PAUSED`, `CANCELED` (access retained until period end), `EXPIRED`.
- **Integration**: Handles all 13 standard Google Play Real-Time Developer Notification (RTDN) types.
- **Tests**: 20/20 invariant tests passed.

### Phase 7G-A: External Configuration & Integration Status Audit
- **Audit**: Mapped dependencies across Google Play Console, Google Cloud KMS, Pub/Sub, Cloud Run, and Firebase.
- **Readiness Classification**: Established that the system is locally prepared with external dependencies pending.

### Phase 7G-B: Security Hardening & Billing Verification Preparation
- **Mitigations Added**:
  - Sliding-window nonce cache for replay attack prevention.
  - 5-minute maximum clock-skew validation.
  - Salted SHA-256 obfuscated account ID binding.
  - GPA order ID format validation regex.
  - Strict rejection of `PENDING` purchase states from immediate entitlement elevation.
- **Tests**: 11/11 invariant tests passed.

### Phase 7G-C: Device, Release & Local Validation
- **Partitioning**: Formally established the 3-Tier validation architecture:
  - Tier 1: Local Automated Validation (GREEN)
  - Tier 2: Physical Device Testing (PENDING HARDWARE)
  - Tier 3: External Production Verification (YELLOW EXTERNAL PENDING)
- **Manifest Audit**: Confirmed Target SDK 36, Min SDK 24, zero dangerous permissions.
- **Tests**: 10/10 invariant tests passed.

### Phase 7G-D: Final Production Readiness Report & Consolidated Audit
- **Deliverables**: Generated all 6 required documentation reports.
- **Overall Classification**: **YELLOW — LOCALLY PREPARED, EXTERNAL OR DEVICE VALIDATION PENDING**.

### Phase 8A: Staging Deployment & Closed Testing Preparation
- **Application ID**: Set to `com.aistudio.neetteachingengine.kpvztx` in `app/build.gradle.kts` and verified against security package validations.
- **Billing Duration Approval (`DEC-01`)**: Formally approved 180-day seasonal academic duration through NEET 2026 examination timetable. Synchronized across `BillingModels.kt` and `NeetCommercialPaywallView.kt` with explicit learner disclosure.
- **Release Packaging Pipeline**: Verified compilation, R8/ProGuard optimization, lint vitals, and bundle packaging via `:app:packageReleaseBundle`.
- **External Configuration Status**: Mapped local code readiness against external dependencies (Play Console, Cloud KMS, Pub/Sub, Firebase).
- **Tests**: 141/141 Phase 7 regression tests passing (100% green).

### Phase 8B: Closed Track Onboarding & Live Sandbox Billing Verification
- **Signed AAB Generated**: Produced and validated signed release bundle `app-release.aab` (17,631,341 bytes, SHA-256: `019c3d3de227d9079b3760e6bd1f37aa99a07c35a2a47f3571435c20344d2a6c`) at `/app/build/outputs/bundle/release/app-release.aab` and `/.build-outputs/app-release.aab`.
- **Google Play Console Track Status**: Identified as `BLOCKED_EXTERNAL_DEPENDENCY / PENDING_HUMAN_ACTION`. Prepared comprehensive setup SOP for `Sachendra.Choudhary@gmail.com`.
- **License-Tester Billing Protocol**: Formulated 6-case test protocol (`TC-BILL-01` to `TC-BILL-06`) for live execution on physical Android hardware.
- **Automated Validation**: All 141 tests passing (100% green).
- **Overall Classification**: **YELLOW — ARTIFACT GENERATED, EXTERNAL STORE TRACK & HARDWARE VALIDATION PENDING**.

---

## 3. Reconciled Test Results & Build Evidence

- **Phase 7 & 8A Dedicated Tests**: 141 Total Tests (141 Passed, 0 Failed).
- **Core App Compilation**: `compile_applet` passed cleanly.
- **Release Packaging Pipeline**: `:app:packageReleaseBundle` verified.

---

## 4. Open Business Decisions & Blockers

1. **`DEC-01` (RESOLVED in Phase 8A)**: Formally approved `neet_crash_course_2026` 180-day seasonal academic duration; learner-facing UI updated.
2. **`DEC-02` (RESOLVED in Phase 8A)**: Production Application ID set to `com.aistudio.neetteachingengine.kpvztx`.
3. **`BLK-01`**: Google Play Console product configuration & Indian merchant banking setup.
4. **`BLK-02`**: Google Cloud KMS production key ring provisioning.
5. **`BLK-03`**: Production `google-services.json` placement.
6. **`BLK-04`**: Physical device testing on real Android hardware.
