package com.yourapp.tryness_ver20.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.repository.CardRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import com.yourapp.tryness_ver20.ui.viewmodels.ReviewViewModel
import com.yourapp.tryness_ver20.ui.viewmodels.ReviewViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(deckId: Long, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val viewModel: ReviewViewModel = viewModel(
        factory = ReviewViewModelFactory(CardRepository(DatabaseHelper(context)), deckId)
    )
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đang ôn tập") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.isSessionEmpty -> Text("Bộ thẻ này hiện không có thẻ nào cần ôn tập.")
                uiState.currentCard != null -> {
                    // Use a key to force recomposition when the card changes
                    key(uiState.currentCard!!.id) {
                        FlipCard(card = uiState.currentCard!!, onUpdate = viewModel::updateCardStatus)
                    }
                }
            }
        }
    }
}

@Composable
fun FlipCard(card: Card, onUpdate: (Int) -> Unit) {
    var isFlipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(targetValue = if (isFlipped) 180f else 0f, label = "")

    Box(
        modifier = Modifier
            .graphicsLayer { rotationY = rotation }
            .clickable { isFlipped = !isFlipped }
    ) {
        if (rotation < 90f) {
            FrontCard(front = card.front)
        } else {
            BackCard(
                back = card.back, 
                onUpdate = { quality ->
                    onUpdate(quality)
                    // The card will flip back automatically on recomposition
                }, 
                modifier = Modifier.graphicsLayer { rotationY = 180f })
        }
    }
}

@Composable
fun FrontCard(front: String) {
    Card(modifier = Modifier.size(300.dp, 250.dp)) { // Increased height slightly
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(front, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
fun BackCard(back: String, onUpdate: (Int) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.size(300.dp, 400.dp)) { // Increased height to fit vertical buttons
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            Text(back, style = MaterialTheme.typography.headlineMedium)
            
            // Vertical buttons with equal width
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onUpdate(1) }, modifier = Modifier.fillMaxWidth()) { Text("Học lại (Again)") }
                Button(onClick = { onUpdate(3) }, modifier = Modifier.fillMaxWidth()) { Text("Khó (Hard)") }
                Button(onClick = { onUpdate(4) }, modifier = Modifier.fillMaxWidth()) { Text("Tốt (Good)") }
                Button(onClick = { onUpdate(5) }, modifier = Modifier.fillMaxWidth()) { Text("Dễ (Easy)") }
            }
        }
    }
}
