package com.example.audio

import com.example.data.PracticeResult
import com.example.data.WordMatch
import kotlin.math.min

object SpeechEvaluator {

    private val contractions = mapOf(
        "i'm" to "i am",
        "don't" to "do not",
        "can't" to "cannot",
        "let's" to "let us",
        "what's" to "what is",
        "it's" to "it is",
        "you're" to "you are",
        "haven't" to "have not",
        "doesn't" to "does not"
    )

    private fun normalize(text: String): List<String> {
        var s = text.lowercase()
            .replace("’", "'")
            .replace(Regex("[^a-z'\\s]"), " ")
        contractions.forEach { (short, full) ->
            s = s.replace(Regex("\\b$short\\b"), full)
        }
        return s.split(Regex("\\s+"))
            .map { it.trim('\'') }
            .filter { it.isNotBlank() }
    }

    private fun wordsMatch(expected: String, spoken: String): Boolean {
        if (expected == spoken) return true
        // Light forgiveness for 2nd–4th grade pronunciation / ASR variants
        if (expected.length >= 4 && spoken.length >= 4) {
            if (expected.startsWith(spoken.take(3)) && levenshtein(expected, spoken) <= 2) {
                return true
            }
        }
        if (expected.length >= 3 && levenshtein(expected, spoken) <= 1) {
            return true
        }
        // Common ASR homophones for young learners
        val equivalences = listOf(
            setOf("hi", "high"),
            setOf("bye", "by", "buy"),
            setOf("two", "to", "too"),
            setOf("see", "sea"),
            setOf("four", "for"),
            setOf("may", "me"),
            setOf("mom", "mum", "ma'am"),
            setOf("dad", "dead"),
            setOf("washroom", "bathroom", "restroom"),
            setOf("dustbin", "bin"),
            setOf("aarav", "arav")
        )
        return equivalences.any { expected in it && spoken in it }
    }

    private fun levenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        if (m == 0) return n
        if (n == 0) return m
        val dp = IntArray(n + 1) { it }
        for (i in 1..m) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..n) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = min(min(dp[j] + 1, dp[j - 1] + 1), prev + cost)
                prev = temp
            }
        }
        return dp[n]
    }

    fun evaluate(
        phraseId: String,
        expectedSentence: String,
        heardAlternatives: List<String>
    ): PracticeResult {
        val expectedDisplayWords = expectedSentence
            .split(Regex("\\s+"))
            .map { it.replace(Regex("[^A-Za-z']"), "") }
            .filter { it.isNotBlank() }

        val bestAlternative = heardAlternatives.maxByOrNull { candidate ->
            val spokenTokens = normalize(candidate)
            expectedDisplayWords.count { exp ->
                val expNorm = normalize(exp).firstOrNull() ?: exp.lowercase()
                spokenTokens.any { sp -> wordsMatch(expNorm, sp) }
            }
        } ?: ""

        val spokenTokens = normalize(bestAlternative)
        val matches = expectedDisplayWords.map { displayWord ->
            val expandedExpected = normalize(displayWord)
            val matched = expandedExpected.any { expNorm ->
                spokenTokens.any { sp -> wordsMatch(expNorm, sp) }
            }
            WordMatch(word = displayWord, matched = matched)
        }

        val total = matches.size.coerceAtLeast(1)
        val matchedCount = matches.count { it.matched }
        val ratio = matchedCount.toFloat() / total.toFloat()

        val (stars, feedback) = when {
            ratio >= 0.80f -> 3 to "वाह! अप्रतिम! तुझ्या उच्चाराने यादव सरांना खूप आनंद झाला! ३ तारे!"
            ratio >= 0.45f -> 2 to "शाब्बास! खूप छान प्रयत्न केलास! आणखी एकदा बोललास की ३ तारे मिळतील!"
            else -> 1 to "छान सुरुवात! यादव सरांसोबत हळू ऐक आणि पुन्हा बोलून दाखव. तू नक्की करू शकतोस!"
        }

        return PracticeResult(
            phraseId = phraseId,
            heardText = bestAlternative.ifBlank { "काही ऐकू आले नाही" },
            stars = stars,
            feedbackMarathi = feedback,
            wordMatches = matches,
            isNewBest = false
        )
    }
}
