package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ChatMessage
import com.example.data.MayaMode
import com.example.data.MayaMood
import com.example.data.MessageSender
import com.example.data.UserProfile
import com.example.data.V20CoolHtmlGenerator
import com.example.ui.MayaViewModel
import com.example.ui.UiState
import com.example.ui.components.GlassContainer
import com.example.ui.components.Maya3DAvatarHero
import com.example.ui.components.MayaWallpaperBackdrop
import com.example.ui.components.VoiceWaveVisualizer
import com.example.ui.components.moodGlowColor
import com.example.ui.theme.DeepPurpleMid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassDarkFill
import com.example.ui.theme.MoodAngryRed
import com.example.ui.theme.MoodHappyPink
import com.example.ui.theme.MoodSadBlue
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayaHomeScreen(
    viewModel: MayaViewModel,
    profile: UserProfile,
    messagesState: UiState<List<ChatMessage>>,
    inputText: String,
    streamingReply: String?,
    isGenerating: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    voiceAmplitude: Float,
    statusBanner: String?,
    onOpenSettings: () -> Unit,
    onOpenV20Html: (Int) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val activeMood = profile.resolvedMood()
    val activeMode = profile.resolvedMode()
    val glowColor = moodGlowColor(activeMood)

    var showGlbViewer by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }

    val glbPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.updateGlbConfig(uri.toString(), profile.glbAutoRotate)
            showGlbViewer = true
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleVoiceListening()
        }
    }

    val handleMicClick = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            viewModel.toggleVoiceListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingReply) {
        val total = messages.size + if (streamingReply != null) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem((total - 1).coerceAtLeast(0))
        }
    }

    MayaWallpaperBackdrop(
        mood = activeMood,
        wallpaper = profile.resolvedWallpaper(),
        glowIntensity = profile.glowIntensity.toFloat()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. TOP BAR: Menu Icon | Glowing "MAYA AI" | Settings Icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassContainer(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("menu_button"),
                        cornerRadius = 16.dp,
                        borderColor = glowColor.copy(alpha = 0.45f)
                    ) {
                        IconButton(
                            onClick = { showMenuSheet = true },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open Maya Menu",
                                tint = Color.White
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "MAYA AI",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = glowColor,
                                shadow = Shadow(
                                    color = glowColor.copy(alpha = 0.85f),
                                    offset = Offset(0f, 0f),
                                    blurRadius = 26f
                                )
                            )
                        )
                        if (profile.licenseTier == "PRO") {
                            Text(
                                text = "V20 COOL PRO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ElectricPurple,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    GlassContainer(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_button"),
                        cornerRadius = 16.dp,
                        borderColor = glowColor.copy(alpha = 0.45f)
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open 8 Settings Rooms",
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 2. CENTER: 3D AI Girl Avatar with Headphones + GLB Support
                Maya3DAvatarHero(
                    mood = activeMood,
                    glowIntensity = profile.glowIntensity.toFloat(),
                    glbUri = profile.glbModelUri,
                    glbAutoRotate = profile.glbAutoRotate,
                    showGlbViewer = showGlbViewer,
                    onToggleGlbMode = { showGlbViewer = !showGlbViewer },
                    onPickGlbClick = { glbPickerLauncher.launch(arrayOf("*/*")) }
                )

                Spacer(Modifier.height(6.dp))

                // 3. BELOW AVATAR: Pink Voice Wave + "Listening... I hear you"
                VoiceWaveVisualizer(
                    mood = activeMood,
                    isListening = isListening,
                    isSpeaking = isSpeaking,
                    isGenerating = isGenerating,
                    amplitude = voiceAmplitude
                )

                Spacer(Modifier.height(10.dp))

                // 4. 3 COOL BUTTONS: Calm | Focused (Pink Glow) | Creative
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MayaMode.entries.forEach { mode ->
                        val isSelected = mode == activeMode
                        GlassContainer(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mode_${mode.name.lowercase()}")
                                .clickable { viewModel.setMode(mode) },
                            cornerRadius = 18.dp,
                            glowColor = if (isSelected) glowColor else null,
                            borderColor = if (isSelected) glowColor else GlassBorder,
                            fillBrush = if (isSelected) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        glowColor.copy(alpha = 0.42f),
                                        ElectricPurple.copy(alpha = 0.28f)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(Color(0x20FFFFFF), GlassDarkFill)
                                )
                            }
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = Color.White,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }

                // Error / Status Banner
                AnimatedVisibility(visible = statusBanner != null) {
                    GlassContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        cornerRadius = 14.dp,
                        borderColor = glowColor.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = statusBanner.orEmpty(),
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { viewModel.dismissBanner() },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 5. CHAT AREA: Left MAYA AI Glass Bubble / Right User Pink Bubble
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (messagesState) {
                        is UiState.Loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Waking Maya's memory...",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                            }
                        }
                        is UiState.Error -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = messagesState.message,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = MoodAngryRed)
                                )
                            }
                        }
                        is UiState.Success -> {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(messages, key = { it.id.ifBlank { it.text.hashCode().toString() } }) { msg ->
                                    ChatBubbleRow(
                                        sender = msg.resolvedSender(),
                                        text = msg.text,
                                        glowColor = glowColor,
                                        onSpeakClick = { viewModel.speakText(msg.text) }
                                    )
                                }

                                // Starter suggestion bubble matching photo when only initial greeting exists
                                if (messages.size <= 1 && streamingReply == null) {
                                    item(key = "starter_suggestion") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .widthIn(max = 280.dp)
                                                    .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                                                    .background(
                                                        Brush.linearGradient(
                                                            colors = listOf(
                                                                glowColor,
                                                                ElectricPurple
                                                            )
                                                        )
                                                    )
                                                    .clickable {
                                                        viewModel.sendMessage("Help me plan content for tomorrow")
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                                    .testTag("starter_user_prompt")
                                            ) {
                                                Text(
                                                    text = "Help me plan content for tomorrow",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                if (streamingReply != null) {
                                    item(key = "streaming_reply") {
                                        ChatBubbleRow(
                                            sender = MessageSender.MAYA,
                                            text = streamingReply.ifBlank { "Thinking..." },
                                            glowColor = glowColor,
                                            onSpeakClick = {}
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 6. BOTTOM SEARCH BAR: "Ask MAYA anything..." with Mic left & Pink Send right
                GlassContainer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    cornerRadius = 28.dp,
                    glowColor = if (isListening) glowColor else null,
                    borderColor = glowColor.copy(alpha = if (isListening) 0.9f else 0.45f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = handleMicClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mic_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = "Voice Mic",
                                tint = if (isListening) glowColor else TextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (inputText.isEmpty()) {
                                Text(
                                    text = "Ask MAYA anything...",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                )
                            }
                            BasicTextField(
                                value = inputText,
                                onValueChange = viewModel::onInputTextChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                                cursorBrush = SolidColor(glowColor),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { viewModel.sendMessage() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ask_maya_input")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(glowColor, ElectricPurple)
                                    )
                                )
                                .clickable(enabled = !isGenerating) {
                                    if (isSpeaking) viewModel.stopSpeaking() else viewModel.sendMessage()
                                }
                                .testTag("send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send to MAYA",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 7. LAST ROW: 3 Small Buttons - Generate Ideas, Summarize, Motivate Me
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Generate Ideas", "Summarize", "Motivate Me").forEach { action ->
                        GlassContainer(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(enabled = !isGenerating) {
                                    viewModel.triggerQuickAction(action)
                                }
                                .testTag("quick_${action.lowercase().replace(" ", "_")}"),
                            cornerRadius = 16.dp,
                            borderColor = glowColor.copy(alpha = 0.42f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = action,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepPurpleMid,
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "MAYA AI • V20 COOL",
                    style = MaterialTheme.typography.titleLarge.copy(color = glowColor)
                )
                Text(
                    text = "Remembered User: ${profile.displayName} • Key Rotation Slot #${profile.activeKeySlot}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )

                // Mood Brain Quick Switch
                Text(
                    text = "Mood Brain Aura",
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MayaMood.entries.forEach { m ->
                        val c = when (m) {
                            MayaMood.HAPPY -> MoodHappyPink
                            MayaMood.SAD -> MoodSadBlue
                            MayaMood.ANGRY -> MoodAngryRed
                        }
                        GlassContainer(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { viewModel.setMood(m) },
                            cornerRadius = 14.dp,
                            borderColor = if (m == activeMood) c else GlassBorder,
                            glowColor = if (m == activeMood) c else null
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${m.label}",
                                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                                )
                            }
                        }
                    }
                }

                // Voice Reply Quick Toggle
                GlassContainer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable {
                            viewModel.updateVoiceSettings(
                                enabled = !profile.voiceEnabled,
                                pitch = profile.voicePitch.toFloat(),
                                rate = profile.voiceRate.toFloat()
                            )
                        },
                    cornerRadius = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = glowColor)
                            Spacer(Modifier.width(10.dp))
                            Text("Female Voice Auto-Reply", color = Color.White)
                        }
                        Text(
                            text = if (profile.voiceEnabled) "ON" else "OFF",
                            color = glowColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Open V20 COOL Single-File HTML & Self-Update
                GlassContainer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable {
                            showMenuSheet = false
                            onOpenV20Html(0)
                        },
                    cornerRadius = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = ElectricPurple)
                        Spacer(Modifier.width(10.dp))
                        Text("V20 COOL HTML & Self-Update", color = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassContainer(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable {
                                showMenuSheet = false
                                onOpenSettings()
                            },
                        cornerRadius = 16.dp,
                        borderColor = glowColor.copy(alpha = 0.6f)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("8 Settings Rooms", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    GlassContainer(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable {
                                showMenuSheet = false
                                onSignOut()
                            },
                        cornerRadius = 16.dp,
                        borderColor = MoodAngryRed.copy(alpha = 0.5f)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Sign Out", color = MoodAngryRed, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(
    sender: MessageSender,
    text: String,
    glowColor: Color,
    onSpeakClick: () -> Unit
) {
    val isMaya = sender == MessageSender.MAYA
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMaya) Arrangement.Start else Arrangement.End
    ) {
        if (isMaya) {
            GlassContainer(
                modifier = Modifier.widthIn(max = 290.dp),
                cornerRadius = 20.dp,
                borderColor = glowColor.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = glowColor,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.Top)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = onSpeakClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Speak reply",
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(glowColor, ElectricPurple)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
