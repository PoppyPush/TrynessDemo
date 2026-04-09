package com.yourapp.tryness_ver20.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.repository.CardRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import com.yourapp.tryness_ver20.ui.viewmodels.BrainStormViewModel
import com.yourapp.tryness_ver20.ui.viewmodels.BrainStormViewModelFactory
import com.yourapp.tryness_ver20.ui.viewmodels.GameResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrainStormScreen(
    deckIds: LongArray,
    questionCount: Int,
    onNavigateToResult: (GameResult) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }
    val viewModel: BrainStormViewModel = viewModel(
        factory = BrainStormViewModelFactory(
            CardRepository(dbHelper),
            dbHelper,
            deckIds,
            questionCount
        )
    )
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var selectedOption by remember(uiState.currentQuestion) { mutableStateOf<String?>(null) }
    val isAnswered = selectedOption != null

    LaunchedEffect(uiState.isGameOver) {
        if (uiState.isGameOver && viewModel.finalResult != null) {
            onNavigateToResult(viewModel.finalResult!!)
        }
    }

    Scaffold(
        topBar = { 
            CenterAlignedTopAppBar(
                title = { Text("THỬ THÁCH", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Black)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(color = Color.Black)
                uiState.currentQuestion != null -> {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LivesIndicator(lives = uiState.lives)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Câu hỏi ${uiState.currentQuestionIndex} / ${uiState.totalQuestions}", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(32.dp))

                        val question = uiState.currentQuestion!!
                        Text(question.questionCard.front, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(48.dp))

                        question.options.forEach { option ->
                            val isCorrect = option == question.questionCard.back
                            val buttonColor = when {
                                !isAnswered -> Color.Black
                                isCorrect -> Color.Black 
                                selectedOption == option -> Color.Gray
                                else -> Color.LightGray
                            }
                            
                            val contentColor = if (buttonColor == Color.Black) Color.White else Color.Black

                            Button(
                                onClick = {
                                    if (isAnswered) return@Button
                                    selectedOption = option
                                    coroutineScope.launch {
                                        delay(800L)
                                        viewModel.handleAnswer(option)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = buttonColor,
                                    contentColor = contentColor,
                                    disabledContainerColor = buttonColor,
                                    disabledContentColor = contentColor
                                )
                            ) {
                                Text(option, fontWeight = FontWeight.Medium, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LivesIndicator(lives: Int) {
    Row(horizontalArrangement = Arrangement.Center) {
        repeat(10) { index ->
            if (index < lives) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp).padding(2.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp).padding(2.dp)
                )
            }
        }
    }
}
