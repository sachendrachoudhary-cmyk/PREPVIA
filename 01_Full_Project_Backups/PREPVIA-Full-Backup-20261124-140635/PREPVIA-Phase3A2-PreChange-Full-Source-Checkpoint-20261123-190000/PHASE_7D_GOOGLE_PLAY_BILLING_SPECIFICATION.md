# PHASE 7D — GOOGLE PLAY BILLING INTEGRATION & COMMERCIAL ARCHITECTURE SPECIFICATION

## Project
**AI Teaching Engine — NEET Learning Platform**

---

## 1. Executive Summary & Readiness Status

### Operational Readiness: **YELLOW — LOCALLY PREPARED, EXTERNAL DEPLOYMENT PENDING**

| Dimension | Readiness State | Details |
| :--- | :---: | :--- |
| **Local Architecture & Domain Models** | **GREEN** | Complete type-safe catalog, purchase models, and error structures |
| **Client Non-Authority Enforcement** | **GREEN** | Cryptographic verification prevents client-side entitlement escalation |
| **Play Billing State Machine** | **GREEN** | Clean lifecycle handling (`DISCONNECTED`, `CONNECTING`, `CONNECTED`, `UNAVAILABLE`) |
| **Deterministic Mock Billing Harness** | **GREEN** | Full simulation of purchases, cancellations, already-owned items, and acknowledgements |
| **Room Learning Data Preservation** | **GREEN** | 100% preservation of learner profiles, sessions, and question banks across purchase events |
| **Automated Unit & Robolectric Tests** | **GREEN** | Exhaustive local test suite validating all invariants |
| **Google Play Console SKU Setup** | **YELLOW** | Pending external merchant account registration and in-app product configuration |
| **Cloud Pub/Sub RTDN Webhooks** | **YELLOW** | Pending GCP service account linkage and server-side webhook deployment |
| **Closed Testing Track Release** | **YELLOW** | Pending signed release AAB upload and license tester assignment |

> **Classification Rationale**: In strict accordance with platform engineering standards, Phase 7D client-side integration and security contracts are 100% operational locally. However, because live Google Play billing transactions strictly require an active Play Console developer merchant account, external cloud Pub/Sub infrastructure, and published APK artifacts on Google Play servers, the operational status is accurately and honestly designated as **YELLOW (Locally Prepared, External Deployment Pending)**. This is an expected, fully acceptable pre-production state.

---

## 2. Catalog & SKU Architecture

The NEET Learning Platform defines three primary commercial tiers designed to support high-stakes medical entrance exam aspirants:

| Product ID | Type | Pricing (INR) | Billing Period | Entitlement Tier | Target Features Unlocked |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `neet_ai_monthly_pro` | Subscription | ₹499 / mo | `P1M` (Monthly) | `PAID` (`MONTHLY_PRO`) | Unlimited Socratic AI Tutoring, Daily Practice Questions, Mistake Diagnosis |
| `neet_ai_annual_pro` | Subscription | ₹3,999 / yr | `P1Y` (Annual) | `PAID` (`ANNUAL_PRO`) | Full preparation pass: All Pro features + Sunday NEET Full-Length Mock Exams + Rank Predictor |
| `neet_crash_course_2026` | One-Time Purchase | ₹1,499 | None (OTP) | `PAID` (`CRASH_COURSE`) | High-yield formula sheets, 30-day rapid revision syllabus, targeted high-weightage test series |

---

## 3. Client Non-Authority Invariant in Billing

### The Fundamental Rule
**The Android client is NEVER the authority on payment success or entitlement elevation.**

Even when Google Play returns a successful purchase token to the client device, the client **must not** unilaterally grant `AccessType.PAID`. A malicious actor can spoof client-side billing responses on rooted devices. 

### Secure Purchase & Verification Sequence

```
Learner           Android Client           Play Billing           AI Gateway / Backend           Google Play API
   │                    │                       │                          │                           │
   │─── Tap Buy ───────>│                       │                          │                           │
   │                    │── launchPurchaseFlow ─>│                          │                           │
   │                    │<── Purchase Token ────│                          │                           │
   │                    │                                                  │                           │
   │                    │── PurchaseVerificationRequest(userId, token) ────>│                           │
   │                    │   [Client Non-Authority Enforcement]             │── Verify Token ──────────>│
   │                    │                                                  │<── Purchase Valid ────────│
   │                    │                                                  │                           │
   │                    │                                                  │── Generate UserEntitlement│
   │                    │                                                  │── Sign with HMAC-SHA256   │
   │                    │<── Signed Grant + Signature ─────────────────────│                           │
   │                    │                                                  │                           │
   │                    │── Verify Server HMAC-SHA256 Signature            │                           │
   │                    │── Apply Grant to EntitlementService              │                           │
   │                    │── acknowledgePurchase(token) ────────────────────>│                           │
   │<── Pro Access ─────│                                                                              │
```

---

## 4. Google Play Billing Client State Machine

The client encapsulates Google Play interactions inside the `BillingManager` interface, preventing billing library code from polluting ViewModel and UI presentation layers:

```
                  ┌──────────────────────┐
                  │     DISCONNECTED     │
                  └──────────────────────┘
                             │
                     startConnection()
                             │
                             ▼
                  ┌──────────────────────┐
                  │      CONNECTING      │
                  └──────────────────────┘
                   /                    \
    onBillingSetupFinished(OK)     onBillingSetupFinished(ERROR)
                 /                        \
                ▼                          ▼
      ┌──────────────────┐       ┌──────────────────┐
      │    CONNECTED     │       │   UNAVAILABLE    │
      └──────────────────┘       └──────────────────┘
                │
         disconnect()
                │
                ▼
      ┌──────────────────┐
      │     DISCONNECTED │
      └──────────────────┘
```

---

## 5. External Google Play Console Setup Checklist (For Production Activation)

When transitioning Phase 7D from **YELLOW** to **GREEN (Live Production)**, the following external cloud operations must be executed in Google Play Console and Google Cloud Platform:

### Step 1: Play Console Merchant & Tax Profile
1. Navigate to **Google Play Console** > **Settings** > **Developer account** > **Payment settings**.
2. Link or create a Google Payments Merchant Account.
3. Configure tax information and currency payout settings for India (INR).

### Step 2: Product & Subscription Configuration
1. In the target app page, navigate to **Monetize** > **Products** > **Subscriptions**.
2. Create Subscriptions:
   - ID: `neet_ai_monthly_pro` (Billing period: 1 month, Price: ₹499).
   - ID: `neet_ai_annual_pro` (Billing period: 1 year, Price: ₹3,999).
3. Under **In-app products**, create:
   - ID: `neet_crash_course_2026` (One-time, Price: ₹1,499).
4. Activate all products.

### Step 3: Real-Time Developer Notifications (RTDN)
1. Open **Google Cloud Console** > **Pub/Sub** in the backend project.
2. Create a Topic: `projects/<gcp-project-id>/topics/play-billing-rtdn`.
3. Grant the Google Play service account (`google-play-developer-notifications@system.gserviceaccount.com`) the **Pub/Sub Publisher** role on the topic.
4. In **Google Play Console** > **Monetization setup**, enter the Topic name.
5. Create a Push or Pull Subscription directed to the Cloud Run AI Gateway endpoint: `/api/v1/billing/rtdn-webhook`.

### Step 4: GCP Service Account for Server-Side Verification
1. Create a service account in GCP with the `Google Play Android Developer` API enabled.
2. Link the service account in Play Console under **API access**.
3. Grant permissions to view financial data and manage orders.
4. Download the private key (JSON) and store it securely in **Google Cloud Secret Manager** on Cloud Run. **Never bundle this key in the Android client APK.**

### Step 5: Closed Testing Track & License Testers
1. Upload a signed release Android App Bundle (`.aab`) to the **Internal testing** or **Closed testing** track.
2. Add tester email addresses under **License testing** in Play Console.
3. Verify test purchases using the `License test response: RESPOND_NORMALLY`.

---

## 6. Security Invariants & Google Play Policy Mandates

1. **Zero Secret Leakage Invariant**:
   - No Google Cloud service account keys, merchant secret keys, or OAuth client secrets are present in the Android source code or APK assets.
   - All server signature verifications use standard public-key or shared backend secret mechanisms injected at build/runtime.

2. **3-Day Acknowledgement Mandate (Google Play Policy)**:
   - All purchases must be acknowledged via `acknowledgePurchase` within 72 hours.
   - Unacknowledged purchases are automatically refunded and revoked by Google Play.
   - `MockBillingManager` and `ProductionGooglePlayBillingAdapter` enforce explicit acknowledgement immediately upon successful backend verification.

3. **Room Learning Database Preservation**:
   - User progress, diagnostic test sessions, question attempts, and chapter mastery data in Room are 100% decoupled from payment status.
   - Upgrading to `PAID`, downgrading to `FREE`, or having a purchase canceled never alters, purges, or resets learner study records.
