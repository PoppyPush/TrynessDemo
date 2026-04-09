package com.yourapp.tryness_ver20.data.logic

import com.yourapp.tryness_ver20.data.model.Card
import java.util.Calendar
import kotlin.math.roundToInt

object SpacedRepetition {

    fun calculate(card: Card, quality: Int): Card {
        if (quality < 0 || quality > 5) {
            throw IllegalArgumentException("Quality must be between 0 and 5.")
        }

        val newRepetition: Int
        val newInterval: Int
        var newEfactor = card.efactor

        if (quality < 3) {
            newRepetition = 0
            newInterval = 1
        } else {
            newEfactor = (card.efactor + (0.1f - (5 - quality) * (0.08f + (5 - quality) * 0.02f))).coerceAtLeast(1.3f)
            newRepetition = card.repetition + 1
            newInterval = when (newRepetition) {
                1 -> 1
                2 -> 6
                else -> (card.interval * newEfactor).roundToInt()
            }
        }

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, newInterval)
        val newDueDate = calendar.time.time

        return card.copy(
            repetition = newRepetition,
            interval = newInterval,
            efactor = newEfactor,
            dueDate = newDueDate
        )
    }

    /**
     * Resets the card's progress to the initial state, as if it were answered "Again".
     * This is used to increase the difficulty of cards the user struggles with.
     */
    fun resetProgress(card: Card): Card {
        return calculate(card, 1) // Quality 1 corresponds to "Again"
    }
}
