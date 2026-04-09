package com.yourapp.tryness_ver20.ui.viewmodels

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

data class DeckDetailsUiState(
    val cards: List<Card> = emptyList(),
    val recentErrors: List<Pair<Card, Int>> = emptyList(), // Added for statistics
    val showSingleDeleteConfirmation: Boolean = false,
    val showMultiDeleteConfirmation: Boolean = false,
    val showEditDialog: Boolean = false,
    val cardToDelete: Card? = null,
    val cardToEdit: Card? = null,
    val isSelectionMode: Boolean = false,
    val selectedCards: Set<Long> = emptySet()
)

class DeckDetailsViewModel(
    private val cardRepository: CardRepository,
    private val dbHelper: DatabaseHelper, // Added dbHelper
    private val deckId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeckDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val cards = cardRepository.getCardsForDeck(deckId)
            val errors = dbHelper.getRecentPracticeErrors(deckId)
            _uiState.update { it.copy(cards = cards, recentErrors = errors) }
        }
    }

    fun addCard(front: String, back: String) {
        if (front.isNotBlank() && back.isNotBlank()) {
            cardRepository.addCard(Card(deckId = deckId, front = front, back = back))
            loadData()
        }
    }

    // --- Edit Logic ---
    fun onEditCardRequest(card: Card) {
        _uiState.update { it.copy(showEditDialog = true, cardToEdit = card) }
    }

    fun onConfirmEdit(front: String, back: String) {
        _uiState.value.cardToEdit?.let { card ->
            val updatedCard = card.copy(front = front, back = back)
            cardRepository.updateCard(updatedCard)
            loadData()
        }
        onDismissEdit()
    }

    fun onDismissEdit() {
        _uiState.update { it.copy(showEditDialog = false, cardToEdit = null) }
    }

    // --- Single Delete Logic ---
    fun onDeleteCardRequest(card: Card) {
        _uiState.update { it.copy(showSingleDeleteConfirmation = true, cardToDelete = card) }
    }

    fun onConfirmDelete() {
        _uiState.value.cardToDelete?.let { card ->
            cardRepository.deleteCard(card.id)
        }
        _uiState.update { it.copy(showSingleDeleteConfirmation = false, cardToDelete = null) }
        loadData()
    }

    fun onDismissDelete() {
        _uiState.update { it.copy(showSingleDeleteConfirmation = false, cardToDelete = null) }
    }

    // --- Multi-Selection & Deletion Logic ---
    fun onEnterSelectionMode(initialCardId: Long) {
        _uiState.update { it.copy(isSelectionMode = true, selectedCards = setOf(initialCardId)) }
    }

    fun onExitSelectionMode() {
        _uiState.update { it.copy(isSelectionMode = false, selectedCards = emptySet()) }
    }

    fun onCardToggled(cardId: Long) {
        val currentSelected = _uiState.value.selectedCards
        val newSelected = if (currentSelected.contains(cardId)) currentSelected - cardId else currentSelected + cardId
        if (newSelected.isEmpty()) {
            onExitSelectionMode()
        } else {
            _uiState.update { it.copy(selectedCards = newSelected) }
        }
    }

    fun onDeleteSelectedRequest() {
        _uiState.update { it.copy(showMultiDeleteConfirmation = true) }
    }

    fun onConfirmMultiDelete() {
        _uiState.value.selectedCards.forEach { cardId ->
            cardRepository.deleteCard(cardId)
        }
        _uiState.update { it.copy(showMultiDeleteConfirmation = false) }
        onExitSelectionMode()
        loadData()
    }

    fun onDismissMultiDelete() {
        _uiState.update { it.copy(showMultiDeleteConfirmation = false) }
    }
}

class DeckDetailsViewModelFactory(
    private val repository: CardRepository,
    private val dbHelper: DatabaseHelper,
    private val deckId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DeckDetailsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DeckDetailsViewModel(repository, dbHelper, deckId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
