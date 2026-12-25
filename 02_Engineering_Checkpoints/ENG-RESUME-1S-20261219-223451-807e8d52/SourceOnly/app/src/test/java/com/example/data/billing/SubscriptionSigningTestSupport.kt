package com.example.data.billing

import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricGrantSigner
import java.security.PrivateKey

/** Server signing fixture for unit tests only. */
fun SubscriptionLifecycleManager.createAuthoritativeSignedGrant(
    state: SubscriptionAccountState,
    serverPrivateKey: PrivateKey,
    algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
): Pair<com.example.data.entitlement.UserEntitlement, String> {
    val entitlement = state.toUserEntitlement()
    return entitlement to AsymmetricGrantSigner.signGrant(entitlement, serverPrivateKey, algorithm)
}
