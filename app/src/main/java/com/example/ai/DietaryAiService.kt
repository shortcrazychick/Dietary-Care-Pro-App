package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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

private const val TAG = "DietaryAiService"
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

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

interface AiRepository {
    suspend fun streamComplianceAdvice(
        prompt: String,
        onChunk: (String) -> Unit
    ): String

    suspend fun draftUrgentAlert(
        topicHint: String,
        onChunk: (String) -> Unit
    ): String
}

/**
 * Live Firebase AI Logic implementation using gemini-4-hydrogen (ThinkingLevel.LOW)
 * with automatic failover to gemini-3.5-flash-lite (ThinkingLevel.MINIMAL) on transient errors.
 */
class FirebaseAiRepository : AiRepository {

    private val dietarySystemInstruction by lazy {
        content {
            text(
                "You are a concise, authoritative healthcare dietary compliance advisor specializing in " +
                    "state health department LTC dietary regulations, CMS 42 CFR §483.60 (F-Tags 800-814), FDA Food Code, " +
                    "IDDSI dysphagia texture standards, and commercial kitchen HACCP sanitation. " +
                    "Provide actionable bullet points suitable for hospital/LTC dietary managers and cooks."
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = dietarySystemInstruction
        )

    private val primaryModel by lazy {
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

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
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

    override suspend fun streamComplianceAdvice(
        prompt: String,
        onChunk: (String) -> Unit
    ): String = runWithFallback { model ->
        val accumulatedText = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulatedText.append(delta)
                onChunk(accumulatedText.toString())
            }
        }
        accumulatedText.toString()
    }

    override suspend fun draftUrgentAlert(
        topicHint: String,
        onChunk: (String) -> Unit
    ): String {
        val alertPrompt = buildString {
            append("Draft a clear, 1-2 sentence URGENT KITCHEN BROADCAST ALERT for healthcare dietary staff ")
            append("under state health department and CMS food safety standards. Do not include markdown headers. ")
            if (topicHint.isNotBlank()) {
                append("Topic: ${topicHint.trim()}")
            } else {
                append("Topic: Immediate walk-in cooler <= 40°F verification, Quat 200-400 PPM sanitizer strip check, and tray line temperature logging.")
            }
        }
        return runWithFallback { model ->
            val accumulatedText = StringBuilder()
            model.generateContentStream(alertPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulatedText.append(delta)
                    onChunk(accumulatedText.toString())
                }
            }
            accumulatedText.toString().trim()
        }
    }
}
