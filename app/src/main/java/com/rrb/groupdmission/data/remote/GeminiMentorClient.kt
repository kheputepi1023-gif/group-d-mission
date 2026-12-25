package com.rrb.groupdmission.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

sealed class GeminiResult {
    data class Success(val text: String) : GeminiResult()
    data class Failure(val reason: String) : GeminiResult()
}

class GeminiMentorClient {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun generateMentorGuidance(
        apiKey: String,
        model: String,
        systemInstruction: String,
        userPrompt: String
    ): GeminiResult = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Failure("No Gemini API key configured.")
        }

        val safeModel = model.ifBlank { "gemini-2.0-flash" }
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent?key=$apiKey"

        var connection: HttpURLConnection? = null
        try {
            val url = URL(endpoint)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 25_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            val payload = buildJsonObject {
                put("systemInstruction", buildJsonObject {
                    put("parts", JsonArray(listOf(
                        buildJsonObject { put("text", JsonPrimitive(systemInstruction)) }
                    )))
                })
                put("contents", JsonArray(listOf(
                    buildJsonObject {
                        put("role", JsonPrimitive("user"))
                        put("parts", JsonArray(listOf(
                            buildJsonObject { put("text", JsonPrimitive(userPrompt)) }
                        )))
                    }
                )))
                put("generationConfig", buildJsonObject {
                    put("temperature", JsonPrimitive(0.4))
                    put("maxOutputTokens", JsonPrimitive(900))
                })
            }.toString()

            connection.outputStream.use { os ->
                os.write(payload.toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val rawResponse = stream?.use {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
            }.orEmpty()

            if (status !in 200..299) {
                return@withContext GeminiResult.Failure("Gemini HTTP $status: ${extractError(rawResponse)}")
            }

            val parsed = json.parseToJsonElement(rawResponse).jsonObject
            val candidateText = parsed["candidates"]
                ?.jsonArray
                ?.firstOrNull()
                ?.jsonObject
                ?.get("content")
                ?.jsonObject
                ?.get("parts")
                ?.jsonArray
                ?.firstOrNull()
                ?.jsonObject
                ?.get("text")
                ?.jsonPrimitive
                ?.content

            if (candidateText.isNullOrBlank()) {
                GeminiResult.Failure("Empty response from Gemini.")
            } else {
                GeminiResult.Success(candidateText.trim())
            }
        } catch (e: Exception) {
            GeminiResult.Failure(e.message ?: "Network error")
        } finally {
            connection?.disconnect()
        }
    }

    private fun extractError(raw: String): String {
        return runCatching {
            val obj = json.parseToJsonElement(raw).jsonObject
            val errObj: JsonObject? = obj["error"]?.jsonObject
            errObj?.get("message")?.jsonPrimitive?.content ?: raw.take(160)
        }.getOrDefault(raw.take(160))
    }
}
