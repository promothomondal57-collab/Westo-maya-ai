package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.MayaMood

private val MayaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MayaAiTheme(
    mood: MayaMood = MayaMood.HAPPY,
    content: @Composable () -> Unit
) {
    val moodAccent = when (mood) {
        MayaMood.HAPPY -> MoodHappyPink
        MayaMood.SAD -> MoodSadBlue
        MayaMood.ANGRY -> MoodAngryRed
    }

    val colorScheme = darkColorScheme(
        primary = moodAccent,
        onPrimary = Color.White,
        primaryContainer = moodAccent.copy(alpha = 0.24f),
        onPrimaryContainer = TextPrimary,
        secondary = ElectricPurple,
        onSecondary = Color.White,
        secondaryContainer = CyberViolet.copy(alpha = 0.28f),
        onSecondaryContainer = TextPrimary,
        tertiary = NeonPinkBright,
        background = VoidBlack,
        onBackground = TextPrimary,
        surface = DeepVioletSurface,
        onSurface = TextPrimary,
        surfaceVariant = DeepPurpleMid,
        onSurfaceVariant = TextSecondary,
        outline = GlassBorder,
        error = MoodAngryRed
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MayaTypography,
        shapes = MayaShapes,
        content = content
    )
}
