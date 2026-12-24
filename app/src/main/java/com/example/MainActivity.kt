package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SoundAndSpeechManager
import com.example.auth.signOutUser
import com.example.data.CustomMaterialRepository
import com.example.data.LearnerProgressRepository
import com.example.model.ChildProfileKey
import com.example.model.LearnerProgress
import com.example.ui.components.TopAppHeader
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BalloonArcadeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicMemorizationScreen
import com.example.ui.screens.ParentTeacherScreen
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReportDialog
import com.example.ui.screens.SummaryScreen
import com.example.ui.theme.AliDilaSyifaTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CustomMaterialsUiState
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.ProfilesUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AliDilaSyifaTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedGameShell(currentUserId = user.uid)
        }
    }
}

@Composable
private fun AuthenticatedGameShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val soundManager = remember(context) { SoundAndSpeechManager(context) }

    DisposableEffect(soundManager) {
        onDispose { soundManager.release() }
    }

    val gameViewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GameViewModel(
                    repository = LearnerProgressRepository(db),
                    customMaterialRepository = CustomMaterialRepository(db),
                    currentUserId = currentUserId,
                    soundManager = soundManager
                )
            }
        }
    )

    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val profilesState by gameViewModel.profilesState.collectAsStateWithLifecycle()
    val customMaterialsState by gameViewModel.customMaterialsState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        gameViewModel.clearSnackbar()
    }

    val profilesMap = remember(profilesState) {
        when (val st = profilesState) {
            is ProfilesUiState.Success -> st.profiles
            else -> ChildProfileKey.entries.associateWith { LearnerProgress(it) }
        }
    }
    val customMaterialsList = remember(customMaterialsState) {
        when (val st = customMaterialsState) {
            is CustomMaterialsUiState.Success -> st.materials
            else -> emptyList()
        }
    }
    val activeProgress = profilesMap[uiState.activeProfile] ?: LearnerProgress(uiState.activeProfile)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppHeader(
                activeProfile = uiState.activeProfile,
                stars = activeProgress.stars,
                isMuted = uiState.isMuted,
                onHomeClick = { gameViewModel.navigateHome() },
                onReportClick = { gameViewModel.openReportDialog() },
                onMuteToggle = { gameViewModel.toggleMute() },
                onSignOutClick = {
                    soundManager.stopSpeech()
                    signOutUser(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (profilesState is ProfilesUiState.Error) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = (profilesState as ProfilesUiState.Error).message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (uiState.screen) {
                    AppScreen.Home -> {
                        HomeScreen(
                            activeProfile = uiState.activeProfile,
                            activeAgeTier = uiState.activeAgeTier,
                            activeLanguage = uiState.activeLanguage,
                            progress = activeProgress,
                            customMaterialsCount = customMaterialsList.size,
                            onSelectProfile = gameViewModel::selectProfile,
                            onSelectAgeTier = gameViewModel::selectAgeTier,
                            onSelectWorld = gameViewModel::startWorldQuiz,
                            onSelectLanguage = gameViewModel::selectLanguageAndStart,
                            onOpenArcade = gameViewModel::openArcade,
                            onOpenIslamic = gameViewModel::openIslamicMenu,
                            onOpenPuzzle = gameViewModel::openPuzzleMenu,
                            onOpenParentTeacher = gameViewModel::openParentTeacherMenu,
                            onPlayCustomMaterials = {
                                gameViewModel.startCustomMaterialsQuiz(customMaterialsList)
                            },
                            onOpenReport = gameViewModel::openReportDialog
                        )
                    }

                    AppScreen.Quiz -> {
                        QuizScreen(
                            quiz = uiState.quiz,
                            ageTier = uiState.activeAgeTier,
                            activeLanguage = uiState.activeLanguage,
                            onBack = gameViewModel::navigateHome,
                            onSelectLanguage = gameViewModel::selectLanguageAndStart,
                            onSpeakQuestion = gameViewModel::speakText,
                            onSpeakInLanguage = gameViewModel::speakInLanguage,
                            onToggleReasoning = gameViewModel::toggleReasoningBox,
                            onSelectOption = gameViewModel::submitAnswer,
                            onNextQuestion = gameViewModel::nextQuestionOrFinish
                        )
                    }

                    AppScreen.Summary -> {
                        SummaryScreen(
                            profile = uiState.activeProfile,
                            progress = activeProgress,
                            quiz = uiState.quiz,
                            onPlayAgain = gameViewModel::replayCurrentQuiz,
                            onBackHome = gameViewModel::navigateHome
                        )
                    }

                    AppScreen.Arcade -> {
                        BalloonArcadeScreen(
                            ageTier = uiState.activeAgeTier,
                            arcadeBest = activeProgress.arcadeBest,
                            onBack = gameViewModel::navigateHome,
                            onSpeak = gameViewModel::speakText,
                            onPopSound = gameViewModel::playPop,
                            onWrongSound = gameViewModel::playWrong,
                            onFanfare = gameViewModel::playFanfare,
                            onArcadeFinished = gameViewModel::recordArcadeFinished
                        )
                    }

                    AppScreen.Islamic -> {
                        IslamicMemorizationScreen(
                            activeProfile = uiState.activeProfile,
                            onBack = gameViewModel::navigateHome,
                            onSpeak = gameViewModel::speakText,
                            onStopSpeech = gameViewModel::stopSpeech,
                            onPlayClick = gameViewModel::playClick,
                            onPlayCorrect = gameViewModel::playCorrect,
                            onPlayWrong = gameViewModel::playWrong,
                            onPlayFanfare = gameViewModel::playFanfare,
                            onAwardStars = gameViewModel::awardBonusStars
                        )
                    }

                    AppScreen.ParentTeacher -> {
                        ParentTeacherScreen(
                            materialsState = customMaterialsState,
                            isSaving = uiState.isSavingMaterial,
                            defaultAgeTier = uiState.activeAgeTier,
                            onBack = gameViewModel::navigateHome,
                            onAddMaterial = gameViewModel::addCustomMaterial,
                            onDeleteMaterial = gameViewModel::deleteCustomMaterial,
                            onPlayMaterials = gameViewModel::startCustomMaterialsQuiz,
                            onSpeak = gameViewModel::speakText
                        )
                    }

                    AppScreen.Puzzle -> {
                        PuzzleScreen(
                            activeProfile = uiState.activeProfile,
                            onBack = gameViewModel::navigateHome,
                            onSpeak = gameViewModel::speakText,
                            onPlayClick = gameViewModel::playClick,
                            onPlayPop = gameViewModel::playPop,
                            onPlayFanfare = gameViewModel::playFanfare,
                            onAwardStars = gameViewModel::awardBonusStars
                        )
                    }
                }
            }
        }

        if (uiState.showReportDialog) {
            ReportDialog(
                profile = uiState.activeProfile,
                progress = activeProgress,
                showResetConfirm = uiState.showResetConfirmDialog,
                onDismiss = gameViewModel::closeReportDialog,
                onRequestReset = gameViewModel::requestResetConfirmation,
                onCancelReset = gameViewModel::cancelResetConfirmation,
                onConfirmReset = gameViewModel::confirmResetActiveProfile
            )
        }
    }
}
