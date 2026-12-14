package com.example.game

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME,
    GAMEPLAY,
}

data class FunKidsUiState(
    val screen: AppScreen = AppScreen.HOME,
    val activeMode: GameMode = GameMode.MATCH_COLOR,
    val currentQuestion: GameQuestion? = null,
    val starScore: Int = 0,
    val streak: Int = 0,
    val roundNumber: Int = 1,
    val isMuted: Boolean = false,
    val feedback: AnswerFeedback = AnswerFeedback.Idle,
    val showParentGate: Boolean = false,
    val parentGateForAppExit: Boolean = false,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val soundManager = SoundManager(application)

    private val _uiState = MutableStateFlow(
        FunKidsUiState(
            starScore = prefs.getInt(KEY_STAR_SCORE, 0),
            isMuted = prefs.getBoolean(KEY_IS_MUTED, false),
        ),
    )
    val uiState: StateFlow<FunKidsUiState> = _uiState.asStateFlow()

    private var wrongAttemptCounter = 0
    private var advanceQuestionJob: Job? = null
    private var clearWrongJob: Job? = null

    private var lastColor: ColorItem? = null
    private var lastAnimal: AnimalItem? = null
    private var lastFruit: FruitItem? = null
    private var lastCount: Int? = null

    init {
        soundManager.setMuted(_uiState.value.isMuted)
    }

    fun startGame(mode: GameMode) {
        soundManager.playClick()
        advanceQuestionJob?.cancel()
        clearWrongJob?.cancel()
        val firstQuestion = generateQuestion(mode)
        _uiState.update {
            it.copy(
                screen = AppScreen.GAMEPLAY,
                activeMode = mode,
                currentQuestion = firstQuestion,
                roundNumber = 1,
                streak = 0,
                feedback = AnswerFeedback.Idle,
                showParentGate = false,
            )
        }
        soundManager.speakClue(firstQuestion.spokenPrompt)
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        prefs.edit().putBoolean(KEY_IS_MUTED, nextMuted).apply()
        soundManager.setMuted(nextMuted)
        if (!nextMuted) {
            soundManager.playClick()
        }
        _uiState.update { it.copy(isMuted = nextMuted) }
    }

    fun replayCurrentClue() {
        soundManager.playClick()
        _uiState.value.currentQuestion?.let { question ->
            soundManager.speakClue(question.spokenPrompt)
        }
    }

    fun onOptionSelected(optionIndex: Int) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        // Prevent double taps while celebration animation is playing
        if (state.feedback is AnswerFeedback.Correct) return

        val isCorrect = when (question) {
            is GameQuestion.ColorMatch ->
                question.options.getOrNull(optionIndex) == question.targetColor

            is GameQuestion.AnimalQuiz ->
                question.options.getOrNull(optionIndex) == question.targetAnimal

            is GameQuestion.FruitCounting ->
                question.options.getOrNull(optionIndex) == question.targetCount
        }

        if (isCorrect) {
            clearWrongJob?.cancel()
            soundManager.playYayDing()
            val newStars = state.starScore + 1
            prefs.edit().putInt(KEY_STAR_SCORE, newStars).apply()

            _uiState.update {
                it.copy(
                    starScore = newStars,
                    streak = it.streak + 1,
                    feedback = AnswerFeedback.Correct(earnedStars = 1),
                )
            }

            advanceQuestionJob?.cancel()
            advanceQuestionJob = viewModelScope.launch {
                delay(1500L)
                val nextQuestion = generateQuestion(state.activeMode)
                _uiState.update {
                    it.copy(
                        currentQuestion = nextQuestion,
                        roundNumber = it.roundNumber + 1,
                        feedback = AnswerFeedback.Idle,
                    )
                }
                soundManager.speakClue(nextQuestion.spokenPrompt)
            }
        } else {
            // Wrong answer: gentle boing, NO points lost, let kid try again
            soundManager.playBoing()
            wrongAttemptCounter += 1
            _uiState.update {
                it.copy(
                    streak = 0,
                    feedback = AnswerFeedback.Wrong(
                        wrongOptionIndex = optionIndex,
                        attemptId = wrongAttemptCounter,
                    ),
                )
            }
            clearWrongJob?.cancel()
            clearWrongJob = viewModelScope.launch {
                delay(1100L)
                _uiState.update { current ->
                    if (current.feedback is AnswerFeedback.Wrong) {
                        current.copy(feedback = AnswerFeedback.Idle)
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun requestParentGate(forAppExit: Boolean = false) {
        soundManager.playClick()
        _uiState.update {
            it.copy(
                showParentGate = true,
                parentGateForAppExit = forAppExit,
            )
        }
    }

    fun dismissParentGate() {
        soundManager.playClick()
        _uiState.update {
            it.copy(
                showParentGate = false,
                parentGateForAppExit = false,
            )
        }
    }

    fun confirmParentGateToHome() {
        soundManager.playClick()
        advanceQuestionJob?.cancel()
        clearWrongJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME,
                currentQuestion = null,
                feedback = AnswerFeedback.Idle,
                showParentGate = false,
                parentGateForAppExit = false,
            )
        }
    }

    fun onAppResumed() {
        if (!_uiState.value.isMuted) {
            soundManager.startBackgroundMusic()
        }
    }

    fun onAppPaused() {
        soundManager.pauseBackgroundMusic()
    }

    private fun generateQuestion(mode: GameMode): GameQuestion {
        return when (mode) {
            GameMode.MATCH_COLOR -> {
                val target = ColorItem.entries.filter { it != lastColor }.random()
                lastColor = target
                val distractors = ColorItem.entries.filter { it != target }.shuffled().take(2)
                val options = (listOf(target) + distractors).shuffled()
                GameQuestion.ColorMatch(targetColor = target, options = options)
            }

            GameMode.GUESS_ANIMAL -> {
                val target = AnimalItem.entries.filter { it != lastAnimal }.random()
                lastAnimal = target
                val distractors = AnimalItem.entries.filter { it != target }.shuffled().take(2)
                val options = (listOf(target) + distractors).shuffled()
                GameQuestion.AnimalQuiz(targetAnimal = target, options = options)
            }

            GameMode.COUNT_FRUITS -> {
                val fruit = FruitItem.entries.filter { it != lastFruit }.random()
                lastFruit = fruit
                val count = (1..8).filter { it != lastCount }.random()
                lastCount = count

                val distractorPool = (1..9).filter { it != count }.shuffled().take(2)
                val options = (listOf(count) + distractorPool).shuffled()
                GameQuestion.FruitCounting(
                    fruit = fruit,
                    targetCount = count,
                    options = options,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }

    private companion object {
        const val PREFS_NAME = "fun_kids_prefs"
        const val KEY_STAR_SCORE = "star_score"
        const val KEY_IS_MUTED = "is_muted"
    }
}
