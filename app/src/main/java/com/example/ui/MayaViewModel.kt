package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessage
import com.example.data.HinglishLevel
import com.example.data.MayaAiService
import com.example.data.MayaMode
import com.example.data.MayaMood
import com.example.data.MayaRepository
import com.example.data.MayaWallpaper
import com.example.data.MessageSender
import com.example.data.UserProfile
import com.example.data.VoiceController
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MayaViewModel(
    private val repository: MayaRepository,
    private val aiService: MayaAiService,
    private val voiceController: VoiceController,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            UiState.Success(profile ?: UserProfile(userId = currentUserId, displayName = initialDisplayName))
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val messagesState: StateFlow<UiState<List<ChatMessage>>> = repository.observeMessages(currentUserId)
        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing messages", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load chat history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val isListening: StateFlow<Boolean> = voiceController.isListening
    val isSpeaking: StateFlow<Boolean> = voiceController.isSpeaking
    val voiceAmplitude: StateFlow<Float> = voiceController.voiceAmplitude

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private var lockCheckedOnce = false

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(currentUserId, initialDisplayName)
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to initialize profile."
            }
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is UiState.Success && !lockCheckedOnce) {
                    lockCheckedOnce = true
                    if (state.data.appLockEnabled && state.data.pinCode.length == 4) {
                        _isLocked.value = true
                    }
                }
            }
        }
    }

    private fun currentProfile(): UserProfile {
        return (profileState.value as? UiState.Success)?.data
            ?: UserProfile(userId = currentUserId, displayName = initialDisplayName)
    }

    private fun currentMessages(): List<ChatMessage> {
        return (messagesState.value as? UiState.Success)?.data.orEmpty()
    }

    fun onInputTextChange(newText: String) {
        _inputText.value = newText
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun setMode(mode: MayaMode) {
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("activeMode" to mode.name))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun setMood(mood: MayaMood) {
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("mood" to mood.name))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun sendMessage(rawText: String = _inputText.value) {
        val text = rawText.trim()
        if (text.isBlank() || _isGenerating.value) return

        val profile = currentProfile()
        val historySnapshot = currentMessages()
        val detectedMood = if (profile.autoMood) {
            aiService.detectMoodFromText(text) ?: profile.resolvedMood()
        } else {
            profile.resolvedMood()
        }
        val activeMode = profile.resolvedMode()

        _inputText.value = ""
        _isGenerating.value = true
        _streamingReply.value = ""
        _statusBanner.value = null

        viewModelScope.launch {
            try {
                if (detectedMood != profile.resolvedMood()) {
                    repository.updateProfileFields(currentUserId, mapOf("mood" to detectedMood.name))
                }

                val userMsgResult = repository.addMessage(
                    userId = currentUserId,
                    sender = MessageSender.USER,
                    text = text,
                    mood = detectedMood,
                    mode = activeMode
                )
                userMsgResult.onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not save message."
                }

                val updatedProfile = profile.copy(mood = detectedMood.name)
                var finalReply = ""
                aiService.streamMayaReply(
                    userMessage = text,
                    profile = updatedProfile,
                    recentHistory = historySnapshot
                ).collect { accumulated ->
                    finalReply = accumulated
                    _streamingReply.value = accumulated
                }

                if (finalReply.isNotBlank()) {
                    // Rotate 3-key slot indicator cleanly
                    val nextSlot = (profile.activeKeySlot % 3L) + 1L
                    val trimmedTopic = text.take(65)
                    val updatedMemory = if (profile.memorySummary.isBlank()) {
                        "Recent talk: $trimmedTopic"
                    } else {
                        "${profile.memorySummary.take(260)} | $trimmedTopic".take(450)
                    }
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "activeKeySlot" to nextSlot,
                            "memorySummary" to updatedMemory
                        )
                    )
                    repository.addMessage(
                        userId = currentUserId,
                        sender = MessageSender.MAYA,
                        text = finalReply,
                        mood = detectedMood,
                        mode = activeMode
                    )
                    if (profile.voiceEnabled) {
                        voiceController.speak(
                            text = finalReply,
                            pitch = profile.voicePitch.toFloat(),
                            rate = profile.voiceRate.toFloat()
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error during Maya AI turn", e)
                _statusBanner.value = e.localizedMessage ?: "Maya AI could not respond right now."
            } finally {
                _streamingReply.value = null
                _isGenerating.value = false
            }
        }
    }

    fun triggerQuickAction(actionLabel: String) {
        val profile = currentProfile()
        val prompt = when (actionLabel) {
            "Generate Ideas" -> "Give me 3 fresh, super cool ideas I can work on today in ${profile.resolvedMode().label} mode!"
            "Summarize" -> "Summarize our chat and key points so far in 3 crisp Hinglish+English bullets."
            "Motivate Me" -> "Give me a short, energetic pep talk in Hinglish+English to boost my vibe right now!"
            else -> actionLabel
        }
        sendMessage(prompt)
    }

    fun toggleVoiceListening() {
        if (voiceController.isListening.value) {
            voiceController.stopListening()
        } else {
            voiceController.startListening(
                onPartialResult = { partial ->
                    _inputText.value = partial
                },
                onFinalResult = { finalSpeech ->
                    _inputText.value = finalSpeech
                    sendMessage(finalSpeech)
                },
                onError = { errorMsg ->
                    _statusBanner.value = errorMsg
                }
            )
        }
    }

    fun speakText(text: String) {
        val profile = currentProfile()
        voiceController.speak(
            text = text,
            pitch = profile.voicePitch.toFloat(),
            rate = profile.voiceRate.toFloat()
        )
    }

    fun stopSpeaking() {
        voiceController.stopSpeaking()
    }

    fun updateDisplayName(name: String) {
        val clean = name.trim().take(60)
        if (clean.isEmpty()) {
            _statusBanner.value = "Name cannot be empty."
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("displayName" to clean))
                .onSuccess { _statusBanner.value = "Maya will remember your name: $clean" }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateCharacterSettings(hinglish: HinglishLevel, shortReplies: Boolean, alwaysSayAi: Boolean) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "hinglishLevel" to hinglish.name,
                    "shortReplies" to shortReplies,
                    "alwaysSayAi" to alwaysSayAi
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateGlbConfig(uri: String?, autoRotate: Boolean) {
        viewModelScope.launch {
            val updates = mutableMapOf<String, Any?>(
                "glbAutoRotate" to autoRotate
            )
            if (uri != null) {
                updates["glbModelUri"] = uri.take(500)
            }
            repository.updateProfileFields(currentUserId, updates)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateBrainSettings(mood: MayaMood, autoMood: Boolean, memorySummary: String) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "mood" to mood.name,
                    "autoMood" to autoMood,
                    "memorySummary" to memorySummary.take(500)
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateWallpaperSettings(wallpaper: MayaWallpaper, glowIntensity: Float) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "wallpaper" to wallpaper.name,
                    "glowIntensity" to glowIntensity.toDouble().coerceIn(0.2, 1.0)
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateVoiceSettings(enabled: Boolean, pitch: Float, rate: Float) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "voiceEnabled" to enabled,
                    "voicePitch" to pitch.toDouble().coerceIn(0.6, 1.5),
                    "voiceRate" to rate.toDouble().coerceIn(0.6, 1.5)
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateSecuritySettings(appLockEnabled: Boolean, pinCode: String) {
        val cleanPin = pinCode.filter { it.isDigit() }.take(4)
        if (appLockEnabled && cleanPin.length != 4) {
            _statusBanner.value = "Enter a 4-digit PIN to enable App Lock."
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "appLockEnabled" to appLockEnabled,
                    "pinCode" to cleanPin
                )
            ).onSuccess {
                _statusBanner.value = if (appLockEnabled) "Security PIN enabled." else "App Lock disabled."
            }.onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun unlockWithPin(enteredPin: String): Boolean {
        val expected = currentProfile().pinCode
        return if (enteredPin == expected) {
            _isLocked.value = false
            true
        } else {
            false
        }
    }

    fun updateGeminiSettings(modelName: String, keySlot: Long) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "geminiModel" to modelName,
                    "activeKeySlot" to keySlot.coerceIn(1L, 3L)
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun activateLicenseKey(rawKey: String) {
        val normalized = rawKey.trim().uppercase().take(40)
        val validProKeys = setOf("MAYA-PRO-2026", "V20-COOL-VIP", "MAYA-AI-GOLD")
        val isPro = normalized in validProKeys || (normalized.startsWith("MAYA-") && normalized.length >= 10)
        viewModelScope.launch {
            if (isPro) {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "licenseKey" to normalized,
                        "licenseTier" to "PRO"
                    )
                ).onSuccess {
                    _statusBanner.value = "V20 COOL Pro License Activated!"
                }.onFailure { _statusBanner.value = it.localizedMessage }
            } else {
                _statusBanner.value = "Invalid key. Try MAYA-PRO-2026 or V20-COOL-VIP."
            }
        }
    }

    fun clearChatHistory() {
        val name = currentProfile().displayName
        viewModelScope.launch {
            repository.clearChatHistory(currentUserId, name)
                .onSuccess { _statusBanner.value = "Chat history cleared." }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceController.release()
    }

    private companion object {
        const val TAG = "MayaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
