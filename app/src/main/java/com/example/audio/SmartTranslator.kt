package com.example.audio

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "SmartTranslator"
private const val PRIMARY_TIMEOUT_MS = 10_000L
private const val FALLBACK_TIMEOUT_MS = 18_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class SmartTranslation(
    val english: String,
    val devanagariPronunciation: String
)

/**
 * Fast, context-aware Marathi (including Marathish/Hinglish spoken in Devanagari) -> English
 * translator powered by Firebase AI Logic.
 * Uses ultra-fast gemini-3.5-flash-lite (ThinkingLevel.MINIMAL) as primary for ~1-2s latency,
 * with automatic failover to gemini-4-hydrogen (ThinkingLevel.LOW) on transient errors.
 */
class SmartTranslator {

    private val cache = ConcurrentHashMap<String, SmartTranslation>()

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "english" to Schema.string(
                description = "Exact, natural, simple English translation."
            ),
            "devanagariPronunciation" to Schema.string(
                description = "Accurate Marathi Devanagari pronunciation (Indian English)."
            )
        )
    )

    private val systemInstruction = content {
        text(
            """
            Translate spoken Marathi (or Marathish/Hinglish in Devanagari) into simple, accurate English for grades 2-4.
            Use context carefully:
            - "मोबाईलची चार्जिंग फुल झाली आहे" -> english: "The mobile charging is full.", devanagariPronunciation: "द मोबाईल चार्जिंग इज फुल."
            - "उंदीर सापडला नाही" -> english: "The mouse was not found.", devanagariPronunciation: "द माऊस वॉज नॉट फाउंड."
            Output only JSON fields. No praise or extra text.
            """.trimIndent()
        )
    }

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        maxTokens: Int
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // Ultra-fast model for instant 1-2s short sentence translation
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            maxTokens = 512
        )
    }

    private val fallbackModel by lazy {
        // Higher-capacity fallback if flash-lite hits transient error/timeout
        buildModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            maxTokens = 1024
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun runWithFallback(
        block: suspend (GenerativeModel) -> String
    ): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary flash-lite timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary flash-lite hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun translate(marathiText: String): Result<SmartTranslation> {
        val cleaned = marathiText.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty Marathi input"))
        }

        val cacheKey = cleaned.lowercase().replace(Regex("\\s+"), " ")
        cache[cacheKey]?.let { return Result.success(it) }

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(cleaned).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                Log.e(TAG, "Gemini returned empty JSON response.")
                return Result.failure(IllegalStateException("Empty AI response"))
            }

            val json = JSONObject(jsonString)
            val english = json.optString("english").trim()
            val pronunciation = json.optString("devanagariPronunciation").trim()

            if (english.isBlank()) {
                Log.e(TAG, "Gemini JSON missing 'english' field: $jsonString")
                return Result.failure(IllegalStateException("Missing english translation"))
            }

            val safePronunciation = pronunciation.ifBlank {
                EnglishToDevanagari.transliterate(english)
            }

            val result = SmartTranslation(
                english = english,
                devanagariPronunciation = safePronunciation
            )
            if (cache.size < 200) {
                cache[cacheKey] = result
            }
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart AI translation failed", e)
            Result.failure(e)
        }
    }
}
