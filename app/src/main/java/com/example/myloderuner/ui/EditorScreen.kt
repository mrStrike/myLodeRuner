package com.example.myloderuner.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloderuner.game.GameEngine
import com.example.myloderuner.game.ProgressManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    levelId: Int? = null,
    onBack: () -> Unit,
    onPlayCustom: (Int) -> Unit
) {
    val context = LocalContext.current
    val progressManager = remember { ProgressManager(context) }

    val initialGrid = remember {
        if (levelId != null) {
            val loaded = progressManager.loadCustomLevelData(levelId)
            if (loaded != null) {
                loaded.grid.map { row ->
                    var r = row
                    while (r.length < GameEngine.GRID_W) r += " "
                    if (r.length > GameEngine.GRID_W) r = r.substring(0, GameEngine.GRID_W)
                    r.toMutableList()
                }.toMutableList()
            } else {
                MutableList(GameEngine.GRID_H) { MutableList(GameEngine.GRID_W) { ' ' } }
            }
        } else {
            MutableList(GameEngine.GRID_H) { MutableList(GameEngine.GRID_W) { ' ' } }
        }
    }

    val initialName = remember {
        if (levelId != null) {
            progressManager.loadCustomLevelData(levelId)?.name ?: "Мой уровень"
        } else {
            "Мой уровень"
        }
    }

    var grid by remember { mutableStateOf(initialGrid) }
    var levelName by remember { mutableStateOf(initialName) }
    var selectedTile by remember { mutableStateOf('#') }
    var canvasSize by remember { mutableStateOf(Size.Zero) }

    val palette = listOf('#', 'F', 'B', 'H', 'S', '-', 'G', 'E', 'P', 'X', 'T', 'I', 'O')

    fun paintCell(offset: Offset) {
        if (canvasSize.width <= 0f || canvasSize.height <= 0f) return
        val cellW = canvasSize.width / GameEngine.GRID_W
        val cellH = canvasSize.height / GameEngine.GRID_H
        val x = (offset.x / cellW).toInt()
        val y = (offset.y / cellH).toInt()
        if (x in 0 until GameEngine.GRID_W && y in 0 until GameEngine.GRID_H) {
            if (grid[y][x] != selectedTile) {
                val newGrid = grid.map { it.toMutableList() }.toMutableList()
                newGrid[y][x] = selectedTile
                grid = newGrid
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактор уровней") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val nameToSave = levelName.ifBlank { "Мой уровень" }
                        val stringGrid = grid.map { it.joinToString("") }
                        progressManager.saveCustomLevel(nameToSave, stringGrid, levelId)
                        Toast.makeText(context, "Уровень сохранен!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Сохранить")
                    }
                    IconButton(onClick = {
                        val nameToSave = levelName.ifBlank { "Мой уровень" }
                        val stringGrid = grid.map { it.joinToString("") }
                        val savedId = progressManager.saveCustomLevel(nameToSave, stringGrid, levelId)
                        onPlayCustom(savedId)
                    }) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Играть")
                    }
                }
            )
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .background(Color(0xFF121212))
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Level Name Input Bar
            OutlinedTextField(
                value = levelName,
                onValueChange = { levelName = it },
                label = { Text("Название уровня") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Grid Canvas Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(2.dp, Color.Gray)
                    .background(Color.Black)
                    .onSizeChanged { canvasSize = Size(it.width.toFloat(), it.height.toFloat()) }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedTile, canvasSize) {
                            detectTapGestures { offset ->
                                paintCell(offset)
                            }
                        }
                        .pointerInput(selectedTile, canvasSize) {
                            detectDragGestures { change, _ ->
                                paintCell(change.position)
                            }
                        }
                ) {
                    val gridW = GameEngine.GRID_W
                    val gridH = GameEngine.GRID_H
                    val cellW = size.width / gridW
                    val cellH = size.height / gridH

                    for (y in 0 until gridH) {
                        for (x in 0 until gridW) {
                            val tile = grid[y][x]
                            val left = x * cellW
                            val top = y * cellH

                            when (tile) {
                                '#' -> {
                                    drawRect(
                                        color = Color(0xFF8B4513),
                                        topLeft = Offset(left, top),
                                        size = Size(cellW, cellH)
                                    )
                                }
                                'F' -> {
                                    // False Brick with Fine 1-Pixel Gray Dots
                                    drawRect(
                                        color = Color(0xFF8B4513),
                                        topLeft = Offset(left, top),
                                        size = Size(cellW, cellH)
                                    )
                                    val dotColor = Color(0xFFB0BEC5)
                                    val dotR = 1.2f
                                    val specks = listOf(
                                        Offset(left + cellW * 0.15f, top + cellH * 0.2f),
                                        Offset(left + cellW * 0.35f, top + cellH * 0.15f),
                                        Offset(left + cellW * 0.7f, top + cellH * 0.22f),
                                        Offset(left + cellW * 0.12f, top + cellH * 0.5f),
                                        Offset(left + cellW * 0.45f, top + cellH * 0.48f),
                                        Offset(left + cellW * 0.82f, top + cellH * 0.52f),
                                        Offset(left + cellW * 0.25f, top + cellH * 0.78f),
                                        Offset(left + cellW * 0.6f, top + cellH * 0.82f),
                                        Offset(left + cellW * 0.88f, top + cellH * 0.8f)
                                    )
                                    for (p in specks) {
                                        drawCircle(dotColor, radius = dotR, center = p)
                                    }
                                }
                                'B' -> {
                                    drawRect(
                                        color = Color(0xFF666666),
                                        topLeft = Offset(left, top),
                                        size = Size(cellW, cellH)
                                    )
                                    drawRect(
                                        color = Color(0xFF333333),
                                        topLeft = Offset(left, top),
                                        size = Size(cellW, cellH),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                                    )
                                }
                                'H' -> {
                                    drawLine(
                                        color = Color(0xFFC0C0C0),
                                        start = Offset(left + cellW * 0.2f, top),
                                        end = Offset(left + cellW * 0.2f, top + cellH),
                                        strokeWidth = 2f
                                    )
                                    drawLine(
                                        color = Color(0xFFC0C0C0),
                                        start = Offset(left + cellW * 0.8f, top),
                                        end = Offset(left + cellW * 0.8f, top + cellH),
                                        strokeWidth = 2f
                                    )
                                }
                                'S' -> {
                                    drawLine(
                                        color = Color(0xFF00BCD4),
                                        start = Offset(left + cellW * 0.2f, top),
                                        end = Offset(left + cellW * 0.2f, top + cellH),
                                        strokeWidth = 2f
                                    )
                                    drawLine(
                                        color = Color(0xFF00BCD4),
                                        start = Offset(left + cellW * 0.8f, top),
                                        end = Offset(left + cellW * 0.8f, top + cellH),
                                        strokeWidth = 2f
                                    )
                                }
                                '-' -> {
                                    drawLine(
                                        color = Color(0xFFD2B48C),
                                        start = Offset(left, top + cellH * 0.5f),
                                        end = Offset(left + cellW, top + cellH * 0.5f),
                                        strokeWidth = 3f
                                    )
                                }
                                'G' -> {
                                    drawCircle(
                                        color = Color(0xFFFFD700),
                                        radius = cellW * 0.3f,
                                        center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                    )
                                }
                                'E' -> {
                                    drawRect(
                                        color = Color(0xFFE53935),
                                        topLeft = Offset(left + cellW * 0.2f, top + cellH * 0.1f),
                                        size = Size(cellW * 0.6f, cellH * 0.8f)
                                    )
                                }
                                'P' -> {
                                    drawRect(
                                        color = Color(0xFF1E88E5),
                                        topLeft = Offset(left + cellW * 0.2f, top + cellH * 0.1f),
                                        size = Size(cellW * 0.6f, cellH * 0.8f)
                                    )
                                }
                                'X' -> {
                                    drawRect(
                                        color = Color(0xFF00FF00),
                                        topLeft = Offset(left + cellW * 0.1f, top),
                                        size = Size(cellW * 0.8f, cellH),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                                    )
                                }
                                'T' -> {
                                    val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                    drawCircle(color = Color(0xFF9C27B0), radius = cellW * 0.35f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                    drawCircle(color = Color(0xFFE1BEE7), radius = cellW * 0.18f, center = center)
                                }
                                'I' -> {
                                    val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                    drawCircle(color = Color(0xFF0288D1), radius = cellW * 0.35f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                    drawCircle(color = Color(0xFFB3E5FC), radius = cellW * 0.18f, center = center)
                                }
                                'O' -> {
                                    val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                    drawCircle(color = Color(0xFFF57C00), radius = cellW * 0.35f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                    drawCircle(color = Color(0xFFFFE0B2), radius = cellW * 0.18f, center = center)
                                }
                            }

                            drawRect(
                                color = Color.DarkGray.copy(alpha = 0.3f),
                                topLeft = Offset(left, top),
                                size = Size(cellW, cellH),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Palette & Eraser Toolbar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Dedicated Eraser Button
                    item {
                        val isEraserSelected = selectedTile == ' '
                        Button(
                            onClick = { selectedTile = ' ' },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEraserSelected) Color(0xFFE53935) else MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(text = "🧽 Ластик", fontSize = 12.sp)
                        }
                    }

                    items(palette) { tile ->
                        val isSelected = selectedTile == tile
                        val label = when (tile) {
                            '#' -> "Кирпич (#)"
                            'F' -> "Ложный кирпич (F)"
                            'B' -> "Бетон (B)"
                            'H' -> "Лестница (H)"
                            'S' -> "Скрытая лестница (S)"
                            '-' -> "Веревка (-)"
                            'G' -> "Золото (G)"
                            'E' -> "Враг (E)"
                            'P' -> "Игрок (P)"
                            'X' -> "Выход (X)"
                            'T' -> "Телепорт T (Двусторонний)"
                            'I' -> "Вход I (Portal Blue)"
                            'O' -> "Выход O (Portal Orange)"
                            else -> "$tile"
                        }

                        Button(
                            onClick = { selectedTile = tile },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(text = label, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
