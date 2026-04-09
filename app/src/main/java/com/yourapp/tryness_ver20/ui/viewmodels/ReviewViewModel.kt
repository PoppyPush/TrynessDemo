package com.yourapp.tryness_ver20.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yourapp.tryness_ver20.data.logic.SpacedRepetition
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val isLoading: Boolean = true,
    val cardsInSession: List<Card> = emptyList(),
    val currentCardIndex: Int = 0,
    val currentCard: Card? = null,
    val isSessionEmpty: Boolean = false
)

class ReviewViewModel(private val cardRepository: CardRepository, private val deckId: Long) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadAllCardsForReview()
    }

    private fun loadAllCardsForReview() {
        viewModelScope.launch {
            val allCards = cardRepository.getCardsForDeck(deckId)
            if (allCards.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, isSessionEmpty = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        cardsInSession = allCards,
                        currentCardIndex = 0,
                        currentCard = allCards[0]
                    )
                }
            }
        }
    }

    fun updateCardStatus(quality: Int) {
        val state = _uiState.value
        val cardToUpdate = state.currentCard ?: return

        viewModelScope.launch {
            // 1. Calculate the new card state and update it in the database
            val updatedCard = SpacedRepetition.calculate(cardToUpdate, quality)
            cardRepository.updateCard(updatedCard)

            // 2. Update the card in the current session list
            val updatedList = state.cardsInSession.toMutableList()
            updatedList[state.currentCardIndex] = updatedCard

            // 3. Calculate the next index, looping back to 0 if at the end
            val nextIndex = (state.currentCardIndex + 1) % state.cardsInSession.size

            // 4. Update the UI state to show the next card
            _uiState.update {
                it.copy(
                    cardsInSession = updatedList,
                    currentCardIndex = nextIndex,
                    currentCard = updatedList[nextIndex]
                )
            }
        }
    }
}

class ReviewViewModelFactory(private val repository: CardRepository, private val deckId: Long) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReviewViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReviewViewModel(repository, deckId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
