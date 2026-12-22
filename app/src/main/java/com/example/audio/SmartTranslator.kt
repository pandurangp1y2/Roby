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

private const val TAG = "SmartTranslator"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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
 * Context-aware Marathi (including Marathish/Hinglish spoken in Devanagari) -> English
 * translator powered by Firebase AI Logic (Gemini). No API key or user login required.
 */
class SmartTranslator {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "english" to Schema.string(
                description = "Exact, natural, grammatically correct, child-friendly English translation of the Marathi sentence."
            ),
            "devanagariPronunciation" to Schema.string(
                description = "Accurate Marathi Devanagari pronunciation guide for how to speak the English sentence aloud (Indian English accent)."
            )
        )
    )

    private val systemInstruction = content {
        text(
            """
            You are an expert Maharashtra Zilla Parishad primary school English teacher translating spoken Marathi sentences into simple, accurate English for 2nd to 4th grade students.

            STRICT RULES:
            1. Translate the EXACT meaning of the Marathi sentence accurately in context. Never guess wildly or substitute a different topic.
            2. Understand English words written in Marathi Devanagari script ("Marathish"/"Hinglish") using context!
               Examples:
               - "मोबाईलची चार्जिंग फुल झाली आहे" -> english: "The mobile charging is full." (NOT "flower"!) -> devanagariPronunciation: "द मोबाईल चार्जिंग इज फुल."
               - "उंदीर सापडला नाही" -> english: "The mouse was not found." (NOT "rod"!) -> devanagariPronunciation: "द माऊस वॉज नॉट फाउंड."
               - "फॅन चालू कर" -> english: "Turn on the fan." -> devanagariPronunciation: "टर्न ऑन द फॅन."
               - "मला शाळेत जायचं आहे" -> english: "I want to go to school." -> devanagariPronunciation: "आय वॉन्ट टू गो टू स्कूल."
            3. Keep the English sentence short, natural, clear, and age-appropriate. End with proper punctuation (., ?, or !).
            4. Write `devanagariPronunciation` accurately in Marathi Devanagari script so a Marathi child can read the English words aloud correctly (e.g., "फाउंड" not "फाऊनड", "चार्जिंग" not "चारगइंग", "मोबाईल" not "मोबिल").
            5. Do NOT add praise, explanations, greetings, or extra sentences. Output only the JSON fields.
            """.trimIndent()
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH; LOW minimizes latency safely (MINIMAL throws HTTP 400).
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun translate(marathiText: String): Result<SmartTranslation> {
        val cleaned = marathiText.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty Marathi input"))
        }

        val prompt = "Translate this Marathi sentence into accurate, kid-friendly English with Devanagari pronunciation:\n$cleaned"

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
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

            Result.success(
                SmartTranslation(
                    english = english,
                    devanagariPronunciation = safePronunciation
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart AI translation failed", e)
            Result.failure(e)
        }
    }
}
