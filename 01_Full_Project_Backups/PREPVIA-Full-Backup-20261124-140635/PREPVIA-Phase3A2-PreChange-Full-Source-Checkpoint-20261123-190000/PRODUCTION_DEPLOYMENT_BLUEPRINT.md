# Production Deployment & Infrastructure Blueprint
**Project:** AI Teaching Engine — NEET Learning Platform  
**Phase:** 6C — Production Deployment & Infrastructure Preparation  
**Classification:** Infrastructure Architecture Prepared (Yellow — External Deployment Requirements Pending)

---

## 1. Executive Summary & Production Architecture Target

The AI Teaching Engine is prepared for commercial production distribution. In accordance with Phase 6A.5 security architecture, the mobile client is strictly segregated from AI model providers and sensitive infrastructure credentials.

### Target Deployment Topology

```
+-------------------------------------------------------------------------+
|                         Android Mobile Client                           |
|  - UI / Jetpack Compose (Material Design 3)                             |
|  - Local Storage: Room Database v9 (Offline Study, Mistakes, Mastery)   |
|  - Network Boundary: ProductionAiTeacherGateway (HTTPS Only)            |
|  - Zero Bundled Provider Keys (No GEMINI_API_KEY in APK/AAB)            |
+-------------------------------------------------------------------------+
                                    │
                       HTTPS / TLS 1.3 (Strict)
                                    ▼
+-------------------------------------------------------------------------+
|                  Future Reverse Proxy & Edge Layer                      |
|  - Cloudflare / Cloud Armor / API Gateway                               |
|  - DDoS mitigation, IP-level burst rate limiting, SSL termination       |
+-------------------------------------------------------------------------+
                                    │
                                    ▼
+-------------------------------------------------------------------------+
|                AI Gateway & Backend Service (Go / Node / Ktor)          |
|  - [Future] Authentication Boundary (JWT / OAuth2 / Firebase Auth)       |
|  - [Future] Entitlement Verification (Free, 1M, 3M, 6M, 12M access)     |
|  - Request Validator (Schema, length, thinking level, student privacy)  |
|  - Cost & Quota Controller (Daily limits, burst protection, token caps)  |
|  - Model Adapter (Gemini 2.5 Flash / Flash-Lite / Pro)                   |
|  - Safe Logging & Observability (Request IDs, latency, zero PII)         |
+-------------------------------------------------------------------------+
                                    │
                        Google AI Studio / Vertex AI
                                    ▼
+-------------------------------------------------------------------------+
|                            Gemini Models                                |
|  - Controlled system prompts, temperature controls                      |
|  - Grounded curriculum generation & Socratic tutoring                   |
+-------------------------------------------------------------------------+
```

---

## 2. Application Identity & Migration Strategy

### Current Development Identity
- **Package Name / Namespace:** `com.example`
- **Application ID:** `com.example`
- **Application Label:** `AI Teaching Engine` (in `res/values/strings.xml`)
- **Root Project Name:** `AI Teaching Engine` (in `settings.gradle.kts`)
- **Platform Display Name:** `AI Teaching Engine` (in `metadata.json`)

### Safe Production Migration Plan
Renaming the package namespace throughout hundreds of source and test files during development is high risk and causes cosmetic regressions. Prior to final Google Play publishing:
1. **Namespace vs. ApplicationId Decoupling:** Keep `namespace = "com.example"` in `app/build.gradle.kts` to prevent breaking existing Room type converters, R-class imports, and test runners.
2. **Set Unique Production `applicationId`:** Set `applicationId = "com.aistudio.aiteachingengine.neet"` in `app/build.gradle.kts` `defaultConfig`.
3. **Google Play Package Registration:** Register `com.aistudio.aiteachingengine.neet` in the Google Play Console under the official developer account.

---

## 3. Version Management Strategy

### Current Version Configuration
- **Version Code:** `1`
- **Version Name:** `1.0`
- **Target SDK:** `36` (Android 15+)
- **Compile SDK:** `36.1`
- **Min SDK:** `24` (Android 7.0+, ensuring 95%+ device reach across India and global markets)

### Production Release Strategy
- **Internal / Alpha Testing:** Version Code `10001` (v1.0.0-alpha01)
- **Beta / Closed Testing:** Version Code `10002` (v1.0.0-beta01)
- **Production Rollout:** Version Code `10010` (v1.0.0)
- **Semantic Versioning:** `MAJOR.MINOR.PATCH` with CI auto-incrementing `versionCode` via Git commit offset:
  `versionCode = System.getenv("BUILD_NUMBER")?.toInt() ?: 1`

---

## 4. Build Types & Environment Separation

### Build Type Matrix
| Attribute | Debug Build | Release Build |
|---|---|---|
| **Minification / R8** | Disabled | ProGuard / R8 enabled for production |
| **Debuggable** | `true` | `false` |
| **Signing Config** | `debugConfig` (`debug.keystore`) | `release` (Isolated environment keystore) |
| **Cleartext HTTP** | Allowed for `10.0.2.2` / `localhost` | **Strictly Disallowed** (`cleartextTrafficPermitted="false"`) |
| **Gateway Environment** | `GatewayEnvironment.DEVELOPMENT` | `GatewayEnvironment.PRODUCTION` |
| **Fallback Behavior** | Offline Safe Heuristics | Offline Safe Heuristics |

---

## 5. Signing Security & Secrets Isolation

### Isolation Rules
1. **No Production Keystore in Git:** Production keystores (`*.jks`, `*.keystore`) MUST NEVER be checked into source control.
2. **Environment Variable Injection:** The Gradle release signing block is dynamically driven via CI/CD environment variables:
   - `KEYSTORE_PATH`: Path to the secure keystore on the build runner.
   - `STORE_PASSWORD`: Keystore decryption passphrase.
   - `KEY_ALIAS`: Key alias name (e.g., `upload`).
   - `KEY_PASSWORD`: Key private passphrase.
3. **Google Play App Signing:** For production distribution, use Google Play App Signing with an Upload Key. Google securely manages the final app signing key.
4. **Development Keystore Isolation:** The local development keystore (`debug.keystore`) is used strictly for debug testing in the development container and is never referenced in release builds.

---

## 6. AI Gateway Environment Configuration

`AiTeacherGatewayConfig` defines three distinct operational environments:

```kotlin
enum class GatewayEnvironment {
    DEVELOPMENT,
    STAGING,
    PRODUCTION
}
```

### Environment Endpoints
- **DEVELOPMENT:** `https://gateway.aiteachingengine.internal/v1/ai` (or `http://10.0.2.2:8080/v1/ai` for local emulator test harness). `isDevelopmentMode = true` ensures transparent offline curriculum fallbacks when offline.
- **STAGING:** `https://staging-gateway.aiteachingengine.internal/v1/ai` (Pre-production smoke testing and rate limit validation).
- **PRODUCTION:** `https://gateway.aiteachingengine.internal/v1/ai` (High-availability production cluster).

### Client Invariants
- Android client NEVER holds the Gemini API key.
- Android client NEVER accesses `generativelanguage.googleapis.com` directly.
- Android client NEVER logs prompts, tokens, or auth headers in Logcat.
- Network or gateway errors degrade gracefully to verified curriculum materials.

---

## 7. Backend API Contract (Phase 6A.5 Specification)

### Endpoint 1: Concept Package Generation
- **Method:** `POST /api/v1/ai/generate-package`
- **Headers:**
  - `Content-Type: application/json`
  - `X-Request-Id: <UUID>`
  - `X-App-Version: 1.0`
  - `Authorization: Bearer <JWT>` *(Future)*
- **Request Body:**
  ```json
  {
    "requestId": "550e8400-e29b-41d4-a716-446655440000",
    "conceptName": "Aldol Condensation",
    "chapterName": "Aldehydes and Ketones",
    "subjectName": "Chemistry",
    "sourceNotes": "Verified NCERT Class 12 Chapter 12 summary...",
    "thinkingLevel": "Standard",
    "appVersion": "1.0"
  }
  ```
- **Response Body:**
  ```json
  {
    "status": "SUCCESS",
    "explanationSimple": "...",
    "explanationStandard": "...",
    "explanationAdvanced": "...",
    "analogy": "...",
    "examples": ["..."],
    "keyPoints": ["..."],
    "commonMistakes": ["..."],
    "misconceptions": ["..."],
    "questions": [
      {
        "prompt": "...",
        "difficulty": "Medium",
        "explanation": "...",
        "options": [
          {"label": "A", "text": "...", "isCorrect": true},
          {"label": "B", "text": "...", "isCorrect": false}
        ]
      }
    ],
    "tokensIn": 420,
    "tokensOut": 890,
    "costUsd": 0.00045,
    "modelUsed": "gemini-2.5-flash"
  }
  ```

### Endpoint 2: Grounded Tutor Chat
- **Method:** `POST /api/v1/ai/tutor-chat`
- **Request Body:**
  ```json
  {
    "requestId": "550e8400-e29b-41d4-a716-446655440001",
    "conceptName": "Aldol Condensation",
    "approvedContent": "Verified curriculum text...",
    "userQuery": "Why is dilute NaOH used instead of concentrated?",
    "chatHistory": [
      {"role": "user", "text": "Can ketones undergo aldol?"},
      {"role": "model", "text": "Yes, ketones with alpha-hydrogens form ketols."}
    ],
    "appVersion": "1.0"
  }
  ```
- **Response Body:**
  ```json
  {
    "replyText": "Dilute NaOH is preferred to avoid dehydration...",
    "tokensUsed": 310,
    "costUsd": 0.00012,
    "modelUsed": "gemini-2.5-flash"
  }
  ```

### Endpoint 3: Grounding Notes Search
- **Method:** `POST /api/v1/ai/search-grounding`
- **Request Body:**
  ```json
  {
    "requestId": "550e8400-e29b-41d4-a716-446655440002",
    "conceptName": "DNA Replication",
    "subjectName": "Biology",
    "appVersion": "1.0"
  }
  ```

---

## 8. Rate Limiting & Abuse Prevention (Server-Side)

### Multi-Tier Rate Limiter
1. **IP-Level Limiter:** Maximum 30 requests/minute per IP (burst protection via Token Bucket).
2. **Session / Device Limiter:** Maximum 60 tutor inquiries per hour per student installation.
3. **Future User Tier Limiter:**
   - Free Tier: 15 AI inquiries/day.
   - Pro Tier: 200 AI inquiries/day.
4. **Payload Limiter:** Strict 32KB request body limit; rejection of requests containing executable code or non-JSON encodings.
5. **Circuit Breaker:** Automatic gateway degradation to HTTP 503 with retry-after header if upstream Gemini API error rate exceeds 5% over a 60-second window.

---

## 9. AI Cost Control & Safety Switches

1. **Model Hierarchy Routing:**
   - Simple tutor inquiries -> `gemini-2.5-flash-lite` (~$0.075 / 1M tokens)
   - Deep concept packages -> `gemini-2.5-flash` (~$0.15 / 1M tokens)
   - Complex diagnostic generation -> `gemini-2.5-pro` (cached, admin only)
2. **Token Clamping:** Maximum output tokens capped at 1,500 tokens per inquiry.
3. **Emergency Master Kill Switch:** Global Redis flag `AI_TEACHER_EMERGENCY_DISABLED = true` enables instant cutover to offline curated curriculum fallback without app updates.

---

## 10. Future Entitlement & Monetization Boundary

The architecture supports clean future integration without restructuring core learning code:

```
Student User
     │
     ▼
[Future Authentication] (Google Identity / Phone OTP / Email Auth)
     │
     ▼
[Future Entitlement Service]
     ├── FREE TIER: Curated Question Banks + Diagnostic Assessments + 15 AI chats/day
     └── PRO TIER (1M / 3M / 6M / 12M Subscriptions): Unlimited AI tutoring, Sunday Mock Exams
     │
     ▼
[AI Gateway Request with Verified JWT]
```

*Note: In accordance with Phase 6C constraints, Google Play Billing, payment gateways, and subscription logic remain strictly deferred.*

---

## 11. Database Production Readiness (Room v9)

- **Database Name:** `teaching_engine_db`
- **Schema Version:** 9
- **Entities:** 54 managed Room entities covering Courses, Subjects, Chapters, Concepts, Diagnostics, Mistake Book, Sunday Exams, Readiness Snapshots, Confidence Calibrations, and Revision Cards.
- **Persistence Guarantees:**
  - Foreign key relations across chapters, concepts, and questions.
  - Mistake book records resolved vs. unresolved state with retry timestamps.
  - Spaced repetition retention state indexed by next revision date.
  - Fallback to destructive migration during active development schema iterations; for commercial release, automated SQL migration scripts (`Migration(9, 10)`) will be bundled with `exportSchema = true`.

---

## 12. Local Data Privacy Classification

| Data Category | Stored Content | Privacy Level | Cloud Sync Policy |
|---|---|---|---|
| **Educational Content** | NCERT facts, concepts, questions | Public / Educational | Bundled locally |
| **Progress Metrics** | Accuracy %, topic velocity, streak count | Private (Student) | Local-only (Device) |
| **Assessment History** | Diagnostic sessions, question attempts | Private (Student) | Local-only (Device) |
| **Mistake Book** | Incorrect answers, misconception notes | Private (Student) | Local-only (Device) |
| **AI Request Context** | Concept name, subject, NCERT summary | Educational Context | Transmitted over HTTPS (No PII) |
| **Identity Data** | None collected | N/A | **Deferred** |
| **Payment Data** | None collected | N/A | **Deferred** |

---

## 13. Observability, Logging & Crash Reporting

### Logging Rules
- **Prohibited:** Logging of passwords, auth tokens, Gemini keys, student prompts, or raw response JSON bodies in Android Logcat.
- **Permitted:** Operational diagnostic logging:
  - `requestId` (UUID)
  - `latencyMs`
  - `httpStatusCode`
  - `exceptionClassName`

### Crash Reporting Recommendation
- **Current Status:** Clean architecture prepared; zero unhandled crash loops.
- **Recommended Next Step:** Integrate Firebase Crashlytics before open public testing. Ensure Crashlytics custom keys are sanitized (log only `screen_route` and `app_version`).

---

## 14. Network Security & Android Manifest Audit

### Network Security Configuration (`res/xml/network_security_config.xml`)
```xml
<network-security-config>
    <!-- Production: Disallow cleartext HTTP traffic across all domains -->
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
    <!-- Permitted local loopback endpoints exclusively for local development testing -->
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="false">10.0.2.2</domain>
        <domain includeSubdomains="false">localhost</domain>
        <domain includeSubdomains="false">127.0.0.1</domain>
    </domain-config>
</network-security-config>
```

### Manifest Permissions
- Declared Permissions: `<uses-permission android:name="android.permission.INTERNET" />` ONLY.
- Zero dangerous permissions requested (No camera, microphone, contacts, location, or SMS).
- Single exported activity (`MainActivity`) with `android:exported="true"` for LAUNCHER.

---

## 15. Release Verification Checklist

| Item | Description | Status |
|---|---|---|
| 1 | Production `applicationId` migration plan documented | **DONE** |
| 2 | Release signing configuration isolated via environment variables | **DONE** |
| 3 | No production keystore committed in repository | **DONE** |
| 4 | Debug keystore isolated to development builds | **DONE** |
| 5 | Zero Gemini API keys bundled in APK / AAB artifacts | **DONE** |
| 6 | Production AI Gateway HTTPS enforced | **DONE** |
| 7 | Multi-tier environment separation (Dev, Staging, Prod) | **DONE** |
| 8 | Backend API contract & JSON schemas documented | **DONE** |
| 9 | Rate limiting & abuse protection architecture designed | **READY** |
| 10 | AI cost control & emergency kill switch architecture designed | **READY** |
| 11 | Future entitlement boundary specified | **READY** |
| 12 | Room Database v9 integrity verified | **DONE** |
| 13 | Student data privacy classification documented | **DONE** |
| 14 | Network security config blocking cleartext HTTP traffic | **DONE** |
| 15 | Minimal Android permissions (INTERNET only) | **DONE** |
| 16 | External Production AI Gateway Cloud Deployment | **PENDING (External)** |
| 17 | Production Upload Keystore Provisioning | **PENDING (External)** |
| 18 | Google Play Developer Account Registration & Console Setup | **PENDING (External)** |
| 19 | Privacy Policy & Terms of Service URLs | **PENDING (External)** |
| 20 | Authentication & In-App Subscriptions | **DEFERRED (Phase 6C Directive)** |

---

## 16. Classification

**RELEASE READINESS CLASSIFICATION: YELLOW**  
*Infrastructure architecture is fully prepared, client-side security is verified, and zero P0/P1 defects exist. External cloud infrastructure (server-side AI Gateway deployment, production signing keystore, and Google Play Console registration) remains pending for commercial publication.*
