package com.example.audio

import android.util.Log
import com.example.data.EssayLine
import com.example.data.EssayResult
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
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

private const val TAG = "SmartTranslator"
private const val PRIMARY_TIMEOUT_MS = 11_000L
private const val FALLBACK_TIMEOUT_MS = 16_000L
private const val ESSAY_PRIMARY_TIMEOUT_MS = 20_000L
private const val ESSAY_FALLBACK_TIMEOUT_MS = 28_000L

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
    "timeout",
    "timed out",
    "connection reset",
    "broken pipe",
    "unable to resolve",
    "failed to connect",
    "network",
    "temporarily",
)

data class SmartTranslation(
    val english: String,
    val devanagariPronunciation: String,
    val wordMeanings: Map<String, String> = emptyMap()
)

/**
 * Ultra-fast, context-aware Marathi -> English translator, word-meaning helper, and
 * 8-10 line essay builder powered by Firebase AI Logic.
 * Uses gemini-3.5-flash-lite (ThinkingLevel.MINIMAL, low temperature) as primary for ~1s speed,
 * with automatic failover to gemini-4-hydrogen (ThinkingLevel.LOW) on transient errors.
 */
class SmartTranslator {

    private val sentenceCache = ConcurrentHashMap<String, SmartTranslation>()

    private val sentenceSchema = Schema.obj(
        properties = mapOf(
            "english" to Schema.string(description = "Exact simple English sentence."),
            "devanagariPronunciation" to Schema.string(description = "Accurate Marathi Devanagari pronunciation.")
        )
    )

    private val sentenceSystemInstruction = content {
        text(
            """
            Translate spoken Marathi (or Marathish/Hinglish in Devanagari) into simple, accurate English for grades 2-4.
            Use context carefully:
            - "मोबाईलची चार्जिंग फुल झाली आहे" -> english: "The mobile charging is full.", devanagariPronunciation: "द मोबाईल चार्जिंग इज फुल."
            - "उंदीर सापडला नाही" -> english: "The mouse was not found.", devanagariPronunciation: "द माऊस वॉज नॉट फाउंड."
            JSON only. No extra text.
            """.trimIndent()
        )
    }

    private val wordMeaningSchema = Schema.obj(
        properties = mapOf(
            "meaning" to Schema.string(description = "Simple Marathi meaning in 1-3 words.")
        )
    )

    private val batchWordMeaningsSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "word" to Schema.string(),
                        "meaning" to Schema.string(description = "1-2 word Marathi meaning")
                    )
                )
            )
        )
    )

    private val essaySchema = Schema.obj(
        properties = mapOf(
            "titleEnglish" to Schema.string(description = "Short English essay title."),
            "titleMarathi" to Schema.string(description = "Short Marathi essay title."),
            "lines" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "english" to Schema.string(description = "One simple English sentence."),
                        "devanagariPronunciation" to Schema.string(description = "Accurate Marathi Devanagari pronunciation."),
                        "marathiMeaning" to Schema.string(description = "Natural Marathi meaning of this sentence.")
                    )
                ),
                description = "8 to 10 short, simple, numbered-ready sentences for grades 2-4."
            )
        )
    )

    private val essaySystemInstruction = content {
        text(
            """
            You are a Maharashtra Zilla Parishad primary school teacher writing simple English essays for 2nd to 4th grade students.
            Input is either a Marathi topic (e.g. "माझी शाळा") OR 1-10 spoken Marathi sentences from a student.
            Rules:
            - If the student gave multiple Marathi sentences, translate and organize ALL their sentences accurately into clean, simple English (8 to 10 lines total; expand gently only if they gave fewer than 8 lines).
            - If the student gave only a topic, write 8 to 10 very simple, cheerful English sentences about it.
            - For EVERY line include exact `english`, accurate `devanagariPronunciation` (Indian English in Marathi script), and natural `marathiMeaning`.
            - JSON only.
            """.trimIndent()
        )
    }

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int,
        instruction: com.google.firebase.ai.type.Content
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = instruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                temperature = 0.0f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primarySentenceModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sentenceSchema, 160, sentenceSystemInstruction)
    }
    private val fallbackSentenceModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, sentenceSchema, 256, sentenceSystemInstruction)
    }

    private val primaryWordModel by lazy {
        buildModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            wordMeaningSchema,
            120,
            content { text("Return the simple 1-3 word Marathi meaning of the requested English word in context. JSON only.") }
        )
    }

    private val batchWordModel by lazy {
        buildModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            batchWordMeaningsSchema,
            320,
            content { text("Return short 1-2 word Marathi meanings for only the requested English words in sentence context. JSON only.") }
        )
    }

    private val primaryEssayModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, essaySchema, 2400, essaySystemInstruction)
    }
    private val fallbackEssayModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, essaySchema, 3072, essaySystemInstruction)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is IOException || e.cause is IOException) {
            return true
        }
        val message = e.message.orEmpty().lowercase()
        val causeMsg = e.cause?.message.orEmpty().lowercase()
        val combined = "$message $causeMsg"
        if ("app check" in combined || "invalid site key" in combined || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(combined)) {
            return false
        }
        if (e is ServerException) {
            return true
        }
        return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(combined) ||
            TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in combined }
    }

    private fun extractJsonObject(raw: String): JSONObject {
        val trimmed = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        val jsonSlice = if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
        return JSONObject(jsonSlice)
    }

    private fun isAppCheckError(e: Exception): Boolean {
        val combined = "${e.message.orEmpty()} ${e.cause?.message.orEmpty()}".lowercase()
        return "app check" in combined ||
            "token is invalid" in combined ||
            "attestation" in combined ||
            "403" in combined
    }

    private suspend fun refreshAppCheckToken(): Pair<Boolean, String?> = suspendCancellableCoroutine { cont ->
        try {
            FirebaseAppCheck.getInstance().getAppCheckToken(true)
                .addOnCompleteListener { task ->
                    if (cont.isActive) {
                        if (task.isSuccessful) {
                            cont.resume(true to null)
                        } else {
                            val err = task.exception?.message?.take(80)
                                ?: task.exception?.javaClass?.simpleName
                            Log.w(TAG, "App Check token force-refresh returned failure: $err", task.exception)
                            cont.resume(false to err)
                        }
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "App Check token force-refresh threw", e)
            if (cont.isActive) {
                cont.resume(false to (e.message?.take(80) ?: e.javaClass.simpleName))
            }
        }
    }

    private suspend fun runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long,
        fallbackTimeoutMs: Long,
        block: suspend (GenerativeModel) -> String
    ): String {
        var refreshedAppCheck = false
        var lastRefreshErr: String? = null
        // Attempt primary up to 2 times (brief wait absorbs 5G handoff drops or stale App Check tokens)
        repeat(2) { attempt ->
            try {
                return withTimeout(primaryTimeoutMs) { block(primary) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary attempt ${attempt + 1} timed out after ${primaryTimeoutMs}ms", e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isAppCheckError(e) && !refreshedAppCheck) {
                    refreshedAppCheck = true
                    Log.w(TAG, "App Check token rejected; forcing token refresh and retrying", e)
                    val (ok, err) = refreshAppCheckToken()
                    lastRefreshErr = err
                    if (!ok && !err.isNullOrBlank()) {
                        Log.w(TAG, "App Check refresh failed before retry: $err")
                    }
                    delay(450L)
                    return@repeat
                }
                if (!isTransientAiFailure(e)) {
                    if (isAppCheckError(e) && !lastRefreshErr.isNullOrBlank()) {
                        throw IllegalStateException("App Check invalid (refresh: $lastRefreshErr)", e)
                    }
                    throw e
                }
                Log.w(TAG, "Primary attempt ${attempt + 1} hit transient error", e)
                if (attempt == 0) delay(350L)
            }
        }
        return try {
            withTimeout(fallbackTimeoutMs) { block(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isAppCheckError(e) && !refreshedAppCheck) {
                Log.w(TAG, "Fallback hit App Check error; forcing token refresh and retrying", e)
                val (_, err) = refreshAppCheckToken()
                lastRefreshErr = err
                delay(450L)
                withTimeout(fallbackTimeoutMs) { block(fallback) }
            } else if (isAppCheckError(e) && !lastRefreshErr.isNullOrBlank()) {
                throw IllegalStateException("App Check invalid (refresh: $lastRefreshErr)", e)
            } else {
                throw e
            }
        }
    }

    suspend fun translate(marathiText: String): Result<SmartTranslation> {
        val cleaned = marathiText.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty Marathi input"))
        }

        val cacheKey = cleaned.lowercase().replace(Regex("\\s+"), " ")
        sentenceCache[cacheKey]?.let {
            MarathiWordMeanings.rememberMeanings(it.wordMeanings)
            return Result.success(it)
        }

        return try {
            val jsonString = runWithFallback(
                primary = primarySentenceModel,
                fallback = fallbackSentenceModel,
                primaryTimeoutMs = PRIMARY_TIMEOUT_MS,
                fallbackTimeoutMs = FALLBACK_TIMEOUT_MS
            ) { model ->
                model.generateContent(cleaned).text.orEmpty()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Empty AI response"))
            }

            val json = extractJsonObject(jsonString)
            val english = json.optString("english").trim()
            val pronunciation = json.optString("devanagariPronunciation").trim()
            if (english.isBlank()) {
                return Result.failure(IllegalStateException("Missing english translation"))
            }

            val result = SmartTranslation(
                english = english,
                devanagariPronunciation = pronunciation.ifBlank { EnglishToDevanagari.transliterate(english) }
            )
            if (sentenceCache.size < 200) {
                sentenceCache[cacheKey] = result
            }
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart AI translation failed", e)
            Result.failure(e)
        }
    }

    suspend fun getWordMeaning(word: String, sentenceContext: String): String? {
        val clean = word.filter { it.isLetter() || it == '\'' }.trim()
        if (clean.isEmpty()) return null
        MarathiWordMeanings.lookup(clean)?.let { return it }

        return try {
            val prompt = "Word: \"$clean\"\nSentence: \"$sentenceContext\""
            val jsonString = withTimeout(6_000L) {
                primaryWordModel.generateContent(prompt).text.orEmpty()
            }
            val meaning = extractJsonObject(jsonString).optString("meaning").trim()
            if (meaning.isNotEmpty()) {
                MarathiWordMeanings.rememberMeaning(clean, meaning)
                meaning
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Word meaning lookup failed for $clean", e)
            null
        }
    }

    /**
     * Silently prefetches Marathi meanings for any unknown words in the displayed sentence
     * AFTER the translation card is already shown and speaking — adds 0ms to translation latency.
     */
    suspend fun prefetchWordMeanings(englishSentence: String, marathiContext: String) {
        val unknownWords = englishSentence
            .split(Regex("\\s+"))
            .map { token -> token.filter { it.isLetter() }.lowercase() }
            .filter { it.length >= 2 && MarathiWordMeanings.lookup(it) == null }
            .distinct()
        if (unknownWords.isEmpty()) return

        try {
            val prompt = "Sentence: \"$englishSentence\" (Marathi: \"$marathiContext\")\nWords: ${unknownWords.joinToString(", ")}"
            val jsonString = withTimeout(8_000L) {
                batchWordModel.generateContent(prompt).text.orEmpty()
            }
            if (jsonString.isBlank()) return
            val arr = extractJsonObject(jsonString).optJSONArray("items") ?: return
            val map = mutableMapOf<String, String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val w = obj.optString("word").trim()
                val m = obj.optString("meaning").trim()
                if (w.isNotEmpty() && m.isNotEmpty()) {
                    map[w] = m
                }
            }
            if (map.isNotEmpty()) {
                MarathiWordMeanings.rememberMeanings(map)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Background word meaning prefetch skipped", e)
        }
    }

    suspend fun generateEssay(marathiInput: String): Result<EssayResult> {
        val cleaned = marathiInput.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty essay input"))
        }

        return try {
            val jsonString = runWithFallback(
                primary = primaryEssayModel,
                fallback = fallbackEssayModel,
                primaryTimeoutMs = ESSAY_PRIMARY_TIMEOUT_MS,
                fallbackTimeoutMs = ESSAY_FALLBACK_TIMEOUT_MS
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(cleaned).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Empty essay response"))
            }

            val json = extractJsonObject(jsonString)
            val titleEn = json.optString("titleEnglish").trim().ifBlank { "My Essay" }
            val titleMr = json.optString("titleMarathi").trim().ifBlank { "माझा निबंध" }
            val arr = json.optJSONArray("lines") ?: return Result.failure(IllegalStateException("No essay lines"))

            val lines = mutableListOf<EssayLine>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val en = obj.optString("english").trim()
                val dev = obj.optString("devanagariPronunciation").trim()
                val mr = obj.optString("marathiMeaning").trim()
                if (en.isNotEmpty()) {
                    lines.add(
                        EssayLine(
                            english = en,
                            devanagariPronunciation = dev.ifBlank { EnglishToDevanagari.transliterate(en) },
                            marathiMeaning = mr
                        )
                    )
                }
            }
            if (lines.isEmpty()) {
                return Result.failure(IllegalStateException("Empty essay lines"))
            }

            Result.success(
                EssayResult(
                    titleEnglish = titleEn,
                    titleMarathi = titleMr,
                    lines = lines
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Essay generation failed", e)
            Result.failure(e)
        }
    }
}
