# Phase 7G-D: Security & Billing Consistency Audit Report

## 1. Executive Summary

This audit assesses the commercial architecture, cryptographic boundaries, anti-fraud controls, and Play Policy compliance of the NEET AI Teaching Engine.

**Auditor Classification**:
- **Local Cryptographic Architecture**: **GREEN (SECURE, ZERO CLIENT-HELD SECRETS)**
- **Billing State Machine & Anti-Fraud**: **GREEN (VERIFIED LOCALLY)**
- **Product Catalog Consistency**: **YELLOW (REQUIRES BUSINESS DECISION ON ONE-TIME PRODUCT DURATION)**
- **External Key Infrastructure (KMS/Play Console)**: **YELLOW (EXTERNAL DEPLOYMENT REQUIRED)**

---

## 2. Comprehensive Security Findings & Risk Classification

| Finding ID | Domain | Observation / Implementation Detail | Risk Level | Status / Mitigation |
| :--- | :--- | :--- | :---: | :--- |
| **SEC-01** | Cryptography | Zero client-held signing secrets. Private keys reside exclusively on server/KMS; Android client only stores and uses server `PublicKey` (RSA-2048/ECDSA). | **LOW** | **MITIGATED & VERIFIED** (`AsymmetricGrantVerifier`) |
| **SEC-02** | Anti-Replay | Intercepted or replayed grants rejected via sliding-window nonce tracking and 5-minute clock-skew limits. | **LOW** | **MITIGATED & VERIFIED** (`ReplayAttackMitigation`) |
| **SEC-03** | Anti-Fraud | Account hijacking / receipt theft mitigated by hashing student `userId` via salted SHA-256 and passing to `setObfuscatedAccountId`. | **LOW** | **MITIGATED & VERIFIED** (`ObfuscatedAccountIdHasher`) |
| **SEC-04** | Billing State | Deferred/unsettled payments (`PlayPurchaseState.PENDING`) strictly blocked from elevating user entitlement. | **LOW** | **MITIGATED & VERIFIED** (`ProductionBillingSecurityValidator`) |
| **SEC-05** | Order ID | Malformed purchase receipts intercepted via strict Google Play GPA regex (`GPA.\d{4}-\d{4}-\d{4}-\d{5}`). | **LOW** | **MITIGATED & VERIFIED** (`isValidGpaOrderId`) |
| **SEC-06** | Hardcoded Secrets | Source code scan confirms 0 hardcoded Gemini API keys, Firebase service account keys, or merchant private keys in Kotlin/Java. | **INFORMATIONAL** | **CLEAN** (Injected via BuildConfig / Secrets plugin) |
| **SEC-07** | Network Security | Cleartext HTTP traffic is disabled. All outbound traffic routes over TLS 1.3 / HTTPS. | **LOW** | **ENFORCED** |
| **SEC-08** | Permissions | Zero dangerous runtime permissions declared (`READ_EXTERNAL_STORAGE`, `ACCESS_FINE_LOCATION`, `CAMERA` absent). | **INFORMATIONAL** | **CLEAN** (100% Google Play Policy Compliant) |
| **SEC-09** | Release Keystore | `build.gradle.kts` uses environment variables `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` for release builds. | **INFORMATIONAL** | **PROPERLY CONFIGURED** |
| **SEC-10** | Firebase Warning Mode | `googleServices { missingGoogleServicesStrategy = WARN }` prevents build failure during development, but requires production file. | **MEDIUM** | **EXTERNAL ACTION REQUIRED** (Place prod `google-services.json`) |

---

## 3. Commercial Catalog & Billing Consistency Audit

### 3.1 Catalog Configuration Matrix

| Product ID | Type | Stated Price | Stated Term | Authoritative Duration in Code | Lifecycle / Grace / Hold |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `neet_ai_annual_pro` | Auto-renewing Subscription | ₹3,999/yr | 12 Months | 365 Days (`365L * 86400000L`) | Grace: 14d, Hold: 30d, Pause: 1-3mo |
| `neet_ai_monthly_pro`| Auto-renewing Subscription | ₹499/mo | 1 Month | 30 Days (`30L * 86400000L`) | Grace: 14d, Hold: 30d, Pause: 1-3mo |
| `neet_crash_course_2026` | In-App One-Time Product | ₹1,499 | Seasonal | **180 Days** (`180L * 86400000L`) | Non-renewing, one-time purchase |

---

## 4. Inconsistency Investigation: `neet_crash_course_2026`

### 4.1 Root Cause & Discrepancy Analysis
- **Definition in `StandardNeetProducts` (`BillingModels.kt`)**:
  - `planType = BillingPlanType.ONE_TIME_PURCHASE`
  - `billingPeriod = null`
  - *Standard Android Industry Perception*: `ONE_TIME_PURCHASE` typically denotes non-consumable lifetime / permanent access unless explicitly scoped.
- **Implementation in `BackendPurchaseValidationContract.kt`**:
  - Authoritative grant duration is hardcoded to:
    ```kotlin
    val durationDays = when (request.productId) {
        StandardNeetProducts.PRODUCT_ANNUAL_PRO -> 365L
        StandardNeetProducts.PRODUCT_MONTHLY_PRO -> 30L
        StandardNeetProducts.PRODUCT_CRASH_COURSE -> 180L // <--- 6-MONTH FIXED EXPIRATION
        else -> 30L
    }
    ```
- **Discrepancy**: A customer purchasing a "One-Time Purchase" product without an explicit duration in the UI could expect permanent access, whereas the backend verifier automatically expires the entitlement after 180 days (6 months).

### 4.2 Status & Required Decision
- **Status**: **REQUIRES BUSINESS & PRODUCT DECISION (FLAGGED IN OPEN DECISIONS)**.
- **Option A (Seasonal Crash Course, Recommended)**: Keep 180-day expiry to match the NEET 2026 academic examination cycle, but update the UI card subtitle in `NeetCommercialPaywallView` to explicitly state: *"One-time payment for 6 months (Valid through NEET 2026 Exam)"*.
- **Option B (Permanent Access)**: Set `expiresAt = Long.MAX_VALUE` in `BackendPurchaseValidationContract.kt` for `PRODUCT_CRASH_COURSE`.

---

## 5. Client Non-Authority & Reverse-Engineering Defense

1. **Client Never Self-Elevates**:
   - `EntitlementService` and `BillingManager` treat device-originated purchase receipts as unverified proposals.
   - Entitlements are only elevated upon parsing a cryptographically valid grant signed by the server's private key.
2. **Zero Symmetric Secrets**:
   - Decompilation of the APK reveals **only** the server's `PublicKey` (`X509EncodedKeySpec`).
   - Attackers cannot forge signed grants or generate unauthorized paid access tokens using client-side reverse engineering.
