package com.yourapp.tryness_ver20.data.repository

import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper

class CardRepository(private val dbHelper: DatabaseHelper) {

    fun getCardsForDeck(deckId: Long): List<Card> {
        return dbHelper.getCardsForDeck(deckId)
    }

    fun addCard(card: Card): Long {
        return dbHelper.addCard(card)
    }

    fun deleteCard(id: Long) {
        dbHelper.deleteCard(id)
    }

    fun updateCard(card: Card): Int {
        return dbHelper.updateCard(card)
    }
    
    fun getDueCardsForDeck(deckId: Long): List<Card> {
        return dbHelper.getDueCardsForDeck(deckId)
    }
}
