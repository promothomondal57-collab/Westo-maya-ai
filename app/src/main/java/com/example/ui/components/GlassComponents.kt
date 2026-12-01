package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.MayaMood
import com.example.data.MayaWallpaper
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DeepPurpleDark
import com.example.ui.theme.DeepPurpleMid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassDarkFill
import com.example.ui.theme.MoodAngryRed
import com.example.ui.theme.MoodHappyPink
import com.example.ui.theme.MoodSadBlue
import com.example.ui.theme.NeonPink
import com.example.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun moodGlowColor(mood: MayaMood): Color {
    val target = when (mood) {
        MayaMood.HAPPY -> MoodHappyPink
        MayaMood.SAD -> MoodSadBlue
        MayaMood.ANGRY -> MoodAngryRed
    }
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 550),
        label = "mood_glow"
    )
    return animated
}

@Composable
fun MayaWallpaperBackdrop(
    mood: MayaMood,
    wallpaper: MayaWallpaper,
    glowIntensity: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val moodColor = moodGlowColor(mood)
    val baseColors = when (wallpaper) {
        MayaWallpaper.PURPLE_NEON -> listOf(VoidBlack, DeepPurpleDark, DeepPurpleMid.copy(alpha = 0.72f), VoidBlack)
        MayaWallpaper.MIDNIGHT_CYBER -> listOf(Color(0xFF030208), Color(0xFF0B041B), Color(0xFF14072E), Color(0xFF04020A))
        MayaWallpaper.OBSIDIAN_ROSE -> listOf(Color(0xFF0B020C), Color(0xFF1E0422), Color(0xFF2B072A), Color(0xFF070209))
        MayaWallpaper.AURORA_VIOLET -> listOf(Color(0xFF040514), Color(0xFF100A35), Color(0xFF1D0D4A), Color(0xFF050310))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(baseColors))
    ) {
        // Ambient radial mood aura halos
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topCenter = Offset(size.width * 0.5f, size.height * 0.25f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        moodColor.copy(alpha = 0.36f * glowIntensity),
                        ElectricPurple.copy(alpha = 0.14f * glowIntensity),
                        Color.Transparent
                    ),
                    center = topCenter,
                    radius = size.width * 0.78f
                ),
                center = topCenter,
                radius = size.width * 0.78f
            )
            val bottomOrb = Offset(size.width * 0.85f, size.height * 0.88f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CyberViolet.copy(alpha = 0.24f * glowIntensity),
                        Color.Transparent
                    ),
                    center = bottomOrb,
                    radius = size.width * 0.55f
                ),
                center = bottomOrb,
                radius = size.width * 0.55f
            )
        }
        content()
    }
}

@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    glowColor: Color? = null,
    borderColor: Color = GlassBorder,
    fillBrush: Brush = Brush.linearGradient(
        colors = listOf(
            Color(0x28FFFFFF),
            Color(0x10FFFFFF),
            GlassDarkFill
        )
    ),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val glowModifier = if (glowColor != null) {
        Modifier.shadow(
            elevation = 16.dp,
            shape = shape,
            ambientColor = glowColor,
            spotColor = glowColor
        )
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(glowModifier)
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, color = borderColor, shape = shape),
        content = content
    )
}

@Composable
fun Maya3DAvatarHero(
    mood: MayaMood,
    glowIntensity: Float,
    glbUri: String?,
    glbAutoRotate: Boolean,
    showGlbViewer: Boolean,
    onToggleGlbMode: () -> Unit,
    onPickGlbClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glowColor = moodGlowColor(mood)
    val infinite = rememberInfiniteTransition(label = "avatar_float")
    val floatOffset by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val ringPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_pulse"
    )

    var dragRotY by remember { mutableFloatStateOf(0f) }
    var dragRotX by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Outer luminous neon ring behind avatar
        Canvas(
            modifier = Modifier
                .size(214.dp)
                .graphicsLayer {
                    scaleX = ringPulse
                    scaleY = ringPulse
                }
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.50f * glowIntensity),
                        ElectricPurple.copy(alpha = 0.25f * glowIntensity),
                        Color.Transparent
                    )
                )
            )
        }

        // Interactive 3D Avatar Frame
        GlassContainer(
            modifier = Modifier
                .size(188.dp)
                .graphicsLayer {
                    translationY = floatOffset
                    rotationY = dragRotY
                    rotationX = dragRotX
                    cameraDistance = 14f * density
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            dragRotX = 0f
                            dragRotY = 0f
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        dragRotY = (dragRotY + dragAmount.x * 0.22f).coerceIn(-22f, 22f)
                        dragRotX = (dragRotX - dragAmount.y * 0.22f).coerceIn(-18f, 18f)
                    }
                },
            cornerRadius = 94.dp,
            glowColor = glowColor,
            borderColor = glowColor.copy(alpha = 0.85f)
        ) {
            if (showGlbViewer && !glbUri.isNullOrBlank()) {
                GlbModelWebView(
                    glbSource = glbUri,
                    autoRotate = glbAutoRotate,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_maya_avatar),
                    contentDescription = "MAYA AI 3D Avatar with neon headphones",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }

        // Compact 3D GLB Switch / Load Pill anchored bottom-right of avatar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(top = 172.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassContainer(
                modifier = Modifier
                    .clickable(onClick = {
                        if (glbUri.isNullOrBlank()) onPickGlbClick() else onToggleGlbMode()
                    }),
                cornerRadius = 16.dp,
                borderColor = glowColor.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (showGlbViewer) Icons.Rounded.AutoAwesome else Icons.Rounded.ViewInAr,
                        contentDescription = "Toggle 3D GLB Avatar",
                        tint = glowColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = when {
                            showGlbViewer -> "Portrait"
                            !glbUri.isNullOrBlank() -> "westo.glb 3D"
                            else -> "Load .GLB"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GlbModelWebView(
    glbSource: String,
    autoRotate: Boolean,
    modifier: Modifier = Modifier
) {
    val autoRotateAttr = if (autoRotate) "auto-rotate" else ""
    val html = remember(glbSource, autoRotate) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <script type="module" src="https://unpkg.com/@google/model-viewer/dist/model-viewer.min.js"></script>
          <style>
            html, body { margin:0; padding:0; width:100%; height:100%; background: transparent; overflow:hidden; }
            model-viewer { width:100%; height:100%; background: transparent; }
          </style>
        </head>
        <body>
          <model-viewer src="$glbSource" $autoRotateAttr camera-controls shadow-intensity="1" exposure="1.1"></model-viewer>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.javaScriptEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                webViewClient = WebViewClient()
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://localhost/", html, "text/html", "UTF-8", null)
        },
        modifier = modifier
    )
}

@Composable
fun VoiceWaveVisualizer(
    mood: MayaMood,
    isListening: Boolean,
    isSpeaking: Boolean,
    isGenerating: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val waveColor = moodGlowColor(mood)
    val infinite = rememberInfiniteTransition(label = "voice_wave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isListening || isSpeaking) 900 else 1900,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val statusText = when {
        isListening -> "Listening... I hear you"
        isGenerating -> "Maya is thinking..."
        isSpeaking -> "Maya is speaking..."
        else -> "Listening... I hear you"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .height(34.dp)
        ) {
            val midY = size.height / 2f
            val activeAmp = when {
                isListening -> (0.45f + amplitude * 0.55f)
                isSpeaking -> 0.8f
                isGenerating -> 0.65f
                else -> 0.34f
            }

            // Soft glowing secondary wave
            val secondaryPath = Path()
            val primaryPath = Path()
            val steps = 72
            for (i in 0..steps) {
                val x = (i.toFloat() / steps) * size.width
                val normX = (i.toFloat() / steps) * 2f - 1f
                val envelope = (1f - normX * normX).coerceAtLeast(0f)
                val y1 = midY + sin(i * 0.28f + phase) * (size.height * 0.42f * activeAmp * envelope)
                val y2 = midY + sin(i * 0.22f - phase * 1.3f) * (size.height * 0.30f * activeAmp * envelope)
                if (i == 0) {
                    primaryPath.moveTo(x, y1)
                    secondaryPath.moveTo(x, y2)
                } else {
                    primaryPath.lineTo(x, y1)
                    secondaryPath.lineTo(x, y2)
                }
            }

            drawPath(
                path = secondaryPath,
                color = ElectricPurple.copy(alpha = 0.55f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = primaryPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        waveColor.copy(alpha = 0.2f),
                        waveColor,
                        NeonPink,
                        waveColor.copy(alpha = 0.2f)
                    )
                ),
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Spacer(Modifier.height(2.dp))
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelLarge.copy(
                color = waveColor.copy(alpha = 0.95f),
                fontWeight = FontWeight.Medium
            )
        )
    }
}
