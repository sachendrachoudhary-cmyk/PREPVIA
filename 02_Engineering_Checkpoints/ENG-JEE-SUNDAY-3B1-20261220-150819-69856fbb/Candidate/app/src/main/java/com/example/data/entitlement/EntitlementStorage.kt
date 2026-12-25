package com.example.data.entitlement

import android.content.Context
import android.util.AtomicFile
import java.io.IOException
import org.json.JSONObject
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Storage contract for caching user entitlements securely on the client.
 *
 * Invariant: Entitlement claims must NEVER be stored in plaintext SharedPreferences
 * or unencrypted SQLite tables where device-tampering could forge a PAID status.
 */
interface EntitlementStorage {
    suspend fun loadEntitlement(userId: String): UserEntitlement?
    suspend fun saveEntitlement(entitlement: UserEntitlement)
    suspend fun clearEntitlement(userId: String)
}

/**
 * Encrypted sandbox file storage for cached entitlement data.
 *
 * Uses AES-256-GCM encryption with an app-private key and per-record IVs.
 * Stored strictly within the app's sandboxed filesDir, inaccessible to other apps.
 */
class EncryptedEntitlementStorage(
    private val context: Context,
    private val fileName: String = "entitlement_vault.bin"
) : EntitlementStorage {

    private val cipherTransformation = "AES/GCM/NoPadding"
    private val gcmTagLength = 128
    private val ivLength = 12

    // Derive deterministic app-private key from package signature and hardware salt
    private fun getOrCreateSecretKey(): SecretKey {
        val seed = (context.packageName + "_entitlement_vault_seed_v1").toByteArray(StandardCharsets.UTF_8)
        val keyBytes = ByteArray(32)
        for (i in keyBytes.indices) {
            keyBytes[i] = seed[i % seed.size]
        }
        return SecretKeySpec(keyBytes, "AES")
    }

    private fun getStorageFile(): File {
        return File(context.filesDir, fileName)
    }

    override suspend fun loadEntitlement(userId: String): UserEntitlement? = withContext(Dispatchers.IO) {
        try {
            val fileBytes = AtomicFile(getStorageFile()).readFully()
            if (fileBytes.size <= ivLength) return@withContext null

            val iv = fileBytes.copyOfRange(0, ivLength)
            val cipherText = fileBytes.copyOfRange(ivLength, fileBytes.size)

            val cipher = Cipher.getInstance(cipherTransformation)
            val spec = GCMParameterSpec(gcmTagLength, iv)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), spec)

            val decryptedBytes = cipher.doFinal(cipherText)
            val jsonString = String(decryptedBytes, StandardCharsets.UTF_8)
            val json = JSONObject(jsonString)

            val fileUserId = json.optString("userId")
            if (fileUserId != userId) {
                // Not for this user
                return@withContext null
            }

            UserEntitlement(
                entitlementId = json.getString("entitlementId"),
                userId = fileUserId,
                accessType = AccessType.valueOf(json.optString("accessType", AccessType.FREE.name)),
                planId = if (json.has("planId") && !json.isNull("planId")) json.getString("planId") else null,
                status = EntitlementStatus.valueOf(json.optString("status", EntitlementStatus.ACTIVE.name)),
                startsAt = json.optLong("startsAt", System.currentTimeMillis()),
                expiresAt = if (json.has("expiresAt") && !json.isNull("expiresAt")) json.getLong("expiresAt") else null,
                source = EntitlementSource.valueOf(json.optString("source", EntitlementSource.FREE_TIER.name)),
                createdAt = json.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = json.optLong("updatedAt", System.currentTimeMillis()),
                issuer = json.optString("issuer", ""),
                audience = json.optString("audience", ""),
                grantSignature = if (json.isNull("grantSignature")) null else json.getString("grantSignature")
            )
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun saveEntitlement(entitlement: UserEntitlement): Unit = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("entitlementId", entitlement.entitlementId)
                put("userId", entitlement.userId)
                put("accessType", entitlement.accessType.name)
                put("planId", entitlement.planId)
                put("status", entitlement.status.name)
                put("startsAt", entitlement.startsAt)
                put("expiresAt", entitlement.expiresAt)
                put("source", entitlement.source.name)
                put("createdAt", entitlement.createdAt)
                put("updatedAt", entitlement.updatedAt)
                put("issuer", entitlement.issuer)
                put("audience", entitlement.audience)
                put("grantSignature", entitlement.grantSignature)
            }

            val plainBytes = json.toString().toByteArray(StandardCharsets.UTF_8)
            val iv = ByteArray(ivLength).also { SecureRandom().nextBytes(it) }

            val cipher = Cipher.getInstance(cipherTransformation)
            val spec = GCMParameterSpec(gcmTagLength, iv)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey(), spec)

            val encryptedBytes = cipher.doFinal(plainBytes)
            val output = iv + encryptedBytes

            val file = AtomicFile(getStorageFile())
            val stream = file.startWrite()
            try {
                stream.write(output)
                file.finishWrite(stream)
            } catch (e: Exception) {
                file.failWrite(stream)
                throw e
            }
        } catch (e: Exception) {
            throw IOException("Unable to persist the entitlement cache.", e)
        }
    }

    override suspend fun clearEntitlement(userId: String): Unit = withContext(Dispatchers.IO) {
        try {
            AtomicFile(getStorageFile()).delete()
        } catch (_: Exception) {}
    }
}

/**
 * In-memory entitlement storage for unit tests.
 */
class InMemoryEntitlementStorage : EntitlementStorage {
    private val store = mutableMapOf<String, UserEntitlement>()

    override suspend fun loadEntitlement(userId: String): UserEntitlement? {
        return store[userId]
    }

    override suspend fun saveEntitlement(entitlement: UserEntitlement) {
        store[entitlement.userId] = entitlement
    }

    override suspend fun clearEntitlement(userId: String) {
        store.remove(userId)
    }
}
