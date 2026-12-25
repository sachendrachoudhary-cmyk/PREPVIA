package com.example.data.auth

import android.content.Context
import com.example.data.remote.security.FirebaseEntitlementIdentity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * PHASE 7A: Central Authentication & Identity Service.
 *
 * Coordinates authentication state, session storage, token refresh, and guest mode.
 *
 * Invariants:
 * 1. Strictly separate identity from entitlement (zero billing/subscription fields).
 * 2. Tokens are stored only in secure session storage, never logged or stored in Room.
 * 3. Logout clears session tokens but NEVER destroys learner database records.
 * 4. In Guest mode (SignedOut), all local learning features remain functional.
 * 5. Returns bearer tokens for secure AI Gateway proxying without leaking server keys.
 */
class AuthenticationService(
    private val sessionStorage: AuthSessionStorage,
    private val provider: AuthenticationProvider,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
) {
    private val mutex = Mutex()

    private val _authState = MutableStateFlow<AuthenticationState>(AuthenticationState.SignedOut)
    val authState: StateFlow<AuthenticationState> = _authState.asStateFlow()

    val currentIdentity: UserIdentity?
        get() = when (val s = _authState.value) {
            is AuthenticationState.Authenticated -> s.identity
            is AuthenticationState.AuthenticatedOffline -> s.identity
            else -> null
        }

    val currentSession: UserSession?
        get() = when (val s = _authState.value) {
            is AuthenticationState.Authenticated -> s.session
            is AuthenticationState.AuthenticatedOffline -> s.session
            else -> null
        }

    val isGuest: Boolean
        get() = _authState.value is AuthenticationState.SignedOut

    /**
     * Initializes session on application startup or cold restart.
     */
    suspend fun initialize(): Unit = mutex.withLock {
        _authState.value = AuthenticationState.Authenticating
        val loaded = sessionStorage.loadSession()
        if (loaded == null) {
            _authState.value = AuthenticationState.SignedOut
            return
        }

        val (identity, session) = loaded
        if (session.isExpired) {
            // Attempt automatic token refresh
            when (val refreshResult = provider.refreshSession(session)) {
                is AuthResult.Success -> {
                    val restoredIdentity = refreshResult.identity.copy(phone = identity.phone)
                    sessionStorage.saveSession(restoredIdentity, refreshResult.session)
                    _authState.value = AuthenticationState.Authenticated(restoredIdentity, refreshResult.session)
                }
                is AuthResult.Error -> {
                    if (refreshResult.error.type == AuthErrorType.NETWORK_UNAVAILABLE) {
                        // Keep as offline authenticated session during transient disconnection
                        _authState.value = AuthenticationState.AuthenticatedOffline(
                            identity = identity,
                            session = session
                        )
                    } else {
                        // Revoked or invalid -> sign out
                        sessionStorage.clearSession()
                        _authState.value = AuthenticationState.SignedOut
                    }
                }
            }
        } else {
            // Session is unexpired. Validate or mark authenticated.
            val isValid = provider.validateSession(session)
            if (isValid) {
                _authState.value = AuthenticationState.Authenticated(identity, session)
            } else {
                // If validation failed due to network or offline mode, fall back to offline
                _authState.value = AuthenticationState.AuthenticatedOffline(identity, session)
            }
        }
    }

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

    suspend fun signInWithGoogle(idToken: String): AuthResult = authenticateFirebase {
        it.signInWithGoogle(idToken)
    }

    suspend fun linkGoogleAccount(idToken: String, expectedUid: String): Boolean = mutex.withLock {
        val signedIn = _authState.value as? AuthenticationState.Authenticated ?: return@withLock false
        if (signedIn.identity.userId != expectedUid) return@withLock false
        (provider as? FirebaseAuthAdapter)?.linkGoogleAccount(idToken, expectedUid) ?: false
    }

    suspend fun rememberOnboardingMobile(expectedUid: String, mobile: String): Boolean = mutex.withLock {
        val online = _authState.value as? AuthenticationState.Authenticated ?: return@withLock false
        if (online.identity.userId != expectedUid) return@withLock false
        sessionStorage.saveSession(online.identity.copy(phone = "+91" + mobile), online.session)
        true
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val firebaseProvider = provider as? FirebaseAuthAdapter
            ?: return Result.failure(
                IllegalStateException("Firebase authentication is not active in this build.")
            )
        return firebaseProvider.sendPasswordResetEmail(email)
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
            } catch (e: CancellationException) {
                _authState.value = AuthenticationState.SignedOut
                throw e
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
    /**
     * Sign in using safe development identity (local testing & development).
     */
    suspend fun signInDevelopment(
        userId: String = "",
        displayName: String = "NEET Aspirant",
        email: String? = null
    ): AuthResult = mutex.withLock {
        _authState.value = AuthenticationState.Authenticating
        val result = provider.signInDevelopment(userId, displayName, email)
        when (result) {
            is AuthResult.Success -> {
                sessionStorage.saveSession(result.identity, result.session)
                _authState.value = AuthenticationState.Authenticated(
                    identity = result.identity,
                    session = result.session
                )
            }
            is AuthResult.Error -> {
                _authState.value = AuthenticationState.AuthErrorState(result.error)
            }
        }
        return result
    }

    /**
     * Sign in using external identity provider token.
     */
    suspend fun signInWithToken(token: String): AuthResult = mutex.withLock {
        _authState.value = AuthenticationState.Authenticating
        val result = provider.signInWithToken(token)
        when (result) {
            is AuthResult.Success -> {
                sessionStorage.saveSession(result.identity, result.session)
                _authState.value = AuthenticationState.Authenticated(
                    identity = result.identity,
                    session = result.session
                )
            }
            is AuthResult.Error -> {
                _authState.value = AuthenticationState.AuthErrorState(result.error)
            }
        }
        return result
    }

    /**
     * Signs out the user, clearing local session credentials from secure storage.
     * CRITICAL: Existing Room database learning data is NOT touched or deleted.
     */
    suspend fun signOut(): Unit = mutex.withLock {
        currentSession?.let { session ->
            try {
                provider.signOut(session)
            } catch (_: Exception) {}
        }
        sessionStorage.clearSession()
        _authState.value = AuthenticationState.SignedOut
    }

    /**
     * Clears error state and returns to SignedOut.
     */
    fun clearError() {
        if (_authState.value is AuthenticationState.AuthErrorState) {
            _authState.value = AuthenticationState.SignedOut
        }
    }

    /**
     * Retrieves the active Bearer token for outbound AI Gateway requests.
     * Returns null if unauthenticated or expired.
     */
    fun getCurrentBearerToken(): String? {
        val session = currentSession ?: return null
        return if (!session.isExpired) session.accessToken else null
    }

    internal fun getFirebaseEntitlementIdentity(): FirebaseEntitlementIdentity? {
        val state = _authState.value as? AuthenticationState.Authenticated ?: return null
        val session = state.session
        if (provider !is FirebaseAuthAdapter || state.identity.provider != AuthProviderType.FIREBASE_AUTH ||
            state.identity.accountStatus != AccountStatus.ACTIVE || session.userId != state.identity.userId ||
            session.isExpired || session.isOfflineRestored || session.accessToken.isBlank()
        ) return null
        return FirebaseEntitlementIdentity(session.userId, session.accessToken)
    }

    companion object {
        @Volatile
        private var instance: AuthenticationService? = null

        fun getInstance(context: Context): AuthenticationService {
            return instance ?: synchronized(this) {
                instance ?: run {
                    val storage = EncryptedAuthSessionStorage(context.applicationContext)
                    val provider = FirebaseAuthAdapter(context.applicationContext)
                    AuthenticationService(storage, provider).also { instance = it }
                }
            }
        }

        fun createForTesting(
            storage: AuthSessionStorage,
            provider: AuthenticationProvider
        ): AuthenticationService {
            return AuthenticationService(storage, provider)
        }
    }
}

