# PHASE 7C: BACKEND SECURITY CONTRACTS ARCHITECTURE

**System:** AI Teaching Engine — NEET Learning Platform  
**Target Platform:** Android (Jetpack Compose, Kotlin DSL, Material 3, Room, Robolectric)  
**Security Tier:** Commercial Grade & Google Play Compliance  
**Document Status:** Formal Architecture Specification  

---

## 1. EXECUTIVE SUMMARY & CONTEXT

Phase 7A established the **Authentication & User Identity Architecture** (`UserIdentity`, `UserSession`, `AuthenticationService`).  
Phase 7B established the **Entitlement & Access Control Foundation** (`UserEntitlement`, `EntitlementService`, `EncryptedEntitlementStorage`).

**Phase 7C establishes the Backend Security Contracts Architecture**, formalizing the protocol specifications, cryptographic boundaries, token claims validation, and entitlement synchronization mechanisms between the Android mobile client and the authoritative server-side gateway.

### The Fundamental Architectural Principle of Phase 7C:
> **Backend security contracts can be designed, implemented, and exhaustively tested locally; however, live Firebase configuration, backend cloud deployment, and live token exchange strictly require external verification.**

---

## 2. THE VERIFICATION BOUNDARY CLASSIFICATION

A core requirement of Phase 7C is making an explicit, compile-time distinction between what is verified locally in the automated test harness versus what requires external cloud infrastructure.

### Boundary Classification Matrix

| Capability / Feature | Boundary Classification | Local Verification Mechanism | External Verification Requirement |
| :--- | :--- | :--- | :--- |
| **Token Schema Validation** | `LOCALLY_VERIFIABLE` | Regex, JSON parsing, Base64 format checks in Robolectric tests | N/A |
| **Token Expiration Enforcement** | `LOCALLY_VERIFIABLE` | Mock clock comparison (`now >= expiresAt`) in JVM tests | N/A |
| **Issuer & Audience Validation** | `LOCALLY_VERIFIABLE` | String matching against trusted authority domain & app ID | N/A |
| **Replay Attack Detection** | `LOCALLY_VERIFIABLE` | Nonce tracking & in-memory cache in `ReplayProtectionContract` | N/A |
| **Clock Skew Tolerance** | `LOCALLY_VERIFIABLE` | Math delta check (`\|serverTime - clientTime\| <= 300_000ms`) | N/A |
| **Payload HMAC-SHA256 Integrity** | `LOCALLY_VERIFIABLE` | Java Cryptography Extension (`javax.crypto.Mac`) unit tests | N/A |
| **Entitlement Sync Contract** | `LOCALLY_VERIFIABLE` | `EntitlementSyncRequest`/`Response` schema verification | N/A |
| **Cryptographic Grant Verification** | `LOCALLY_VERIFIABLE` | HMAC signature verification of `UserEntitlement` string | N/A |
| **Offline Fallback & Honest Cache** | `LOCALLY_VERIFIABLE` | Verifying `isCached=true` and `isOnlineVerified=false` on error | N/A |
| **Learning Data Preservation** | `LOCALLY_VERIFIABLE` | Verifying Room database rows intact across token/sync lifecycle | N/A |
| **Firebase Console Setup** | `REQUIRES_EXTERNAL_VERIFICATION` | Graceful fallback when unconfigured (`PROVIDER_UNAVAILABLE`) | Active Firebase Project & Console Configuration |
| **`google-services.json` Deployment**| `REQUIRES_EXTERNAL_VERIFICATION` | Warning/skip strategy in Gradle build | Valid `google-services.json` placed in `/app` |
| **Google Sign-In / OAuth Flow** | `REQUIRES_EXTERNAL_VERIFICATION` | Simulated auth provider in development mode | Production keystore SHA-256 fingerprint registered in Cloud Console |
| **Live JWKS Token Exchange** | `REQUIRES_EXTERNAL_VERIFICATION` | Mock token verification provider | Live call to Google's public key endpoint (`securetoken.google.com`) |
| **Production AI Gateway Deployment** | `REQUIRES_EXTERNAL_VERIFICATION` | Loopback / offline fallback gateway | Deployed Cloud Run container with TLS 1.3 & Cloud Armor |
| **Google Play Billing RTDN Webhooks**| `REQUIRES_EXTERNAL_VERIFICATION` | Deferred to Phase 7D | Google Cloud Pub/Sub linked to Google Play Console |

---

## 3. FORMAL TOKEN VERIFICATION CONTRACT SPECIFICATION

### 3.1 Token Verification Request Schema

```json
{
  "idToken": "eyJhbGciOiJSUzI1NiIs...",
  "clientTimestamp": 1773662400000,
  "nonce": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "clientVersion": "1.0",
  "expectedAudience": "neet-ai-teaching-engine",
  "expectedIssuer": "https://securetoken.google.com/neet-ai-teaching-engine"
}
```

### 3.2 Standard Token Claims Schema (`TokenClaims`)

```json
{
  "uid": "usr_948274a",
  "email": "student@neet.ai",
  "emailVerified": true,
  "issuer": "https://securetoken.google.com/neet-ai-teaching-engine",
  "audience": "neet-ai-teaching-engine",
  "issuedAt": 1773662000000,
  "expiresAt": 1773665600000,
  "authTime": 1773662000000,
  "roles": ["STUDENT"],
  "customClaims": {
    "entitlementTier": "FREE"
  }
}
```

### 3.3 Token Security Errors (`TokenSecurityError`)

The contract strictly models error states to avoid ambiguous failures:
1. `EXPIRED_TOKEN`: Token `exp` claim is in the past relative to authoritative server time.
2. `INVALID_SIGNATURE`: Cryptographic signature segment does not match public key.
3. `ISSUER_MISMATCH`: Token `iss` does not match the configured trusted identity authority.
4. `AUDIENCE_MISMATCH`: Token `aud` does not match the app's registered client identifier.
5. `MALFORMED_TOKEN`: Token lacks proper JWT or format structure.
6. `REVOKED_TOKEN`: Token UID or session was explicitly revoked server-side.
7. `FUTURE_TOKEN`: Token `iat` or request `clientTimestamp` is beyond the allowable clock skew window.
8. `REPLAY_DETECTED`: Nonce was already presented to the server within the active time window.
9. `PROVIDER_UNAVAILABLE`: Identity provider service is unreachable or unconfigured.
10. `NETWORK_ERROR`: Transport layer failure during communication.

---

## 4. BACKEND SECURE GATEWAY CONTRACT

### 4.1 Standard Security Headers (`BackendSecurityHeaders`)

All requests egressing from the Android client to the server-side AI Gateway or security service attach the following standardized headers:

| Header Name | Type | Description |
| :--- | :--- | :--- |
| `Authorization` | `Bearer <token>` | Opaque or JWT identity token (optional for public endpoints, required for personalized features) |
| `X-Request-Id` | `UUID` | Unique tracing identifier per outgoing HTTP call |
| `X-Timestamp` / `X-Client-Timestamp` | `Long` | UTC epoch milliseconds at time of client dispatch |
| `X-Client-Version` / `X-App-Version` | `String` | Mobile application version string (e.g., `1.0`) |
| `X-User-Id` | `String` | Canonical user ID (`usr_...`), never email or PII |
| `X-Nonce` | `UUID` | Cryptographic single-use nonce for replay protection |
| `X-Payload-Signature` | `Hex String` | HMAC-SHA256 digest of request body (when signed) |

### 4.2 Replay Protection & Clock Skew Rules

1. **Maximum Clock Skew Window:** `MAX_CLOCK_SKEW_MS = 300_000L` (5 minutes). Requests where `|serverTime - clientTimestamp| > 300_000ms` are unconditionally rejected with `FUTURE_TOKEN` or `EXPIRED_TOKEN`.
2. **Nonce De-duplication:** Nonces are cached in an active memory ring buffer with a 10-minute TTL. Any repeated nonce within this window is rejected with `REPLAY_DETECTED`.

### 4.3 Payload Integrity (`PayloadIntegrityManager`)

To guarantee request integrity and prevent man-in-the-middle tampering, payloads can be signed with HMAC-SHA256:
$$\text{Signature} = \text{HMAC-SHA256}(\text{payload\_utf8}, \text{secret\_key})$$
Validation is performed in constant time using `MessageDigest.isEqual` to prevent timing attacks.

---

## 5. AUTHORITATIVE ENTITLEMENT SYNCHRONIZATION CONTRACT

### 5.1 Entitlement Sync Request & Response

- **Request:** Transmits `userId`, `cachedEntitlementId`, and `cachedUpdatedAt`.
- **Response:**
  - `status`: `UP_TO_DATE`, `UPDATED`, `REVOKED`, `UNAUTHENTICATED`, or `SERVER_ERROR`.
  - `entitlement`: Authoritative `UserEntitlement` instance.
  - `grantSignature`: Cryptographic HMAC signature created by the backend:
    $$\text{GrantSignature} = \text{HMAC-SHA256}(\text{userId} \parallel \text{accessType} \parallel \text{status} \parallel \text{expiresAt} \parallel \text{source} \parallel \text{updatedAt}, \text{secretKey})$$

### 5.2 Client Non-Authority & Tamper Resistance

1. **Signature Verification:** When receiving an `UPDATED` grant, the client verifies `grantSignature`. If the signature does not match, the upgrade is rejected, and the client remains on its existing tier.
2. **Immediate Revocation:** If the server returns `REVOKED`, the client immediately sets `EntitlementStatus.REVOKED` in local encrypted storage.
3. **Honest Offline Semantics:** If the server is unreachable or returns `SERVER_ERROR`, the client continues using the cached entitlement, but explicitly sets `isOnlineVerified = false`.

### 5.3 Learning Data Invariant

Entitlement changes, token expirations, and backend synchronization events **NEVER mutate or delete learning records** in the Room database (`assessment_sessions`, `assessment_attempts`, `mistake_log_items`, `curriculum_progress`).

---

## 6. EXTERNAL VERIFICATION & CLOUD DEPLOYMENT BLUEPRINT

To move from local verification to live production operation, the following external cloud infrastructure steps are required:

```
[Android Client] 
       │ (HTTPS + Bearer ID Token)
       ▼
[Google Cloud Run / GKE: AI Gateway & Security Gateway]
       ├── Verify Token against Google Public JWKS (https://www.googleapis.com/robot/v1/metadata/x509/...)
       ├── Authoritative Entitlement Service (Cloud Spanner / Cloud SQL)
       └── Server-Side Gemini 2.5 Flash / Pro (GEMINI_API_KEY injected server-side)
```

### Production Setup Checklist (External Verification):
1. **Google Cloud / Firebase Project:** Create project `neet-ai-teaching-engine`.
2. **SHA-256 Fingerprint Registration:** Export release/debug keystore SHA-256 and register in Firebase Android App settings.
3. **`google-services.json`:** Download from Firebase Console and copy to `/app/google-services.json`.
4. **Enable Providers:** Enable Google Sign-In and Email/Password in Firebase Authentication Console.
5. **Backend Deployment:** Deploy Docker container to Cloud Run in `asia-south1` or `asia-southeast1`.
6. **Public JWKS Caching:** Configure gateway container to cache Google public keys with 6-hour refresh interval.
7. **Secrets Management:** Inject `GEMINI_API_KEY` and `GATEWAY_HMAC_SECRET` into Cloud Run Secret Manager. Never expose in Android client code.

---

## 7. SUMMARY OF INVARIANTS SATISFIED IN PHASE 7C

1. ✅ Formal separation between locally verifiable contracts and external verification requirements.
2. ✅ Complete Token Verification Contract with detailed claims and explicit error typing.
3. ✅ Standardized backend security headers (`Authorization`, `X-Request-Id`, `X-Timestamp`, `X-Nonce`, etc.).
4. ✅ Replay attack mitigation and clock skew window enforcement.
5. ✅ Cryptographic HMAC-SHA256 payload integrity validation.
6. ✅ Authoritative entitlement synchronization with cryptographic grant verification.
7. ✅ Client non-authority: client cannot fabricate a PAID or ADMIN grant.
8. ✅ Zero leakage of server API keys or payment secrets into client code or logs.
9. ✅ 100% preservation of Room database learning records across token and entitlement events.
10. ✅ Deterministic local mock provider for thorough offline JVM/Robolectric testing.
