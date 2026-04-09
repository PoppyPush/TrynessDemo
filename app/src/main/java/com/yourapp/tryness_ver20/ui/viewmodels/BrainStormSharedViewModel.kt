package com.yourapp.tryness_ver20.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.yourapp.tryness_ver20.data.model.Card

data class BrainStormResult(val accuracy: Float, val incorrectCards: List<Card>)

class BrainStormSharedViewModel : ViewModel() {
    var result: BrainStormResult? = null
}
