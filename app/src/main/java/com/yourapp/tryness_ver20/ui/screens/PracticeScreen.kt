package com.yourapp.tryness_ver20.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.tryness_ver20.data.repository.CardRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import com.yourapp.tryness_ver20.ui.viewmodels.GameResult
import com.yourapp.tryness_ver20.ui.viewmodels.PracticeViewModel
import com.yourapp.tryness_ver20.ui.viewmodels.PracticeViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(deckId: Long, onNavigateToResult: (GameResult) -> Unit) {
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }
    val viewModel: PracticeViewModel = viewModel(
        factory = PracticeViewModelFactory(
            CardRepository(dbHelper),
            dbHelper,
            deckId
        )
    )
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var selectedOption by remember(uiState.currentQuestion) { mutableStateOf<String?>(null) }
    val isAnswered = selectedOption != null

    LaunchedEffect(uiState.isSessionFinished) {
        if (uiState.isSessionFinished && viewModel.finalResult != null) {
            onNavigateToResult(viewModel.finalResult!!)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "LUYỆN TẬP", 
                        fontWeight = FontWeight.Bold, 
                        color = Color.White,
                        fontSize = 20.sp
                    ) 
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Black)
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
                uiState.isLoading -> CircularProgressIndicator(color = Color.Black)
                !uiState.hasEnoughCards -> {
                    Text(
                        "Bộ thẻ này cần ít nhất 4 thẻ để luyện tập.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                uiState.currentQuestion != null -> {
                    val question = uiState.currentQuestion!!
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearProgressIndicator(
                            progress = { uiState.progress }, 
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .graphicsLayer(shape = RoundedCornerShape(4.dp), clip = true),
                            color = Color.Black,
                            trackColor = Color.LightGray.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Surface(
                            color = Color.Black,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                "Chuỗi: ${uiState.streak}" + if (uiState.streak >= 5) " 🔥" else "",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(48.dp))
                        Text(
                            question.questionCard.front, 
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(48.dp))
                        
                        question.options.forEach { option ->
                            val shakeController = remember { ShakeController() }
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
                                        if (!isCorrect) {
                                            shakeController.shake()
                                        }
                                        delay(800L) 
                                        viewModel.handleAnswer(option)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .height(56.dp)
                                    .then(shakeController.shakeModifier()),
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

class ShakeController {
    private val animatable = Animatable(0f)

    suspend fun shake() {
        animatable.animateTo(0f)
        animatable.animateTo(10f, tween(50, easing = LinearEasing))
        animatable.animateTo(-10f, tween(50, easing = LinearEasing))
        animatable.animateTo(5f, tween(50, easing = LinearEasing))
        animatable.animateTo(-5f, tween(50, easing = LinearEasing))
        animatable.animateTo(0f, tween(50, easing = LinearEasing))
    }

    fun shakeModifier(): Modifier {
        return Modifier
            .graphicsLayer(translationX = animatable.value)
            .clipToBounds()
    }
}
