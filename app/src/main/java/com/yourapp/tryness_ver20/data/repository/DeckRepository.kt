package com.yourapp.tryness_ver20.data.repository

import android.net.Uri
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.model.Deck
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper

class DeckRepository(private val dbHelper: DatabaseHelper) {

    fun getAllDecks(): List<Deck> {
        return dbHelper.getAllDecks()
    }

    fun addDeck(deck: Deck): Long {
        return dbHelper.addDeck(deck)
    }

    fun deleteDeck(id: Long) {
        dbHelper.deleteDeck(id)
    }

    fun getCardCountForDeck(deckId: Long): Int {
        return dbHelper.getCardCountForDeck(deckId)
    }

    fun getCardsForDeck(deckId: Long): List<Card> {
        return dbHelper.getCardsForDeck(deckId)
    }

    fun importDeck(uri: Uri, name: String) {
        dbHelper.importDeckFromUri(uri, name)
    }
}
