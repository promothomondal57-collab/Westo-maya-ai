package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MayaMood
import com.example.data.MayaWallpaper
import com.example.ui.components.GlassContainer
import com.example.ui.components.MayaWallpaperBackdrop
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MoodAngryRed
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextSecondary

@Composable
fun PinLockScreen(
    displayName: String,
    onSubmitPin: (String) -> Boolean
) {
    var entered by remember { mutableStateOf("") }
    var wrongPin by remember { mutableStateOf(false) }

    MayaWallpaperBackdrop(
        mood = MayaMood.HAPPY,
        wallpaper = MayaWallpaper.PURPLE_NEON,
        glowIntensity = 0.85f
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp),
                cornerRadius = 32.dp,
                glowColor = NeonPink,
                borderColor = NeonPink.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Security Lock",
                        tint = NeonPink,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "MAYA SECURITY",
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                    Text(
                        text = "Hey $displayName, enter your 4-digit PIN",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Text(
                        text = "● ".repeat(entered.length) + "○ ".repeat(4 - entered.length),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = if (wrongPin) MoodAngryRed else NeonPink
                        )
                    )
                    if (wrongPin) {
                        Text(
                            text = "Incorrect PIN. Try again.",
                            style = MaterialTheme.typography.labelSmall.copy(color = MoodAngryRed)
                        )
                    }

                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("C", "0", "<")
                    )
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { key ->
                                GlassContainer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clickable {
                                            wrongPin = false
                                            when (key) {
                                                "C" -> entered = ""
                                                "<" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                                else -> {
                                                    if (entered.length < 4) {
                                                        val next = entered + key
                                                        entered = next
                                                        if (next.length == 4) {
                                                            if (!onSubmitPin(next)) {
                                                                wrongPin = true
                                                                entered = ""
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    cornerRadius = 18.dp,
                                    borderColor = GlassBorder
                                ) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        if (key == "<") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                contentDescription = "Backspace",
                                                tint = Color.White
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}
