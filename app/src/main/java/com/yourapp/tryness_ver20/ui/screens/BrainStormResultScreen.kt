package com.yourapp.tryness_ver20.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yourapp.tryness_ver20.data.model.Card

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrainStormResultScreen(
    accuracy: Float,
    incorrectCards: Array<Card>,
    onDone: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("BrainStorm Results") })
        }
    ) {
        paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Challenge Over!", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Accuracy: ${String.format("%.1f", accuracy * 100)}%", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            if (incorrectCards.isNotEmpty()) {
                Text("Cards you never got right:", style = MaterialTheme.typography.titleLarge)
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(incorrectCards) { card ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp)) {
                                Text(card.front, modifier = Modifier.weight(1f))
                                Text(card.back, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                Text("Flawless Victory! You got every card right!", style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onDone) {
                Text("Back to Home")
            }
        }
    }
}
