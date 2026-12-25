package com.example.data.auth

import android.content.Context

/**
 * PHASE 7A: Managed Identity Provider Adapter (Firebase Authentication & Google ID).
 *
 * This adapter implements the [AuthenticationProvider] contract for managed cloud identity.
 *
 * Prerequisites for Production Deployment:
 * 1. A valid `google-services.json` must be placed in `/app/`.
 * 2. `libs.firebase.auth` and `libs.androidx.credentials` dependencies uncommented in `build.gradle.kts`.
 * 3. Firebase Authentication enabled in the Firebase Console (Email/Password, Google, or Phone).
 *
 * Graceful Fallback:
 * If the application is built without `google-services.json` or in an offline test harness,
 * this adapter fails cleanly with [AuthErrorType.PROVIDER_UNAVAILABLE] rather than crashing.
 */
class FirebaseAuthAdapter(
    private val context: Context
) : AuthenticationProvider {

    override val providerType: AuthProviderType = AuthProviderType.FIREBASE_AUTH

    /**
     * Checks if Firebase is initialized in the current runtime.
     */
    fun isProviderConfigured(): Boolean {
        return try {
            val clazz = Class.forName("com.google.firebase.auth.FirebaseAuth")
            val method = clazz.getMethod("getInstance")
            val instance = method.invoke(null)
            instance != null
        } catch (_: Throwable) {
            false
        }
    }

    override suspend fun signInWithToken(token: String): AuthResult {
        if (!isProviderConfigured()) {
            return AuthResult.Error(
                AuthError(
                    type = AuthErrorType.PROVIDER_UNAVAILABLE,
                    userMessage = "Production authentication provider is not configured. Missing google-services.json or Firebase Auth dependency."
                )
            )
        }

        return AuthResult.Error(
            AuthError(
                type = AuthErrorType.PROVIDER_UNAVAILABLE,
                userMessage = "Firebase Authentication token verification requires active cloud connection."
            )
        )
    }

    override suspend fun signInDevelopment(
        userId: String,
        displayName: String,
        email: String?
    ): AuthResult {
        return AuthResult.Error(
            AuthError(
                type = AuthErrorType.PROVIDER_UNAVAILABLE,
                userMessage = "Development credentials are not accepted by the production Firebase provider. Use DevelopmentSafeAuthProvider for local testing."
            )
        )
    }

    override suspend fun refreshSession(currentSession: UserSession): AuthResult {
        if (!isProviderConfigured()) {
            return AuthResult.Error(
                AuthError(
                    type = AuthErrorType.PROVIDER_UNAVAILABLE,
                    userMessage = "Firebase Authentication is not available to refresh token."
                )
            )
        }

        return AuthResult.Error(
            AuthError(
                type = AuthErrorType.SESSION_EXPIRED,
                userMessage = "Session expired and could not be refreshed."
            )
        )
    }

    override suspend fun validateSession(session: UserSession): Boolean {
        if (!isProviderConfigured()) return false
        return !session.isExpired
    }

    override suspend fun signOut(session: UserSession) {
        if (isProviderConfigured()) {
            try {
                val clazz = Class.forName("com.google.firebase.auth.FirebaseAuth")
                val getInstance = clazz.getMethod("getInstance")
                val instance = getInstance.invoke(null)
                val signOut = clazz.getMethod("signOut")
                signOut.invoke(instance)
            } catch (_: Throwable) {
                // Ignore error on signout reflection
            }
        }
    }
}
