package com.example.data.remote.gateway

import com.example.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Phase 6C: Gateway Environment Definition.
 * Separates Development, Staging, and Production infrastructure targets.
 */
enum class GatewayEnvironment {
    DEVELOPMENT,
    STAGING,
    PRODUCTION
}

/**
 * Phase 6A.5 & 6C: Gateway Network & Operational Configuration.
 *
 * Configures communication with the remote server-side gateway.
 * All communication MUST use HTTPS in production and staging environments.
 */
data class AiTeacherGatewayConfig(
    val gatewayBaseUrl: String = if (BuildConfig.DEBUG) {
        BuildConfig.PREPVIA_GATEWAY_DEVELOPMENT_URL
    } else {
        BuildConfig.PREPVIA_GATEWAY_PRODUCTION_URL
    },
    val isDevelopmentMode: Boolean = BuildConfig.DEBUG,
    val environment: GatewayEnvironment = defaultEnvironment(BuildConfig.DEBUG),
    val connectTimeoutSeconds: Long = 30L,
    val readTimeoutSeconds: Long = 60L,
    val writeTimeoutSeconds: Long = 30L,
    val maxRetries: Int = 1
) {
    val isConfigured: Boolean
        get() {
            if (!BuildConfig.DEBUG && (environment != GatewayEnvironment.PRODUCTION || isDevelopmentMode)) return false
            if (isDevelopmentMode && environment != GatewayEnvironment.DEVELOPMENT) return false
            val endpoint = gatewayBaseUrl.toHttpUrlOrNull() ?: return false
            if (endpoint.username.isNotEmpty() || endpoint.password.isNotEmpty() ||
                endpoint.query != null || endpoint.fragment != null
            ) return false

            val local = endpoint.host in listOf("localhost", "127.0.0.1", "10.0.2.2", "::1")
            return if (environment == GatewayEnvironment.DEVELOPMENT && BuildConfig.DEBUG && isDevelopmentMode) {
                endpoint.isHttps || local
            } else {
                endpoint.isHttps && !local
            }
        }


    companion object {
        val DEFAULT_GATEWAY_URL: String get() = BuildConfig.PREPVIA_GATEWAY_DEVELOPMENT_URL
        val STAGING_GATEWAY_URL: String get() = BuildConfig.PREPVIA_GATEWAY_STAGING_URL
        val PRODUCTION_GATEWAY_URL: String get() = BuildConfig.PREPVIA_GATEWAY_PRODUCTION_URL

        const val HEADER_REQUEST_ID = "X-Request-Id"
        const val HEADER_APP_VERSION = "X-App-Version"
        const val HEADER_CLIENT_TIMESTAMP = "X-Client-Timestamp"

        const val OFFLINE_REFUSAL_MESSAGE =
            "I’m offline and I don’t have verified local content for this concept yet. I won’t guess. Please reconnect or open an available verified curriculum topic."

        internal fun defaultEnvironment(debugBuild: Boolean): GatewayEnvironment =
            if (debugBuild) GatewayEnvironment.DEVELOPMENT else GatewayEnvironment.PRODUCTION

        fun forEnvironment(env: GatewayEnvironment): AiTeacherGatewayConfig {
            return when (env) {
                GatewayEnvironment.DEVELOPMENT -> AiTeacherGatewayConfig(
                    gatewayBaseUrl = DEFAULT_GATEWAY_URL,
                    isDevelopmentMode = true,
                    environment = GatewayEnvironment.DEVELOPMENT
                )
                GatewayEnvironment.STAGING -> AiTeacherGatewayConfig(
                    gatewayBaseUrl = STAGING_GATEWAY_URL,
                    isDevelopmentMode = false,
                    environment = GatewayEnvironment.STAGING
                )
                GatewayEnvironment.PRODUCTION -> AiTeacherGatewayConfig(
                    gatewayBaseUrl = PRODUCTION_GATEWAY_URL,
                    isDevelopmentMode = false,
                    environment = GatewayEnvironment.PRODUCTION
                )
            }
        }
    }
}
