# Phase 7G-D: Open Decisions & Production Blockers

## 1. Executive Summary

This document enumerates the architectural and business decisions requiring stakeholder sign-off, alongside the concrete external blockers that prevent declaring overall production readiness as **GREEN**.

---

## 2. Open Decisions Requiring Stakeholder Resolution

### Decision 01: `neet_crash_course_2026` Entitlement Duration
- **Problem Statement**: In `StandardNeetProducts` (`BillingModels.kt`), the crash course is designated as `ONE_TIME_PURCHASE` with `billingPeriod = null`. In `BackendPurchaseValidationContract.kt`, the authoritative backend verifier assigns `durationDays = 180L` (6 months / ~180 days).
- **Risk**: Potential customer dispute if a student assumes "one-time payment" grants indefinite lifetime access.
- **Resolution Options**:
  - **Option A (Recommended — Academic Seasonal Access)**: Maintain 180-day expiry to align with the NEET 2026 examination timetable. Update the UI string in `strings.xml` and `NeetCommercialPaywallView` to explicitly read: *"One-Time Payment • Valid for 6 Months (Through NEET 2026)"*.
  - **Option B (Permanent Lifetime Entitlement)**: Update `BackendPurchaseValidationContract.kt` to set `expiresAt = Long.MAX_VALUE` for `PRODUCT_CRASH_COURSE`.
- **Status**: **REQUIRES BUSINESS/PRODUCT LEAD SIGN-OFF**.

### Decision 02: Production Application ID / Namespace Assignment
- **Problem Statement**: The project template currently uses `com.example` as the namespace and `applicationId`. Google Play Console rejects apps uploaded with generic `com.example` application IDs.
- **Recommended Value**: `com.aistudio.neetteachingengine` (or official company domain).
- **Status**: **REQUIRES DEPLOYMENT LEAD SIGN-OFF**.

### Decision 03: Cloud KMS Key Rotation Policy
- **Problem Statement**: The client currently supports `RotatedPublicKeyProvider` capable of holding primary and secondary public keys. An organizational policy must dictate whether asymmetric signing keys rotate every 180 days or annually.
- **Recommended Policy**: Annual rotation with a 60-day dual-key acceptance overlap window.
- **Status**: **REQUIRES SECURITY ARCHITECT SIGN-OFF**.

---

## 3. Production Blockers Register

| Blocker ID | Type | Description | Remediation Pathway |
| :--- | :---: | :--- | :--- |
| **BLK-01** | External | Google Play Console subscriptions and merchant banking profile not yet configured. | Developer Admin must create SKUs in Play Console and link Indian merchant bank account. |
| **BLK-02** | External | Google Cloud KMS asymmetric signing key (`grant-signer-prod`) not provisioned. | Cloud Admin must create key in Cloud KMS and export public key to Android app. |
| **BLK-03** | External | Production `google-services.json` not placed at `/app/google-services.json`. | Firebase Admin must register app fingerprints and download configuration file. |
| **BLK-04** | Hardware | Physical device touch, hardware radio, and Google Play Store app verification pending. | QA engineer must execute physical test script on real Android devices. |

*Note: None of the above blockers halt or invalidate local development, automated testing, or APK/AAB build generation. They strictly block live commercial deployment.*
