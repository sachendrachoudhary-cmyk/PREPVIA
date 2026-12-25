package com.example.data.remote.security

import com.example.data.entitlement.UserEntitlement
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/** HMAC helpers used only by local unit tests; production code has no HMAC grant path. */
object TestHmacGrantSignature {
    fun signGrant(entitlement: UserEntitlement, key: ByteArray): String =
        PayloadIntegrityManager.computeHmacSha256(EntitlementGrantSignature.canonicalGrantString(entitlement), key)

    fun verifyGrant(entitlement: UserEntitlement, signature: String?, key: ByteArray): Boolean {
        if (signature.isNullOrBlank()) return false
        val expected = signGrant(entitlement, key)
        return MessageDigest.isEqual(expected.toByteArray(StandardCharsets.UTF_8), signature.toByteArray(StandardCharsets.UTF_8))
    }
}