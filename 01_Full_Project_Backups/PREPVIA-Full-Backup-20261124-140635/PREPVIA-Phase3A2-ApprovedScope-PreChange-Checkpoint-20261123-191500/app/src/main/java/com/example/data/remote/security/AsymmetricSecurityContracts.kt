package com.example.data.remote.security

import android.util.Base64
import com.example.data.entitlement.UserEntitlement
import java.nio.charset.StandardCharsets
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec

/**
 * PHASE 7E: Asymmetric Cryptography Architecture & Elimination of Client-Held Shared Secrets.
 *
 * Core Security Invariants:
 * 1. ZERO CLIENT-HELD SHARED SIGNING SECRET:
 *    The Android client NEVER possesses a symmetric HMAC secret key or server private key in production.
 * 2. PUBLIC-KEY VERIFICATION:
 *    The client ONLY holds the server's public key (e.g. X.509 encoded / JWKS).
 *    Even if the APK is reverse-engineered or decompiled, the public key cannot be used to forge
 *    authoritative entitlement grants (PAID/ADMIN access).
 * 3. SERVER-ONLY SIGNING:
 *    Entitlement grants are signed exclusively on the backend server using an asymmetric Private Key
 *    stored in Google Cloud KMS / Secret Manager.
 * 4. ROTATION SUPPORT:
 *    The architecture natively supports Key IDs (kid) and multiple public keys for seamless key rotation.
 */

/**
 * Supported asymmetric digital signature algorithms.
 */
enum class AsymmetricAlgorithm(val jcaName: String, val keyAlgorithm: String) {
    RSA_SHA256("SHA256withRSA", "RSA"),
    ECDSA_SHA256("SHA256withECDSA", "EC")
}

/**
 * Cryptographic utility functions for asymmetric key operations, conversions, and generation.
 */
object AsymmetricKeyUtils {

    /**
     * Generates an RSA 2048-bit keypair for test harnesses and simulated backend authority.
     */
    fun generateRsaKeyPair(keySize: Int = 2048): KeyPair {
        val kpg = KeyPairGenerator.getInstance("RSA")
        kpg.initialize(keySize)
        return kpg.generateKeyPair()
    }

    /**
     * Generates an ECDSA P-256 (secp256r1) keypair for test harnesses.
     */
    fun generateEcKeyPair(): KeyPair {
        val kpg = KeyPairGenerator.getInstance("EC")
        val ecSpec = ECGenParameterSpec("secp256r1")
        kpg.initialize(ecSpec)
        return kpg.generateKeyPair()
    }

    /**
     * Converts a PublicKey to standard Base64 representation.
     */
    fun publicKeyToBase64(publicKey: PublicKey): String {
        return Base64.encodeToString(publicKey.encoded, Base64.NO_WRAP)
    }

    /**
     * Reconstructs an RSA PublicKey from Base64 encoded X.509 bytes.
     */
    fun base64ToRsaPublicKey(base64: String): PublicKey {
        val cleanBase64 = base64
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val keyBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        val spec = X509EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance("RSA")
        return keyFactory.generatePublic(spec)
    }

    /**
     * Reconstructs an EC PublicKey from Base64 encoded X.509 bytes.
     */
    fun base64ToEcPublicKey(base64: String): PublicKey {
        val cleanBase64 = base64
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val keyBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        val spec = X509EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance("EC")
        return keyFactory.generatePublic(spec)
    }
}

/**
 * Server-side asymmetric grant signer.
 *
 * NOTE: This component runs exclusively on the backend server in production.
 * It requires the server's Private Key to sign entitlement grants.
 * The client APK NEVER contains the Private Key.
 */
object AsymmetricGrantSigner {

    /**
     * Signs an authoritative entitlement grant using the server's Private Key.
     */
    fun signGrant(
        entitlement: UserEntitlement,
        privateKey: PrivateKey,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): String {
        val canonical = EntitlementGrantSignature.canonicalGrantString(entitlement)
        val signer = Signature.getInstance(algorithm.jcaName)
        signer.initSign(privateKey)
        signer.update(canonical.toByteArray(StandardCharsets.UTF_8))
        val signatureBytes = signer.sign()
        return Base64.encodeToString(signatureBytes, Base64.NO_WRAP)
    }
}

/**
 * Client-side asymmetric grant verifier.
 *
 * This is the ONLY component used by the Android client in production.
 * It strictly requires a PublicKey. It CANNOT sign or forge grants.
 */
object AsymmetricGrantVerifier {

    /**
     * Verifies that the entitlement grant was signed by the authoritative server's Private Key.
     *
     * @param entitlement The user entitlement to verify.
     * @param signatureBase64 The Base64 encoded digital signature from the server.
     * @param publicKey The server's public key (safe to embed or fetch dynamically).
     * @param algorithm The signature algorithm (default: SHA256withRSA).
     * @return true if and only if the signature is cryptographically valid.
     */
    fun verifyGrant(
        entitlement: UserEntitlement,
        signatureBase64: String?,
        publicKey: PublicKey,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): Boolean {
        if (signatureBase64.isNullOrBlank()) return false
        return try {
            val signatureBytes = Base64.decode(signatureBase64.trim(), Base64.DEFAULT)
            val canonical = EntitlementGrantSignature.canonicalGrantString(entitlement)
            val verifier = Signature.getInstance(algorithm.jcaName)
            verifier.initVerify(publicKey)
            verifier.update(canonical.toByteArray(StandardCharsets.UTF_8))
            verifier.verify(signatureBytes)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Verifies against a list of active and rotating public keys.
     */
    fun verifyGrantWithKeyList(
        entitlement: UserEntitlement,
        signatureBase64: String?,
        publicKeys: List<PublicKey>,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): Boolean {
        if (publicKeys.isEmpty()) return false
        return publicKeys.any { key ->
            verifyGrant(entitlement, signatureBase64, key, algorithm)
        }
    }
}

/**
 * Abstraction for providing public keys to the client.
 * Decouples public key retrieval (embedded, remote JWKS, or test keys) from the verification logic.
 */
interface EntitlementPublicKeyProvider {
    val currentKeyId: String
    fun getActivePublicKey(): PublicKey
    fun getAllValidPublicKeys(): List<PublicKey>
}

/**
 * Embedded public key provider holding an X.509 public key.
 * Contains ZERO private keys or symmetric secrets.
 */
class EmbeddedPublicKeyProvider(
    private val publicKey: PublicKey,
    override val currentKeyId: String = "k_neet_auth_primary_2026"
) : EntitlementPublicKeyProvider {

    override fun getActivePublicKey(): PublicKey = publicKey
    override fun getAllValidPublicKeys(): List<PublicKey> = listOf(publicKey)
}

/**
 * Public key provider supporting graceful key rotation with retired and candidate keys.
 */
class RotatedPublicKeyProvider(
    private val activeKey: PublicKey,
    private val fallbackKeys: List<PublicKey> = emptyList(),
    override val currentKeyId: String = "k_neet_auth_active"
) : EntitlementPublicKeyProvider {

    override fun getActivePublicKey(): PublicKey = activeKey
    override fun getAllValidPublicKeys(): List<PublicKey> = listOf(activeKey) + fallbackKeys
}
