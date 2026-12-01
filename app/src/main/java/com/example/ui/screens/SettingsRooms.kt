package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HinglishLevel
import com.example.data.MayaMode
import com.example.data.MayaMood
import com.example.data.MayaWallpaper
import com.example.data.SettingsRoom
import com.example.data.UserProfile
import com.example.data.V20CoolHtmlGenerator
import com.example.ui.MayaViewModel
import com.example.ui.components.GlassContainer
import com.example.ui.components.MayaWallpaperBackdrop
import com.example.ui.components.moodGlowColor
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MoodAngryRed
import com.example.ui.theme.MoodHappyPink
import com.example.ui.theme.MoodSadBlue
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun SettingsRoomScreen(
    room: SettingsRoom,
    profile: UserProfile,
    viewModel: MayaViewModel,
    onOpenV20Html: (Int) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val mood = profile.resolvedMood()
    val glowColor = moodGlowColor(mood)

    MayaWallpaperBackdrop(
        mood = mood,
        wallpaper = profile.resolvedWallpaper(),
        glowIntensity = profile.glowIntensity.toFloat()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassContainer(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("room_back_button"),
                        cornerRadius = 16.dp,
                        borderColor = glowColor.copy(alpha = 0.5f)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Settings",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        imageVector = roomIcon(room),
                        contentDescription = null,
                        tint = glowColor,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${room.title.uppercase()} ROOM",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = room.subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (room) {
                        SettingsRoom.CHARACTER -> CharacterRoomContent(profile, viewModel, glowColor)
                        SettingsRoom.SECURITY -> SecurityRoomContent(profile, viewModel, glowColor, onSignOut)
                        SettingsRoom.BRAIN -> BrainRoomContent(profile, viewModel, glowColor)
                        SettingsRoom.WALLPAPER -> WallpaperRoomContent(profile, viewModel, glowColor)
                        SettingsRoom.VOICE -> VoiceRoomContent(profile, viewModel, glowColor)
                        SettingsRoom.CHAT -> ChatRoomContent(profile, viewModel, glowColor, onOpenV20Html)
                        SettingsRoom.GEMINI -> GeminiRoomContent(profile, viewModel, glowColor)
                        SettingsRoom.USER -> UserRoomContent(profile, viewModel, glowColor)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun CharacterRoomContent(profile: UserProfile, viewModel: MayaViewModel, glowColor: Color) {
    val context = LocalContext.current
    val glbPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.updateGlbConfig(uri.toString(), profile.glbAutoRotate)
        }
    }

    RoomSectionCard("Hinglish + English Personality", glowColor) {
        HinglishLevel.entries.forEach { level ->
            val selected = profile.resolvedHinglishLevel() == level
            OptionRow(
                label = level.label,
                selected = selected,
                accent = glowColor,
                onClick = {
                    viewModel.updateCharacterSettings(level, profile.shortReplies, profile.alwaysSayAi)
                }
            )
        }
    }

    RoomSectionCard("Behavior Rules", glowColor) {
        ToggleRow("Short Punchy Messages", profile.shortReplies, glowColor) {
            viewModel.updateCharacterSettings(profile.resolvedHinglishLevel(), it, profile.alwaysSayAi)
        }
        ToggleRow("Always Say \"I am AI\"", profile.alwaysSayAi, glowColor) {
            viewModel.updateCharacterSettings(profile.resolvedHinglishLevel(), profile.shortReplies, it)
        }
    }

    RoomSectionCard("3D Model (westo.glb)", glowColor) {
        ToggleRow("Auto-Rotate 3D Model", profile.glbAutoRotate, glowColor) {
            viewModel.updateGlbConfig(profile.glbModelUri, it)
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { glbPicker.launch(arrayOf("*/*")) },
            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.ViewInAr, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (profile.glbModelUri.isNullOrBlank()) "Pick westo.glb File" else "Change .GLB File")
        }
    }
}

@Composable
private fun SecurityRoomContent(
    profile: UserProfile,
    viewModel: MayaViewModel,
    glowColor: Color,
    onSignOut: () -> Unit
) {
    var pinInput by remember(profile.pinCode) { mutableStateOf(profile.pinCode) }
    var lockEnabled by remember(profile.appLockEnabled) { mutableStateOf(profile.appLockEnabled) }

    RoomSectionCard("App Lock PIN Protection", glowColor) {
        ToggleRow("Require 4-Digit PIN on Launch", lockEnabled, glowColor) { enabled ->
            lockEnabled = enabled
            if (!enabled) {
                viewModel.updateSecuritySettings(false, pinInput)
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = pinInput,
            onValueChange = { pinInput = it.filter(Char::isDigit).take(4) },
            label = { Text("4-Digit Security PIN") },
            singleLine = true,
            colors = mayaTextFieldColors(glowColor),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { viewModel.updateSecuritySettings(lockEnabled, pinInput) },
            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Save Security Config")
        }
    }

    RoomSectionCard("Session & Privacy", glowColor) {
        Button(
            onClick = onSignOut,
            colors = ButtonDefaults.buttonColors(containerColor = MoodAngryRed),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Sign Out of Google Account", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BrainRoomContent(profile: UserProfile, viewModel: MayaViewModel, glowColor: Color) {
    var memoryText by remember(profile.memorySummary) { mutableStateOf(profile.memorySummary) }

    RoomSectionCard("Mood Brain Glow", glowColor) {
        MayaMood.entries.forEach { mood ->
            val moodColor = when (mood) {
                MayaMood.HAPPY -> MoodHappyPink
                MayaMood.SAD -> MoodSadBlue
                MayaMood.ANGRY -> MoodAngryRed
            }
            OptionRow(
                label = "${mood.label} = ${mood.glowName}",
                selected = profile.resolvedMood() == mood,
                accent = moodColor,
                onClick = { viewModel.updateBrainSettings(mood, profile.autoMood, memoryText) }
            )
        }
        Spacer(Modifier.height(6.dp))
        ToggleRow("Auto-Detect Mood from Chats", profile.autoMood, glowColor) {
            viewModel.updateBrainSettings(profile.resolvedMood(), it, memoryText)
        }
    }

    RoomSectionCard("Long-Term Memory", glowColor) {
        OutlinedTextField(
            value = memoryText,
            onValueChange = { memoryText = it.take(500) },
            label = { Text("What Maya remembers about you") },
            minLines = 3,
            colors = mayaTextFieldColors(glowColor),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { viewModel.updateBrainSettings(profile.resolvedMood(), profile.autoMood, memoryText) },
            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Save Brain Memory")
        }
    }
}

@Composable
private fun WallpaperRoomContent(profile: UserProfile, viewModel: MayaViewModel, glowColor: Color) {
    var sliderGlow by remember(profile.glowIntensity) { mutableFloatStateOf(profile.glowIntensity.toFloat()) }

    RoomSectionCard("Dark Neon Wallpaper Theme", glowColor) {
        MayaWallpaper.entries.forEach { wp ->
            OptionRow(
                label = "${wp.label} — ${wp.subtitle}",
                selected = profile.resolvedWallpaper() == wp,
                accent = glowColor,
                onClick = { viewModel.updateWallpaperSettings(wp, sliderGlow) }
            )
        }
    }

    RoomSectionCard("Glass Glow Intensity", glowColor) {
        Text(
            text = "Aura Brightness: ${(sliderGlow * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
        )
        Slider(
            value = sliderGlow,
            onValueChange = { sliderGlow = it },
            onValueChangeFinished = {
                viewModel.updateWallpaperSettings(profile.resolvedWallpaper(), sliderGlow)
            },
            valueRange = 0.25f..1.0f,
            colors = SliderDefaults.colors(thumbColor = glowColor, activeTrackColor = glowColor)
        )
    }
}

@Composable
private fun VoiceRoomContent(profile: UserProfile, viewModel: MayaViewModel, glowColor: Color) {
    var pitch by remember(profile.voicePitch) { mutableFloatStateOf(profile.voicePitch.toFloat()) }
    var rate by remember(profile.voiceRate) { mutableFloatStateOf(profile.voiceRate.toFloat()) }

    RoomSectionCard("Female Voice Synthesis", glowColor) {
        ToggleRow("Auto-Speak Maya Replies", profile.voiceEnabled, glowColor) {
            viewModel.updateVoiceSettings(it, pitch, rate)
        }
        Spacer(Modifier.height(8.dp))
        Text("Voice Pitch (${String.format("%.2f", pitch)})", color = TextSecondary)
        Slider(
            value = pitch,
            onValueChange = { pitch = it },
            onValueChangeFinished = { viewModel.updateVoiceSettings(profile.voiceEnabled, pitch, rate) },
            valueRange = 0.7f..1.45f,
            colors = SliderDefaults.colors(thumbColor = glowColor, activeTrackColor = glowColor)
        )
        Text("Speech Speed (${String.format("%.2f", rate)})", color = TextSecondary)
        Slider(
            value = rate,
            onValueChange = { rate = it },
            onValueChangeFinished = { viewModel.updateVoiceSettings(profile.voiceEnabled, pitch, rate) },
            valueRange = 0.7f..1.4f,
            colors = SliderDefaults.colors(thumbColor = glowColor, activeTrackColor = glowColor)
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                viewModel.speakText("Hi ${profile.displayName}! I am AI, aur main bilkul ready hoon!")
            },
            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Test Female Voice")
        }
    }
}

@Composable
private fun ChatRoomContent(
    profile: UserProfile,
    viewModel: MayaViewModel,
    glowColor: Color,
    onOpenV20Html: (Int) -> Unit
) {
    val context = LocalContext.current
    var copiedHtml by remember { mutableStateOf(false) }

    RoomSectionCard("Default Conversation Mode", glowColor) {
        MayaMode.entries.forEach { mode ->
            OptionRow(
                label = "${mode.label} — ${mode.tagline}",
                selected = profile.resolvedMode() == mode,
                accent = glowColor,
                onClick = { viewModel.setMode(mode) }
            )
        }
    }

    RoomSectionCard("V20 COOL Single-File HTML & Self-Update", glowColor) {
        Text(
            text = "Run the standalone V20 COOL HTML with browser Web Speech API mic + female TTS, or paste/replace your own single-file HTML code.",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { onOpenV20Html(1) },
            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.Code, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Open Self-Update HTML Editor")
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val html = V20CoolHtmlGenerator.loadEffectiveHtml(context, profile.displayName)
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("V20 COOL.html", html))
                copiedHtml = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.Code, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (copiedHtml) "Copied V20 COOL.html!" else "Copy V20 COOL HTML Code")
        }
    }

    RoomSectionCard("History Management", glowColor) {
        Button(
            onClick = { viewModel.clearChatHistory() },
            colors = ButtonDefaults.buttonColors(containerColor = MoodAngryRed),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.DeleteForever, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Clear All Old Talks")
        }
    }
}

@Composable
private fun GeminiRoomContent(profile: UserProfile, viewModel: MayaViewModel, glowColor: Color) {
    RoomSectionCard("Firebase AI Logic Engine", glowColor) {
        Text(
            text = "Connected via Firebase AI Logic & App Check (zero hardcoded keys).",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
        )
        Spacer(Modifier.height(8.dp))
        listOf("gemini-3.8-flash" to "Gemini 3.8 Flash (Recommended)", "gemini-3.5-flash-lite" to "Gemini 3.5 Flash-Lite (Ultra Fast)").forEach { (id, label) ->
            OptionRow(
                label = label,
                selected = profile.geminiModel == id,
                accent = glowColor,
                onClick = { viewModel.updateGeminiSettings(id, profile.activeKeySlot) }
            )
        }
    }

    RoomSectionCard("3 Keys Rotation Manager", glowColor) {
        Text(
            text = "Auto-rotates across 3 virtual inference slots on each reply to balance traffic cleanly.",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1L..3L).forEach { slot ->
                val active = profile.activeKeySlot == slot
                GlassContainer(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clickable { viewModel.updateGeminiSettings(profile.geminiModel, slot) },
                    cornerRadius = 16.dp,
                    glowColor = if (active) glowColor else null,
                    borderColor = if (active) glowColor else GlassBorder
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = if (active) glowColor else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Slot #$slot",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (active) Color.White else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val next = (profile.activeKeySlot % 3L) + 1L
                viewModel.updateGeminiSettings(profile.geminiModel, next)
            },
            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Rotate to Next Key Slot")
        }
    }
}

@Composable
private fun UserRoomContent(profile: UserProfile, viewModel: MayaViewModel, glowColor: Color) {
    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var licenseInput by remember(profile.licenseKey) { mutableStateOf(profile.licenseKey) }
    val email = Firebase.auth.currentUser?.email ?: "Signed in with Google"

    RoomSectionCard("Your Name (Maya Memory)", glowColor) {
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it.take(60) },
            label = { Text("What should Maya call you?") },
            singleLine = true,
            colors = mayaTextFieldColors(glowColor),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { viewModel.updateDisplayName(nameInput) },
            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Save My Name")
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Account: $email",
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
        )
    }

    RoomSectionCard("License: Paid Key System", glowColor) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = if (profile.licenseTier == "PRO") glowColor else TextMuted
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Current Plan: ${profile.licenseTier}",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = if (profile.licenseTier == "PRO") glowColor else Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = licenseInput,
            onValueChange = { licenseInput = it.take(40) },
            label = { Text("Enter Paid Key (e.g. MAYA-PRO-2026)") },
            singleLine = true,
            colors = mayaTextFieldColors(glowColor),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { viewModel.activateLicenseKey(licenseInput) },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Activate Paid License Key")
        }
    }
}

@Composable
private fun RoomSectionCard(
    title: String,
    glowColor: Color,
    content: @Composable () -> Unit
) {
    GlassContainer(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        borderColor = glowColor.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = glowColor,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    GlassContainer(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(50.dp)
            .clickable(onClick = onClick),
        cornerRadius = 16.dp,
        borderColor = if (selected) accent else GlassBorder,
        glowColor = if (selected) accent.copy(alpha = 0.35f) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                ),
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent
            )
        )
    }
}

@Composable
private fun mayaTextFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = GlassBorder,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextSecondary,
    cursorColor = accent
)
