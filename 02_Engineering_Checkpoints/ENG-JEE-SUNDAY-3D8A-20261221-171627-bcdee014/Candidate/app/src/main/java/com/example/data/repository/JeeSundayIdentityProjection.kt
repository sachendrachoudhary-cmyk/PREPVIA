package com.example.data.repository

import com.example.data.auth.AccountStatus
import com.example.data.auth.AuthProviderType
import com.example.data.auth.AuthenticationState
import com.example.data.model.LearnerProfileEntity

/**
 * Read-only local identity/profile projection. No token leaves this adapter.
 * It is NOT a backend authentication or account/profile ownership check.
 * A fresh signed authority response is still required and must verify the provider token
 * and bind the exact user, session, learner profile, scope and paper set.
 */
internal object JeeSundayIdentityProjection {
    fun from(state: AuthenticationState, profile: LearnerProfileEntity?): JeeSundayAdmission.Principal {
        val target = profile?.targetExam
        val id = profile?.id
        fun denied(kind: JeeSundayAdmission.Auth) =
            JeeSundayAdmission.Principal(null, null, id, target, kind)
        return when (state) {
            AuthenticationState.SignedOut -> denied(JeeSundayAdmission.Auth.GUEST)
            is AuthenticationState.AuthenticatedOffline -> denied(JeeSundayAdmission.Auth.OFFLINE)
            is AuthenticationState.Authenticated -> {
                val identity = state.identity
                val session = state.session
                when {
                    identity.provider == AuthProviderType.GUEST_DEV ->
                        denied(JeeSundayAdmission.Auth.DEVELOPMENT)
                    identity.accountStatus != AccountStatus.ACTIVE || profile == null ||
                        identity.userId.isBlank() || identity.userId != session.userId ||
                        session.sessionId.isBlank() || session.accessToken.isBlank() ||
                        session.isOfflineRestored || session.tokenExpiresAt <= session.issuedAt ->
                        denied(JeeSundayAdmission.Auth.UNAVAILABLE)
                    else -> JeeSundayAdmission.Principal(
                        identity.userId, session.sessionId, profile.id, profile.targetExam,
                        JeeSundayAdmission.Auth.ONLINE_ACTIVE
                    )
                }
            }
            else -> denied(JeeSundayAdmission.Auth.UNAVAILABLE)
        }
    }
}
