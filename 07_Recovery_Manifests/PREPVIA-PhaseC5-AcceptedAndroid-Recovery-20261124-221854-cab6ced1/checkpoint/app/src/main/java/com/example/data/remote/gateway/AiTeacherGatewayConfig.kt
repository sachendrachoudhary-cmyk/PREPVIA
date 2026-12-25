package com.example.data.remote.gateway

import com.example.BuildConfig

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
    val gatewayBaseUrl: String = BuildConfig.PREPVIA_GATEWAY_DEVELOPMENT_URL,
    val isDevelopmentMode: Boolean = true, // Defaults to true until external production backend is deployed
    val environment: GatewayEnvironment = GatewayEnvironment.DEVELOPMENT,
    val connectTimeoutSeconds: Long = 30L,
    val readTimeoutSeconds: Long = 60L,
    val writeTimeoutSeconds: Long = 30L,
    val maxRetries: Int = 1
) {
    init {
        require(gatewayBaseUrl.isBlank() || gatewayBaseUrl.startsWith("https://") || gatewayBaseUrl.startsWith("http://10.0.2.2") || gatewayBaseUrl.startsWith("http://localhost")) {
            "Gateway URL must be HTTPS (or local emulator address during development): $gatewayBaseUrl"
        }
    }

    val isConfigured: Boolean
        get() = gatewayBaseUrl.isNotBlank() &&
            (gatewayBaseUrl.startsWith("https://") || (isDevelopmentMode && (gatewayBaseUrl.startsWith("http://10.0.2.2") || gatewayBaseUrl.startsWith("http://localhost"))))

    companion object {
        val DEFAULT_GATEWAY_URL: String get() = BuildConfig.PREPVIA_GATEWAY_DEVELOPMENT_URL
        val STAGING_GATEWAY_URL: String get() = BuildConfig.PREPVIA_GATEWAY_STAGING_URL
        val PRODUCTION_GATEWAY_URL: String get() = BuildConfig.PREPVIA_GATEWAY_PRODUCTION_URL

        const val HEADER_REQUEST_ID = "X-Request-Id"
        const val HEADER_APP_VERSION = "X-App-Version"
        const val HEADER_CLIENT_TIMESTAMP = "X-Client-Timestamp"

        const val OFFLINE_REFUSAL_MESSAGE =
            "I’m offline and I don’t have verified local content for this concept yet. I won’t guess. Please reconnect or open an available verified curriculum topic."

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
