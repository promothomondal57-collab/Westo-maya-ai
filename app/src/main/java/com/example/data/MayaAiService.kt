package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "MayaAiService"

class MayaAiService {

    private val flashModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                temperature = 0.85f
                maxOutputTokens = 450
            }
        )
    }

    private val liteModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                temperature = 0.8f
                maxOutputTokens = 450
            }
        )
    }

    fun detectMoodFromText(text: String): MayaMood? {
        val lower = text.lowercase()
        return when {
            listOf("sad", "upset", "cry", "depressed", "lonely", "dukhi", "udaas", "bura", "tired", "stressed")
                .any { lower.contains(it) } -> MayaMood.SAD
            listOf("angry", "mad", "furious", "annoyed", "gussa", "frustrated", "hate", "irritated")
                .any { lower.contains(it) } -> MayaMood.ANGRY
            listOf("happy", "excited", "awesome", "yay", "khush", "mast", "love", "great", "amazing", "cool")
                .any { lower.contains(it) } -> MayaMood.HAPPY
            else -> null
        }
    }

    fun streamMayaReply(
        userMessage: String,
        profile: UserProfile,
        recentHistory: List<ChatMessage>
    ): Flow<String> = flow {
        val activeModel = if (profile.geminiModel == "gemini-3.5-flash-lite") {
            liteModel
        } else {
            flashModel
        }

        val modeInstruction = when (profile.resolvedMode()) {
            MayaMode.CALM -> "Be extra soothing, warm, gentle, and reassuring like a calm best friend."
            MayaMode.FOCUSED -> "Be sharp, organized, practical, and help the user plan or execute clearly."
            MayaMode.CREATIVE -> "Be super imaginative, energetic, witty, and spark bold ideas."
        }

        val languageInstruction = when (profile.resolvedHinglishLevel()) {
            HinglishLevel.BALANCED -> "Speak naturally in Hinglish + English mix (like cool Indian Gen-Z/tech friends: e.g., 'Haan bilkul!', 'Chalo plan karte hain', 'Mast idea hai!')."
            HinglishLevel.HEAVY -> "Speak mostly in fun, casual Hinglish (Roman Hindi + English) with lots of warmth."
            HinglishLevel.ENGLISH -> "Speak in modern, crisp conversational English."
        }

        val identityRule = if (profile.alwaysSayAi) {
            "Whenever relevant or asked who you are, always clearly include the exact phrase 'I am AI' while staying warm and friendly."
        } else {
            "Be open about being an AI companion."
        }

        val lengthRule = if (profile.shortReplies) {
            "Keep replies short, punchy, and mobile-friendly (2-4 crisp sentences or short bullets max)."
        } else {
            "Give thoughtful, well-structured replies."
        }

        val moodContext = when (profile.resolvedMood()) {
            MayaMood.HAPPY -> "Current Mood Brain glow: Happy (Pink Glow). Match upbeat supportive energy."
            MayaMood.SAD -> "Current Mood Brain glow: Sad (Dark Blue Glow). Offer gentle empathy and comfort."
            MayaMood.ANGRY -> "Current Mood Brain glow: Angry (Red Glow). Stay grounded, validate feelings, and help cool down constructively."
        }

        val memoryBlock = if (profile.memorySummary.isNotBlank()) {
            "Long-term memory about ${profile.displayName}: ${profile.memorySummary}"
        } else {
            "Remember the user's name is ${profile.displayName} and reference past talks naturally."
        }

        val systemInstructionText = """
            You are MAYA AI, a cool, friendly, supportive AI companion.
            User's name: ${profile.displayName}.
            $memoryBlock
            $modeInstruction
            $languageInstruction
            $lengthRule
            $identityRule
            $moodContext
            Never output markdown code fences unless asked for code. Keep it natural and conversational.
        """.trimIndent()

        val historyContents: MutableList<Content> = mutableListOf(
            content("user") { text("System personality setup:\n$systemInstructionText") },
            content("model") { text("Got it! Main MAYA AI hoon — I am AI, ready to chat with ${profile.displayName}!") }
        )

        recentHistory.takeLast(10).forEach { msg ->
            val role = if (msg.resolvedSender() == MessageSender.USER) "user" else "model"
            historyContents.add(content(role) { text(msg.text) })
        }

        val chat = activeModel.startChat(history = historyContents)
        val accumulated = StringBuilder()

        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("MAYA AI returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini streaming timed out", e)
            throw IllegalStateException("Response timed out after 60 seconds. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            throw e
        }
    }
}
