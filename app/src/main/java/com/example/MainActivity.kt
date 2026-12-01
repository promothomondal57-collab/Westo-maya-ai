package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.MayaAiService
import com.example.data.MayaMood
import com.example.data.MayaRepository
import com.example.data.MayaWallpaper
import com.example.data.SettingsRoom
import com.example.data.UserProfile
import com.example.data.VoiceController
import com.example.data.attemptAutoSignIn
import com.example.data.configureAppCheck
import com.example.data.signOut
import com.example.ui.MayaViewModel
import com.example.ui.UiState
import com.example.ui.components.MayaWallpaperBackdrop
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MayaHomeScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.SettingsRoomScreen
import com.example.ui.screens.V20HtmlScreen
import com.example.ui.theme.MayaAiTheme
import com.example.ui.theme.MoodAngryRed
import com.example.ui.theme.NeonPink
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

sealed interface AppScreenRoute {
    data object Home : AppScreenRoute
    data object SettingsHub : AppScreenRoute
    data class Room(val room: SettingsRoom) : AppScreenRoute
    data class V20Html(val initialTab: Int = 0) : AppScreenRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        setContent {
            MayaAiTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var checkingAutoSignIn by remember { mutableStateOf(auth.currentUser == null) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                checkingAutoSignIn = false
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = auth.currentUser
                    checkingAutoSignIn = false
                },
                onUnauthenticated = {
                    checkingAutoSignIn = false
                },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        if (checkingAutoSignIn) {
            MayaWallpaperBackdrop(
                mood = MayaMood.HAPPY,
                wallpaper = MayaWallpaper.PURPLE_NEON,
                glowIntensity = 0.8f
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonPink)
                }
            }
        } else {
            AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
        }
    } else {
        val uid = user.uid
        val initialName = user.displayName?.substringBefore(" ")?.ifBlank { "Friend" } ?: "Friend"
        key(uid) {
            val viewModel: MayaViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        MayaViewModel(
                            repository = MayaRepository(db),
                            aiService = MayaAiService(),
                            voiceController = VoiceController(app),
                            currentUserId = uid,
                            initialDisplayName = initialName
                        )
                    }
                }
            )
            MayaAuthenticatedRoot(
                viewModel = viewModel,
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
fun MayaAuthenticatedRoot(
    viewModel: MayaViewModel,
    onSignOut: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val voiceAmplitude by viewModel.voiceAmplitude.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()

    var currentRoute by remember { mutableStateOf<AppScreenRoute>(AppScreenRoute.Home) }

    when (val state = profileState) {
        is UiState.Loading -> {
            MayaWallpaperBackdrop(
                mood = MayaMood.HAPPY,
                wallpaper = MayaWallpaper.PURPLE_NEON,
                glowIntensity = 0.85f
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonPink)
                }
            }
        }
        is UiState.Error -> {
            MayaWallpaperBackdrop(
                mood = MayaMood.ANGRY,
                wallpaper = MayaWallpaper.PURPLE_NEON,
                glowIntensity = 0.85f
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.message, color = MoodAngryRed)
                }
            }
        }
        is UiState.Success -> {
            val profile: UserProfile = state.data
            MayaAiTheme(mood = profile.resolvedMood()) {
                if (isLocked) {
                    PinLockScreen(
                        displayName = profile.displayName,
                        onSubmitPin = viewModel::unlockWithPin
                    )
                } else {
                    when (val route = currentRoute) {
                        AppScreenRoute.Home -> {
                            MayaHomeScreen(
                                viewModel = viewModel,
                                profile = profile,
                                messagesState = messagesState,
                                inputText = inputText,
                                streamingReply = streamingReply,
                                isGenerating = isGenerating,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                voiceAmplitude = voiceAmplitude,
                                statusBanner = statusBanner,
                                onOpenSettings = { currentRoute = AppScreenRoute.SettingsHub },
                                onOpenV20Html = { tab -> currentRoute = AppScreenRoute.V20Html(tab) },
                                onSignOut = onSignOut
                            )
                        }
                        AppScreenRoute.SettingsHub -> {
                            SettingsHubScreen(
                                profile = profile,
                                onSelectRoom = { room -> currentRoute = AppScreenRoute.Room(room) },
                                onBack = { currentRoute = AppScreenRoute.Home }
                            )
                        }
                        is AppScreenRoute.Room -> {
                            SettingsRoomScreen(
                                room = route.room,
                                profile = profile,
                                viewModel = viewModel,
                                onOpenV20Html = { tab -> currentRoute = AppScreenRoute.V20Html(tab) },
                                onSignOut = onSignOut,
                                onBack = { currentRoute = AppScreenRoute.SettingsHub }
                            )
                        }
                        is AppScreenRoute.V20Html -> {
                            V20HtmlScreen(
                                profile = profile,
                                initialTab = route.initialTab,
                                onBack = { currentRoute = AppScreenRoute.Home }
                            )
                        }
                    }
                }
            }
        }
    }
}
