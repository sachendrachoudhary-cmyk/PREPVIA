# JEE Sunday admission preview authority contract — 3B1
Version: PREPVIA-JEE-SUNDAY-ADMISSION-PREVIEW-V1. Candidate only; no deployed endpoint, no configured trust key and no live caller.

## Existing architecture
- AuthenticationService exposes AuthenticationState. The projection adapts that state and LearnerProfileEntity without returning access or refresh tokens. Online active provider identity is only a local input; the remote service must independently verify the real provider token, revocation/account state and canonical ownership mapping for the exact profile. Local profile IDs can be generic; they are NOT treated as authenticated UIDs. NEET legacy route is unchanged; only exact known profile values are classified, unknown strings never default to NEET or JEE.
- The legacy Room academic approval evidence explicitly describes synthetic staging evidence, not authenticated human review. Do not elevate it to authority. The 3A store remains unpublished staging only and must not be called for real learners.

## Request and signer obligations
A new in-memory cryptographically random 32-byte lowercase-hex nonce per challenge. Bind exact UID, session ID, profile ID, exam scope, selected paper index and ordered requested assessment/slot IDs. Backend must authenticate real user tokens through existing approved infrastructure (not the nonce or a client boolean), verify the account and learner-profile association, and determine the permitted exam independently. An HTTP endpoint, request authentication protocol/transport, production key distribution, timeout and revocation policy have **not** been implemented. Never accept arbitrary keys from the response; use owner-approved pinned public keys and rotation policy. Start with no configured keys = denied.

A response is signed only after checking the exact frozen paper digest and every question's source revision, scope and syllabus revision, payload digest, independent approval and actual publication (or decline). For Advanced, both full papers, distinct IDs/revisions, common syllabus and shared release are necessary. Signed grant binds both papers and the selected paper index. Do not sign speculative recommendations, AI-authored draft approvals, missing scope/evidence, held content or a local paper hash recomputed from mutable content. Backend is responsible for performing these checks; this client verifies a designated authority's attestation, not independent academic truth.

## Canonical signing format
Binary, big endian: Java DataOutputStream writeUTF of checked printable ASCII fields (unsigned 16-bit byte length then ASCII bytes); int = signed 32-bit, long = signed 64-bit, boolean = one byte (0/1). Ordered fields:
1. domain, keyId, nonce, uid, sessionId, profileId, targetExam
2. requestedPaper (int), serverTimeMs (long), expiresAtMs (long), accountAndProfileAuthorized (boolean), paper count (int)
3. per ordered paper: assessmentId, slotId, exact canonical frozen paper SHA-256, syllabus year (int), revision (int), syllabus SHA-256, policy ID, publication enum name.
RSA SHA-256 (SHA256withRSA), modulus 2048–4096 bits, public exponent 65537. Only verification in client; test keys generated in memory and never persisted, production signing key must remain on backend. Do not reuse existing entitlement signature domain or private credentials.

## Clock and replay
Challenge consumed once even on denial; owner instance binding, current principal must equal original online active snapshot, nonce and signature verified. Inject platform monotonic elapsed timer (future Android adapter should use elapsedRealtime); no device wall clock used. Entire round trip plus validation limited to 10 seconds. Signed server time and elapsed time define conservative interval [server time, server time + observed elapsed milliseconds]; max 30-second signed expiry; deny expiry/rollback and boundary ambiguity. Trusted backend must sample server time after receiving challenge and sign promptly. UI state is ephemeral, nontransferable as a grant, not authority for session writes. Revalidate each future action, acquire fresh proof and use effective trusted time; backend must enforce actual action authorization/rate limiting and result release. This is not an anti-tamper guarantee on devices.

## Output contract
AUTH_REQUIRED / SCOPE_BLOCKED / AUTHORITY_UNAVAILABLE / DENIED / UPCOMING / WINDOW_UNCERTAIN / CLOSED / ELIGIBLE_PREVIEW_ONLY. No question payload, answer key, raw token, score, reusable grant, active route or result exposed in the decision. For Advanced both payloads must restore with the signed digest and expected slot. Raw frozen bytes are synthetic only here; production must enforce transport/storage/access policy for confidential keys; client must not pre-distribute them. The preview does not modify Room, legacy NEET, or session state.

## Next
3B2: integrate a read-only route/status presentation with exact profile taxonomy, safe UI states and a disabled default. Do not activate JEE Sunday or use real learner data without externally verified authority, approved content, and end-to-end QA. The actual trusted backend and production publication authority remain a release/activation blocker, separate from this isolated engineering milestone.
