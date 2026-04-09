package com.yourapp.tryness_ver20.data.model

import java.util.Date

data class Card(
    val id: Long = 0,
    val deckId: Long,
    val front: String,
    val back: String,
    var interval: Int = 0,
    var repetition: Int = 0,
    var efactor: Float = 2.5f,
    var dueDate: Long = Date().time
)
