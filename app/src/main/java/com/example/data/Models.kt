package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MayaMode(val label: String, val tagline: String) {
    CALM("Calm", "Chill, gentle & soothing Hinglish vibes"),
    FOCUSED("Focused", "Sharp, structured & productive brainstorm"),
    CREATIVE("Creative", "Wild, imaginative & high-energy ideas")
}

enum class MayaMood(val label: String, val glowName: String) {
    HAPPY("Happy", "Pink Glow"),
    SAD("Sad", "Dark Blue Glow"),
    ANGRY("Angry", "Red Glow")
}

enum class MayaWallpaper(val label: String, val subtitle: String) {
    PURPLE_NEON("Deep Purple Neon", "Signature Maya V20 dark purple & pink"),
    MIDNIGHT_CYBER("Midnight Cyber", "Obsidian black with electric violet mist"),
    OBSIDIAN_ROSE("Obsidian Rose", "Velvet dark magenta & warm neon halo"),
    AURORA_VIOLET("Aurora Violet", "Cosmic indigo & ultra-violet glow")
}

enum class HinglishLevel(val label: String) {
    BALANCED("Hinglish + English"),
    HEAVY("Desi Hinglish"),
    ENGLISH("Clean English")
}

enum class MessageSender {
    MAYA,
    USER
}

enum class SettingsRoom(
    val title: String,
    val subtitle: String
) {
    CHARACTER("Character", "Maya persona, Hinglish & westo.glb 3D model"),
    SECURITY("Security", "App Lock PIN, privacy shield & session"),
    BRAIN("Brain", "Mood Brain glow & long-term memory"),
    WALLPAPER("Wallpaper", "Dark neon backdrops & glass glow"),
    VOICE("Voice", "Mic input & Female Voice TTS tuning"),
    CHAT("Chat", "Chat style, history & V20 COOL HTML"),
    GEMINI("Gemini", "Firebase AI Logic & 3 Keys Rotation"),
    USER("User", "Your name, Google profile & Paid License")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Friend",
    val activeMode: String = MayaMode.FOCUSED.name,
    val mood: String = MayaMood.HAPPY.name,
    val autoMood: Boolean = true,
    val wallpaper: String = MayaWallpaper.PURPLE_NEON.name,
    val glowIntensity: Double = 0.85,
    val voiceEnabled: Boolean = true,
    val voicePitch: Double = 1.12,
    val voiceRate: Double = 1.0,
    val hinglishLevel: String = HinglishLevel.BALANCED.name,
    val shortReplies: Boolean = true,
    val alwaysSayAi: Boolean = true,
    val appLockEnabled: Boolean = false,
    val pinCode: String = "",
    val geminiModel: String = "gemini-3.8-flash",
    val activeKeySlot: Long = 1L,
    val licenseKey: String = "",
    val licenseTier: String = "FREE",
    val memorySummary: String = "",
    val glbModelUri: String? = null,
    val glbAutoRotate: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedMode(): MayaMode =
        MayaMode.entries.firstOrNull { it.name == activeMode } ?: MayaMode.FOCUSED

    fun resolvedMood(): MayaMood =
        MayaMood.entries.firstOrNull { it.name == mood } ?: MayaMood.HAPPY

    fun resolvedWallpaper(): MayaWallpaper =
        MayaWallpaper.entries.firstOrNull { it.name == wallpaper } ?: MayaWallpaper.PURPLE_NEON

    fun resolvedHinglishLevel(): HinglishLevel =
        HinglishLevel.entries.firstOrNull { it.name == hinglishLevel } ?: HinglishLevel.BALANCED

    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mapOf(
            "userId" to uid,
            "displayName" to displayName.trim().ifBlank { "Friend" }.take(60),
            "activeMode" to activeMode,
            "mood" to mood,
            "autoMood" to autoMood,
            "wallpaper" to wallpaper,
            "glowIntensity" to glowIntensity.coerceIn(0.2, 1.0),
            "voiceEnabled" to voiceEnabled,
            "voicePitch" to voicePitch.coerceIn(0.6, 1.5),
            "voiceRate" to voiceRate.coerceIn(0.6, 1.5),
            "hinglishLevel" to hinglishLevel,
            "shortReplies" to shortReplies,
            "alwaysSayAi" to alwaysSayAi,
            "appLockEnabled" to appLockEnabled,
            "pinCode" to pinCode.take(6),
            "geminiModel" to geminiModel,
            "activeKeySlot" to activeKeySlot.coerceIn(1L, 3L),
            "licenseKey" to licenseKey.take(40),
            "licenseTier" to licenseTier,
            "memorySummary" to memorySummary.take(500),
            "glbModelUri" to glbModelUri?.take(500),
            "glbAutoRotate" to glbAutoRotate,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = MessageSender.MAYA.name,
    val text: String = "",
    val mood: String = MayaMood.HAPPY.name,
    val mode: String = MayaMode.FOCUSED.name,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun resolvedSender(): MessageSender =
        MessageSender.entries.firstOrNull { it.name == sender } ?: MessageSender.MAYA

    fun resolvedMood(): MayaMood =
        MayaMood.entries.firstOrNull { it.name == mood } ?: MayaMood.HAPPY

    fun resolvedMode(): MayaMode =
        MayaMode.entries.firstOrNull { it.name == mode } ?: MayaMode.FOCUSED
}
