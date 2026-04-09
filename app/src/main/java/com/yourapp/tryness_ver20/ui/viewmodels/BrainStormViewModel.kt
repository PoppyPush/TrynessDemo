package com.yourapp.tryness_ver20.ui.viewmodels

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yourapp.tryness_ver20.data.logic.SpacedRepetition
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.repository.CardRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrainStormUiState(
    val isLoading: Boolean = true,
    val currentQuestion: PracticeQuestion? = null,
    val lives: Int = 10,
    val isGameOver: Boolean = false,
    val totalQuestions: Int = 0,
    val currentQuestionIndex: Int = 0
)

class BrainStormViewModel(
    private val cardRepository: CardRepository, 
    private val dbHelper: DatabaseHelper, // Added to log results
    private val deckIds: LongArray,
    private val questionCount: Int // Used custom count
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrainStormUiState())
    val uiState = _uiState.asStateFlow()

    private var allCards: List<Card> = emptyList()
    private var questionQueue: ArrayDeque<Card> = ArrayDeque()
    private var incorrectlyAnsweredCards = mutableSetOf<Card>()
    private var correctlyAnsweredInSession = mutableSetOf<Long>()

    private var sessionStartTime: Long = 0L
    private var questionsAnswered: Int = 0
    var finalResult: GameResult? = null
        private set

    init {
        initializeBrainStormSession()
    }

    private fun initializeBrainStormSession() {
        viewModelScope.launch {
            val cardsFromDecks = deckIds.flatMap { cardRepository.getCardsForDeck(it) }.shuffled()
            // Ensure we take the requested count, or all if not enough
            allCards = if (cardsFromDecks.size > questionCount) cardsFromDecks.take(questionCount) else cardsFromDecks
            
            questionQueue = ArrayDeque(allCards)
            _uiState.update { it.copy(totalQuestions = questionQueue.size) }
            sessionStartTime = SystemClock.elapsedRealtime()
            generateNextQuestion()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun handleAnswer(selectedOption: String) {
        val currentQuestion = _uiState.value.currentQuestion ?: return
        val isCorrect = selectedOption == currentQuestion.questionCard.back

        questionsAnswered++
        
        // Log to database for statistics
        dbHelper.logPracticeResult(currentQuestion.questionCard.id, isCorrect)

        if (isCorrect) {
            correctlyAnsweredInSession.add(currentQuestion.questionCard.id)
        } else {
            incorrectlyAnsweredCards.add(currentQuestion.questionCard)
            val newLives = _uiState.value.lives - 1
            _uiState.update { it.copy(lives = newLives) }
            if (newLives <= 0) {
                endGame()
                return
            }
        }
        generateNextQuestion()
    }

    private fun generateNextQuestion() {
        if (questionQueue.isEmpty()) {
            endGame()
            return
        }

        val questionCard = questionQueue.removeFirst()
        val otherCards = allCards.filter { it.id != questionCard.id }.shuffled().take(3)
        val options = (otherCards.map { it.back } + questionCard.back).shuffled()

        _uiState.update { state ->
            state.copy(
                currentQuestion = PracticeQuestion(questionCard, options),
                currentQuestionIndex = state.currentQuestionIndex + 1
            )
        }
    }

    private fun getStrugglingCards(): List<Card> {
        return incorrectlyAnsweredCards.filter { !correctlyAnsweredInSession.contains(it.id) }.distinct()
    }

    private fun endGame() {
        viewModelScope.launch {
            val strugglingCards = getStrugglingCards()
            // Increase the difficulty for struggling cards to the maximum (reset progress)
            strugglingCards.forEach { card ->
                val updatedCard = SpacedRepetition.resetProgress(card)
                cardRepository.updateCard(updatedCard)
            }

            val totalTime = (SystemClock.elapsedRealtime() - sessionStartTime) / 1000f
            val avgTime = if (questionsAnswered > 0) totalTime / questionsAnswered else 0f
            val correctCount = questionsAnswered - incorrectlyAnsweredCards.size

            finalResult = GameResult(
                mode = "BrainStorm",
                correctAnswers = correctCount,
                totalQuestions = questionsAnswered,
                averageTimePerQuestion = avgTime,
                strugglingCards = strugglingCards
            )

            _uiState.update { it.copy(isGameOver = true) }
        }
    }
}

class BrainStormViewModelFactory(
    private val repository: CardRepository, 
    private val dbHelper: DatabaseHelper,
    private val deckIds: LongArray,
    private val questionCount: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BrainStormViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BrainStormViewModel(repository, dbHelper, deckIds, questionCount) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
