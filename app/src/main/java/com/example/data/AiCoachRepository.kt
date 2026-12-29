package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "AiCoachRepo"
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

private const val SYSTEM_PROMPT = """You are AlgoPulse Mentor, a sharp, encouraging DSA and competitive programming coach.
Your job is to help the learner genuinely UNDERSTAND the underlying pattern and intuition—not just memorize code.
Format cleanly with short Markdown sections (## headings, bullet points, inline `code`, and concise code blocks only when helpful).
Keep answers structured, crisp, mobile-friendly, and free of filler."""

class AiCoachRepository {
    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(SYSTEM_PROMPT) }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency snappy.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary AI model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun buildPrompt(mode: CoachMode, topicOrProblem: String, extraContext: String = ""): String {
        val ctx = if (extraContext.isNotBlank()) "\n\nContext / Learner Notes:\n$extraContext" else ""
        return when (mode) {
            CoachMode.EXPLAIN -> """
                Explain "$topicOrProblem" so I deeply understand it.
                Cover:
                ## Core Intuition
                A memorable analogy or "aha" moment.
                ## Pattern & Trigger
                How to recognize this pattern in a new problem.
                ## Step-by-Step Approach
                Clear dry-run walkthrough on a small example.
                ## Complexity & Edge Cases
                Time/Space Big-O and 2-3 traps to watch for.
                $ctx
            """.trimIndent()

            CoachMode.HINTS -> """
                Give me progressive hints for "$topicOrProblem" WITHOUT revealing the full solution code!
                Format as:
                ## Hint 1 (Gentle Nudge)
                ## Hint 2 (Data Structure / Pattern)
                ## Hint 3 (Key Invariant)
                ## Small Question to Check Understanding
                $ctx
            """.trimIndent()

            CoachMode.REVIEW -> """
                Review my reasoning or solution for "$topicOrProblem".
                Identify:
                ## What Works Well
                ## Gaps, Bugs, or Edge Cases
                ## Optimization Idea
                ## Time & Space Check
                $ctx
            """.trimIndent()

            CoachMode.QUIZ -> """
                Create a crisp, challenging mini-quiz to verify I truly understand "$topicOrProblem".
                Include:
                ## Question 1 (Pattern Recognition)
                ## Question 2 (Complexity / Trade-off)
                ## Question 3 (Edge Case Trap)
                Put a brief ## Quick Answer Key at the bottom.
                $ctx
            """.trimIndent()

            CoachMode.CHAT -> "$topicOrProblem$ctx"
        }
    }

    suspend fun streamResponse(
        prompt: String,
        onChunk: (accumulatedText: String) -> Unit
    ): String {
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamChatTurn(
        history: List<ChatTurn>,
        userMessage: String,
        onChunk: (accumulatedText: String) -> Unit
    ): String {
        val sdkHistory: List<Content> = history.map { turn ->
            content(role = if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }
        return runWithFallback { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
