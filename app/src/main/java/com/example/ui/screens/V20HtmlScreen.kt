package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.UserProfile
import com.example.data.V20CoolHtmlGenerator
import com.example.ui.components.GlassContainer
import com.example.ui.components.MayaWallpaperBackdrop
import com.example.ui.components.moodGlowColor
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.TextSecondary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun V20HtmlScreen(
    profile: UserProfile,
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val mood = profile.resolvedMood()
    val glowColor = moodGlowColor(mood)

    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var htmlCode by remember(profile.displayName) {
        mutableStateOf(V20CoolHtmlGenerator.loadEffectiveHtml(context, profile.displayName))
    }
    var hasCustom by remember { mutableStateOf(V20CoolHtmlGenerator.hasCustomOverride(context)) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var webReloadKey by remember { mutableIntStateOf(0) }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val htmlFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onSuccess { loaded ->
                if (!loaded.isNullOrBlank()) {
                    htmlCode = loaded
                    statusMessage = "Loaded HTML from file. Tap Save & Launch to apply!"
                }
            }.onFailure {
                statusMessage = "Could not read selected file."
            }
        }
    }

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
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassContainer(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("v20_html_back_button"),
                        cornerRadius = 16.dp,
                        borderColor = glowColor.copy(alpha = 0.5f)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "V20 COOL • SINGLE HTML",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = glowColor,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = if (hasCustom) "Running custom self-updated HTML" else "Web Speech API + 3D westo.glb HTML",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }

                // Tab Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        0 to Pair("Live V20 COOL", Icons.Rounded.PlayArrow),
                        1 to Pair("Self-Update Code", Icons.Rounded.Code)
                    ).forEach { (idx, meta) ->
                        val active = selectedTab == idx
                        GlassContainer(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { selectedTab = idx }
                                .testTag("v20_tab_$idx"),
                            cornerRadius = 16.dp,
                            glowColor = if (active) glowColor else null,
                            borderColor = if (active) glowColor else GlassBorder
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = meta.second,
                                    contentDescription = null,
                                    tint = if (active) glowColor else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = meta.first,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = Color.White,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }

                if (statusMessage != null) {
                    GlassContainer(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = glowColor.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = statusMessage!!,
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                if (selectedTab == 0) {
                    GlassContainer(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        cornerRadius = 26.dp,
                        borderColor = glowColor.copy(alpha = 0.45f)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.allowFileAccess = true
                                    settings.allowContentAccess = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    webViewClient = WebViewClient()
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onPermissionRequest(request: PermissionRequest?) {
                                            if (request == null) return
                                            val audioNeeded = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                                            if (audioNeeded) {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    ctx,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) {
                                                    request.grant(request.resources)
                                                } else {
                                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                    request.deny()
                                                }
                                            } else {
                                                request.grant(request.resources)
                                            }
                                        }
                                    }
                                }
                            },
                            update = { webView ->
                                val tagKey = "loaded_$webReloadKey"
                                if (webView.tag != tagKey) {
                                    webView.tag = tagKey
                                    webView.loadDataWithBaseURL(
                                        "https://localhost/",
                                        htmlCode,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(26.dp))
                        )
                    }
                } else {
                    // Self-Update Code Editor
                    OutlinedTextField(
                        value = htmlCode,
                        onValueChange = { htmlCode = it },
                        label = { Text("Single-File HTML Source (V20 COOL)") },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color.White
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = glowColor,
                            unfocusedBorderColor = GlassBorder,
                            focusedLabelColor = glowColor,
                            unfocusedLabelColor = TextSecondary,
                            cursorColor = glowColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("self_update_html_editor")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                V20CoolHtmlGenerator.saveCustomHtml(context, htmlCode)
                                hasCustom = true
                                webReloadKey++
                                statusMessage = "Self-update applied!"
                                selectedTab = 0
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = glowColor),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_self_update_button")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save & Launch")
                        }

                        OutlinedButton(
                            onClick = { htmlFilePicker.launch(arrayOf("text/html", "text/plain", "*/*")) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.FileOpen, contentDescription = "Import HTML", tint = Color.White)
                        }

                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("V20_COOL.html", htmlCode))
                                statusMessage = "Copied full V20 COOL HTML to clipboard!"
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy HTML", tint = Color.White)
                        }

                        OutlinedButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "V20 COOL.html")
                                    putExtra(Intent.EXTRA_TEXT, htmlCode)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share V20 COOL HTML"))
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share HTML", tint = ElectricPurple)
                        }
                    }

                    if (hasCustom) {
                        OutlinedButton(
                            onClick = {
                                V20CoolHtmlGenerator.resetCustomHtml(context)
                                htmlCode = V20CoolHtmlGenerator.buildSingleFileHtml(profile.displayName)
                                hasCustom = false
                                webReloadKey++
                                statusMessage = "Reset to built-in V20 COOL HTML."
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = TextSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text("Reset to Default V20 COOL HTML", color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
