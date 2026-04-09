package com.yourapp.tryness_ver20.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.repository.CardRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import com.yourapp.tryness_ver20.ui.viewmodels.DeckDetailsUiState
import com.yourapp.tryness_ver20.ui.viewmodels.DeckDetailsViewModel
import com.yourapp.tryness_ver20.ui.viewmodels.DeckDetailsViewModelFactory

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DeckDetailsScreen(
    deckId: Long,
    deckName: String,
    onNavigateBack: () -> Unit,
    onReviewClick: () -> Unit,
    onPracticeClick: () -> Unit,
    onLookupClick: () -> Unit
) {
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }
    val viewModel: DeckDetailsViewModel = viewModel(
        factory = DeckDetailsViewModelFactory(CardRepository(dbHelper), dbHelper, deckId)
    )
    val uiState by viewModel.uiState.collectAsState(initial = DeckDetailsUiState())
    var showAddCardDialog by remember { mutableStateOf(false) }
    var showErrorsHistory by remember { mutableStateOf(false) }

    if (uiState.showSingleDeleteConfirmation) {
        DeleteConfirmationDialog(
            onConfirm = { viewModel.onConfirmDelete() },
            onDismiss = { viewModel.onDismissDelete() },
            itemName = uiState.cardToDelete?.front ?: "",
            itemCount = 1
        )
    }

    if (uiState.showMultiDeleteConfirmation) {
        DeleteConfirmationDialog(
            onConfirm = { viewModel.onConfirmMultiDelete() },
            onDismiss = { viewModel.onDismissMultiDelete() },
            itemName = "các thẻ đã chọn",
            itemCount = uiState.selectedCards.size
        )
    }

    if (uiState.showEditDialog && uiState.cardToEdit != null) {
        EditCardDialog(
            card = uiState.cardToEdit!!,
            onDismiss = { viewModel.onDismissEdit() },
            onConfirm = { front, back ->
                viewModel.onConfirmEdit(front, back)
            }
        )
    }

    Scaffold(
        topBar = {
            if (uiState.isSelectionMode) {
                SelectionTopAppBar(
                    selectedCount = uiState.selectedCards.size,
                    onClose = { viewModel.onExitSelectionMode() },
                    onDelete = { viewModel.onDeleteSelectedRequest() }
                )
            } else {
                NormalTopAppBar(deckName, onNavigateBack)
            }
        },
        floatingActionButton = {
            if (!uiState.isSelectionMode) {
                Column(horizontalAlignment = Alignment.End) {
                    SmallFloatingActionButton(
                        onClick = onLookupClick,
                        modifier = Modifier.padding(bottom = 8.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Tra cứu", modifier = Modifier.size(18.dp))
                    }
                    FloatingActionButton(
                        onClick = { showAddCardDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Thêm thẻ", modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (!uiState.isSelectionMode) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onReviewClick, 
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) { 
                            Text("XEM TRƯỚC", fontWeight = FontWeight.Bold) 
                        }
                        OutlinedButton(
                            onClick = onPracticeClick, 
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) { 
                            Text("LUYỆN TẬP", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) 
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            item {
                Text(
                    "Danh sách thẻ", 
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            items(uiState.cards) { card ->
                val isSelected = uiState.selectedCards.contains(card.id)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .combinedClickable(
                            onClick = {
                                if (uiState.isSelectionMode) viewModel.onCardToggled(card.id)
                            },
                            onLongClick = { viewModel.onEnterSelectionMode(card.id) }
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(card.front, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(card.back, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!uiState.isSelectionMode) {
                            Row {
                                IconButton(onClick = { viewModel.onEditCardRequest(card) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Sửa", modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { viewModel.onDeleteCardRequest(card) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Xóa", modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (!uiState.isSelectionMode) {
                item {
                    Spacer(modifier = Modifier.height(40.dp))
                    TextButton(
                        onClick = { showErrorsHistory = !showErrorsHistory },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (showErrorsHistory) "ẨN LỊCH SỬ LỖI SAI" else "HIỆN LỊCH SỬ LỖI SAI",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (showErrorsHistory) {
                    if (uiState.recentErrors.isEmpty()) {
                        item {
                            Text("Chưa có dữ liệu lỗi sai.", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        item {
                            Text("Lỗi thường gặp", style = MaterialTheme.typography.titleMedium, color = Color.Red)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        items(uiState.recentErrors) { (card, errorCount) ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.2f))
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(card.front, fontWeight = FontWeight.Bold)
                                        Text(card.back, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Surface(
                                        color = Color.Red,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            "$errorCount", 
                                            color = Color.White, 
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }

    if (showAddCardDialog) {
        AddCardDialog(
            onDismiss = { showAddCardDialog = false },
            onConfirm = { front, back ->
                viewModel.addCard(front, back)
                showAddCardDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NormalTopAppBar(deckName: String, onNavigateBack: () -> Unit) {
    TopAppBar(
        title = { Text(deckName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionTopAppBar(selectedCount: Int, onClose: () -> Unit, onDelete: () -> Unit) {
    TopAppBar(
        title = { Text("Đã chọn $selectedCount", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Đóng")
            }
        },
        actions = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Xóa")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    )
}

@Composable
private fun DeleteConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit, itemName: String, itemCount: Int) {
    val text = if (itemCount == 1) "Bạn có chắc chắn muốn xóa \"$itemName\"?" else "Bạn có chắc chắn muốn xóa $itemCount mục?"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("XÓA", color = Color.Red, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("HỦY") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun AddCardDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm thẻ mới", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = front, 
                    onValueChange = { front = it }, 
                    label = { Text("Mặt trước") }, 
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = back, 
                    onValueChange = { back = it }, 
                    label = { Text("Mặt sau") }, 
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { 
            Button(
                onClick = { if (front.isNotBlank() && back.isNotBlank()) onConfirm(front, back) },
                shape = RoundedCornerShape(12.dp)
            ) { Text("Thêm") } 
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun EditCardDialog(card: Card, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var front by remember { mutableStateOf(card.front) }
    var back by remember { mutableStateOf(card.back) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sửa thẻ", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = front, 
                    onValueChange = { front = it }, 
                    label = { Text("Mặt trước") }, 
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = back, 
                    onValueChange = { back = it }, 
                    label = { Text("Mặt sau") }, 
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { 
            Button(
                onClick = { if (front.isNotBlank() && back.isNotBlank()) onConfirm(front, back) },
                shape = RoundedCornerShape(12.dp)
            ) { Text("Lưu") } 
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
        shape = RoundedCornerShape(24.dp)
    )
}
