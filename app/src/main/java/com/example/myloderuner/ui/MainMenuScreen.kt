package com.example.myloderuner.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloderuner.game.GameEngine
import com.example.myloderuner.game.ProgressManager
import com.example.myloderuner.game.levels.Levels

@Composable
fun MainMenuScreen(
    onNewGame: () -> Unit,
    onResumeGame: () -> Unit,
    onRandomGame: () -> Unit,
    onSelectLevel: () -> Unit,
    onOpenEditor: () -> Unit
) {
    val context = LocalContext.current
    val progressManager = remember { ProgressManager(context) }
    var hasSavedGame by remember { mutableStateOf(progressManager.hasSavedGame()) }

    // Pick a random level background from Levels (0 to 99) for a unique background scene every launch
    val backgroundGrid = remember {
        val randomId = java.util.Random().nextInt(Levels.totalCount())
        Levels.byId(randomId).grid
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        // Background Level Artwork Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridW = GameEngine.GRID_W
            val gridH = GameEngine.GRID_H
            val cellW = size.width / gridW
            val cellH = size.height / gridH

            for (y in 0 until gridH) {
                for (x in 0 until gridW) {
                    if (y < backgroundGrid.size && x < backgroundGrid[y].length) {
                        val tile = backgroundGrid[y][x]
                        val left = x * cellW
                        val top = y * cellH

                        when (tile) {
                            '#' -> {
                                val brickBg = Color(0xFF8B4513)
                                val mortarColor = Color(0xFF3E1F0B)
                                drawRect(color = brickBg, topLeft = Offset(left, top), size = Size(cellW, cellH))

                                val rowH = cellH / 3f
                                drawLine(mortarColor, Offset(left, top + rowH), Offset(left + cellW, top + rowH), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left, top + rowH * 2f), Offset(left + cellW, top + rowH * 2f), strokeWidth = 2f)

                                drawLine(mortarColor, Offset(left + cellW * 0.5f, top), Offset(left + cellW * 0.5f, top + rowH), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.25f, top + rowH), Offset(left + cellW * 0.25f, top + rowH * 2f), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.75f, top + rowH), Offset(left + cellW * 0.75f, top + rowH * 2f), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.5f, top + rowH * 2f), Offset(left + cellW * 0.5f, top + cellH), strokeWidth = 2f)
                            }
                            'H' -> {
                                drawLine(Color(0xFFC0C0C0), Offset(left + cellW * 0.2f, top), Offset(left + cellW * 0.2f, top + cellH), strokeWidth = 2f)
                                drawLine(Color(0xFFC0C0C0), Offset(left + cellW * 0.8f, top), Offset(left + cellW * 0.8f, top + cellH), strokeWidth = 2f)
                                for (i in 0..3) {
                                    val rungY = top + cellH * (0.125f + i * 0.25f)
                                    drawLine(Color(0xFFC0C0C0), Offset(left + cellW * 0.2f, rungY), Offset(left + cellW * 0.8f, rungY), strokeWidth = 2f)
                                }
                            }
                            '-' -> {
                                drawLine(Color(0xFFD2B48C), Offset(left, top + cellH * 0.2f), Offset(left + cellW, top + cellH * 0.2f), strokeWidth = 3f)
                            }
                            'G' -> {
                                val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                drawCircle(color = Color(0xFFFFD700), radius = cellW * 0.25f, center = center)
                            }
                            'P' -> {
                                drawRect(color = Color(0xFF1E88E5), topLeft = Offset(left + cellW * 0.2f, top + cellH * 0.1f), size = Size(cellW * 0.6f, cellH * 0.8f))
                            }
                            'E' -> {
                                drawRect(color = Color(0xFFE53935), topLeft = Offset(left + cellW * 0.2f, top + cellH * 0.1f), size = Size(cellW * 0.6f, cellH * 0.8f))
                            }
                            'X' -> {
                                drawRect(color = Color(0xFF00FF00), topLeft = Offset(left + cellW * 0.1f, top), size = Size(cellW * 0.8f, cellH), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                            }
                        }
                    }
                }
            }
        }

        // Light dark overlay so the game background is vivid and clearly visible while keeping buttons readable
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        // Menu content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.width(300.dp)
            ) {
                Text(
                    text = "LODE RUNNER",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD700)
                )
                Text(
                    text = "Бегающий по лестницам Золотоискатель",
                    fontSize = 13.sp,
                    color = Color(0xFFFFF59D),
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (hasSavedGame) {
                    Button(
                        onClick = onResumeGame,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ПРОДОЛЖИТЬ")
                    }
                }

                Button(
                    onClick = onNewGame,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("НОВАЯ ИГРА")
                }

                Button(
                    onClick = onSelectLevel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ВЫБОР УРОВНЯ")
                }

                Button(
                    onClick = onOpenEditor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("РЕДАКТОР УРОВНЕЙ")
                }

                Button(
                    onClick = onRandomGame,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("СЛУЧАЙНЫЙ УРОВЕНЬ")
                }

                Button(
                    onClick = {
                        progressManager.resetAllProgress()
                        hasSavedGame = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("СБРОС ПРОГРЕССА")
                }
            }
        }

        // Bottom-left attribution
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Text(text = "Автор: Борисенко Д.А.", color = Color.Gray, fontSize = 11.sp)
            Text(text = "г.Краснодон, 2026 г.", color = Color.Gray, fontSize = 11.sp)
            Text(text = "Учебный проект КРАФиМ", color = Color.Gray, fontSize = 11.sp)
            Text(text = "группа КРз-341", color = Color.Gray, fontSize = 11.sp)
        }

        // Bottom-right attribution
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            Text(text = "По мотивам оригинальной игры", color = Color.Gray, fontSize = 11.sp)
            Text(text = "Дугласа Смита от 1983 года", color = Color.Gray, fontSize = 11.sp)
        }
    }
}
