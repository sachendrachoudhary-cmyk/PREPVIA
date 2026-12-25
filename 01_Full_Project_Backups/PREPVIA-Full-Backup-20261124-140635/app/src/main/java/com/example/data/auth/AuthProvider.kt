package com.example.data.auth

/**
 * PHASE 7A: Authentication Provider Abstraction.
 *
 * Allows the Android application to interact with managed identity providers
 * (such as Firebase Authentication, Google Identity / Credential Manager, or enterprise OIDC)
 * through a unified contract without coupling the domain or UI layers to a specific SDK.
 */
interface AuthenticationProvider {
    /** The specific provider represented by this implementation. */
    val providerType: AuthProviderType

    /** Authenticate using an external credential/token. */
    suspend fun signInWithToken(token: String): AuthResult

    /** Safe local developer / test authentication. Strictly for development and automated testing. */
    suspend fun signInDevelopment(
        userId: String,
        displayName: String,
        email: String? = null
    ): AuthResult

    /** Refresh an expired or near-expiry session token. */
    suspend fun refreshSession(currentSession: UserSession): AuthResult

    /** Validate whether the session is currently active and unrevoked on the provider side. */
    suspend fun validateSession(session: UserSession): Boolean

    /** Invalidate provider session on sign out. */
    suspend fun signOut(session: UserSession)
}
