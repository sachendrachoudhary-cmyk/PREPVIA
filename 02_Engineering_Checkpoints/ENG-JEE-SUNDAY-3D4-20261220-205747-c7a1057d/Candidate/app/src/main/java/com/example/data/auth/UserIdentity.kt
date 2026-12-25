package com.example.data.auth

/**
 * PHASE 7A: Commercial Identity Foundation — User Identity Architecture.
 *
 * Core Principle: STRICT SEPARATION OF IDENTITY FROM ACCESS / ENTITLEMENT.
 * - Identity answers: "Who is this user?"
 * - Entitlement later answers: "Is this user allowed to access this feature?"
 *
 * Under no circumstances does this model contain payment, subscription, or billing logic
 * (e.g., isPaid, subscriptionActive, premiumUser are strictly prohibited here).
 */

enum class AuthProviderType {
    /** Safe local developer or offline test identity (Explicitly non-production). */
    GUEST_DEV,

    /** Managed Firebase Authentication provider (Email/Password, Phone, etc.). */
    FIREBASE_AUTH,

    /** Google Sign-In via Android Credential Manager / Google ID. */
    GOOGLE_ID,

    /** Enterprise or external OpenID Connect provider. */
    EXTERNAL_OIDC
}

/**
 * Basic account lifecycle status, strictly distinct from billing/subscription status.
 */
enum class AccountStatus {
    ACTIVE,
    PENDING_VERIFICATION,
    SUSPENDED,
    DELETED
}

/**
 * Canonical user identity representation.
 * Collects ONLY minimal necessary fields. No sensitive personal data (age, address, gender, etc.).
 */
data class UserIdentity(
    /** Immutable unique canonical user ID across providers. */
    val userId: String,
    val provider: AuthProviderType,
    val email: String? = null,
    val phone: String? = null,
    val displayName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastAuthenticatedAt: Long = System.currentTimeMillis(),
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val signedInWithGoogle: Boolean = false
)

/**
 * Session tokens and lifespan metadata.
 * Tokens are kept in secure memory or encrypted local storage; never logged or saved in plaintext.
 */
data class UserSession(
    val sessionId: String,
    val userId: String,
    val accessToken: String,
    val tokenExpiresAt: Long,
    val refreshToken: String? = null,
    val issuedAt: Long = System.currentTimeMillis(),
    val isOfflineRestored: Boolean = false
) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() >= tokenExpiresAt
}

/**
 * Explicit authentication states for the Prepvia client.
 */
sealed class AuthenticationState {
    /** Signed out (Guest mode). Learning remains fully functional using local profile. */
    data object SignedOut : AuthenticationState()

    /** Actively communicating with identity provider. */
    data object Authenticating : AuthenticationState()

    /** Authenticated online with verified session tokens. */
    data class Authenticated(
        val identity: UserIdentity,
        val session: UserSession
    ) : AuthenticationState()

    /** Authenticated offline: Valid local session exists, but server is currently unreachable. */
    data class AuthenticatedOffline(
        val identity: UserIdentity,
        val session: UserSession
    ) : AuthenticationState()

    /** Authentication failure or session revocation state. */
    data class AuthErrorState(
        val error: AuthError
    ) : AuthenticationState()
}

/**
 * Standard authentication errors without leaking internal credentials or stack traces.
 */
data class AuthError(
    val type: AuthErrorType,
    val userMessage: String,
    val cause: Throwable? = null
)

enum class AuthErrorType {
    INVALID_CREDENTIALS,
    SESSION_EXPIRED,
    SESSION_REVOKED,
    PROVIDER_UNAVAILABLE,
    NETWORK_UNAVAILABLE,
    MALFORMED_PROVIDER_RESPONSE,
    TIMEOUT,
    RATE_LIMITED,
    ACCOUNT_UNAVAILABLE,
    UNKNOWN
}

/**
 * Operation result from an authentication provider.
 */
sealed class AuthResult {
    data class Success(val identity: UserIdentity, val session: UserSession) : AuthResult()
    data class Error(val error: AuthError) : AuthResult()
}
