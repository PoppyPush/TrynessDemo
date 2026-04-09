package com.yourapp.tryness_ver20.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.tryness_ver20.data.model.Deck
import com.yourapp.tryness_ver20.data.repository.DeckRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import com.yourapp.tryness_ver20.ui.viewmodels.HomeUiState
import com.yourapp.tryness_ver20.ui.viewmodels.HomeViewModel
import com.yourapp.tryness_ver20.ui.viewmodels.HomeViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrainStormSetupScreen(
    onNavigateBack: () -> Unit,
    onStartClick: (LongArray, Int) -> Unit // Added Int for question count
) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(DeckRepository(DatabaseHelper(context)))
    )

    val uiState by viewModel.uiState.collectAsState(initial = HomeUiState())
    val allDecks = (uiState.hskDecks + uiState.ieltsDecks + uiState.myDecks).distinctBy { it.id }

    var selectedDeckIds by remember { mutableStateOf(emptySet<Long>()) }
    var questionCountText by remember { mutableStateOf("60") }
    val questionCount = questionCountText.toIntOrNull() ?: 60

    val isStartEnabled = selectedDeckIds.size in 2..4 && questionCount >= 60

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cài đặt BrainStorm") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Bắt đầu") },
                icon = { Text("🚀") },
                onClick = { if (isStartEnabled) onStartClick(selectedDeckIds.toLongArray(), questionCount) },
                containerColor = if (isStartEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            Text("1. Chọn từ 2 đến 4 bộ thẻ:", style = MaterialTheme.typography.titleMedium)
            
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(allDecks) { deck ->
                    DeckSelectionRow(deck = deck, isSelected = selectedDeckIds.contains(deck.id)) {
                        selectedDeckIds = if (selectedDeckIds.contains(deck.id)) {
                            selectedDeckIds - deck.id
                        } else {
                            selectedDeckIds + deck.id
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Text("2. Số lượng câu hỏi (tối thiểu 60):", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = questionCountText,
                onValueChange = { questionCountText = it },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = questionCount < 60
            )
            if (questionCount < 60) {
                Text("Số lượng tối thiểu là 60", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            
            Spacer(modifier = Modifier.height(80.dp)) // Space for FAB
        }
    }
}

@Composable
fun DeckSelectionRow(deck: Deck, isSelected: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = isSelected, onCheckedChange = { onToggle() })
        Spacer(modifier = Modifier.width(16.dp))
        Text(deck.name)
    }
}
