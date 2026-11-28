package com.example.myloderuner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloderuner.game.ProgressManager
import com.example.myloderuner.game.levels.Levels

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelectScreen(
    onBack: () -> Unit,
    onLevelSelected: (Int) -> Unit,
    onOpenEditor: () -> Unit,
    onEditCustomLevel: (Int) -> Unit,
    onPlayCustomLevel: (Int) -> Unit
) {
    val context = LocalContext.current
    val progressManager = remember { ProgressManager(context) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Official, 1: Custom
    var customLevels by remember { mutableStateOf(progressManager.getCustomLevels()) }

    val totalLevels = Levels.totalCount()
    val unlockedLevel = progressManager.getUnlockedLevel().coerceAtMost(totalLevels - 1)
    val isAllCompleted = progressManager.isLevelCompleted(totalLevels - 1)

    val visibleLevelsCount = if (isAllCompleted) totalLevels else (unlockedLevel + 1).coerceAtMost(totalLevels)
    val visibleLevels = (0 until visibleLevelsCount).toList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Выбор уровня") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
        ) {
            // Compact, neat, centered TabRow
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier
                    .width(340.dp)
                    .align(Alignment.CenterHorizontally)
                    .height(40.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Официальные", fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        customLevels = progressManager.getCustomLevels()
                    },
                    text = { Text("Пользовательские", fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    if (isAllCompleted) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "🎉 ИГРА ПРОЙДЕНА!",
                                    color = Color(0xFFFFD700),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Все 100 уровней открыты для свободного прохождения!",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(visibleLevels) { id ->
                            val isCompleted = progressManager.isLevelCompleted(id)
                            val buttonColor = if (isCompleted) Color(0xFF388E3C) else MaterialTheme.colorScheme.primary

                            Button(
                                onClick = { onLevelSelected(id) },
                                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier
                                    .height(68.dp)
                                    .fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${id + 1}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Пройдено",
                                            tint = Color(0xFFFFD700),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = onOpenEditor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("➕ СОЗДАТЬ НОВЫЙ УРОВЕНЬ")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (customLevels.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Нет сохраненных уровней.\nСоздайте свой уровень в редакторе!",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(customLevels) { level ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = level.name,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "ID: ${level.id}",
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            IconButton(onClick = { onPlayCustomLevel(level.id) }) {
                                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Играть", tint = Color(0xFF4CAF50))
                                            }
                                            IconButton(onClick = { onEditCustomLevel(level.id) }) {
                                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Редактировать", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = {
                                                progressManager.deleteCustomLevel(level.id)
                                                customLevels = progressManager.getCustomLevels()
                                            }) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFE53935))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
