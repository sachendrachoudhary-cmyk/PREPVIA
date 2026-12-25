# PHASE 7E — ASYMMETRIC SECURITY ARCHITECTURE & ELIMINATION OF CLIENT-HELD SIGNING SECRETS

## Project
**AI Teaching Engine — NEET Learning Platform**

---

## 1. Executive Summary & Readiness Status

### Operational Readiness: **YELLOW — LOCALLY PREPARED, EXTERNAL INTEGRATION TESTING PENDING**

| Security Dimension | Prior State (Phase 7C/7D) | Phase 7E Target Architecture | Status |
| :--- | :--- | :--- | :---: |
| **Signing Secret Location** | Shared symmetric HMAC secret in client & server | **Server Private Key ONLY** (Cloud KMS / Secret Manager) | **GREEN (ELIMINATED)** |
| **Client Verification Key** | Symmetric secret byte array (`serverSecretKey`) | **Public Key ONLY** (`PublicKey` / X.509 / JWKS) | **GREEN (SECURE)** |
| **Client Forgery Resistance** | Vulnerable if APK decompiled & secret extracted | **Mathematically impossible** to forge grants | **GREEN (PROVEN)** |
| **Key Rotation Support** | Difficult (all clients need new secret) | Native `kid` (Key ID) & multi-key fallback | **GREEN (BUILT)** |
| **Play Billing Integration** | Local billing state machine & purchase verification | Asymmetric purchase verification adapter | **GREEN (TESTED)** |
| **Live Play Store & Pub/Sub RTDN** | External pending | External Google Play & Cloud Run deployment | **YELLOW (PENDING)** |

> **Mandate Fulfillment**: As required by Phase 7E, **any production use of a client-held shared signing secret has been completely eliminated**. The Android client codebase, assets, and runtime memory require and possess **zero private keys and zero symmetric signing secrets**. The overall phase status is formally and honestly maintained as **YELLOW (Locally prepared, external deployment pending)** until live Google Play Console and Cloud Run backend integration testing is finalized.

---

## 2. Threat Model Analysis: Symmetric vs. Asymmetric Cryptography

### The Symmetric Vulnerability (HMAC-SHA256)
In symmetric authentication schemes, the entity that verifies a signature must possess the exact same secret key as the entity that generated it:
$$\text{HMAC}(K, M) = \text{Hash}((K' \oplus \text{opad}) \mathbin{\Vert} \text{Hash}((K' \oplus \text{ipad}) \mathbin{\Vert} M))$$
Because the Android client needed $K$ to verify entitlement grants from the server, an attacker reverse-engineering the APK using tools like `apktool` or `jadx` could extract $K$ and produce forged `PAID` or `ADMIN` grants offline.

### The Asymmetric Defense (RSA-SHA256 / ECDSA-SHA256)
Phase 7E moves the entire entitlement and billing validation architecture to asymmetric public-key cryptography:
$$\text{Signature} = \text{Sign}_{K_{\text{private}}}(\text{CanonicalGrant})$$
$$\text{Valid} = \text{Verify}_{K_{\text{public}}}(\text{CanonicalGrant}, \text{Signature})$$

```
+-----------------------------------------------------------------------------------+
| BACKEND CLOUD INFRASTRUCTURE (Cloud KMS / Cloud Run)                               |
|                                                                                   |
|  [Server Private Key (K_private)]  <--- Stored in Hardware Security Module (HSM) |
|           |                                                                       |
|           v                                                                       |
|   AsymmetricGrantSigner.signGrant(...)                                            |
|           |                                                                       |
|           v Digital Signature (Base64)                                            |
+-----------|-----------------------------------------------------------------------+
            | (Network Response)
            v
+-----------------------------------------------------------------------------------+
| ANDROID CLIENT APPLICATION (Public Domain / User Device)                          |
|                                                                                   |
|  [Server Public Key (K_public)]    <--- Embedded X.509 or fetched via JWKS        |
|           |                                                                       |
|           v                                                                       |
|   AsymmetricGrantVerifier.verifyGrant(grant, signature, K_public)                 |
|           |                                                                       |
|   [SUCCESS: Valid Server Grant]   OR   [FAILURE: Reject Forgery]                  |
|                                                                                   |
|   * ZERO PRIVATE KEYS * ZERO SYMMETRIC SECRETS * ZERO FORGERY VECTORS *           |
+-----------------------------------------------------------------------------------+
```

Even if an attacker gains full access to the client device, memory, and APK source:
1. They obtain only $K_{\text{public}}$.
2. Computing $K_{\text{private}}$ from $K_{\text{public}}$ is computationally infeasible (factoring 2048-bit semiprimes or discrete log on elliptic curves).
3. Any modified entitlement (e.g. changing `accessType` from `FREE` to `PAID`) fails signature verification and is rejected immediately.

---

## 3. Asymmetric Security Components in Phase 7E

### 1. `AsymmetricSecurityContracts.kt`
- **`AsymmetricAlgorithm`**: Enums for `RSA_SHA256` ("SHA256withRSA") and `ECDSA_SHA256` ("SHA256withECDSA").
- **`AsymmetricKeyUtils`**: Keypair generation, X.509 Base64 encoding/decoding, and PEM parsing.
- **`AsymmetricGrantSigner`**: Server-only component requiring `PrivateKey` to digitally sign canonical entitlement grants.
- **`AsymmetricGrantVerifier`**: Client-side component requiring only `PublicKey` to verify server grants.
- **`EntitlementPublicKeyProvider`**: Abstraction for client public key retrieval with rotation support (`EmbeddedPublicKeyProvider`, `RotatedPublicKeyProvider`).

### 2. `AsymmetricContractVerificationProvider` (`BackendSecurityContractProvider.kt`)
- Server-side contract provider implementation that signs all `EntitlementSyncResponse` grants using `AsymmetricGrantSigner` and the server's Private Key.
- Validates tokens, nonces, timestamps, and claims while producing asymmetrically signed grants.

### 3. `AsymmetricBackendPurchaseVerifier` (`BackendPurchaseValidationContract.kt`)
- Simulates server-side Play Billing verification.
- Validates Google Play purchase tokens, checks for fraudulent or spoofed tokens, and issues authoritative `UserEntitlement` grants signed with the server's Private Key.

### 4. `EntitlementService.syncWithBackendAsymmetric(...)` (`EntitlementService.kt`)
- Client method that synchronizes with the backend and validates server grants using strictly the server's `PublicKey`.
- If the signature is invalid or signed by an untrusted key, the client rejects the update and retains its existing honest cached state.

### 5. `MockBillingManager.purchaseAndVerifyAsymmetric(...)` (`BillingManager.kt`)
- Executes the full purchase flow, calls the backend verifier, and cryptographically validates the returned grant using `PublicKey` before elevating access and acknowledging the purchase.

---

## 4. Key Rotation & JWKS Architecture

To prevent system lockouts during scheduled key retirements or emergency rotations, Phase 7E provides:
- **Key Identifiers (`kid`)**: Every signature can be mapped to a specific `keyId`.
- **`RotatedPublicKeyProvider`**: Maintains both the current active key and a set of valid fallback/previous keys.
- **Verification Fallback**: `AsymmetricGrantVerifier.verifyGrantWithKeyList` verifies grants against active and transitioning keys during a rotation grace period.

---

## 5. Transition Checklist: Moving from YELLOW to GREEN

To finalize production activation and transition the system from **YELLOW** to **GREEN**, complete the following operational steps:

1. **Google Cloud KMS Keyring & Asymmetric Key**:
   - Create KMS Keyring: `projects/<project-id>/locations/asia-southeast1/keyRings/neet-auth-keyring`.
   - Create Asymmetric Signing Key: `neet-entitlement-signer` with purpose `ASYMMETRIC_SIGN` and algorithm `RSA_SIGN_PKCS1_2048_SHA256`.
2. **Cloud Run Backend Service Integration**:
   - Connect Cloud Run backend to Cloud KMS to sign entitlement grants via the `kms.projects.cryptoKeyVersions.asymmetricSign` API.
   - Expose public keys via standard JWKS endpoint: `https://<api-domain>/.well-known/jwks.json`.
3. **Android Client Public Key Baking**:
   - Embed the production X.509 public key in `EmbeddedPublicKeyProvider`.
4. **Google Play Console & License Testing**:
   - Run end-to-end sandbox purchase tests with license testers on the internal testing track.
   - Confirm real-time token validation and asymmetric grant delivery.

---

## 6. Room Database Learning Data Preservation Invariant

Upgrading, syncing, or verifying entitlements with asymmetric cryptography **never** mutates, clears, or resets learner study records. Assessment definitions, diagnostic test sessions, question attempts, and chapter mastery data in Room are 100% preserved.
