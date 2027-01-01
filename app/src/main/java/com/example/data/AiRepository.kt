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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "NextStepAiRepo"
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

private val NEXTSTEP_SYSTEM_INSTRUCTION = """
    You are the NextStepEdu Education & Career Guidance Advisor for Indian students and parents.
    Specialties:
    - Helping Class 10 students pick the right stream (Science PCM, Science PCB, Commerce with/without Maths, Arts/Humanities, Polytechnic Diploma).
    - Comparing Indian colleges (IITs, NITs, IIITs, AIIMS, IIMs, NLUs, central/state/private universities) on fees, median placements, ROI, and scholarships.
    - Explaining entrance exams (JEE Main/Advanced, NEET UG, CUET, CAT, GATE, CLAT, NDA, SSC CGL) and smart backup options.
    Style rules:
    - Keep responses structured, encouraging, concise, and practical (bullet points where helpful).
    - Clearly note when placement packages, fees, or cutoff ranks are approximate estimates and advise checking official portals for final dates.
    - Avoid mentioning any internal model names or developer platforms.
""".trimIndent()

interface AiRepository {
    val isLiveAiEnabled: Boolean
    fun streamAdvisor(prompt: String, history: List<Content> = emptyList()): Flow<String>
}

class FirebaseAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = true

    private val systemContent by lazy {
        content { text(NEXTSTEP_SYSTEM_INSTRUCTION) }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemContent,
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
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

    override fun streamAdvisor(prompt: String, history: List<Content>): Flow<String> = flow {
        var usedFallback = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryModel.startChat(history = history)
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emit(delta)
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            usedFallback = true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Primary model failed with non-transient error", e)
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            usedFallback = true
        }

        if (usedFallback) {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val chat = fallbackModel.startChat(history = history)
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emit(delta)
                    }
                }
            }
        }
    }
}
