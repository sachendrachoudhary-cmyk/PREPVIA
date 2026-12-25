$ErrorActionPreference = 'Stop'

$project = 'D:\AI Learning\AI_PROJECTS\AI_Teaching_Engine (PREPVIA)\Final APP (As on 04.10.2026)\PREPVIA-Phase2-Recovery-Backup-20261017-103837'
$source = Join-Path $project 'app\src\main\java'
$authDir = Join-Path $source 'com\example\data\auth'
$serviceFile = Join-Path $authDir 'AuthenticationService.kt'
$adapterFile = Join-Path $authDir 'FirebaseAuthAdapter.kt'

if (-not (Test-Path -LiteralPath $serviceFile)) { throw "AuthenticationService.kt not found: $serviceFile" }
if (-not (Test-Path -LiteralPath $adapterFile)) { throw "FirebaseAuthAdapter.kt not found: $adapterFile" }

$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$backupDir = Join-Path $project "PREPVIA-before-firebase-backend-$stamp"
New-Item -ItemType Directory -Path $backupDir | Out-Null
Copy-Item -LiteralPath $serviceFile -Destination (Join-Path $backupDir 'AuthenticationService.kt')
Copy-Item -LiteralPath $adapterFile -Destination (Join-Path $backupDir 'FirebaseAuthAdapter.kt')

$adapter = @'
package com.example.data.auth

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import com.google.android.gms.tasks.Task
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.util.UUID

/**
 * Firebase email/password authentication adapter.
 * Firebase ID tokens are short-lived and are refreshed through FirebaseAuth.
 */
class FirebaseAuthAdapter(
    private val context: Context
) : AuthenticationProvider {

    private val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    override val providerType: AuthProviderType = AuthProviderType.FIREBASE_AUTH

    fun isProviderConfigured(): Boolean = try {
        auth.app != null
    } catch (_: Exception) {
        false
    }

    suspend fun registerWithEmailPassword(
        email: String,
        password: String,
        displayName: String
    ): AuthResult {
        return try {
        val result = awaitTask(auth.createUserWithEmailAndPassword(email.trim(), password))
        val user = result.user ?: return providerError(
            AuthErrorType.MALFORMED_PROVIDER_RESPONSE,
            "Firebase did not return a student account."
        )
        val cleanName = displayName.trim()
        if (cleanName.isNotEmpty()) {
            awaitTask(user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
            ))
        }
        buildSuccess(user.uid, user.email, user.displayName ?: cleanName)
        } catch (e: Exception) {
            mapError(e, registration = true)
        }
    }

    suspend fun signInWithEmailPassword(email: String, password: String): AuthResult {
        return try {
        val result = awaitTask(auth.signInWithEmailAndPassword(email.trim(), password))
        val user = result.user ?: return providerError(
            AuthErrorType.MALFORMED_PROVIDER_RESPONSE,
            "Firebase did not return a student account."
        )
        buildSuccess(user.uid, user.email, user.displayName)
        } catch (e: Exception) {
            mapError(e, registration = false)
        }
    }

    private suspend fun buildSuccess(uid: String, email: String?, displayName: String?): AuthResult {
        val user = auth.currentUser
            ?: return providerError(AuthErrorType.MALFORMED_PROVIDER_RESPONSE, "The Firebase account is unavailable.")
        val tokenResult = awaitTask(user.getIdToken(true))
        val token = tokenResult.token
            ?: return providerError(AuthErrorType.MALFORMED_PROVIDER_RESPONSE, "Firebase did not return a sign-in token.")
        val now = System.currentTimeMillis()
        val identity = UserIdentity(
            userId = uid,
            provider = AuthProviderType.FIREBASE_AUTH,
            email = email,
            displayName = displayName,
            lastAuthenticatedAt = now
        )
        val session = UserSession(
            sessionId = UUID.randomUUID().toString(),
            userId = uid,
            accessToken = token,
            tokenExpiresAt = now + 55L * 60L * 1000L,
            refreshToken = null,
            issuedAt = now
        )
        return AuthResult.Success(identity, session)
    }

    override suspend fun signInWithToken(token: String): AuthResult =
        providerError(AuthErrorType.PROVIDER_UNAVAILABLE, "Use your PREPVIA email and password to sign in.")

    override suspend fun signInDevelopment(
        userId: String,
        displayName: String,
        email: String?
    ): AuthResult = providerError(
        AuthErrorType.PROVIDER_UNAVAILABLE,
        "Development sign-in is disabled. Register or sign in with a Firebase account."
    )

    override suspend fun refreshSession(currentSession: UserSession): AuthResult {
        return try {
        val user = auth.currentUser
            ?: return providerError(AuthErrorType.SESSION_EXPIRED, "Please sign in again.")
        if (user.uid != currentSession.userId) {
            return providerError(AuthErrorType.SESSION_REVOKED, "The active account has changed. Please sign in again.")
        }
        buildSuccess(user.uid, user.email, user.displayName)
        } catch (e: Exception) {
            mapError(e, registration = false)
        }
    }

    override suspend fun validateSession(session: UserSession): Boolean {
        val user = try { auth.currentUser } catch (_: Exception) { null }
        return user != null && user.uid == session.userId && !session.isExpired
    }

    override suspend fun signOut(session: UserSession) {
        try { auth.signOut() } catch (_: Exception) { /* local service clears its saved session */ }
    }

    private fun providerError(type: AuthErrorType, message: String) =
        AuthResult.Error(AuthError(type = type, userMessage = message))

    private fun mapError(error: Exception, registration: Boolean): AuthResult {
        val root = generateSequence(error as Throwable?) { it.cause }.last()
        val type = when {
            error is FirebaseAuthUserCollisionException ->
                AuthErrorType.ACCOUNT_UNAVAILABLE
            error is FirebaseAuthInvalidCredentialsException ||
                error is FirebaseAuthInvalidUserException ->
                AuthErrorType.INVALID_CREDENTIALS
            error.message?.contains("network", ignoreCase = true) == true ->
                AuthErrorType.NETWORK_UNAVAILABLE
            error.message?.contains("too many", ignoreCase = true) == true ->
                AuthErrorType.RATE_LIMITED
            else -> AuthErrorType.UNKNOWN
        }
        val message = when (type) {
            AuthErrorType.ACCOUNT_UNAVAILABLE -> "An account already exists with this email. Please sign in instead."
            AuthErrorType.INVALID_CREDENTIALS -> if (registration)
                "The email or password is invalid. Use a valid email and a password of at least 6 characters."
                else "Email or password is incorrect."
            AuthErrorType.NETWORK_UNAVAILABLE -> "Network unavailable. Check your internet connection and try again."
            AuthErrorType.RATE_LIMITED -> "Too many attempts. Please wait and try again later."
            else -> "Authentication could not be completed. Please check your details and try again."
        }
        return AuthResult.Error(AuthError(type = type, userMessage = message, cause = root))
    }

    private suspend fun <T> awaitTask(task: Task<T>): T =
        suspendCancellableCoroutine { continuation ->
            task.addOnCompleteListener { completed ->
                if (!continuation.isActive) return@addOnCompleteListener
                if (completed.isSuccessful) {
                    @Suppress("UNCHECKED_CAST")
                    continuation.resume(completed.result as T)
                } else {
                    continuation.resumeWithException(
                        completed.exception ?: IllegalStateException("Firebase task failed.")
                    )
                }
            }
        }
}
'@

$service = Get-Content -LiteralPath $serviceFile -Raw
if ($service -notmatch 'fun registerWithEmailPassword') {
    $insert = @'
    suspend fun registerWithEmailPassword(
        email: String,
        password: String,
        displayName: String
    ): AuthResult = authenticateFirebase {
        it.registerWithEmailPassword(email, password, displayName)
    }

    suspend fun signInWithEmailPassword(
        email: String,
        password: String
    ): AuthResult = authenticateFirebase {
        it.signInWithEmailPassword(email, password)
    }

    private suspend fun authenticateFirebase(
        operation: suspend (FirebaseAuthAdapter) -> AuthResult
    ): AuthResult = mutex.withLock {
        _authState.value = AuthenticationState.Authenticating
        val firebaseProvider = provider as? FirebaseAuthAdapter
        val result = if (firebaseProvider == null) {
            AuthResult.Error(AuthError(
                type = AuthErrorType.PROVIDER_UNAVAILABLE,
                userMessage = "Firebase authentication is not active in this app build."
            ))
        } else {
            try {
                operation(firebaseProvider)
            } catch (e: Exception) {
                AuthResult.Error(AuthError(
                    type = AuthErrorType.UNKNOWN,
                    userMessage = "Authentication could not be completed. Please try again.",
                    cause = e
                ))
            }
        }
        when (result) {
            is AuthResult.Success -> {
                sessionStorage.saveSession(result.identity, result.session)
                _authState.value = AuthenticationState.Authenticated(result.identity, result.session)
            }
            is AuthResult.Error -> _authState.value = AuthenticationState.AuthErrorState(result.error)
        }
        result
    }

'@
    $marker = '    /**' + "`r`n" + '     * Sign in using safe development identity'
    if (-not $service.Contains($marker)) {
        $marker = '    /**' + "`n" + '     * Sign in using safe development identity'
    }
    if (-not $service.Contains($marker)) {
        throw "Could not safely locate insertion point in AuthenticationService.kt. No source files have been changed."
    }
    $service = $service.Replace($marker, $insert + $marker)
}
$service = $service.Replace('val provider = DevelopmentSafeAuthProvider()', 'val provider = FirebaseAuthAdapter(context.applicationContext)')

# Write only after backup exists and insertion point has been validated.
Set-Content -LiteralPath $adapterFile -Value $adapter -Encoding UTF8
Set-Content -LiteralPath $serviceFile -Value $service -Encoding UTF8

Write-Host "`nBackend source updated." -ForegroundColor Green
Write-Host "Backup directory: $backupDir" -ForegroundColor Green
Write-Host "Changed files:" -ForegroundColor Cyan
Get-Item -LiteralPath $adapterFile, $serviceFile | Select-Object Name, Length, LastWriteTime
Write-Host "`nNext: compile only. Do not install the APK yet." -ForegroundColor Yellow
