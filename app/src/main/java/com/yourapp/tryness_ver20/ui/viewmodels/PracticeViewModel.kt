package com.yourapp.tryness_ver20.ui.viewmodels

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.repository.CardRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeQuestion(
    val questionCard: Card,
    val options: List<String>
)

data class PracticeUiState(
    val isLoading: Boolean = true,
    val hasEnoughCards: Boolean = true,
    val currentQuestion: PracticeQuestion? = null,
    val progress: Float = 0f,
    val streak: Int = 0,
    val isSessionFinished: Boolean = false
)

class PracticeViewModel(
    private val cardRepository: CardRepository,
    private val dbHelper: DatabaseHelper, // Added dbHelper to log results
    private val deckId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState = _uiState.asStateFlow()

    private var allCards: List<Card> = emptyList()
    private var correctAnswersCount = mutableMapOf<Long, Int>()
    private val requiredCorrectAnswers = 2

    private var sessionStartTime: Long = 0L
    private var questionsAnswered: Int = 0
    var finalResult: GameResult? = null
        private set

    init {
        initializePracticeSession()
    }

    private fun initializePracticeSession() {
        viewModelScope.launch {
            allCards = cardRepository.getCardsForDeck(deckId)
            if (allCards.size < 4) {
                _uiState.update { it.copy(isLoading = false, hasEnoughCards = false) }
                return@launch
            }
            allCards.forEach { correctAnswersCount[it.id] = 0 }
            sessionStartTime = SystemClock.elapsedRealtime()
            generateNextQuestion()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun handleAnswer(selectedOption: String) {
        val currentQuestion = _uiState.value.currentQuestion ?: return
        val isCorrect = selectedOption == currentQuestion.questionCard.back

        questionsAnswered++

        // Log the result for statistics
        dbHelper.logPracticeResult(currentQuestion.questionCard.id, isCorrect)

        if (isCorrect) {
            val cardId = currentQuestion.questionCard.id
            correctAnswersCount[cardId] = (correctAnswersCount[cardId] ?: 0) + 1
            _uiState.update { it.copy(streak = it.streak + 1) }
        } else {
            _uiState.update { it.copy(streak = 0) }
        }

        updateProgress()
        generateNextQuestion()
    }

    private fun generateNextQuestion() {
        val cardsToPractice = allCards.filter { (correctAnswersCount[it.id] ?: 0) < requiredCorrectAnswers }

        if (cardsToPractice.isEmpty()) {
            finishSession()
            return
        }

        val questionCard = cardsToPractice.random()
        val otherCards = allCards.filter { it.id != questionCard.id }.shuffled().take(3)
        val options = (otherCards.map { it.back } + questionCard.back).shuffled()

        _uiState.update { it.copy(currentQuestion = PracticeQuestion(questionCard, options)) }
    }

    private fun updateProgress() {
        val totalCorrectAnswers = correctAnswersCount.values.sum()
        val totalRequired = allCards.size * requiredCorrectAnswers
        val progress = if (totalRequired > 0) totalCorrectAnswers.toFloat() / totalRequired else 0f
        _uiState.update { it.copy(progress = progress) }
    }

    private fun finishSession() {
        val totalTime = (SystemClock.elapsedRealtime() - sessionStartTime) / 1000f
        val avgTime = if (questionsAnswered > 0) totalTime / questionsAnswered else 0f
        val correctCount = correctAnswersCount.values.sum()

        finalResult = GameResult(
            mode = "Practice",
            correctAnswers = correctCount,
            totalQuestions = questionsAnswered,
            averageTimePerQuestion = avgTime
        )

        _uiState.update { it.copy(isSessionFinished = true) }
    }
}

class PracticeViewModelFactory(
    private val repository: CardRepository, 
    private val dbHelper: DatabaseHelper, 
    private val deckId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PracticeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PracticeViewModel(repository, dbHelper, deckId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
