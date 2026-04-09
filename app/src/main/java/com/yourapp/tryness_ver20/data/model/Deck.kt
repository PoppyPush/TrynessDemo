package com.yourapp.tryness_ver20.data.model

/**
 * Represents a deck of cards.
 * @param cardCount The number of cards in this deck. This is typically loaded with a custom query.
 */
data class Deck(
    val id: Long = 0,
    val name: String,
    val cardCount: Int = 0
)
