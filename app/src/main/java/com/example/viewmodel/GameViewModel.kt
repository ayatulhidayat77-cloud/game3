package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundAndSpeechManager
import com.example.data.CustomMaterialRepository
import com.example.data.LearnerProgressRepository
import com.example.domain.QuestionGenerator
import com.example.model.AgeTier
import com.example.model.ChildProfileKey
import com.example.model.CustomMaterial
import com.example.model.LanguageChoice
import com.example.model.LearnerProgress
import com.example.model.LearningWorld
import com.example.model.MaterialCategory
import com.example.model.QuizQuestion
import com.example.model.SubjectStats
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object Quiz : AppScreen
    data object Summary : AppScreen
    data object Arcade : AppScreen
    data object Islamic : AppScreen
    data object ParentTeacher : AppScreen
    data object Puzzle : AppScreen
}

sealed interface ProfilesUiState {
    data object Loading : ProfilesUiState
    data class Success(val profiles: Map<ChildProfileKey, LearnerProgress>) : ProfilesUiState
    data class Error(val message: String) : ProfilesUiState
}

sealed interface CustomMaterialsUiState {
    data object Loading : CustomMaterialsUiState
    data class Success(val materials: List<CustomMaterial>) : CustomMaterialsUiState
    data class Error(val message: String) : CustomMaterialsUiState
}

data class QuizSessionState(
    val world: LearningWorld = LearningWorld.TAMBAH,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val showReasoning: Boolean = false,
    val roundCorrectCount: Int = 0,
    val roundStarsEarned: Int = 0,
    val currentStreak: Int = 0,
    val wrongShakeCounter: Int = 0,
    val celebrationCounter: Int = 0,
    val isCustomMaterialsQuiz: Boolean = false
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
    val totalQuestions: Int
        get() = questions.size
    val isLastQuestion: Boolean
        get() = currentIndex >= questions.lastIndex
}

data class GameUiState(
    val screen: AppScreen = AppScreen.Home,
    val activeProfile: ChildProfileKey = ChildProfileKey.ALI,
    val activeAgeTier: AgeTier = AgeTier.TUNAS,
    val activeLanguage: LanguageChoice = LanguageChoice.ALL,
    val isMuted: Boolean = false,
    val showReportDialog: Boolean = false,
    val showResetConfirmDialog: Boolean = false,
    val isSavingMaterial: Boolean = false,
    val quiz: QuizSessionState = QuizSessionState(),
    val snackbarMessage: String? = null
)

class GameViewModel(
    private val repository: LearnerProgressRepository,
    private val customMaterialRepository: CustomMaterialRepository,
    private val currentUserId: String,
    private val soundManager: SoundAndSpeechManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val profilesState: StateFlow<ProfilesUiState> = repository.observeProfiles(currentUserId)
        .map<Map<ChildProfileKey, LearnerProgress>, ProfilesUiState> { ProfilesUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing learner profiles", rootError)
            emit(ProfilesUiState.Error(rootError.localizedMessage ?: "Gagal memuat progres belajar"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ProfilesUiState.Loading
        )

    val customMaterialsState: StateFlow<CustomMaterialsUiState> =
        customMaterialRepository.observeMaterials(currentUserId)
            .map<List<CustomMaterial>, CustomMaterialsUiState> { CustomMaterialsUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing custom materials", rootError)
                emit(CustomMaterialsUiState.Error(rootError.localizedMessage ?: "Gagal memuat materi orang tua/guru"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CustomMaterialsUiState.Loading
            )

    private fun currentProfilesMap(): Map<ChildProfileKey, LearnerProgress> {
        return when (val state = profilesState.value) {
            is ProfilesUiState.Success -> state.profiles
            else -> ChildProfileKey.entries.associateWith { LearnerProgress(it) }
        }
    }

    fun getActiveProgress(profiles: Map<ChildProfileKey, LearnerProgress>): LearnerProgress {
        val key = _uiState.value.activeProfile
        return profiles[key] ?: LearnerProgress(profileKey = key)
    }

    fun selectProfile(profileKey: ChildProfileKey) {
        soundManager.playClick()
        val savedTier = currentProfilesMap()[profileKey]?.lastAgeTier ?: _uiState.value.activeAgeTier
        _uiState.update {
            it.copy(
                activeProfile = profileKey,
                activeAgeTier = savedTier
            )
        }
    }

    fun selectAgeTier(ageTier: AgeTier) {
        soundManager.playClick()
        val activeProfile = _uiState.value.activeProfile
        _uiState.update { it.copy(activeAgeTier = ageTier) }
        viewModelScope.launch {
            repository.updateAgeTier(currentUserId, activeProfile, ageTier)
        }
    }

    fun selectLanguageAndStart(language: LanguageChoice) {
        _uiState.update { it.copy(activeLanguage = language) }
        startWorldQuiz(LearningWorld.BAHASA)
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        soundManager.isMuted = nextMuted
        if (nextMuted) {
            soundManager.stopSpeech()
        } else {
            soundManager.playClick()
        }
        _uiState.update { it.copy(isMuted = nextMuted) }
    }

    fun speakText(text: String) {
        soundManager.speak(text, _uiState.value.activeAgeTier)
    }

    fun speakInLanguage(text: String, localeTag: String) {
        soundManager.speakInLanguage(text, localeTag, _uiState.value.activeAgeTier)
    }

    fun stopSpeech() = soundManager.stopSpeech()
    fun playClick() = soundManager.playClick()
    fun playPop() = soundManager.playPop()
    fun playCorrect() = soundManager.playCorrect()
    fun playWrong() = soundManager.playWrong()
    fun playFanfare() = soundManager.playFanfare()

    fun startWorldQuiz(world: LearningWorld) {
        soundManager.playClick()
        val ageTier = _uiState.value.activeAgeTier
        val activeLang = _uiState.value.activeLanguage
        val questions = QuestionGenerator.generateRound(
            world = world,
            ageTier = ageTier,
            count = 5,
            languageChoice = activeLang
        )
        val first = questions.firstOrNull()
        _uiState.update {
            it.copy(
                screen = AppScreen.Quiz,
                quiz = QuizSessionState(
                    world = world,
                    questions = questions,
                    currentIndex = 0,
                    showReasoning = ageTier == AgeTier.TUNAS || world == LearningWorld.BAHASA,
                    isCustomMaterialsQuiz = false
                )
            )
        }
        if (first != null) {
            soundManager.speak(first.speakText, ageTier)
        }
    }

    fun startCustomMaterialsQuiz(materials: List<CustomMaterial>) {
        if (materials.isEmpty()) {
            _uiState.update {
                it.copy(snackbarMessage = "Belum ada materi. Tambahkan dulu di Menu Orang Tua / Guru.")
            }
            return
        }
        soundManager.playClick()
        val ageTier = _uiState.value.activeAgeTier
        val questions = materials.shuffled().map { it.toQuizQuestion() }
        val first = questions.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                screen = AppScreen.Quiz,
                quiz = QuizSessionState(
                    world = first.world,
                    questions = questions,
                    currentIndex = 0,
                    showReasoning = false,
                    isCustomMaterialsQuiz = true
                )
            )
        }
        soundManager.speak(first.speakText, ageTier)
    }

    fun replayCurrentQuiz() {
        val quiz = _uiState.value.quiz
        if (quiz.isCustomMaterialsQuiz) {
            val materials = (customMaterialsState.value as? CustomMaterialsUiState.Success)?.materials.orEmpty()
            if (materials.isNotEmpty()) {
                startCustomMaterialsQuiz(materials)
            } else {
                navigateHome()
            }
        } else {
            startWorldQuiz(quiz.world)
        }
    }

    fun toggleReasoningBox() {
        soundManager.playClick()
        _uiState.update { state ->
            state.copy(quiz = state.quiz.copy(showReasoning = !state.quiz.showReasoning))
        }
    }

    fun submitAnswer(option: String) {
        val currentState = _uiState.value
        val quiz = currentState.quiz
        val question = quiz.currentQuestion ?: return
        if (quiz.isAnswered) return

        val isCorrect = option == question.correctAnswer
        val newStreak = if (isCorrect) quiz.currentStreak + 1 else 0
        val earnedStars = if (isCorrect) 1 else 0

        if (isCorrect) {
            soundManager.playCorrect()
            val praises = listOf("Hebat sekali!", "Pintar!", "Benar sekali!", "Keren!")
            soundManager.speak(praises.random(), currentState.activeAgeTier)
        } else {
            soundManager.playWrong()
            soundManager.speak(
                "Belum tepat, yuk lihat cara nalarnya! ${question.explanation}",
                currentState.activeAgeTier
            )
        }

        _uiState.update { state ->
            state.copy(
                quiz = state.quiz.copy(
                    selectedOption = option,
                    isAnswered = true,
                    isCorrect = isCorrect,
                    showReasoning = if (!isCorrect) true else state.quiz.showReasoning,
                    roundCorrectCount = state.quiz.roundCorrectCount + if (isCorrect) 1 else 0,
                    roundStarsEarned = state.quiz.roundStarsEarned + earnedStars,
                    currentStreak = newStreak,
                    wrongShakeCounter = if (!isCorrect) state.quiz.wrongShakeCounter + 1 else state.quiz.wrongShakeCounter,
                    celebrationCounter = if (isCorrect) state.quiz.celebrationCounter + 1 else state.quiz.celebrationCounter
                )
            )
        }

        val currentProgress = getActiveProgress(currentProfilesMap())
        val prevStats = currentProgress.statsFor(question.world)
        val updatedWorldStats = SubjectStats(
            correct = prevStats.correct + if (isCorrect) 1 else 0,
            total = prevStats.total + 1
        )
        val updatedProgress = currentProgress.copy(
            stars = currentProgress.stars + earnedStars,
            bestStreak = maxOf(currentProgress.bestStreak, newStreak),
            statsByWorld = currentProgress.statsByWorld + (question.world to updatedWorldStats),
            lastAgeTier = currentState.activeAgeTier
        )

        persistProgress(updatedProgress)
    }

    fun nextQuestionOrFinish() {
        soundManager.stopSpeech()
        soundManager.playClick()
        val state = _uiState.value
        val quiz = state.quiz
        if (!quiz.isLastQuestion) {
            val nextIdx = quiz.currentIndex + 1
            val nextQ = quiz.questions.getOrNull(nextIdx)
            _uiState.update {
                it.copy(
                    quiz = it.quiz.copy(
                        currentIndex = nextIdx,
                        selectedOption = null,
                        isAnswered = false,
                        isCorrect = false,
                        showReasoning = !quiz.isCustomMaterialsQuiz &&
                            (it.activeAgeTier == AgeTier.TUNAS || quiz.world == LearningWorld.BAHASA)
                    )
                )
            }
            if (nextQ != null) {
                soundManager.speak(nextQ.speakText, state.activeAgeTier)
            }
        } else {
            val perfectBonus = if (quiz.roundCorrectCount == quiz.totalQuestions && quiz.totalQuestions > 0) 2 else 0
            if (perfectBonus > 0) {
                val currentProgress = getActiveProgress(currentProfilesMap())
                persistProgress(
                    currentProgress.copy(
                        stars = currentProgress.stars + perfectBonus,
                        lastAgeTier = state.activeAgeTier
                    )
                )
            }
            soundManager.playFanfare()
            val profileName = state.activeProfile.displayName
            val totalStarsRound = quiz.roundStarsEarned + perfectBonus
            soundManager.speak(
                "Selamat $profileName! Kamu menjawab benar ${quiz.roundCorrectCount} dari ${quiz.totalQuestions} soal dan mendapat $totalStarsRound bintang!",
                state.activeAgeTier
            )
            _uiState.update {
                it.copy(
                    screen = AppScreen.Summary,
                    quiz = it.quiz.copy(
                        roundStarsEarned = totalStarsRound,
                        celebrationCounter = it.quiz.celebrationCounter + 1
                    )
                )
            }
        }
    }

    fun openArcade() {
        soundManager.stopSpeech()
        soundManager.playClick()
        _uiState.update { it.copy(screen = AppScreen.Arcade) }
    }

    fun openIslamicMenu() {
        soundManager.stopSpeech()
        soundManager.playClick()
        _uiState.update { it.copy(screen = AppScreen.Islamic) }
    }

    fun openParentTeacherMenu() {
        soundManager.stopSpeech()
        soundManager.playClick()
        _uiState.update { it.copy(screen = AppScreen.ParentTeacher) }
    }

    fun openPuzzleMenu() {
        soundManager.stopSpeech()
        soundManager.playClick()
        _uiState.update { it.copy(screen = AppScreen.Puzzle) }
    }

    fun recordArcadeFinished(score: Int, correctPops: Int) {
        val earnedStars = (correctPops / 2).coerceAtLeast(if (score >= 10) 1 else 0)
        val currentProgress = getActiveProgress(currentProfilesMap())
        val updated = currentProgress.copy(
            stars = currentProgress.stars + earnedStars,
            arcadeBest = maxOf(currentProgress.arcadeBest, score),
            lastAgeTier = _uiState.value.activeAgeTier
        )
        persistProgress(updated)
    }

    fun awardBonusStars(stars: Int, toastMessage: String? = null) {
        if (stars <= 0) return
        val currentProgress = getActiveProgress(currentProfilesMap())
        val updated = currentProgress.copy(
            stars = currentProgress.stars + stars,
            lastAgeTier = _uiState.value.activeAgeTier
        )
        persistProgress(updated)
        if (!toastMessage.isNullOrBlank()) {
            _uiState.update { it.copy(snackbarMessage = toastMessage) }
        }
    }

    fun addCustomMaterial(
        title: String,
        category: MaterialCategory,
        ageTier: AgeTier,
        question: String,
        correctAnswer: String,
        wrongOption1: String,
        wrongOption2: String,
        wrongOption3: String,
        explanation: String,
        onSaved: () -> Unit = {}
    ) {
        soundManager.playClick()
        _uiState.update { it.copy(isSavingMaterial = true) }
        viewModelScope.launch {
            val result = customMaterialRepository.addMaterial(
                userId = currentUserId,
                title = title,
                category = category,
                ageTier = ageTier,
                question = question,
                correctAnswer = correctAnswer,
                wrongOption1 = wrongOption1,
                wrongOption2 = wrongOption2,
                wrongOption3 = wrongOption3,
                explanation = explanation
            )
            _uiState.update { state ->
                state.copy(
                    isSavingMaterial = false,
                    snackbarMessage = if (result.isSuccess) {
                        "Materi \"$title\" berhasil disimpan!"
                    } else {
                        result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan materi. Periksa isian & koneksi."
                    }
                )
            }
            if (result.isSuccess) {
                soundManager.playCorrect()
                onSaved()
            } else {
                soundManager.playWrong()
            }
        }
    }

    fun deleteCustomMaterial(material: CustomMaterial) {
        soundManager.playClick()
        viewModelScope.launch {
            val result = customMaterialRepository.deleteMaterial(currentUserId, material.id)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (result.isSuccess) {
                        "Materi \"${material.title}\" berhasil dihapus."
                    } else {
                        "Gagal menghapus materi. Periksa koneksi internet."
                    }
                )
            }
        }
    }

    fun navigateHome() {
        soundManager.stopSpeech()
        soundManager.playClick()
        _uiState.update { it.copy(screen = AppScreen.Home) }
    }

    fun openReportDialog() {
        soundManager.playClick()
        _uiState.update { it.copy(showReportDialog = true) }
    }

    fun closeReportDialog() {
        soundManager.playClick()
        _uiState.update { it.copy(showReportDialog = false, showResetConfirmDialog = false) }
    }

    fun requestResetConfirmation() {
        soundManager.playClick()
        _uiState.update { it.copy(showResetConfirmDialog = true) }
    }

    fun cancelResetConfirmation() {
        soundManager.playClick()
        _uiState.update { it.copy(showResetConfirmDialog = false) }
    }

    fun confirmResetActiveProfile() {
        soundManager.playClick()
        val activeProfile = _uiState.value.activeProfile
        _uiState.update { it.copy(showResetConfirmDialog = false) }
        viewModelScope.launch {
            val result = repository.resetProfile(currentUserId, activeProfile)
            if (result.isFailure) {
                _uiState.update {
                    it.copy(snackbarMessage = "Gagal mereset progres. Periksa koneksi internet.")
                }
            } else {
                _uiState.update {
                    it.copy(snackbarMessage = "Progres ${activeProfile.displayName} berhasil direset.")
                }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun persistProgress(updated: LearnerProgress) {
        viewModelScope.launch {
            val result = repository.saveProgress(currentUserId, updated)
            if (result.isFailure) {
                _uiState.update {
                    it.copy(snackbarMessage = "Progres belum tersinkron ke cloud. Periksa koneksi.")
                }
            }
        }
    }

    private companion object {
        const val TAG = "GameViewModel"
    }
}
