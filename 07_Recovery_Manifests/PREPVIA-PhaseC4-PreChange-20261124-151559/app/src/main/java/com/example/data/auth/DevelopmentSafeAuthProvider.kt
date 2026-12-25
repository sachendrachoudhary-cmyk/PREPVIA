package com.example.data.auth

import java.util.UUID

/**
 * PHASE 7A: Development-Safe Authentication Provider.
 *
 * *************************************************************************
 * DEVELOPMENT & TEST HARNESS ONLY
 * Strictly isolated for local development, preview builds, and automated unit/Robolectric tests.
 * Never contacts external servers.
 * Does NOT store or verify plaintext passwords.
 * *************************************************************************
 */
class DevelopmentSafeAuthProvider(
    private val defaultSessionDurationMs: Long = 24 * 60 * 60 * 1000L // 24 hours
) : AuthenticationProvider {

    override val providerType: AuthProviderType = AuthProviderType.GUEST_DEV

    // Test simulation switches
    var simulateNetworkFailure: Boolean = false
    var simulateExpiredSession: Boolean = false
    var simulateRevokedSession: Boolean = false

    override suspend fun signInWithToken(token: String): AuthResult {
        if (simulateNetworkFailure) {
            return AuthResult.Error(
                AuthError(
                    type = AuthErrorType.NETWORK_UNAVAILABLE,
                    userMessage = "Network unreachable during authentication."
                )
            )
        }

        if (token.isBlank() || token == "invalid_token") {
            return AuthResult.Error(
                AuthError(
                    type = AuthErrorType.INVALID_CREDENTIALS,
                    userMessage = "Invalid authentication credential."
                )
            )
        }

        val userId = "usr_dev_${UUID.nameUUIDFromBytes(token.toByteArray()).toString().take(8)}"
        val identity = UserIdentity(
            userId = userId,
            provider = providerType,
            email = "developer@neet.ai.local",
            displayName = "Dev Aspirant",
            accountStatus = AccountStatus.ACTIVE
        )

        val session = createSession(userId)
        return AuthResult.Success(identity, session)
    }

    override suspend fun signInDevelopment(
        userId: String,
        displayName: String,
        email: String?
    ): AuthResult {
        if (simulateNetworkFailure) {
            return AuthResult.Error(
                AuthError(
                    type = AuthErrorType.NETWORK_UNAVAILABLE,
                    userMessage = "Network connection failed. Please verify your internet connection."
                )
            )
        }

        val sanitizedUserId = if (userId.isNotBlank()) userId else "usr_dev_${UUID.randomUUID().toString().take(8)}"
        val identity = UserIdentity(
            userId = sanitizedUserId,
            provider = providerType,
            email = email ?: "aspirant.${sanitizedUserId.takeLast(4)}@neet.ai.local",
            displayName = displayName.ifBlank { "NEET Aspirant" },
            accountStatus = AccountStatus.ACTIVE
        )

        val session = createSession(sanitizedUserId)
        return AuthResult.Success(identity, session)
    }

    override suspend fun refreshSession(currentSession: UserSession): AuthResult {
        if (simulateNetworkFailure) {
            return AuthResult.Error(
                AuthError(
                    type = AuthErrorType.NETWORK_UNAVAILABLE,
                    userMessage = "Network unavailable during token refresh."
                )
            )
        }

        if (simulateRevokedSession) {
            return AuthResult.Error(
                AuthError(
                    type = AuthErrorType.SESSION_REVOKED,
                    userMessage = "Session has been revoked on server."
                )
            )
        }

        val newSession = createSession(currentSession.userId)
        val identity = UserIdentity(
            userId = currentSession.userId,
            provider = providerType,
            displayName = "Dev Aspirant",
            accountStatus = AccountStatus.ACTIVE
        )
        return AuthResult.Success(identity, newSession)
    }

    override suspend fun validateSession(session: UserSession): Boolean {
        if (simulateRevokedSession) return false
        if (simulateExpiredSession) return false
        return !session.isExpired
    }

    override suspend fun signOut(session: UserSession) {
        // Development provider requires no remote revocation
    }

    private fun createSession(userId: String): UserSession {
        val now = System.currentTimeMillis()
        val expiresAt = if (simulateExpiredSession) {
            now - 1000L // Already expired
        } else {
            now + defaultSessionDurationMs
        }

        val syntheticAccessToken = "eyJhbGciOiJkZXYifQ.eyJzdWIiOiIke3VzZXJJZH0iLCJpYXQiOiR7bm93fX0.dev_sig_${UUID.randomUUID().toString().take(12)}"
        val syntheticRefreshToken = "rt_dev_${UUID.randomUUID().toString().replace("-", "")}"

        return UserSession(
            sessionId = "sess_${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            accessToken = syntheticAccessToken,
            tokenExpiresAt = expiresAt,
            refreshToken = syntheticRefreshToken,
            issuedAt = now,
            isOfflineRestored = false
        )
    }
}
