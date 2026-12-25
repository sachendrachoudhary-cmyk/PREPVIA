# PHASE 7F — SUBSCRIPTION LIFECYCLE, RTDN & COMMERCIAL RECONCILIATION SPECIFICATION

## Project
**AI Teaching Engine — NEET Learning Platform**

---

## 1. Executive Summary & Operational Status

### Operational Readiness: **YELLOW — LOCALLY PREPARED, EXTERNAL INTEGRATION TESTING PENDING**

| Component | Status | Verification Target |
| :--- | :---: | :--- |
| **Subscription Lifecycle State Machine** | **GREEN (LOCALLY READY)** | `SubscriptionLifecycleManager` (Active, Grace, Hold, Cancel, Expire) |
| **Real-Time Developer Notifications (RTDN)** | **GREEN (LOCALLY READY)** | `RtdnPayload` parser & state transition engine |
| **Restore Purchases Engine** | **GREEN (LOCALLY READY)** | `PurchaseReconciliationService` with Asymmetric Verification |
| **Commercial Paywall & Management UI** | **GREEN (LOCALLY READY)** | `NeetCommercialPaywallView` (M3, Play Policy Compliant) |
| **Zero Client-Held Secrets Invariant** | **GREEN (VERIFIED)** | Asymmetric verification using only server `PublicKey` |
| **Room Database Preservation Invariant** | **GREEN (VERIFIED)** | 100% preservation of all learner history and attempts |
| **Live Google Play Console & Pub/Sub RTDN** | **YELLOW (PENDING)** | External merchant account, SKU publishing, and Cloud KMS |

> **Operational Note**: In accordance with project governance, Phase 7F is formally maintained in a **YELLOW** state (locally prepared, external deployment pending) until live Google Play Developer Console, Google Cloud Pub/Sub webhooks, and Cloud KMS asymmetric signing are integrated and tested end-to-end.

---

## 2. Google Play Subscription Lifecycle State Machine

```
              [ User Purchases Pro ]
                        |
                        v
                 +--------------+
                 |    ACTIVE    |<--------------------+
                 +--------------+                     |
                   |          |                       |
        Renewal    |          | Payment               | Payment
        Cancelled  |          | Failed                | Recovered
                   v          v                       |
            +----------+  +-----------------+         |
            | CANCELED |  | IN_GRACE_PERIOD |---------+
            +----------+  +-----------------+         |
                   |               |                  |
           Period  |       Grace   | Grace Period     |
           Ends    |       Expired | Recovery         |
                   |               v                  |
                   |         +-------------+          |
                   |         |   ON_HOLD   |----------+
                   |         +-------------+
                   |               |
                   |       30-Day  | Unrecovered
                   |       Timeout |
                   v               v
                 +-------------------+
                 |      EXPIRED      | (Downgraded to FREE)
                 +-------------------+
```

### State Definitions & Access Rules

1. **`ACTIVE`** (Auto-Renewing):
   - User has full access to all NEET Pro features (AI Tutoring, Sunday Mock Exams, Analytics).
   - Invariant: `now < expiresAt`.

2. **`IN_GRACE_PERIOD`** (Billing Retry Window: 3–16 Days):
   - Google Play is retrying payment after an initial decline.
   - **Access Policy**: Access is **GRANTED** to avoid disruptive drop-off.
   - **UI Behavior**: Displays a warning banner advising the student to update their payment method in Google Play.

3. **`ON_HOLD`** (Payment Failure: Up to 30 Days):
   - Grace period elapsed without successful payment.
   - **Access Policy**: Access is **SUSPENDED / DENIED**.
   - **UI Behavior**: Displays an account hold message with a direct link to Google Play Subscriptions center.

4. **`PAUSED`** (Voluntary User Pause):
   - User paused subscription from the Play Store for a designated duration (e.g. 1–3 months).
   - **Access Policy**: Access is **SUSPENDED**.

5. **`CANCELED`** (Auto-Renew Disabled):
   - User turned off auto-renew in Play Store.
   - **Access Policy**: Access remains **GRANTED** until the current period ends (`expiresAt`).

6. **`EXPIRED`** (Final State):
   - Subscription ended without renewal.
   - **Access Policy**: User is downgraded to `FREE` tier. Room database history remains 100% intact.

---

## 3. Real-Time Developer Notifications (RTDN) Architecture

```
+--------------------------+       Pub/Sub Push        +---------------------------+
| Google Play Billing API  | ------------------------> | Google Cloud Pub/Sub      |
| (Purchases, Renewals,    |                           | Topic: neet-play-rtdn     |
|  Holds, Revocations)     |                           +---------------------------+
+--------------------------+                                         |
                                                                     v
+--------------------------+    Asymmetric Grant       +---------------------------+
| Android Client           | <------------------------ | Cloud Run AI Gateway      |
| (EntitlementService)     |      (Signed by KMS)      | (Webhook Receiver)        |
+--------------------------+                           +---------------------------+
```

### Handled RTDN Event Types

| Type Code | Notification Type | Lifecycle Action |
| :---: | :--- | :--- |
| **1** | `SUBSCRIPTION_RECOVERED` | Transitions from `ON_HOLD` to `ACTIVE`; access resumed. |
| **2** | `SUBSCRIPTION_RENEWED` | Extends `expiresAt` by billing period; access maintained. |
| **3** | `SUBSCRIPTION_CANCELED` | Marks `autoRenewing = false`; access kept until `expiresAt`. |
| **4** | `SUBSCRIPTION_PURCHASED` | Creates new `ACTIVE` subscription; signs initial grant. |
| **5** | `SUBSCRIPTION_ON_HOLD` | Transitions to `ON_HOLD`; access suspended. |
| **6** | `SUBSCRIPTION_IN_GRACE_PERIOD` | Transitions to `IN_GRACE_PERIOD`; warning banner triggered. |
| **10** | `SUBSCRIPTION_PAUSED` | Transitions to `PAUSED`; access suspended until resume date. |
| **12** | `SUBSCRIPTION_REVOKED` | Immediate revocation; entitlement set to `REVOKED`. |
| **13** | `SUBSCRIPTION_EXPIRED` | Final expiration; user downgraded to `FREE`. |

---

## 4. Purchase Reconciliation & Restore Purchases Flow

Google Play Policy mandates that apps offering subscriptions must provide a reliable mechanism for users to restore previously purchased products (e.g., when switching devices or reinstalling the app).

### Reconciliation Protocol (`PurchaseReconciliationService`):
1. **Query Play Billing**: Calls `queryPurchasesAsync` to retrieve all active purchase tokens tied to the user's Google Play account.
2. **Backend Receipt Validation**: Transmits token to backend verifier (`BackendPurchaseVerifier`).
3. **Asymmetric Verification**: Server signs the reconstructed grant with its Private Key; client verifies with `serverPublicKey`.
4. **Honest State Elevation**: If valid, `EntitlementService` upgrades the user to `PAID`. If no active purchases exist, returns `NoPurchasesFound` without altering existing state.
5. **Zero Data Loss**: Learning records in Room database (scores, diagnostic attempts, mistake book) are never modified or reset during restoration.

---

## 5. Commercial Production Audit Checklist (Phase 7F Sign-off)

- [x] **Client Non-Authority**: Android client never unilaterally elevates access without authoritative server verification.
- [x] **Zero Client Secrets**: Shared HMAC secrets eliminated; client uses only asymmetric `PublicKey`.
- [x] **Grace Period Compliance**: 14-day grace period keeps access active with user alerts.
- [x] **Account Hold Compliance**: Account hold suspends access while permitting Play Store payment updates.
- [x] **Restore Purchases**: Fully functional restore flow compliant with Google Play guidelines.
- [x] **Learning Data Preservation**: 100% preservation of all SQLite/Room learning records.
- [x] **Readiness Status**: **YELLOW — LOCALLY PREPARED, EXTERNAL INTEGRATION TESTING PENDING**.
