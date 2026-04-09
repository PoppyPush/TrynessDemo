package com.yourapp.tryness_ver20.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.yourapp.tryness_ver20.data.model.Deck
import com.yourapp.tryness_ver20.data.repository.DeckRepository
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import com.yourapp.tryness_ver20.service.FloatingBubbleService
import com.yourapp.tryness_ver20.ui.viewmodels.HomeUiState
import com.yourapp.tryness_ver20.ui.viewmodels.HomeViewModel
import com.yourapp.tryness_ver20.ui.viewmodels.HomeViewModelFactory
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onDeckClick: (Long, String) -> Unit, 
    onLookupClick: () -> Unit,
    onBrainStormClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(DeckRepository(DatabaseHelper(context)))
    )

    val uiState by viewModel.uiState.collectAsState(initial = HomeUiState())
    var showAddDeckDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var selectedImportUri by remember { mutableStateOf<Uri?>(null) }
    var exportContent by remember { mutableStateOf("") }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        if (Settings.canDrawOverlays(context)) {
            context.startService(Intent(context, FloatingBubbleService::class.java))
            (context as? Activity)?.moveTaskToBack(true)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    outputStream.write(exportContent.toByteArray())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImportUri = it
            showImportDialog = true
        }
    }

    if (uiState.showDeleteConfirmation) {
        val deckName = uiState.deckToDelete?.name ?: ""
        DeleteConfirmationDialog(
            onConfirm = { viewModel.onConfirmDelete() },
            onDismiss = { viewModel.onDismissDelete() },
            itemName = deckName,
            itemCount = 1
        )
    }

    if (uiState.showMultiDeleteConfirmation) {
        DeleteConfirmationDialog(
            onConfirm = { viewModel.onConfirmMultiDelete() },
            onDismiss = { viewModel.onDismissMultiDelete() },
            itemName = "các bộ thẻ đã chọn",
            itemCount = uiState.selectedDecks.size
        )
    }

    Scaffold(
        topBar = {
            if (uiState.isSelectionMode) {
                HomeSelectionTopAppBar(
                    selectedCount = uiState.selectedDecks.size,
                    onClose = { viewModel.onExitSelectionMode() },
                    onDelete = { viewModel.onDeleteSelectedDecksRequest() }
                )
            } else {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "TRYNESS", 
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 20.sp),
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        ) 
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Black
                    )
                )
            }
        },
        floatingActionButton = {
            if (!uiState.isSelectionMode) {
                Column(horizontalAlignment = Alignment.End) {
                    // Mở bong bóng - Dấu ba chấm màu đen
                    SmallFloatingActionButton(
                        onClick = {
                            if (!Settings.canDrawOverlays(context)) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                overlayPermissionLauncher.launch(intent)
                            } else {
                                context.startService(Intent(context, FloatingBubbleService::class.java))
                                (context as? Activity)?.moveTaskToBack(true)
                            }
                        },
                        modifier = Modifier.padding(bottom = 8.dp),
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ) {
                        Icon(Icons.Filled.MoreHoriz, contentDescription = "Mở bong bóng", modifier = Modifier.size(20.dp))
                    }

                    // Import - Mũi tên hướng xuống
                    SmallFloatingActionButton(
                        onClick = { importLauncher.launch("*/*") },
                        modifier = Modifier.padding(bottom = 8.dp),
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ) {
                        Icon(Icons.Filled.VerticalAlignBottom, contentDescription = "Nhập CSV", modifier = Modifier.size(20.dp))
                    }

                    // BrainStorm - Tia chớp đen
                    SmallFloatingActionButton(
                        onClick = onBrainStormClick,
                        modifier = Modifier.padding(bottom = 8.dp),
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = "Thách thức", modifier = Modifier.size(20.dp))
                    }
                    
                    // Tra cứu - Kính lúp đen
                    SmallFloatingActionButton(
                        onClick = onLookupClick,
                        modifier = Modifier.padding(bottom = 8.dp),
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Tra cứu thẻ", modifier = Modifier.size(20.dp))
                    }

                    FloatingActionButton(
                        onClick = { showAddDeckDialog = true },
                        containerColor = Color.Black,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Thêm bộ thẻ", modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            val tabs = listOf("汉语", "English", "Của tôi")
            val pagerState = rememberPagerState { tabs.size }
            val coroutineScope = rememberCoroutineScope()

            if (!uiState.isSelectionMode) {
                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                            color = MaterialTheme.colorScheme.primary,
                            height = 3.dp
                        )
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                            text = { 
                                Text(
                                    title, 
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 14.sp),
                                    fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Normal
                                ) 
                            }
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val decksToShow = when (page) {
                    0 -> uiState.hskDecks
                    1 -> uiState.ieltsDecks
                    else -> uiState.myDecks
                }
                DeckList(
                    decks = decksToShow,
                    uiState = uiState,
                    onDeckClick = { deck ->
                         if (uiState.isSelectionMode) {
                            viewModel.onDeckToggled(deck.id)
                        } else {
                            onDeckClick(deck.id, deck.name)
                        }
                    },
                    onDeckLongClick = { deck -> viewModel.onEnterSelectionMode(deck.id) },
                    onDeleteClick = { deck -> viewModel.onDeleteDeckRequest(deck) },
                    onExportClick = { deck ->
                        exportContent = viewModel.getDeckCsvContent(deck.id)
                        exportLauncher.launch("${deck.name}.csv")
                    }
                )
            }
        }
    }

    if (showAddDeckDialog) {
        AddDeckDialog(
            onDismiss = { showAddDeckDialog = false },
            onConfirm = { deckName ->
                viewModel.addDeck(deckName)
                showAddDeckDialog = false
            }
        )
    }

    if (showImportDialog) {
        ImportDeckDialog(
            onDismiss = { 
                showImportDialog = false 
                selectedImportUri = null
            },
            onConfirm = { deckName ->
                selectedImportUri?.let { uri ->
                    viewModel.importDeck(uri, deckName)
                }
                showImportDialog = false
                selectedImportUri = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DeckList(
    decks: List<Deck>,
    uiState: HomeUiState,
    onDeckClick: (Deck) -> Unit,
    onDeckLongClick: (Deck) -> Unit,
    onDeleteClick: (Deck) -> Unit,
    onExportClick: (Deck) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Bộ sưu tập",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "${decks.size}",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp, start = 16.dp, end = 16.dp)
        ) {
            items(decks) { deck ->
                val isSelected = uiState.selectedDecks.contains(deck.id)
                
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .combinedClickable(
                            onClick = { onDeckClick(deck) },
                            onLongClick = { onDeckLongClick(deck) }
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                deck.name, 
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${deck.cardCount} thẻ", 
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!uiState.isSelectionMode) {
                            Row {
                                IconButton(onClick = { onExportClick(deck) }) {
                                    Icon(Icons.Filled.Share, contentDescription = "Xuất", modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { onDeleteClick(deck) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Xóa", modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeSelectionTopAppBar(selectedCount: Int, onClose: () -> Unit, onDelete: () -> Unit) {
    TopAppBar(
        title = { Text("$selectedCount mục đã chọn", style = MaterialTheme.typography.titleLarge) },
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
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

@Composable
private fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    itemName: String,
    itemCount: Int
) {
    val text = if (itemCount == 1) {
        "Bạn có chắc chắn muốn xóa \"$itemName\"?"
    } else {
        "Bạn có chắc chắn muốn xóa $itemCount mục?"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) },
        text = { Text(text) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
            ) { Text("XÓA", color = Color.Red, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("HỦY", color = MaterialTheme.colorScheme.onSurface) }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun AddDeckDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bộ thẻ mới", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Tên bộ thẻ") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text) },
                shape = RoundedCornerShape(12.dp)
            ) { Text("Tạo") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun ImportDeckDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nhập bộ thẻ", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Nhập tên cho bộ thẻ được nhập:", modifier = Modifier.padding(bottom = 8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Tên bộ thẻ") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text) },
                shape = RoundedCornerShape(12.dp)
            ) { Text("Nhập") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
