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

