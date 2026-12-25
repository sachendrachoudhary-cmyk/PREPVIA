# Phase 7G-D: External Dependency Register & Production Cloud Readiness

## 1. Executive Summary

This register catalogs all external cloud services, developer portal configurations, and infrastructure assets required to transition the NEET AI Teaching Engine from its currently verified **YELLOW** state to full commercial production **GREEN**.

---

## 2. Comprehensive External Dependency Register

| Item ID | Category | Dependency Name | Local Code Readiness | Live External Status | Action Required & Configuration Target |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **EXT-01** | Play Console | App Registration | Complete | **PENDING** | Create app entry in Google Play Console with Package Name `com.example` (or updated unique app ID). |
| **EXT-02** | Play Console | In-App Product: Crash Course | Complete | **PENDING** | Create Managed Product `neet_crash_course_2026`, Price: ₹1,499.00 INR. |
| **EXT-03** | Play Console | Subscription: Monthly Pro | Complete | **PENDING** | Create Subscription `neet_ai_monthly_pro`, Base Plan: Auto-renewing, ₹499.00 INR/month. |
| **EXT-04** | Play Console | Subscription: Annual Pro | Complete | **PENDING** | Create Subscription `neet_ai_annual_pro`, Base Plan: Auto-renewing, ₹3,999.00 INR/year. |
| **EXT-05** | Play Console | Grace Period Configuration | Complete | **PENDING** | Set Subscription Grace Period to **14 days** in Play Console Monetization settings. |
| **EXT-06** | Play Console | Account Hold Configuration | Complete | **PENDING** | Set Subscription Account Hold to **30 days** in Play Console Monetization settings. |
| **EXT-07** | Merchant Center | Merchant Verification | Complete | **PENDING** | Complete legal business identity verification and Indian bank account setup for INR payouts. |
| **EXT-08** | Merchant Center | Tax & GST Profile | Complete | **PENDING** | Configure GSTIN and tax classification for educational software/services in India. |
| **EXT-09** | Cloud KMS | Asymmetric Key Ring & Key | Complete | **PENDING** | In GCP project, create KMS Key Ring `billing-keys` and Asymmetric Signing Key `grant-signer-prod` (`RSA_SIGN_PKCS1_2048_SHA256`). |
| **EXT-10** | Cloud KMS | Public Key Export | Complete | **PENDING** | Export public key certificate (`X509`) from KMS and place Base64 string in `EmbeddedPublicKeyProvider.kt`. |
| **EXT-11** | Cloud Pub/Sub | RTDN Topic | Complete | **PENDING** | Create GCP Pub/Sub topic `google-play-rtdn-topic` and grant `google-play-developer-notifications@system.gserviceaccount.com` Publish rights. |
| **EXT-12** | Cloud Pub/Sub | Push Subscription | Complete | **PENDING** | Create Push Subscription to Cloud Run endpoint `https://<BACKEND>/api/v1/billing/rtdn`. |
| **EXT-13** | Backend Gateway | Play Developer API Access | Complete | **PENDING** | Enable Android Publisher API in GCP project; configure service account with `purchases.subscriptionsv2.get` scope. |
| **EXT-14** | Firebase Prod | Production Project Linking | Complete | **PENDING** | Generate production `google-services.json` containing release SHA-1/SHA-256 fingerprints; place at `/app/google-services.json`. |
| **EXT-15** | Secrets Manager | Server-Side Secrets | Complete | **PENDING** | Store Gemini 2.5 API Key, Firebase service credentials, and database passwords in Google Secret Manager. |

---

## 3. Dependency Blocking Analysis

- **Are any external dependencies blocking local development?**
  - **NO**. The local architecture employs deterministic mock harnesses (`MockBillingManager`, `DevelopmentSafeAuthProvider`, `LocalContractVerificationProvider`, `AsymmetricBackendPurchaseVerifier`) that allow 100% of offline features, UI flows, and state machines to be verified on the JVM without external connectivity.
- **Are external dependencies blocking commercial Google Play distribution?**
  - **YES**. Live Google Play real-money transactions cannot execute until items EXT-01 through EXT-15 are provisioned in Google Play Console and Google Cloud Platform.
