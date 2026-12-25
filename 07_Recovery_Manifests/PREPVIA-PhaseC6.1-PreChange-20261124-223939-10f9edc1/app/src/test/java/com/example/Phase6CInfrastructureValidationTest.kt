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

        assertTrue("AppDatabase must declare version = 10", dbSource.contains("version = 10"))
        assertTrue("AppDatabase must declare fallbackToDestructiveMigration", dbSource.contains("fallbackToDestructiveMigration()"))

        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        assertEquals("Instantiated database version must be 10", 10, db.openHelper.readableDatabase.version)
        db.close()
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

        assertTrue("Release signing must use System.getenv(STORE_PASSWORD)", content.contains("System.getenv(\"STORE_PASSWORD\")"))
        assertTrue("Release signing must use System.getenv(KEY_PASSWORD)", content.contains("System.getenv(\"KEY_PASSWORD\")"))
        assertFalse("Release signing must not hardcode passwords", content.contains("storePassword = \"password\""))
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
}
