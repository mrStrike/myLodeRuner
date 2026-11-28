package com.example.myloderuner.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myloderuner.game.GameEngine
import com.example.myloderuner.game.GameViewModel
import com.example.myloderuner.game.ProgressManager
import com.example.myloderuner.game.models.EnemyState
import com.example.myloderuner.game.models.GameStatus

import com.example.myloderuner.ui.theme.getLevelTheme

@Composable
fun GameScreen(
    levelId: Int,
    isRandom: Boolean,
    isNewGame: Boolean,
    isCustom: Boolean,
    onBackToMenu: () -> Unit,
    onNextLevel: () -> Unit
) {
    val context = LocalContext.current
    val progressManager = remember { ProgressManager(context) }
    val viewModel: GameViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return GameViewModel(levelId, isRandom, isNewGame, isCustom, progressManager) as T
            }
        }
    )

    val state by viewModel.state.collectAsState()
    val theme = remember(state.levelId, state.isRandom) { getLevelTheme(state.levelId, state.isRandom) }
    var showBackDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler {
        viewModel.pause()
        showBackDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.backgroundColor)
            .statusBarsPadding()
            .padding(top = 10.dp, start = 8.dp, end = 8.dp)
    ) {
        // HUD & Canvas (Top 70%)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridW = GameEngine.GRID_W
                val gridH = GameEngine.GRID_H
                val cellW = size.width / gridW
                val cellH = size.height / gridH
                val goldOnGrid = state.grid.sumOf { row -> row.count { it == 'G' || it == '$' } }
                val goldWithEnemies = state.enemies.count { it.hasGold }
                val isExitActive = (goldOnGrid == 0 && goldWithEnemies == 0)

                // Draw Grid
                for (y in 0 until gridH) {
                    for (x in 0 until gridW) {
                        val tile = state.grid[y][x]
                        val left = x * cellW
                        val top = y * cellH

                        when (tile) {
                            '#' -> { // Brick Pattern with Theme Colors
                                val brickBg = theme.brickColor
                                val mortarColor = theme.mortarColor
                                drawRect(color = brickBg, topLeft = Offset(left, top), size = Size(cellW, cellH))

                                val rowH = cellH / 3f
                                drawLine(mortarColor, Offset(left, top + rowH), Offset(left + cellW, top + rowH), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left, top + rowH * 2f), Offset(left + cellW, top + rowH * 2f), strokeWidth = 2f)

                                drawLine(mortarColor, Offset(left + cellW * 0.5f, top), Offset(left + cellW * 0.5f, top + rowH), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.25f, top + rowH), Offset(left + cellW * 0.25f, top + rowH * 2f), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.75f, top + rowH), Offset(left + cellW * 0.75f, top + rowH * 2f), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.5f, top + rowH * 2f), Offset(left + cellW * 0.5f, top + cellH), strokeWidth = 2f)

                                drawRect(color = mortarColor, topLeft = Offset(left, top), size = Size(cellW, cellH), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                            }
                            'F' -> { // False Brick (Speckled with fine 1-pixel gray dots)
                                val brickBg = theme.brickColor
                                val mortarColor = theme.mortarColor
                                val dotColor = Color(0xFFB0BEC5)
                                drawRect(color = brickBg, topLeft = Offset(left, top), size = Size(cellW, cellH))

                                val rowH = cellH / 3f
                                drawLine(mortarColor, Offset(left, top + rowH), Offset(left + cellW, top + rowH), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left, top + rowH * 2f), Offset(left + cellW, top + rowH * 2f), strokeWidth = 2f)

                                drawLine(mortarColor, Offset(left + cellW * 0.5f, top), Offset(left + cellW * 0.5f, top + rowH), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.25f, top + rowH), Offset(left + cellW * 0.25f, top + rowH * 2f), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.75f, top + rowH), Offset(left + cellW * 0.75f, top + rowH * 2f), strokeWidth = 2f)
                                drawLine(mortarColor, Offset(left + cellW * 0.5f, top + rowH * 2f), Offset(left + cellW * 0.5f, top + cellH), strokeWidth = 2f)

                                drawRect(color = mortarColor, topLeft = Offset(left, top), size = Size(cellW, cellH), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))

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
                            'B' -> { // Bedrock / Solid Concrete
                                drawRect(color = theme.bedrockColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                drawRect(color = theme.bedrockStroke, topLeft = Offset(left, top), size = Size(cellW, cellH), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                            }
                            'H' -> { // Seamless Ladders
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                drawLine(theme.ladderColor, Offset(left + cellW * 0.2f, top), Offset(left + cellW * 0.2f, top + cellH), strokeWidth = 3f)
                                drawLine(theme.ladderColor, Offset(left + cellW * 0.8f, top), Offset(left + cellW * 0.8f, top + cellH), strokeWidth = 3f)
                                for (i in 0..3) {
                                    val rungY = top + cellH * (0.125f + i * 0.25f)
                                    drawLine(theme.ladderColor, Offset(left + cellW * 0.2f, rungY), Offset(left + cellW * 0.8f, rungY), strokeWidth = 2.5f)
                                }
                            }
                            'S' -> { // Appearing Ladder (faint before activation)
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                drawLine(Color(0xFF00BCD4).copy(alpha = 0.3f), Offset(left + cellW * 0.2f, top), Offset(left + cellW * 0.2f, top + cellH), strokeWidth = 2f)
                                drawLine(Color(0xFF00BCD4).copy(alpha = 0.3f), Offset(left + cellW * 0.8f, top), Offset(left + cellW * 0.8f, top + cellH), strokeWidth = 2f)
                            }
                            '-' -> { // Rope along top of cell
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                drawLine(theme.ropeColor, Offset(left, top + cellH * 0.2f), Offset(left + cellW, top + cellH * 0.2f), strokeWidth = 4f)
                            }
                            'G' -> { // Compact Gold Coin ('G' instead of '$') with Shine Detail
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                val r = cellW * 0.20f
                                drawCircle(color = Color(0xFFFFD700), radius = r, center = center)
                                drawCircle(color = Color(0xFFFFF59D), radius = r * 0.4f, center = Offset(center.x - r * 0.3f, center.y - r * 0.3f))
                            }
                            'X' -> {
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                val archColor = if (isExitActive) Color(0xFF00FF00) else Color(0xFF555555)
                                drawRect(color = archColor, topLeft = Offset(left + cellW * 0.1f, top), size = Size(cellW * 0.8f, cellH), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
                            }
                            'T' -> { // Bidirectional Portal (Purple)
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                drawCircle(color = Color(0xFF9C27B0), radius = cellW * 0.35f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                drawCircle(color = Color(0xFFE1BEE7), radius = cellW * 0.18f, center = center)
                            }
                            'I' -> { // One-way Input Portal (Portal Blue)
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                drawCircle(color = Color(0xFF0288D1), radius = cellW * 0.35f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                drawCircle(color = Color(0xFFB3E5FC), radius = cellW * 0.18f, center = center)
                            }
                            'O' -> { // One-way Output Portal (Portal Orange)
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                                val center = Offset(left + cellW * 0.5f, top + cellH * 0.5f)
                                drawCircle(color = Color(0xFFF57C00), radius = cellW * 0.35f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                drawCircle(color = Color(0xFFFFE0B2), radius = cellW * 0.18f, center = center)
                            }
                            else -> {
                                drawRect(color = theme.backgroundColor, topLeft = Offset(left, top), size = Size(cellW, cellH))
                            }
                        }
                    }
                }

                // Draw Holes & Progress Bars
                for (hole in state.holes) {
                    val left = hole.x * cellW
                    val top = hole.y * cellH
                    drawRect(color = Color.Black, topLeft = Offset(left, top), size = Size(cellW, cellH))
                    val progress = hole.timer / hole.maxTimer
                    val barColor = if (progress > 0.4f) Color(0xFFFFD700) else Color(0xFFE53935)
                    drawRect(color = barColor, topLeft = Offset(left, top + cellH * 0.85f), size = Size(cellW * progress, cellH * 0.15f))
                }

                // Draw Pixel-Art Player (Runner) with death flicker effect
                val p = state.player
                val pDrawX = if (p.targetX != -1) (p.gridX + (p.targetX - p.gridX) * p.moveProgress) * cellW else p.gridX * cellW
                val pDrawY = if (p.targetY != -1) (p.gridY + (p.targetY - p.gridY) * p.moveProgress) * cellH else p.gridY * cellH

                val shouldDrawPlayer = !state.isDying || (System.currentTimeMillis() / 150 % 2 == 0L)
                if (shouldDrawPlayer) {
                    drawRunnerPixelArt(
                        left = pDrawX,
                        top = pDrawY,
                        cellW = cellW,
                        cellH = cellH,
                        facing = p.facing,
                        isOnLadder = p.isOnLadder,
                        isOnRope = p.isOnRope,
                        animFrame = p.animFrame,
                        isDying = state.isDying
                    )
                }

                // Draw Pixel-Art Enemies (Guards)
                for (e in state.enemies) {
                    if (e.state != EnemyState.DEAD) {
                        val eDrawX = if (e.targetX != -1) (e.gridX + (e.targetX - e.gridX) * e.moveProgress) * cellW else e.gridX * cellW
                        val eDrawY = if (e.targetY != -1) (e.gridY + (e.targetY - e.gridY) * e.moveProgress) * cellH else e.gridY * cellH

                        drawGuardPixelArt(
                            left = eDrawX,
                            top = eDrawY,
                            cellW = cellW,
                            cellH = cellH,
                            facing = e.facing,
                            isInHole = e.state == EnemyState.IN_HOLE || e.state == EnemyState.CLIMBING_OUT,
                            animFrame = e.animFrame,
                            hasGold = e.hasGold,
                            enemyColor = e.color // <-- Теперь этот цвет реально используется!
                        )
                    }
                }
            }

            // HUD overlay on top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val levelTitle = if (state.isRandom) "Случайная карта" else "Уровень ${state.levelId + 1}"
                Text(text = levelTitle, color = Color.White, fontSize = 14.sp)
                Text(text = "Счёт: ${state.score}", color = Color(0xFF4FC3F7), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "Жизни: ${state.lives}", color = Color(0xFFE53935), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "Золото: ${state.goldCollected} / ${state.goldTotal}", color = Color(0xFFFFD700), fontSize = 14.sp)
                IconButton(onClick = { viewModel.pause() }) {
                    Icon(imageVector = Icons.Default.Menu, contentDescription = "Пауза", tint = Color.White)
                }
            }

            // Death overlay banner during 3-second celebration
            if (state.isDying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ЖИЗНЬ ПОТЕРЯНА!",
                        color = Color.Red,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Controls (Bottom 30%)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.3f)
                .background(Color(0xFF1A1A1A))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VirtualJoystick(
                    modifier = Modifier.padding(start = 16.dp),
                    onMove = { offset ->
                        viewModel.setJoystickInput(offset)
                    }
                )

                ControlButtons(
                    modifier = Modifier.padding(end = 16.dp),
                    onDigLeft = { viewModel.digLeft() },
                    onDigRight = { viewModel.digRight() }
                )
            }
        }
    }

    if (state.isPaused && state.status == GameStatus.PLAYING) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "ПАУЗА", fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold)
                Button(onClick = { viewModel.resume() }, modifier = Modifier.width(200.dp)) {
                    Text("ПРОДОЛЖИТЬ")
                }
                Button(onClick = { viewModel.restart() }, modifier = Modifier.width(200.dp)) {
                    Text("ЗАНОВО")
                }
                Button(onClick = onBackToMenu, modifier = Modifier.width(200.dp)) {
                    Text("В МЕНЮ")
                }
            }
        }
    }

    if (state.status == GameStatus.WON) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val isLastLevel = state.levelId == com.example.myloderuner.game.levels.Levels.totalCount() - 1 && !state.isRandom
                val titleText = if (isLastLevel) "ИГРА ПОЛНОСТЬЮ ПРОЙДЕНА!" else "УРОВЕНЬ ПРОЙДЕН!"
                Text(text = titleText, fontSize = 28.sp, color = Color(0xFF00FF00), fontWeight = FontWeight.Bold)

                if (viewModel.nextLevel()) {
                    val nextButtonText = if (state.isRandom) "СЛЕДУЮЩАЯ СЛУЧАЙНАЯ КАРТА" else "СЛЕДУЮЩИЙ УРОВЕНЬ"
                    Button(
                        onClick = {
                            if (state.isRandom) {
                                viewModel.restart()
                            } else {
                                onNextLevel()
                            }
                        },
                        modifier = Modifier.width(260.dp)
                    ) {
                        Text(nextButtonText)
                    }
                }

                Button(onClick = { viewModel.restart() }, modifier = Modifier.width(260.dp)) {
                    Text("ПОВТОРИТЬ")
                }
                Button(onClick = onBackToMenu, modifier = Modifier.width(260.dp)) {
                    Text("В МЕНЮ")
                }
            }
        }
    }

    if (state.status == GameStatus.DEAD) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "ВЫ ПОГИБЛИ", fontSize = 28.sp, color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                Button(onClick = { viewModel.restart() }, modifier = Modifier.width(200.dp)) {
                    Text("ЗАНОВО")
                }
                Button(onClick = onBackToMenu, modifier = Modifier.width(200.dp)) {
                    Text("В МЕНЮ")
                }
            }
        }
    }

    if (showBackDialog) {
        AlertDialog(
            onDismissRequest = { showBackDialog = false },
            title = { Text("Выход в меню") },
            text = { Text("Выйти в меню? Прогресс уровня сохранится.") },
            confirmButton = {
                TextButton(onClick = {
                    showBackDialog = false
                    onBackToMenu()
                }) {
                    Text("Да")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showBackDialog = false
                    viewModel.resume()
                }) {
                    Text("Отмена")
                }
            }
        )
    }
}

private fun DrawScope.drawRunnerPixelArt(
    left: Float,
    top: Float,
    cellW: Float,
    cellH: Float,
    facing: Int,
    isOnLadder: Boolean,
    isOnRope: Boolean,
    animFrame: Int,
    isDying: Boolean = false
) {
    val charW = cellW * 0.60f
    val charLeft = left + (cellW - charW) * 0.5f
    val px = charW / 12f
    val py = cellH / 16f

    fun pRect(x: Float, y: Float, w: Float, h: Float, color: Color) {
        drawRect(
            color = color,
            topLeft = Offset(charLeft + x * px, top + y * py),
            size = Size(w * px, h * py)
        )
    }

    val cyan = if (isDying) Color(0xFFE53935) else Color(0xFF4FC3F7)
    val white = Color.White
    val black = Color.Black

    // Head
    pRect(4f, 1f, 4f, 4f, white)
    val eyeX = if (facing > 0) 6.5f else 4.5f
    pRect(eyeX, 2f, 1.5f, 1.5f, black)

    // Body (Shirt)
    pRect(3.5f, 5f, 5f, 5f, cyan)

    // Arms
    when {
        isOnLadder -> {
            val armY = if (animFrame % 2 == 0) 1f else 3f
            pRect(1f, armY, 2.5f, 2f, cyan)
            pRect(8.5f, 5f - armY, 2.5f, 2f, cyan)
        }
        isOnRope -> {
            pRect(1f, 1f, 2.5f, 2f, cyan)
            pRect(8.5f, 1f, 2.5f, 2f, cyan)
        }
        else -> {
            when (animFrame) {
                0 -> {
                    pRect(1.5f, 5f, 2f, 4f, cyan)
                    pRect(8.5f, 5f, 2f, 4f, cyan)
                }
                1 -> {
                    pRect(1f, 4f, 2.5f, 2f, cyan)
                    pRect(8.5f, 6f, 2f, 4f, cyan)
                }
                else -> {
                    pRect(1.5f, 6f, 2f, 4f, cyan)
                    pRect(8.5f, 4f, 2.5f, 2f, cyan)
                }
            }
        }
    }

    // Legs
    when (animFrame) {
        0 -> {
            pRect(3.5f, 10f, 2f, 5f, white)
            pRect(6.5f, 10f, 2f, 5f, white)
        }
        1 -> {
            pRect(2f, 10f, 2f, 5f, white)
            pRect(8f, 10f, 2f, 4f, white)
        }
        else -> {
            pRect(2f, 10f, 2f, 4f, white)
            pRect(8f, 10f, 2f, 5f, white)
        }
    }
}

private fun DrawScope.drawGuardPixelArt(
    left: Float,
    top: Float,
    cellW: Float,
    cellH: Float,
    facing: Int,
    isInHole: Boolean,
    animFrame: Int,
    hasGold: Boolean = false,
    enemyColor: Color // <-- Этот параметр теперь реально используется!
) {
    val charW = cellW * 0.60f
    val charLeft = left + (cellW - charW) * 0.5f
    val px = charW / 12f
    val py = cellH / 16f

    fun pRect(x: Float, y: Float, w: Float, h: Float, color: Color) {
        drawRect(
            color = color,
            topLeft = Offset(charLeft + x * px, top + y * py),
            size = Size(w * px, h * py)
        )
    }

    val yellow = Color(0xFFFFD700)

    if (isInHole) {
        // Head and waving arms sticking out of hole
        pRect(4f, 8f, 4f, 4f, enemyColor)
        val eyeX = if (facing > 0) 6.5f else 4.5f
        pRect(eyeX, 9f, 1.5f, 1.5f, yellow)

        val armY = if (animFrame % 2 == 0) 6f else 8f
        pRect(1f, armY, 2.5f, 2f, enemyColor)
        pRect(8.5f, 14f - armY, 2.5f, 2f, enemyColor)
        return
    }

    // Head
    pRect(4f, 1f, 4f, 4f, enemyColor)
    val eyeX = if (facing > 0) 6.5f else 4.5f
    pRect(eyeX, 2f, 1.5f, 1.5f, yellow)

    // Body (Shirt)
    pRect(3.5f, 5f, 5f, 5f, enemyColor)

    // Draw carried gold coin on chest if enemy holds gold
    if (hasGold) {
        drawCircle(
            color = yellow,
            radius = px * 1.5f,
            center = Offset(charLeft + 6f * px, top + 7.5f * py)
        )
    }

    // Arms
    when (animFrame) {
        0 -> {
            pRect(1.5f, 5f, 2f, 4f, enemyColor)
            pRect(8.5f, 5f, 2f, 4f, enemyColor)
        }
        1 -> {
            pRect(1f, 4f, 2.5f, 2f, enemyColor)
            pRect(8.5f, 6f, 2f, 4f, enemyColor)
        }
        else -> {
            pRect(1.5f, 6f, 2f, 4f, enemyColor)
            pRect(8.5f, 4f, 2f, 4f, enemyColor)
        }
    }

    // Legs
    when (animFrame) {
        0 -> {
            pRect(3.5f, 10f, 2f, 5f, yellow)
            pRect(6.5f, 10f, 2f, 5f, yellow)
        }
        1 -> {
            pRect(2f, 10f, 2f, 5f, yellow)
            pRect(8f, 10f, 2f, 4f, yellow)
        }
        else -> {
            pRect(2f, 10f, 2f, 4f, yellow)
            pRect(8f, 10f, 2f, 5f, yellow)
        }
    }
}