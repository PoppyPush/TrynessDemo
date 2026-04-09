package com.yourapp.tryness_ver20.ui.viewmodels

import com.yourapp.tryness_ver20.data.model.Card

/**
 * Data class to hold the results of a game session (Practice or BrainStorm).
 */
data class GameResult(
    val mode: String, // "Practice" or "BrainStorm"
    val correctAnswers: Int,
    val totalQuestions: Int,
    val averageTimePerQuestion: Float, // in seconds
    val strugglingCards: List<Card> = emptyList() // Only for BrainStorm mode
)
