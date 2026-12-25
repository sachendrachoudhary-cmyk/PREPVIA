package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AuthenticationService
import com.example.data.auth.AuthenticationState
import com.example.data.auth.DevelopmentSafeAuthProvider
import com.example.data.auth.EncryptedAuthSessionStorage
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.FeatureKey
import com.example.data.entitlement.InMemoryEntitlementStorage
import com.example.data.entitlement.UserEntitlement
import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricGrantSigner
import com.example.data.remote.security.AsymmetricKeyUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class LocalCouponEntitlementTest {
    @Test
    fun complimentaryGrantUsesExistingAccessGateAndPreservesPaidAccess() = runTest {
        val context: Context = ApplicationProvider.getApplicationContext()
        val auth = AuthenticationService.createForTesting(
            EncryptedAuthSessionStorage(context, "coupon-test-${UUID.randomUUID()}.bin"),
            DevelopmentSafeAuthProvider()
        )
        val key = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        val storage = InMemoryEntitlementStorage()
        val service = EntitlementService(auth, storage, backgroundScope, listOf(key.public))
        auth.signInDevelopment(userId = "coupon_test_learner", displayName = "Test learner")
        service.initialize()
        val session = auth.authState.value as AuthenticationState.Authenticated
        val now = System.currentTimeMillis() - 1000
        val promo = UserEntitlement(
            userId = session.identity.userId,
            accessType = AccessType.PAID,
            planId = null,
            startsAt = now,
            expiresAt = now + 60_000,
            source = EntitlementSource.PROMOTIONAL_GRANT,
            createdAt = now,
            updatedAt = now
        )
        val signature = AsymmetricGrantSigner.signGrant(promo, key.private)
        assertFalse(service.evaluateAccess(FeatureKey.PREMIUM_CONTENT).isGranted)
        assertFalse(service.applyVerifiedPromotionalGrant(promo, "invalid", key.public, session))
        val other = promo.copy(userId = "different_coupon_learner")
        assertFalse(service.applyVerifiedPromotionalGrant(
            other, AsymmetricGrantSigner.signGrant(other, key.private), key.public, session
        ))
        assertTrue(service.applyVerifiedPromotionalGrant(promo, signature, key.public, session))
        assertTrue(service.evaluateAccess(FeatureKey.PREMIUM_CONTENT).isGranted)
        assertEquals(promo.entitlementId, storage.loadEntitlement(promo.userId)?.entitlementId)

        val paid = promo.copy(entitlementId = "paid-test", source = EntitlementSource.GOOGLE_PLAY, updatedAt = now + 1)
        assertTrue(service.applyVerifiedGrant(
            paid, AsymmetricGrantSigner.signGrant(paid, key.private), key.public, AsymmetricAlgorithm.RSA_SHA256
        ))
        val laterPromo = promo.copy(entitlementId = "new-promo", updatedAt = now + 2)
        assertFalse(service.applyVerifiedPromotionalGrant(
            laterPromo, AsymmetricGrantSigner.signGrant(laterPromo, key.private), key.public, session
        ))
        assertEquals(paid.entitlementId, service.currentEntitlement.value.entitlementId)
    }
}
