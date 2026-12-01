package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SettingsRoom
import com.example.data.UserProfile
import com.example.ui.components.GlassContainer
import com.example.ui.components.MayaWallpaperBackdrop
import com.example.ui.components.moodGlowColor
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsHubScreen(
    profile: UserProfile,
    onSelectRoom: (SettingsRoom) -> Unit,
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
                            .testTag("settings_back_button"),
                        cornerRadius = 16.dp,
                        borderColor = glowColor.copy(alpha = 0.5f)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Maya",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "SETTINGS ROOMS",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = glowColor,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "8 Full-Page Control Rooms",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(SettingsRoom.entries, key = { it.name }) { room ->
                        GlassContainer(
                            modifier = Modifier
                                .height(136.dp)
                                .clickable { onSelectRoom(room) }
                                .testTag("room_${room.name.lowercase()}"),
                            cornerRadius = 24.dp,
                            glowColor = glowColor.copy(alpha = 0.35f),
                            borderColor = glowColor.copy(alpha = 0.45f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    imageVector = roomIcon(room),
                                    contentDescription = room.title,
                                    tint = glowColor,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column {
                                    Text(
                                        text = room.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = room.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun roomIcon(room: SettingsRoom): ImageVector = when (room) {
    SettingsRoom.CHARACTER -> Icons.Rounded.Face
    SettingsRoom.SECURITY -> Icons.Rounded.Security
    SettingsRoom.BRAIN -> Icons.Rounded.Psychology
    SettingsRoom.WALLPAPER -> Icons.Rounded.Wallpaper
    SettingsRoom.VOICE -> Icons.Rounded.RecordVoiceOver
    SettingsRoom.CHAT -> Icons.AutoMirrored.Rounded.Chat
    SettingsRoom.GEMINI -> Icons.Rounded.AutoAwesome
    SettingsRoom.USER -> Icons.Rounded.Person
}
