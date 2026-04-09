package com.yourapp.tryness_ver20.ui.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.yourapp.tryness_ver20.data.model.Deck
import com.yourapp.tryness_ver20.data.repository.DeckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val hskDecks: List<Deck> = emptyList(),
    val ieltsDecks: List<Deck> = emptyList(),
    val myDecks: List<Deck> = emptyList(),
    // For single deletion
    val showDeleteConfirmation: Boolean = false,
    val deckToDelete: Deck? = null,
    // For multi-deletion
    val showMultiDeleteConfirmation: Boolean = false,
    val isSelectionMode: Boolean = false,
    val selectedDecks: Set<Long> = emptySet()
)

class HomeViewModel(private val deckRepository: DeckRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadDecks()
    }

    fun loadDecks() {
        val allDecks = deckRepository.getAllDecks()
        _uiState.update {
            it.copy(
                hskDecks = allDecks.filter { deck -> deck.name.contains("Tiếng Trung", ignoreCase = true) },
                ieltsDecks = allDecks.filter { deck -> deck.name.contains("Tiếng Anh", ignoreCase = true) },
                myDecks = allDecks.filter { deck ->
                    !deck.name.contains("Tiếng Trung", ignoreCase = true) && !deck.name.contains("Tiếng Anh", ignoreCase = true)
                }
            )
        }
    }

    fun addDeck(name: String) {
        if (name.isNotBlank()) {
            deckRepository.addDeck(Deck(name = name))
            loadDecks()
        }
    }

    fun importDeck(uri: Uri, name: String) {
        deckRepository.importDeck(uri, name)
        loadDecks()
    }

    // --- Single Delete ---
    fun onDeleteDeckRequest(deck: Deck) {
        _uiState.update { it.copy(showDeleteConfirmation = true, deckToDelete = deck) }
    }

    fun onConfirmDelete() {
        _uiState.value.deckToDelete?.let { deck ->
            deckRepository.deleteDeck(deck.id)
        }
        _uiState.update { it.copy(showDeleteConfirmation = false, deckToDelete = null) }
        loadDecks()
    }

    fun onDismissDelete() {
        _uiState.update { it.copy(showDeleteConfirmation = false, deckToDelete = null) }
    }

    // --- Multi-Selection & Deletion Logic ---
    fun onEnterSelectionMode(initialDeckId: Long) {
        _uiState.update { it.copy(isSelectionMode = true, selectedDecks = setOf(initialDeckId)) }
    }

    fun onExitSelectionMode() {
        _uiState.update { it.copy(isSelectionMode = false, selectedDecks = emptySet()) }
    }

    fun onDeckToggled(deckId: Long) {
        val currentSelected = _uiState.value.selectedDecks
        val newSelected = if (currentSelected.contains(deckId)) currentSelected - deckId else currentSelected + deckId

        if (newSelected.isEmpty()) {
            onExitSelectionMode()
        } else {
            _uiState.update { it.copy(selectedDecks = newSelected) }
        }
    }

    fun onDeleteSelectedDecksRequest() {
        _uiState.update { it.copy(showMultiDeleteConfirmation = true) }
    }

    fun onConfirmMultiDelete() {
        _uiState.value.selectedDecks.forEach { deckId ->
            deckRepository.deleteDeck(deckId)
        }
        _uiState.update { it.copy(showMultiDeleteConfirmation = false) }
        onExitSelectionMode()
        loadDecks()
    }

    fun onDismissMultiDelete() {
        _uiState.update { it.copy(showMultiDeleteConfirmation = false) }
    }

    fun getDeckCsvContent(deckId: Long): String {
        val cards = deckRepository.getCardsForDeck(deckId)
        return cards.joinToString("\n") { "${it.front},${it.back}" }
    }
}

class HomeViewModelFactory(private val repository: DeckRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
