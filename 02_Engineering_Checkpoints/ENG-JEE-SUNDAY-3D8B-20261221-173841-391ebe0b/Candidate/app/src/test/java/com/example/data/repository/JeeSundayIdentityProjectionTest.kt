package com.example.data.repository

import com.example.data.auth.*
import com.example.data.model.LearnerProfileEntity
import org.junit.Assert.*
import org.junit.Test

class JeeSundayIdentityProjectionTest {
    private val identity = UserIdentity("synthetic_uid", AuthProviderType.FIREBASE_AUTH)
    private val session = UserSession("synthetic_session", "synthetic_uid", "synthetic_fixture_token", 20_000L, issuedAt=10_000L)
    private val profile = LearnerProfileEntity(id="synthetic_profile", targetExam="JEE_MAIN")
    private fun project(s: AuthenticationState, p: LearnerProfileEntity?=profile)=JeeSundayIdentityProjection.from(s,p)
    @Test fun onlineProjectionHasNoToken() {
        val p=project(AuthenticationState.Authenticated(identity,session))
        assertEquals(JeeSundayAdmission.Auth.ONLINE_ACTIVE,p.auth)
        assertEquals("synthetic_uid",p.uid)
        assertEquals("synthetic_session",p.sessionId)
        assertEquals("synthetic_profile",p.profileId)
        assertEquals("JEE_MAIN",p.targetExam)
        assertFalse(p.javaClass.fields.any { it.name.contains("token",ignoreCase=true) })
    }
    @Test fun guestAndOfflineStayDenied() {
        assertEquals(JeeSundayAdmission.Auth.GUEST,project(AuthenticationState.SignedOut).auth)
        assertEquals(JeeSundayAdmission.Auth.OFFLINE,project(AuthenticationState.AuthenticatedOffline(identity,session)).auth)
    }
    @Test fun devIdentityDenied() {
        assertEquals(JeeSundayAdmission.Auth.DEVELOPMENT,project(AuthenticationState.Authenticated(identity.copy(provider=AuthProviderType.GUEST_DEV),session)).auth)
    }
    @Test fun suspendedAndMismatchedIdentityDenied() {
        assertEquals(JeeSundayAdmission.Auth.UNAVAILABLE,project(AuthenticationState.Authenticated(identity.copy(accountStatus=AccountStatus.SUSPENDED),session)).auth)
        assertEquals(JeeSundayAdmission.Auth.UNAVAILABLE,project(AuthenticationState.Authenticated(identity,session.copy(userId="other"))).auth)
    }
    @Test fun missingProfileOrInvalidSessionDenied() {
        assertEquals(JeeSundayAdmission.Auth.UNAVAILABLE,project(AuthenticationState.Authenticated(identity,session),null).auth)
        assertEquals(JeeSundayAdmission.Auth.UNAVAILABLE,project(AuthenticationState.Authenticated(identity,session.copy(accessToken=""))).auth)
        assertEquals(JeeSundayAdmission.Auth.UNAVAILABLE,project(AuthenticationState.Authenticated(identity,session.copy(isOfflineRestored=true))).auth)
        assertEquals(JeeSundayAdmission.Auth.UNAVAILABLE,project(AuthenticationState.Authenticated(identity,session.copy(tokenExpiresAt=session.issuedAt))).auth)
    }
    @Test fun exactProfileScopeNotCoerced() {
        val state=AuthenticationState.Authenticated(identity,session)
        assertEquals(JeeSundayAdmission.Route.NEET_LEGACY,JeeSundayAdmission.route(project(state,profile.copy(targetExam="NEET")).targetExam))
        assertEquals(JeeSundayAdmission.Route.BLOCK_UNKNOWN,JeeSundayAdmission.route(project(state,profile.copy(targetExam="JEE")).targetExam))
        assertEquals(JeeSundayAdmission.Route.JEE_ADVANCED,JeeSundayAdmission.route(project(state,profile.copy(targetExam="JEE_ADVANCED")).targetExam))
    }
}
