# Entitlement & Access Control Architecture

## Phase 7B Technical Specification — NEET Learning Platform

---

## 1. Executive Summary & Purpose

The **Entitlement & Access Control Architecture** defines the commercial permission and feature-gating foundation for the NEET AI Teaching Engine.

This subsystem provides:
- Clean, provider-independent access tier representation (`FREE`, `PAID`, `ADMIN`).
- Explicit entitlement lifecycles (`ACTIVE`, `EXPIRED`, `REVOKED`, `PENDING`, `SUSPENDED`).
- Authoritative backend-driven decision boundaries where client devices cannot self-authorize paid access.
- Honest offline evaluation that never misrepresents local cache as live online verification.
- Absolute preservation of local Room learning history (diagnostics, attempts, mistake books) regardless of entitlement status changes.
- Seamless compatibility with Phase 7A User Identity and Phase 6A.5 AI Gateway.
- Zero commercial friction in this phase: core NEET learning features remain 100% unlocked for aspirants.

---

## 2. Core Principle: Strict Separation of Concerns

The architecture strictly decouples four distinct domains:

```
┌─────────────────┐       ┌─────────────────┐       ┌─────────────────┐       ┌─────────────────┐
│    IDENTITY     │       │   ENTITLEMENT   │       │     PAYMENT     │       │      USAGE      │
│   (Who you are) │  ───► │  (What you get) │  ◄─── │ (How you paid)  │  ───► │(What you consumed│
└─────────────────┘       └─────────────────┘       └─────────────────┘       └─────────────────┘
 • UserIdentity            • UserEntitlement         • DEFERRED                • AI Token Quota
 • Stable canonical ID     • AccessType:             • Google Play Billing     • Daily Diagnostics
 • Display name, provider    FREE, PAID, ADMIN         (Future Phase 7C)       • Assessment Attempts
 • AccountStatus:          • EntitlementStatus:      • No billing SDKs
   ACTIVE, SUSPENDED         ACTIVE, EXPIRED, etc.   • Zero client payment
 • Zero billing fields     • No payment secrets        secrets
```

### Invariants:
1. **UserIdentity contains zero billing or entitlement fields**: No `isPaid`, `planId`, `subscription`, or `billingId` on identity objects.
2. **UserEntitlement contains zero identity secrets**: No passwords, OAuth tokens, email, or phone numbers.
3. **Canonical Identifier**: Both systems correlate strictly through an opaque `userId` string (e.g. `usr_22094...`). Email and phone numbers are never used as permanent join keys.

---

## 3. Access Tiers & Plan Lifecycle

### 3.1 Access Types (`AccessType`)
- **`FREE`**: Baseline access available to all NEET learners (guest and authenticated). Grants full access to core NCERT syllabus, 3-question diagnostics, chapter tests, mistake books, and the Socratic AI Teacher.
- **`PAID`**: Commercial subscription or prepaid duration tier. Unlocks future premium content (national all-India mock tests, live AI masterclasses, specialized analytics).
- **`ADMIN`**: Platform administration and curriculum management tier. Strictly requires backend cryptographic verification. Untrusted client flags can never grant admin access.

### 3.2 Entitlement Status (`EntitlementStatus`)
| Status | Description | Access Evaluation |
|---|---|---|
| `ACTIVE` | Currently valid grant within start and expiry boundaries. | GRANTED |
| `EXPIRED` | System clock has elapsed past `expiresAt`. | DENIED (`EXPIRED`) |
| `REVOKED` | Invalidation issued by platform or support. | DENIED (`REVOKED`) |
| `PENDING` | Awaiting backend confirmation or order validation. | DENIED (`PENDING`) |
| `SUSPENDED` | Temporarily paused (dispute, chargeback, or fraud check). | DENIED (`SUSPENDED`) |

### 3.3 Plan Durations (`PlanDuration`)
- **1 Month**: 30 days (`30 * 24 * 60 * 60 * 1000` ms)
- **3 Months**: 90 days (`90 * 24 * 60 * 60 * 1000` ms)
- **6 Months**: 180 days (`180 * 24 * 60 * 60 * 1000` ms)
- **12 Months**: 365 days (`365 * 24 * 60 * 60 * 1000` ms)
- **Indefinite / Lifetime**: `expiresAt = null` (e.g., Free Tier, Institutional Grants)

---

## 4. Authoritative Server Boundary & Offline Verification

### 4.1 Client Non-Authority Rule
Under no circumstances does the Android client independently declare or self-authorize a user as `PAID` or `ADMIN`. Commercial access grants must be issued by the backend server via signed token or secure sync.

### 4.2 Honest Offline Semantics
When the client operates without network connectivity, it evaluates access using cached credentials stored in `EncryptedEntitlementStorage`.

However, the evaluation result explicitly declares:
- `isCached = true`
- `verifiedOnline = false`
- `lastVerifiedAt = <timestamp>`

The client never fabricates online verification status while offline.

---

## 5. Security Invariants & Storage Architecture

1. **AES-256-GCM Vault**: Cached entitlements are encrypted with AES-256-GCM in the application's sandboxed private storage (`filesDir/entitlement_vault.bin`).
2. **Zero Plaintext Storage**: Plaintext SharedPreferences and unencrypted SQLite database tables are strictly forbidden for entitlement records.
3. **No Leaked Credentials**: No payment secrets, Stripe/Razorpay keys, Google Play service accounts, or merchant IDs exist in client code, resources, or manifests.
4. **AI Gateway Isolation**: The `ProductionAiTeacherGateway` remains the sole egress boundary for AI interactions. Gemini API keys remain strictly server-side.

---

## 6. Learning Data Preservation Guarantee

When a user's entitlement expires, changes, or is revoked:
- **Zero Data Loss**: All local Room database entities (`AssessmentSessionEntity`, `DiagnosticEntity`, `MistakeDiagnosisEntity`, `LearnerProfileEntity`, `QuestionEntity`) remain 100% intact.
- **Continuous Local Study**: The learner seamlessly falls back to the `FREE` tier without interruption to ongoing NCERT study or mistake revision.

---

## 7. Future Monetization & Billing Roadmap

The Phase 7B foundation cleanly accommodates future monetization phases:
- **Phase 7C**: Google Play Billing integration (`com.android.billingclient:billing-ktx`).
- **Subscription Lifecycle**: Backend webhook processing for renewals, cancellations, and grace periods.
- **Quota Subsystem**: AI token and diagnostic consumption limits tied to user entitlements.
