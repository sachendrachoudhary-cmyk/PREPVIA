# Production Release Integrity Checklist

**Project:** AI Teaching Engine — NEET Learning Platform  
**Target Release Track:** Google Play Store (Production Track)  
**Security & Architecture Foundation:** Phase 6C Infrastructure Preparation & Phase 6D Database Migration Integrity  

---

## 1. Release Gate Verification Matrix

Before promoting an APK or AAB artifact to Staging or Production, every item on this checklist must be verified.

| Category | Requirement | Verification Command / Target | Status |
|:---|:---|:---|:---:|
| **Database Migration** | Current Room DB version is 9 | `DatabaseMigrations.CURRENT_DATABASE_VERSION == 9` | PASSED |
| **Database Migration** | `fallbackToDestructiveMigration` disabled in Release | `AppDatabase.kt` guards by `BuildConfig.DEBUG` | PASSED |
| **Database Migration** | `MIGRATION_8_9` registered and tested | `Phase6DProductionDatabaseMigrationValidationTest` (10/10) | PASSED |
| **Data Preservation** | Zero loss of historical student assessments, attempts, mistakes | `test03_migrationFromVersion8ToVersion9PreservesAllStudentData` | PASSED |
| **Data Preservation** | Database cold-restart and reopen tested | `test05_databaseReopenAndColdRestartIntegrity` | PASSED |
| **Data Preservation** | Foreign key cascades enforced | `test06_foreignKeyConstraintsEnforcedAfterMigration` | PASSED |
| **Data Preservation** | Seed data initialization is idempotent | `test07_seedDataIdempotencyOnMigratedDatabase` | PASSED |
| **AI Security Architecture** | Zero production Gemini API keys in client code or APK | `grep -rn "AIzaSy" app/src/` | PASSED |
| **AI Security Architecture** | AI Gateway proxy pattern enforced | `AiServiceFactory.kt` & `GatewayGeminiApiService.kt` | PASSED |
| **AI Security Architecture** | Client authentication tokens sanitized | `Phase6A5ProductionAiSecurityArchitectureTest` (20/20) | PASSED |
| **Network Security** | Cleartext HTTP traffic prohibited | `network_security_config.xml`: `cleartextTrafficPermitted="false"` | PASSED |
| **Network Security** | HTTPS strictly enforced for all remote calls | Manifest `android:networkSecurityConfig` attached | PASSED |
| **Play Policy Compliance** | Zero broad storage permissions (`READ_EXTERNAL_STORAGE`) | `AndroidManifest.xml` verified | PASSED |
| **Play Policy Compliance** | Target SDK version aligned | `targetSdk = 34`, `compileSdk = 34` | PASSED |
| **Play Policy Compliance** | App Title compliant (<= 30 characters, no buzzwords) | `res/values/strings.xml`: `app_name = "NEET Biology"` | PASSED |
| **Offline-First Functionality** | Complete offline capability for learning, diagnostics, recaps | Robolectric offline test suite | PASSED |
| **Signing Architecture** | No debug keystore or hardcoded signing passwords committed | `app/build.gradle.kts` production signing ready | PASSED |
| **Curriculum Systems** | NEET 540 & NEET 720 multi-subject readiness preserved | `StudentCommandCenterService` verified | PASSED |

---

## 2. Pre-Release Technical Audit Steps

### Step 1: Automated Unit & Migration Test Suite
Execute the full automated test suite including all regression and migration suites:
```bash
gradle :app:testDebugUnitTest
```
**Acceptance Criterion:** 100% test pass rate with zero flaky failures.

### Step 2: Static Code Secret Audit
Scan the entire codebase to guarantee zero raw credentials or API keys exist in git tracking:
```bash
grep -rn "AIzaSy" app/src/
grep -rn "BEGIN PRIVATE KEY" app/src/
```
**Acceptance Criterion:** Zero matches found in client sources or assets.

### Step 3: Network Security & Manifest Verification
Verify that `AndroidManifest.xml` has:
1. `android:networkSecurityConfig="@xml/network_security_config"`
2. No `android:usesCleartextTraffic="true"`
3. No forbidden permissions (`android.permission.READ_EXTERNAL_STORAGE`, `android.permission.WRITE_EXTERNAL_STORAGE`, `android.permission.MANAGE_EXTERNAL_STORAGE`)
4. Proactive accessibility and edge-to-edge support.

### Step 4: Database Upgrade Dry Run
Using `Phase6DProductionDatabaseMigrationValidationTest`:
1. Generate canonical Version 8 SQLite database containing student history.
2. Initialize Room database builder with `addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)`.
3. Assert that all student profile records, assessment attempts, mistakes, and mastery states are preserved.
4. Execute operations on newly added tables (`sunday_exam_definitions`, `sunday_exam_participations`).

---

## 3. Deployment Stage Sign-off

- **Development Environment (DEBUG):**  
  - In-memory or local test database.  
  - Controlled mock gateway or direct development API key.  
  - `allowDestructiveMigrationForDebug = false` by default; can be overridden only for isolated development testing.

- **Staging / Beta Environment:**  
  - Real SQLite persistence with production migration path.  
  - Remote Staging AI Gateway endpoint.  
  - Pre-release student cohort testing.

- **Production Environment (RELEASE):**  
  - Production AI Gateway endpoint with rate limiting and audit logging.  
  - Release keystore managed via CI/CD secure environment variables.  
  - `fallbackToDestructiveMigration` mathematically impossible.  
  - Student learning state permanently protected.
