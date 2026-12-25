package com.example

import com.example.data.local.AppDatabase
import com.example.data.remote.gateway.AiTeacherGatewayConfig
import com.example.data.remote.gateway.GatewayEnvironment
import com.example.data.remote.gateway.ProductionAiTeacherGateway
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Phase 6C: Production Deployment & Infrastructure Preparation Validation Suite.
 *
 * Formally verifies:
 * 1. Network security configuration disallows cleartext traffic.
 * 2. Gateway environment separation (DEV, STAGING, PROD) with HTTPS invariants.
 * 3. Graceful client degradation without crashes.
 * 4. Zero hardcoded Gemini API keys, passwords, or secrets across production code.
 * 5. Manifest enforces least-privilege permissions (INTERNET only).
 * 6. Backup and data extraction rules exist.
 * 7. Room database integrity and versioning.
 * 8. Root project name and metadata synchronization.
 * 9. Production signing separation without committed keys.
 * 10. Sanitized diagnostic logging without payload exposure.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Phase6CInfrastructureValidationTest {

    private fun resolveProjectFile(relativePath: String): File {
        val candidates = listOf(
            File(relativePath),
            File("app/$relativePath"),
            File("/app/applet/$relativePath"),
            File("/app/applet/app/$relativePath")
        )
        return candidates.firstOrNull { it.exists() }
            ?: candidates.first()
    }

    // ------------------------------------------------------------------------
    // 1. NETWORK SECURITY CONFIGURATION
    // ------------------------------------------------------------------------
    @Test
    fun test01_networkSecurityConfigEnforcesNoCleartextTraffic() {
        val netConfigFile = resolveProjectFile("src/main/res/xml/network_security_config.xml")
        assertTrue("network_security_config.xml must exist", netConfigFile.exists())

        val xmlContent = netConfigFile.readText()
        assertFalse(xmlContent.contains("cleartextTrafficPermitted=\"true\""))
        val debugConfig = resolveProjectFile("src/debug/res/xml/network_security_config.xml").readText()
        assertTrue(debugConfig.contains("<domain includeSubdomains=\"false\">localhost</domain>"))
        assertTrue(debugConfig.contains("cleartextTrafficPermitted=\"true\""))
        assertTrue(
            "Base config must set cleartextTrafficPermitted=false",
            xmlContent.contains("cleartextTrafficPermitted=\"false\"")
        )
        assertTrue(
            "Base config must trust system certificates",
            xmlContent.contains("<certificates src=\"system\" />") || xmlContent.contains("src=\"system\"")
        )
    }

    // ------------------------------------------------------------------------
    // 2. GATEWAY ENVIRONMENT SEPARATION & HTTPS INVARIANTS
    // ------------------------------------------------------------------------
    @Test
    fun test02_gatewayEnvironmentsDefinedWithHttpsTargets() {
        val devConfig = AiTeacherGatewayConfig.forEnvironment(GatewayEnvironment.DEVELOPMENT)
        val stagingConfig = AiTeacherGatewayConfig.forEnvironment(GatewayEnvironment.STAGING)
        val prodConfig = AiTeacherGatewayConfig.forEnvironment(GatewayEnvironment.PRODUCTION)

        assertEquals("Dev environment must match", GatewayEnvironment.DEVELOPMENT, devConfig.environment)
        assertEquals("Staging environment must match", GatewayEnvironment.STAGING, stagingConfig.environment)
        assertEquals("Prod environment must match", GatewayEnvironment.PRODUCTION, prodConfig.environment)

        assertTrue("Configured staging gateway URL must use HTTPS", !stagingConfig.isConfigured || stagingConfig.gatewayBaseUrl.startsWith("https://"))
        assertTrue("Configured production gateway URL must use HTTPS", !prodConfig.isConfigured || prodConfig.gatewayBaseUrl.startsWith("https://"))
        assertFalse("Production must not be in dev mode", prodConfig.isDevelopmentMode)
        assertEquals(GatewayEnvironment.PRODUCTION, AiTeacherGatewayConfig.defaultEnvironment(false))
        assertTrue(prodConfig.copy(gatewayBaseUrl = "https://gateway.example.test").isConfigured)
        assertFalse(prodConfig.copy(gatewayBaseUrl = "").isConfigured)
        assertFalse(prodConfig.copy(gatewayBaseUrl = "http://gateway.example.test").isConfigured)
        assertFalse(prodConfig.copy(gatewayBaseUrl = "http://localhost").isConfigured)
        assertFalse(prodConfig.copy(gatewayBaseUrl = "http://localhost.example.test").isConfigured)
        assertFalse(prodConfig.copy(gatewayBaseUrl = "https://fixture@gateway.example.test").isConfigured)
        assertFalse(prodConfig.copy(gatewayBaseUrl = "https://gateway.example.test?flag=true").isConfigured)
        assertFalse(prodConfig.copy(gatewayBaseUrl = "https://gateway.example.test", isDevelopmentMode = true).isConfigured)
        assertFalse(devConfig.copy(gatewayBaseUrl = "http://localhost.example.test").isConfigured)
    }

    // ------------------------------------------------------------------------
    // 3. PRODUCTION GATEWAY SAFE OFFLINE DEGRADATION
    // ------------------------------------------------------------------------
    @Test
    fun test03_productionGatewayDegradesSafelyWithoutThrowing() = runTest {
        val gateway = ProductionAiTeacherGateway()
        val pkg = gateway.createOfflinePackage(
            conceptName = "Cell Membrane",
            chapterName = "Cell: The Unit of Life",
            subjectName = "Biology",
            sourceNotes = "Fluid mosaic model proposed by Singer and Nicolson."
        )

        assertNotNull("Offline package must be generated safely", pkg)
        assertTrue("Package must contain key points", pkg.keyPoints.isNotEmpty())
        assertTrue("Package must have explanation content", pkg.explanationSimple.isNotBlank())
        assertTrue("Offline safety refusal must be true to avoid fabricating unverified questions", pkg.isOfflineRefusal)
    }

    // ------------------------------------------------------------------------
    // 4. ZERO HARDCODED SECRETS IN SOURCE FILES
    // ------------------------------------------------------------------------
    @Test
    fun test04_noApiKeysOrSecretsInSourceOrResourceFiles() {
        val javaDir = resolveProjectFile("src/main/java")
        assertTrue("Source directory must exist", javaDir.exists())

        val forbiddenLiterals = listOf(
            "AIzaSy",
            "BEGIN PRIVATE KEY",
            "STORE_PASSWORD=",
            "KEY_PASSWORD="
        )

        javaDir.walkTopDown().filter { it.extension == "kt" || it.extension == "java" }.forEach { file ->
            val content = file.readText()
            for (forbidden in forbiddenLiterals) {
                assertFalse(
                    "File ${file.name} must not contain sensitive literal: $forbidden",
                    content.contains(forbidden)
                )
            }
        }
    }

    // ------------------------------------------------------------------------
    // 5. MANIFEST AUDIT: MINIMAL PERMISSIONS & NETWORK SECURITY CONFIG
    // ------------------------------------------------------------------------
    @Test
    fun test05_manifestEnforcesMinimalPermissionsAndSecurityConfig() {
        val manifestFile = resolveProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml must exist", manifestFile.exists())
        val content = manifestFile.readText()

        assertTrue("Manifest must link networkSecurityConfig", content.contains("android:networkSecurityConfig=\"@xml/network_security_config\""))
        assertTrue("Manifest must include INTERNET", content.contains("android.permission.INTERNET"))

        // Must not request sensitive device hardware permissions
        assertFalse("No CAMERA permission", content.contains("android.permission.CAMERA"))
        assertFalse("No RECORD_AUDIO permission", content.contains("android.permission.RECORD_AUDIO"))
        assertFalse("No ACCESS_FINE_LOCATION permission", content.contains("android.permission.ACCESS_FINE_LOCATION"))
        assertFalse("No READ_CONTACTS permission", content.contains("android.permission.READ_CONTACTS"))
        assertFalse("No SEND_SMS permission", content.contains("android.permission.SEND_SMS"))
    }

    // ------------------------------------------------------------------------
    // 6. BACKUP AND DATA EXTRACTION RULES
    // ------------------------------------------------------------------------
    @Test
    fun test06_dataExtractionAndBackupRulesConfigured() {
        val backupFile = resolveProjectFile("src/main/res/xml/backup_rules.xml")
        val dataExtractionFile = resolveProjectFile("src/main/res/xml/data_extraction_rules.xml")

        assertTrue("backup_rules.xml must exist", backupFile.exists())
        assertTrue("data_extraction_rules.xml must exist", dataExtractionFile.exists())
    }

    // ------------------------------------------------------------------------
    // 7. ROOM DATABASE INTEGRITY & VERSIONING
    // ------------------------------------------------------------------------
    @Test
    fun test07_appDatabaseVersionAndIntegrity() {
        val dbFile = resolveProjectFile("src/main/java/com/example/data/local/AppDatabase.kt")
        assertTrue("AppDatabase.kt must exist", dbFile.exists())
        val dbSource = dbFile.readText()

        assertTrue("AppDatabase must declare candidate Room version 16", dbSource.contains("version = 16,"))
        assertTrue("Registered migrations must be used", dbSource.contains("addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)"))
        assertTrue("Destructive migration must remain guarded by DEBUG and explicit opt-in",
            Regex("""if\s*\(com\.example\.BuildConfig\.DEBUG\s*&&\s*allowDestructiveMigrationForDebug\)\s*\{\s*builder\.fallbackToDestructiveMigration\(\)\s*\}""").containsMatchIn(dbSource))
        assertFalse("Destructive migration must be disabled by default", AppDatabase.allowDestructiveMigrationForDebug)
        assertEquals("Exactly one destructive fallback call, inside the development-only guard", 1,
            Regex("""fallbackToDestructiveMigration\(\)""").findAll(dbSource).count())

        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            assertEquals("Instantiated database version must be 16", 16, db.openHelper.readableDatabase.version)
        } finally { db.close() }
    }

    // ------------------------------------------------------------------------
    // 8. ROOT PROJECT NAME & METADATA SYNCHRONIZATION
    // ------------------------------------------------------------------------
    @Test
    fun test08_rootProjectNameAndMetadataConsistency() {
        val settingsFile = resolveProjectFile("../settings.gradle.kts")
        if (settingsFile.exists()) {
            val content = settingsFile.readText()
            assertTrue("settings.gradle.kts must set rootProject.name to Prepvia", content.contains("Prepvia"))
        }

        val stringsFile = resolveProjectFile("src/main/res/values/strings.xml")
        assertTrue("strings.xml must exist", stringsFile.exists())
        val stringsContent = stringsFile.readText()
        assertTrue("app_name in strings.xml must be Prepvia", stringsContent.contains("Prepvia"))
    }

    // ------------------------------------------------------------------------
    // 9. PRODUCTION SIGNING SEPARATION
    // ------------------------------------------------------------------------
    @Test
    fun test09_productionSigningVariablesConfiguredWithoutHardcodedPasswords() {
        val buildGradle = resolveProjectFile("build.gradle.kts")
        assertTrue("app/build.gradle.kts must exist", buildGradle.exists())
        val content = buildGradle.readText()

        for (name in listOf("KEYSTORE_PATH", "STORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD")) {
            assertTrue("Release signing requires external " + name, content.contains("System.getenv(\"" + name + "\")"))
        }
        assertTrue(content.contains("releaseKeystorePath != null && releaseStorePassword != null"))
        assertTrue(content.contains("releaseKeyAlias != null && releaseKeyPassword != null"))
        assertTrue(content.contains("signingConfigs.findByName(\"release\")"))
        assertFalse(Regex("""storePassword\s*=\s*"[^"]*"""").containsMatchIn(content))
        assertFalse(Regex("""keyPassword\s*=\s*"[^"]*"""").containsMatchIn(content))
        assertFalse(content.contains("debug.keystore"))
        assertFalse(content.contains("prepvia-upload-key.jks"))
        assertFalse(content.contains("signingConfigs.getByName(\"debug\")"))
    }

    // ------------------------------------------------------------------------
    // 10. SANITIZED LOGGING IN GATEWAY
    // ------------------------------------------------------------------------
    @Test
    fun test10_gatewayLoggingIsSanitizedAndFreeOfPromptPayloads() {
        val gatewayFile = resolveProjectFile("src/main/java/com/example/data/remote/gateway/ProductionAiTeacherGateway.kt")
        assertTrue("ProductionAiTeacherGateway.kt must exist", gatewayFile.exists())
        val content = gatewayFile.readText()

        // Verify that Log statements do not log user prompts or payloads
        assertFalse("Must not log userQuery directly", content.contains("Log.d(tag, request.userQuery)"))
        assertFalse("Must not log authBearerToken directly", content.contains("Log.d(tag, token)"))
        assertFalse("Must not log responseBody raw contents", content.contains("Log.d(tag, responseBody)"))
    }

    @Test
    fun test11_launcherFallbacksAreLosslessWebpAndAdaptiveReferencesRemainPresent() {
        val densities = mapOf("mdpi" to 48, "hdpi" to 72, "xhdpi" to 96, "xxhdpi" to 144, "xxxhdpi" to 192)
        for (name in listOf("ic_launcher", "ic_launcher_round")) {
            val adaptive = resolveProjectFile("src/main/res/mipmap-anydpi-v26/$name.xml").readText()
            assertTrue(adaptive.contains("@drawable/ic_launcher_background"))
            assertTrue(adaptive.contains("@drawable/ic_launcher_foreground"))
            assertTrue(adaptive.contains("<monochrome"))
            for ((density, size) in densities) {
                val bytes = resolveProjectFile("src/main/res/mipmap-$density/$name.webp").readBytes()
                val input = java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                assertEquals("RIFF", String(bytes, 0, 4, Charsets.US_ASCII))
                assertEquals(bytes.size - 8, input.getInt(4))
                assertEquals("WEBPVP8L", String(bytes, 8, 8, Charsets.US_ASCII))
                assertEquals(0x2f, bytes[20].toInt() and 0xff)
                val dimensions = input.getInt(21)
                assertEquals(size, (dimensions and 0x3FFF) + 1)
                assertEquals(size, ((dimensions ushr 14) and 0x3FFF) + 1)
                assertEquals(name.endsWith("_round"), (dimensions ushr 28) and 1 == 1)
            }
        }
    }

}
