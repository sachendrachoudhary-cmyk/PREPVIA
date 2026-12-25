package com.example.data.remote.gateway

import android.util.Log
import com.example.data.remote.GeneratedConceptPackage
import com.example.data.remote.GeneratedOptionItem
import com.example.data.remote.GeneratedQuestionItem
import com.example.data.remote.GroundedTutorResponse
import com.example.data.remote.SearchGroundingResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Phase 6A.5: Production AI Teacher Gateway Client.
 *
 * Directs AI teaching and tutoring requests to a secure backend gateway.
 * The production Gemini API key and model routing reside EXCLUSIVELY on the server-side gateway.
 *
 * Security Invariants:
 * 1. The client NEVER sends or stores a Gemini API key.
 * 2. All communications MUST use HTTPS (or localhost during local backend development).
 * 3. Logcat logging is strictly sanitized: prompt texts, tokens, and payloads are never logged.
 * 4. Network and JSON parsing failures deterministically degrade to safe offline curriculum fallback.
 */
class ProductionAiTeacherGateway(
    val config: AiTeacherGatewayConfig = AiTeacherGatewayConfig(),
    val okHttpClient: OkHttpClient? = null,
    val fallbackGateway: AiTeacherGateway = DevelopmentSafeGateway()
) : AiTeacherGateway {

    private val tag = "AiTeacherGateway"
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient by lazy {
        okHttpClient ?: OkHttpClient.Builder()
            .connectTimeout(config.connectTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(config.readTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(config.writeTimeoutSeconds, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    override suspend fun generateConceptPackage(request: AiTeacherPackageRequest): GeneratedConceptPackage =
        withContext(Dispatchers.IO) {
            // If in development/offline mode or no deployed backend URL is configured, use safe fallback
            if (config.isDevelopmentMode || !config.isConfigured || isLocalUnreachableUrl(config.gatewayBaseUrl)) {
                return@withContext fallbackGateway.generateConceptPackage(request)
            }

            try {
                val url = "${config.gatewayBaseUrl}/generate-package"
                val requestJson = JSONObject().apply {
                    put("requestId", request.requestId)
                    put("conceptName", request.conceptName)
                    put("chapterName", request.chapterName)
                    put("subjectName", request.subjectName)
                    put("sourceNotes", request.sourceNotes)
                    put("thinkingLevel", request.thinkingLevel)
                    put("appVersion", request.appVersion)
                }

                val httpRequestBuilder = Request.Builder()
                    .url(url)
                    .addHeader(AiTeacherGatewayConfig.HEADER_REQUEST_ID, request.requestId)
                    .addHeader(AiTeacherGatewayConfig.HEADER_APP_VERSION, request.appVersion)
                    .addHeader(AiTeacherGatewayConfig.HEADER_CLIENT_TIMESTAMP, System.currentTimeMillis().toString())
                    .post(requestJson.toString().toRequestBody(jsonMediaType))

                request.authBearerToken?.let { token ->
                    if (token.isNotBlank()) {
                        httpRequestBuilder.addHeader("Authorization", "Bearer $token")
                    }
                }

                val response = client.newCall(httpRequestBuilder.build()).execute()
                val responseBody = response.body?.string() ?: ""

                if (!response.isSuccessful || responseBody.isBlank()) {
                    Log.w(tag, "Gateway response code: ${response.code} for requestId: ${request.requestId}. Using safe fallback.")
                    return@withContext fallbackGateway.generateConceptPackage(request)
                }

                parsePackageResponse(responseBody, request)
            } catch (e: Exception) {
                Log.e(tag, "Gateway error on generateConceptPackage: ${e.javaClass.simpleName}. Using safe fallback.")
                fallbackGateway.generateConceptPackage(request)
            }
        }

    override suspend fun searchGroundingNotes(request: AiTeacherSearchRequest): SearchGroundingResult =
        withContext(Dispatchers.IO) {
            if (config.isDevelopmentMode || !config.isConfigured || isLocalUnreachableUrl(config.gatewayBaseUrl)) {
                return@withContext fallbackGateway.searchGroundingNotes(request)
            }

            try {
                val url = "${config.gatewayBaseUrl}/search-grounding"
                val requestJson = JSONObject().apply {
                    put("requestId", request.requestId)
                    put("conceptName", request.conceptName)
                    put("subjectName", request.subjectName)
                    put("appVersion", request.appVersion)
                }

                val httpRequestBuilder = Request.Builder()
                    .url(url)
                    .addHeader(AiTeacherGatewayConfig.HEADER_REQUEST_ID, request.requestId)
                    .addHeader(AiTeacherGatewayConfig.HEADER_APP_VERSION, request.appVersion)
                    .post(requestJson.toString().toRequestBody(jsonMediaType))

                request.authBearerToken?.let { token ->
                    if (token.isNotBlank()) {
                        httpRequestBuilder.addHeader("Authorization", "Bearer $token")
                    }
                }

                val response = client.newCall(httpRequestBuilder.build()).execute()
                val responseBody = response.body?.string() ?: ""

                if (!response.isSuccessful || responseBody.isBlank()) {
                    Log.w(tag, "Gateway response code: ${response.code} for searchGrounding. Using safe fallback.")
                    return@withContext fallbackGateway.searchGroundingNotes(request)
                }

                val respObj = JSONObject(responseBody)
                val enrichedNotes = respObj.optString("enrichedNotes", "Search grounding unavailable for ${request.conceptName}.")
                val tokensUsed = respObj.optInt("tokensUsed", 0)
                val costUsd = respObj.optDouble("costUsd", 0.0)

                val sources = mutableListOf<String>()
                val sourcesArr = respObj.optJSONArray("sources")
                if (sourcesArr != null) {
                    for (i in 0 until sourcesArr.length()) sources.add(sourcesArr.getString(i))
                } else {
                    sources.add("Curriculum Gateway Grounding")
                }

                SearchGroundingResult(
                    enrichedNotes = enrichedNotes,
                    sources = sources,
                    tokensUsed = tokensUsed,
                    costUsd = costUsd
                )
            } catch (e: Exception) {
                Log.e(tag, "Gateway error on searchGrounding: ${e.javaClass.simpleName}. Using safe fallback.")
                fallbackGateway.searchGroundingNotes(request)
            }
        }

    override suspend fun tutorChat(request: AiTeacherTutorRequest): GroundedTutorResponse =
        withContext(Dispatchers.IO) {
            if (config.isDevelopmentMode || !config.isConfigured || isLocalUnreachableUrl(config.gatewayBaseUrl)) {
                return@withContext fallbackGateway.tutorChat(request)
            }

            try {
                val url = "${config.gatewayBaseUrl}/tutor-chat"
                val chatHistoryArray = JSONArray().apply {
                    for ((role, text) in request.chatHistory) {
                        put(JSONObject().apply {
                            put("role", role)
                            put("text", text)
                        })
                    }
                }

                val requestJson = JSONObject().apply {
                    put("requestId", request.requestId)
                    put("conceptName", request.conceptName)
                    put("approvedContent", request.approvedContent)
                    put("userQuery", request.userQuery)
                    put("chatHistory", chatHistoryArray)
                    put("appVersion", request.appVersion)
                }

                val httpRequestBuilder = Request.Builder()
                    .url(url)
                    .addHeader(AiTeacherGatewayConfig.HEADER_REQUEST_ID, request.requestId)
                    .addHeader(AiTeacherGatewayConfig.HEADER_APP_VERSION, request.appVersion)
                    .post(requestJson.toString().toRequestBody(jsonMediaType))

                request.authBearerToken?.let { token ->
                    if (token.isNotBlank()) {
                        httpRequestBuilder.addHeader("Authorization", "Bearer $token")
                    }
                }

                val response = client.newCall(httpRequestBuilder.build()).execute()
                val responseBody = response.body?.string() ?: ""

                if (!response.isSuccessful || responseBody.isBlank()) {
                    Log.w(tag, "Gateway response code: ${response.code} for tutorChat. Using safe fallback.")
                    return@withContext fallbackGateway.tutorChat(request)
                }

                val respObj = JSONObject(responseBody)
                val replyText = respObj.optString("replyText", "").ifBlank {
                    if (request.approvedContent.isNotBlank()) {
                        "Based on verified curriculum materials for '${request.conceptName}':\n\n${request.approvedContent}"
                    } else {
                        AiTeacherGatewayConfig.OFFLINE_REFUSAL_MESSAGE
                    }
                }
                val tokensUsed = respObj.optInt("tokensUsed", 0)
                val costUsd = respObj.optDouble("costUsd", 0.0)
                val modelUsed = respObj.optString("modelUsed", "Server AI Gateway")

                GroundedTutorResponse(
                    replyText = replyText,
                    tokensUsed = tokensUsed,
                    modelUsed = modelUsed,
                    costUsd = costUsd
                )
            } catch (e: Exception) {
                Log.e(tag, "Gateway error on tutorChat: ${e.javaClass.simpleName}. Using safe fallback.")
                fallbackGateway.tutorChat(request)
            }
        }

    override fun createOfflinePackage(
        conceptName: String,
        chapterName: String,
        subjectName: String,
        sourceNotes: String
    ): GeneratedConceptPackage {
        return fallbackGateway.createOfflinePackage(conceptName, chapterName, subjectName, sourceNotes)
    }

    private suspend fun parsePackageResponse(
        jsonString: String,
        request: AiTeacherPackageRequest
    ): GeneratedConceptPackage {
        return try {
            val cleaned = jsonString.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val obj = JSONObject(cleaned)

            // Check if gateway returned a status indicating refusal or failure
            val status = obj.optString("status", "SUCCESS")
            if (status.equals("OFFLINE_REFUSAL", ignoreCase = true) || status.equals("REFUSAL", ignoreCase = true)) {
                return fallbackGateway.createOfflinePackage(
                    conceptName = request.conceptName,
                    chapterName = request.chapterName,
                    subjectName = request.subjectName,
                    sourceNotes = request.sourceNotes
                )
            }

            val explanationSimple = obj.optString("explanationSimple", "").ifBlank {
                "Curriculum overview for ${request.conceptName}."
            }
            val explanationStandard = obj.optString("explanationStandard", "").ifBlank {
                "Standard curriculum explanation for ${request.conceptName}."
            }
            val explanationAdvanced = obj.optString("explanationAdvanced", "").ifBlank {
                "Advanced curriculum concepts for ${request.conceptName}."
            }
            val analogy = obj.optString("analogy", "")

            val examples = mutableListOf<String>()
            val examplesArr = obj.optJSONArray("examples")
            if (examplesArr != null) {
                for (i in 0 until examplesArr.length()) examples.add(examplesArr.getString(i))
            }

            val keyPoints = mutableListOf<String>()
            val keyPointsArr = obj.optJSONArray("keyPoints")
            if (keyPointsArr != null) {
                for (i in 0 until keyPointsArr.length()) keyPoints.add(keyPointsArr.getString(i))
            }

            val commonMistakes = mutableListOf<String>()
            val mistakesArr = obj.optJSONArray("commonMistakes")
            if (mistakesArr != null) {
                for (i in 0 until mistakesArr.length()) commonMistakes.add(mistakesArr.getString(i))
            }

            val misconceptions = mutableListOf<String>()
            val miscArr = obj.optJSONArray("misconceptions")
            if (miscArr != null) {
                for (i in 0 until miscArr.length()) misconceptions.add(miscArr.getString(i))
            }

            val visualSpecObj = obj.optJSONObject("visualSpec")
            val visualSpecJson = visualSpecObj?.toString() ?: "{}"

            val questionsList = mutableListOf<GeneratedQuestionItem>()
            val questionsArr = obj.optJSONArray("questions")
            if (questionsArr != null) {
                for (i in 0 until questionsArr.length()) {
                    val qObj = questionsArr.getJSONObject(i)
                    val prompt = qObj.optString("prompt", "Question regarding ${request.conceptName}")
                    val difficulty = qObj.optString("difficulty", "Medium")
                    val explanation = qObj.optString("explanation", "Grounded in verified curriculum.")
                    val optList = mutableListOf<GeneratedOptionItem>()
                    val optsArr = qObj.optJSONArray("options")
                    if (optsArr != null) {
                        for (j in 0 until optsArr.length()) {
                            val oObj = optsArr.getJSONObject(j)
                            optList.add(
                                GeneratedOptionItem(
                                    label = oObj.optString("label", ('A' + j).toString()),
                                    text = oObj.optString("text", "Option ${j + 1}"),
                                    isCorrect = oObj.optBoolean("isCorrect", false)
                                )
                            )
                        }
                    }
                    val correctCount = optList.count { it.isCorrect }
                    val sanitizedOptions = if (correctCount == 1) {
                        optList
                    } else if (optList.isNotEmpty()) {
                        val firstTrueIndex = optList.indexOfFirst { it.isCorrect }.let { if (it >= 0) it else 0 }
                        optList.mapIndexed { idx, opt -> opt.copy(isCorrect = (idx == firstTrueIndex)) }
                    } else {
                        optList
                    }
                    questionsList.add(GeneratedQuestionItem(prompt, difficulty, explanation, sanitizedOptions))
                }
            }

            val tokensIn = obj.optInt("tokensIn", 0)
            val tokensOut = obj.optInt("tokensOut", 0)
            val costUsd = obj.optDouble("costUsd", 0.0)
            val modelUsed = obj.optString("modelUsed", "Server AI Gateway")

            GeneratedConceptPackage(
                explanationSimple = explanationSimple,
                explanationStandard = explanationStandard,
                explanationAdvanced = explanationAdvanced,
                analogy = analogy,
                examples = examples,
                keyPoints = keyPoints,
                commonMistakes = commonMistakes,
                misconceptions = misconceptions,
                visualSpecJson = visualSpecJson,
                questions = questionsList,
                tokensIn = tokensIn,
                tokensOut = tokensOut,
                costUsd = costUsd,
                modelUsed = modelUsed,
                isOfflineRefusal = false
            )
        } catch (e: Exception) {
            Log.e(tag, "Failed to parse gateway response JSON, safely falling back", e)
            fallbackGateway.generateConceptPackage(request)
        }
    }

    private fun isLocalUnreachableUrl(url: String): Boolean {
        // Unconfigured internal hostname or non-deployed placeholder
        return url.contains(".internal") || url.contains("placeholder") || url.contains("example.com")
    }
}
