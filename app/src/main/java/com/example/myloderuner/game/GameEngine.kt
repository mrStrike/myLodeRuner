package com.example.myloderuner.game

import androidx.compose.ui.geometry.Offset
import com.example.myloderuner.game.models.*
import java.util.LinkedList
import java.util.Queue
import kotlin.math.abs

object GameEngine {
    const val GRID_W = 28
    const val GRID_H = 16

    private fun getTile(grid: List<List<Char>>, x: Int, y: Int): Char {
        if (x !in 0 until GRID_W || y < 0) return '#'
        if (y >= GRID_H) return ' '
        return grid[y][x]
    }

    private fun setTile(grid: List<MutableList<Char>>, x: Int, y: Int, tile: Char) {
        if (y in grid.indices && x in grid[y].indices) {
            grid[y][x] = tile
        }
    }

    private fun isGold(tile: Char): Boolean = tile == 'G' || tile == '$'

    fun createInitialState(levelData: LevelData): GameState {
        val grid = levelData.grid.map { rawRow ->
            var r = rawRow
            while (r.length < GRID_W) r += "#"
            if (r.length > GRID_W) r = r.substring(0, GRID_W)
            r.toMutableList()
        }.toMutableList()

        var player = Player(gridX = 1, gridY = 1)
        val enemies = mutableListOf<Enemy>()
        val initialEnemies = mutableListOf<Pair<Int, Int>>()
        val appearingLadders = mutableListOf<Pair<Int, Int>>()
        var goldTotal = 0
        var pX = 1
        var pY = 1

        var enemyIdCounter = 0
        for (y in 0 until GRID_H) {
            if (y >= grid.size) break
            for (x in 0 until GRID_W) {
                if (x >= grid[y].size) break
                when (grid[y][x]) {
                    'P' -> {
                        pX = x
                        pY = y
                        player = Player(gridX = x, gridY = y)
                        setTile(grid, x, y, ' ')
                    }
                    'E' -> {
                        initialEnemies.add(Pair(x, y))
                        enemies.add(
                            Enemy(
                                id = enemyIdCounter++,
                                gridX = x,
                                gridY = y,
                                state = EnemyState.NORMAL
                            )
                        )
                        setTile(grid, x, y, ' ')
                    }
                    'S' -> {
                        appearingLadders.add(Pair(x, y))
                        setTile(grid, x, y, ' ')
                    }
                    'G', '$' -> {
                        goldTotal++
                    }
                }
            }
        }

        return GameState(
            levelId = levelData.id,
            levelName = levelData.name,
            isRandom = levelData.isRandom,
            grid = grid,
            player = player,
            enemies = enemies,
            holes = emptyList(),
            goldCollected = 0,
            goldTotal = goldTotal,
            status = GameStatus.PLAYING,
            isPaused = false,
            seed = levelData.seed,
            lives = 3,
            score = 0,
            initialPlayerX = pX,
            initialPlayerY = pY,
            initialEnemies = initialEnemies,
            appearingLadders = appearingLadders,
            isDying = false,
            deathTimer = 0f
        )
    }

    fun dig(state: GameState, dir: Int): GameState {
        if (state.status != GameStatus.PLAYING || state.isPaused || state.isDying) return state
        val grid = state.grid.map { it.toMutableList() }
        val holes = state.holes.toMutableList()

        val digX = state.player.gridX + dir
        val digY = state.player.gridY + 1

        if (digX in 0 until GRID_W && digY in 0 until GRID_H) {
            val hasBrickAbove = digY - 1 >= 0 && getTile(grid, digX, digY - 1) in listOf('#', 'B')
            if (!hasBrickAbove && getTile(grid, digX, digY) == '#') {
                if (!holes.any { it.x == digX && it.y == digY }) {
                    setTile(grid, digX, digY, ' ')
                    holes.add(Hole(x = digX, y = digY, timer = 4.0f))
                    SoundManager.playDig()
                }
            }
        }

        return state.copy(grid = grid, holes = holes)
    }

    fun update(state: GameState, joystick: Offset, dt: Float): GameState {
        if (state.status != GameStatus.PLAYING || state.isPaused) return state

        val grid = state.grid.map { it.toMutableList() }
        val holes = state.holes.toMutableList()
        val player = state.player.copy()
        val enemies = state.enemies.map { it.copy() }.toMutableList()
        var goldCollected = state.goldCollected
        var score = state.score
        var status = state.status
        var lives = state.lives
        var teleportCooldown = (state.teleportCooldown - dt).coerceAtLeast(0f)

        if (state.isDying) {
            val newDeathTimer = state.deathTimer - dt
            for (e in enemies) {
                if (e.state == EnemyState.NORMAL) {
                    e.animFrame = (e.animFrame + 1) % 3
                }
            }

            if (newDeathTimer <= 0f) {
                val nextLives = lives - 1
                if (nextLives > 0) {
                    player.gridX = state.initialPlayerX
                    player.gridY = state.initialPlayerY
                    player.targetX = -1
                    player.targetY = -1
                    player.moveProgress = 0f

                    for (i in enemies.indices) {
                        val initPos = if (i in state.initialEnemies.indices) state.initialEnemies[i] else Pair(1, 1)
                        enemies[i].gridX = initPos.first
                        enemies[i].gridY = initPos.second
                        enemies[i].targetX = -1
                        enemies[i].targetY = -1
                        enemies[i].moveProgress = 0f
                        enemies[i].state = EnemyState.NORMAL
                        enemies[i].hasGold = false
                    }
                    return state.copy(
                        player = player,
                        enemies = enemies,
                        lives = nextLives,
                        isDying = false,
                        deathTimer = 0f
                    )
                } else {
                    return state.copy(
                        lives = 0,
                        status = GameStatus.DEAD,
                        isDying = false,
                        deathTimer = 0f
                    )
                }
            }

            return state.copy(deathTimer = newDeathTimer, enemies = enemies)
        }

        var playerDiedThisFrame = false

        val goldOnGrid = grid.sumOf { row -> row.count { it == 'G' || it == '$' } }
        val goldWithEnemies = enemies.count { it.hasGold }
        val isAllGoldCollected = (goldOnGrid == 0 && goldWithEnemies == 0)

        if (isAllGoldCollected && state.appearingLadders.isNotEmpty()) {
            for (p in state.appearingLadders) {
                if (getTile(grid, p.first, p.second) == ' ') {
                    setTile(grid, p.first, p.second, 'H')
                }
            }
        }

        val iterator = holes.iterator()
        val newlyRestoredHoles = mutableListOf<Hole>()
        while (iterator.hasNext()) {
            val h = iterator.next()
            val newTimer = h.timer - dt
            if (newTimer <= 0f) {
                iterator.remove()
                newlyRestoredHoles.add(h)
            } else {
                val index = holes.indexOf(h)
                if (index >= 0) holes[index] = h.copy(timer = newTimer)
            }
        }

        // Любой враг в клетке восстанавливающейся ямы умирает, независимо от состояния
        for (h in newlyRestoredHoles) {
            if (h.x in 0 until GRID_W && h.y in 0 until GRID_H) {
                setTile(grid, h.x, h.y, '#')

                for (e in enemies) {
                    val inCell = (e.gridX == h.x && e.gridY == h.y) || (e.targetX == h.x && e.targetY == h.y)
                    if (inCell) {
                        e.state = EnemyState.DEAD
                        e.respawnTimer = 7.5f
                        e.targetX = -1
                        e.targetY = -1
                        e.moveProgress = 0f
                        score += 750

                        if (e.hasGold) {
                            if (e.goldOriginX in 0 until GRID_W && e.goldOriginY in 0 until GRID_H && getTile(grid, e.goldOriginX, e.goldOriginY) == ' ') {
                                setTile(grid, e.goldOriginX, e.goldOriginY, 'G')
                            } else if (h.y - 1 >= 0 && getTile(grid, h.x, h.y - 1) == ' ') {
                                setTile(grid, h.x, h.y - 1, 'G')
                            }
                            e.hasGold = false
                        }
                    }
                }

                if ((player.gridX == h.x && player.gridY == h.y) || (player.targetX == h.x && player.targetY == h.y)) {
                    playerDiedThisFrame = true
                }
            }
        }

        if (player.targetX != -1) {
            val moveSpeed = if (player.targetY > player.gridY && !player.isOnLadder) 8.0f else 4.0f
            val prevProgress = player.moveProgress
            player.moveProgress += dt * moveSpeed

            if (prevProgress == 0f) {
                if (player.isOnLadder) SoundManager.playLadder()
                else if (player.isOnRope) SoundManager.playRope()
                else SoundManager.playStep()
            }

            if (player.moveProgress >= 1.0f) {
                player.gridX = player.targetX
                player.gridY = player.targetY
                player.targetX = -1
                player.targetY = -1
                player.moveProgress = 0f
                player.animFrame = (player.animFrame + 1) % 3

                val currentTile = getTile(grid, player.gridX, player.gridY)
                if (isGold(currentTile)) {
                    setTile(grid, player.gridX, player.gridY, ' ')
                    goldCollected++
                    score += 250
                    SoundManager.playGold()
                }
            }
        } else {
            val currTile = getTile(grid, player.gridX, player.gridY)
            val belowTile = getTile(grid, player.gridX, player.gridY + 1)

            if (teleportCooldown <= 0f) {
                if (currTile == 'T') {
                    val otherT = mutableListOf<Pair<Int, Int>>()
                    for (y in 0 until GRID_H) {
                        for (x in 0 until GRID_W) {
                            if (grid[y][x] == 'T' && (x != player.gridX || y != player.gridY)) {
                                otherT.add(Pair(x, y))
                            }
                        }
                    }
                    if (otherT.isNotEmpty()) {
                        val target = otherT[java.util.Random().nextInt(otherT.size)]
                        player.gridX = target.first
                        player.gridY = target.second
                        player.targetX = -1
                        player.targetY = -1
                        player.moveProgress = 0f
                        teleportCooldown = 0.5f
                        SoundManager.playLadder()
                    }
                } else if (currTile == 'I') {
                    val oList = mutableListOf<Pair<Int, Int>>()
                    for (y in 0 until GRID_H) {
                        for (x in 0 until GRID_W) {
                            if (grid[y][x] == 'O') {
                                oList.add(Pair(x, y))
                            }
                        }
                    }
                    if (oList.isNotEmpty()) {
                        val target = oList[java.util.Random().nextInt(oList.size)]
                        player.gridX = target.first
                        player.gridY = target.second
                        player.targetX = -1
                        player.targetY = -1
                        player.moveProgress = 0f
                        teleportCooldown = 0.5f
                        SoundManager.playLadder()
                    }
                }
            }

            player.isOnRope = currTile == '-'
            player.isOnLadder = currTile == 'H' || belowTile == 'H'

            val hasTrappedEnemyBelow = enemies.any {
                it.gridX == player.gridX && it.gridY == player.gridY + 1 &&
                        (it.state == EnemyState.IN_HOLE || it.state == EnemyState.CLIMBING_OUT)
            }
            val hasFloor = belowTile in listOf('#', 'B', 'H') ||
                    currTile == '-' || currTile == 'H' || hasTrappedEnemyBelow

            if (!hasFloor && !player.isOnLadder && !player.isOnRope) {
                if (player.gridY >= GRID_H - 1) {
                    playerDiedThisFrame = true
                } else {
                    player.targetX = player.gridX
                    player.targetY = player.gridY + 1
                    player.moveProgress = 0f
                }
            } else {
                val deadzone = 0.2f
                val jx = if (abs(joystick.x) > deadzone) (if (joystick.x > 0) 1 else -1) else 0
                val jy = if (abs(joystick.y) > deadzone) (if (joystick.y > 0) 1 else -1) else 0

                val canMoveVertical = (player.isOnRope && jy > 0) ||
                        (jy != 0 && (player.isOnLadder || (jy < 0 && getTile(grid, player.gridX, player.gridY - 1) == 'H')))
                val canMoveHorizontal = jx != 0
                val preferHorizontal = abs(joystick.x) >= abs(joystick.y)

                var moved = false
                if (canMoveHorizontal && (preferHorizontal || !canMoveVertical)) {
                    val targetX = player.gridX + jx
                    player.facing = jx
                    if (targetX in 0 until GRID_W && getTile(grid, targetX, player.gridY) !in listOf('#', 'B')) {
                        player.targetX = targetX
                        player.targetY = player.gridY
                        player.moveProgress = 0f
                        moved = true
                    }
                }

                if (!moved && canMoveVertical) {
                    val targetY = player.gridY + jy
                    if (targetY in 0 until GRID_H && getTile(grid, player.gridX, targetY) !in listOf('#', 'B')) {
                        player.targetX = player.gridX
                        player.targetY = targetY
                        player.moveProgress = 0f
                        moved = true
                    }
                }

                if (!moved && canMoveHorizontal) {
                    val targetX = player.gridX + jx
                    player.facing = jx
                    if (targetX in 0 until GRID_W && getTile(grid, targetX, player.gridY) !in listOf('#', 'B')) {
                        player.targetX = player.gridX
                        player.targetY = player.gridY
                        player.moveProgress = 0f
                    }
                }
            }
        }

        for (e in enemies) {
            when (e.state) {
                EnemyState.NORMAL -> {
                    if (e.targetX != -1) {
                        e.moveProgress += dt * 2.8f
                        if (e.moveProgress >= 1.0f) {
                            e.gridX = e.targetX
                            e.gridY = e.targetY
                            e.targetX = -1
                            e.targetY = -1
                            e.moveProgress = 0f
                            e.animFrame = (e.animFrame + 1) % 3

                            val currentTile = getTile(grid, e.gridX, e.gridY)
                            if (!e.hasGold && isGold(currentTile)) {
                                e.hasGold = true
                                e.goldOriginX = e.gridX
                                e.goldOriginY = e.gridY
                                setTile(grid, e.gridX, e.gridY, ' ')
                            }

                            val isHoleOccupied = enemies.any {
                                it.id != e.id && it.gridX == e.gridX && it.gridY == e.gridY &&
                                        (it.state == EnemyState.IN_HOLE || it.state == EnemyState.CLIMBING_OUT)
                            }

                            if (holes.any { it.x == e.gridX && it.y == e.gridY } && !isHoleOccupied) {
                                e.state = EnemyState.IN_HOLE
                                e.stunTimer = 3.0f
                                score += 75
                                if (e.hasGold && e.gridY - 1 >= 0 && getTile(grid, e.gridX, e.gridY - 1) == ' ') {
                                    setTile(grid, e.gridX, e.gridY - 1, 'G')
                                    e.hasGold = false
                                }
                            }
                        }
                    } else {
                        val currTile = getTile(grid, e.gridX, e.gridY)
                        val belowTile = getTile(grid, e.gridX, e.gridY + 1)

                        val hasTrappedEnemyBelow = enemies.any {
                            it.gridX == e.gridX && it.gridY == e.gridY + 1 &&
                                    (it.state == EnemyState.IN_HOLE || it.state == EnemyState.CLIMBING_OUT)
                        }

                        val hasFloor = (belowTile in listOf('#', 'B', 'H', 'X') || currTile == '-' || currTile == 'H' || hasTrappedEnemyBelow)

                        if (!hasFloor) {
                            e.state = EnemyState.FALLING
                            e.targetX = e.gridX
                            e.targetY = e.gridY + 1
                            e.moveProgress = 0f
                        } else {
                            val nextStep = findBfsStep(e.gridX, e.gridY, player.gridX, player.gridY, grid)
                            if (nextStep != null) {
                                e.targetX = nextStep.first
                                e.targetY = nextStep.second
                                e.moveProgress = 0f
                                if (e.targetX != e.gridX) {
                                    e.facing = if (e.targetX > e.gridX) 1 else -1
                                }
                            } else {
                                // Fallback AI: patrol / wander if no path to player is found
                                val candidateX = e.gridX + e.facing
                                val candidateTile = getTile(grid, candidateX, e.gridY)
                                val candidateBelow = getTile(grid, candidateX, e.gridY + 1)
                                val hasCandidateFloor = candidateBelow in listOf('#', 'B', 'H', 'X') || candidateTile == '-' || candidateTile == 'H'

                                if (candidateX in 0 until GRID_W && candidateTile !in listOf('#', 'B') && hasCandidateFloor) {
                                    e.targetX = candidateX
                                    e.targetY = e.gridY
                                    e.moveProgress = 0f
                                } else {
                                    e.facing = -e.facing
                                    val oppositeX = e.gridX + e.facing
                                    val oppTile = getTile(grid, oppositeX, e.gridY)
                                    val oppBelow = getTile(grid, oppositeX, e.gridY + 1)
                                    val hasOppFloor = oppBelow in listOf('#', 'B', 'H', 'X') || oppTile == '-' || oppTile == 'H'
                                    if (oppositeX in 0 until GRID_W && oppTile !in listOf('#', 'B') && hasOppFloor) {
                                        e.targetX = oppositeX
                                        e.targetY = e.gridY
                                        e.moveProgress = 0f
                                    }
                                }
                            }
                        }
                    }
                }
                EnemyState.FALLING -> {
                    e.moveProgress += dt * 8.0f
                    if (e.moveProgress >= 1.0f) {
                        e.gridX = e.targetX
                        e.gridY = e.targetY
                        e.targetX = -1
                        e.targetY = -1
                        e.moveProgress = 0f

                        if (e.gridY >= GRID_H - 1) {
                            e.state = EnemyState.DEAD
                            e.respawnTimer = 5.0f
                            if (e.hasGold) {
                                if (e.goldOriginX in 0 until GRID_W && e.goldOriginY in 0 until GRID_H && getTile(grid, e.goldOriginX, e.goldOriginY) == ' ') {
                                    setTile(grid, e.goldOriginX, e.goldOriginY, 'G')
                                }
                                e.hasGold = false
                            }
                        } else {
                            val currentTile = getTile(grid, e.gridX, e.gridY)
                            if (!e.hasGold && isGold(currentTile)) {
                                e.hasGold = true
                                e.goldOriginX = e.gridX
                                e.goldOriginY = e.gridY
                                setTile(grid, e.gridX, e.gridY, ' ')
                            }

                            val isHoleOccupied = enemies.any {
                                it.id != e.id && it.gridX == e.gridX && it.gridY == e.gridY &&
                                        (it.state == EnemyState.IN_HOLE || it.state == EnemyState.CLIMBING_OUT)
                            }

                            if (holes.any { it.x == e.gridX && it.y == e.gridY } && !isHoleOccupied) {
                                e.state = EnemyState.IN_HOLE
                                e.stunTimer = 3.0f
                                score += 75
                                if (e.hasGold && e.gridY - 1 >= 0 && getTile(grid, e.gridX, e.gridY - 1) == ' ') {
                                    setTile(grid, e.gridX, e.gridY - 1, 'G')
                                    e.hasGold = false
                                }
                            } else {
                                e.state = EnemyState.NORMAL
                            }
                        }
                    }
                }
                EnemyState.IN_HOLE -> {
                    e.stunTimer -= dt
                    e.targetX = -1
                    e.targetY = -1
                    e.moveProgress = 0f
                    if (e.stunTimer <= 0f) {
                        e.state = EnemyState.CLIMBING_OUT
                        e.targetX = e.gridX
                        e.targetY = e.gridY - 1
                        e.moveProgress = 0f
                    }
                }
                EnemyState.CLIMBING_OUT -> {
                    e.moveProgress += dt * 2.0f
                    if (e.moveProgress >= 1.0f) {
                        e.gridX = e.targetX
                        e.gridY = e.targetY
                        e.targetX = -1
                        e.targetY = -1
                        e.moveProgress = 0f
                        e.state = EnemyState.NORMAL
                    }
                }
                EnemyState.DEAD -> {
                    e.respawnTimer -= dt
                    if (e.respawnTimer <= 0f) {
                        val otherEnemies = enemies.filter { it.id != e.id && it.state != EnemyState.DEAD }.map { Pair(it.gridX, it.gridY) }
                        val respawnPos = findRespawnPosition(grid, player.gridX, player.gridY, otherEnemies)
                        e.gridX = respawnPos.first
                        e.gridY = respawnPos.second
                        e.targetX = -1
                        e.targetY = -1
                        e.moveProgress = 0f
                        e.state = EnemyState.NORMAL
                        e.hasGold = false
                    }
                }
            }

            if (e.state == EnemyState.NORMAL || e.state == EnemyState.FALLING) {
                val eVisualX = if (e.targetX != -1) e.gridX + (e.targetX - e.gridX) * e.moveProgress else e.gridX.toFloat()
                val eVisualY = if (e.targetY != -1) e.gridY + (e.targetY - e.gridY) * e.moveProgress else e.gridY.toFloat()
                val pVisualX = if (player.targetX != -1) player.gridX + (player.targetX - player.gridX) * player.moveProgress else player.gridX.toFloat()
                val pVisualY = if (player.targetY != -1) player.gridY + (player.targetY - player.gridY) * player.moveProgress else player.gridY.toFloat()

                val dist = kotlin.math.hypot(eVisualX - pVisualX, eVisualY - pVisualY)
                if (dist < 0.5f) {
                    playerDiedThisFrame = true
                }
            }
        }

        if (playerDiedThisFrame) {
            SoundManager.playDeath()
            return state.copy(
                isDying = true,
                deathTimer = 3.0f,
                grid = grid,
                holes = holes,
                goldCollected = goldCollected,
                score = score
            )
        }

        if (isAllGoldCollected && player.gridX in 0 until GRID_W && player.gridY in 0 until GRID_H && getTile(grid, player.gridX, player.gridY) == 'X') {
            if (status != GameStatus.WON) {
                SoundManager.playVictory()
                score += 2000
            }
            status = GameStatus.WON
        }

        return state.copy(
            grid = grid,
            player = player,
            enemies = enemies,
            holes = holes,
            goldCollected = goldCollected,
            status = status,
            lives = lives,
            score = score,
            teleportCooldown = teleportCooldown
        )
    }

    private fun findRespawnPosition(grid: List<MutableList<Char>>, playerX: Int, playerY: Int, otherEnemies: List<Pair<Int, Int>>): Pair<Int, Int> {
        val random = java.util.Random()
        val candidates = mutableListOf<Pair<Int, Int>>()

        // 1. Строгий поиск: первые 3 строки, отступ 2 клетки от краев
        for (y in 1..3) {
            for (x in 2 until GRID_W - 2) {
                val tile = getTile(grid, x, y)
                if (tile != ' ' && tile != '-') continue

                val below = getTile(grid, x, y + 1)
                val hasSupport = below in listOf('#', 'B', 'H') || tile == 'H' || tile == '-'
                if (!hasSupport) continue

                // Не менее 5 клеток от игрока
                val distToPlayer = abs(x - playerX) + abs(y - playerY)
                if (distToPlayer < 5) continue

                // Не в клетке, где уже стоит другой живой враг
                val occupiedByEnemy = otherEnemies.any { it.first == x && it.second == y }
                if (occupiedByEnemy) continue

                candidates.add(Pair(x, y))
            }
        }

        if (candidates.isNotEmpty()) {
            return candidates[random.nextInt(candidates.size)]
        }

        // 2. FALLBACK: расширяем зону до 8 строк, сохраняя требование дистанции
        for (y in 1..8) {
            for (x in 2 until GRID_W - 2) {
                if (getTile(grid, x, y) !in listOf('#', 'B')) {
                    val distToPlayer = abs(x - playerX) + abs(y - playerY)
                    if (distToPlayer >= 5) {
                        candidates.add(Pair(x, y))
                    }
                }
            }
        }
        if (candidates.isNotEmpty()) {
            return candidates[random.nextInt(candidates.size)]
        }

        // 3. FALLBACK: если совсем ничего не нашли — спавним в случайной клетке без ограничений
        for (y in 1..8) {
            for (x in 1 until GRID_W - 1) {
                if (getTile(grid, x, y) !in listOf('#', 'B')) {
                    candidates.add(Pair(x, y))
                }
            }
        }
        if (candidates.isNotEmpty()) {
            return candidates[random.nextInt(candidates.size)]
        }

        return Pair(2, 1)
    }

    private fun findBfsStep(sx: Int, sy: Int, tx: Int, ty: Int, grid: List<List<Char>>): Pair<Int, Int>? {
        if (sx == tx && sy == ty) return null

        val visited = Array(GRID_H) { BooleanArray(GRID_W) }
        val parent = Array(GRID_H) { Array<Pair<Int, Int>?>(GRID_W) { null } }
        val queue: Queue<Pair<Int, Int>> = LinkedList()

        queue.add(Pair(sx, sy))
        visited[sy][sx] = true

        val dirs = listOf(Pair(0, 1), Pair(0, -1), Pair(1, 0), Pair(-1, 0))
        var found = false

        while (queue.isNotEmpty()) {
            val curr = queue.poll()!!
            if (curr.first == tx && curr.second == ty) {
                found = true
                break
            }

            for (d in dirs) {
                val nx = curr.first + d.first
                val ny = curr.second + d.second

                if (nx in 0 until GRID_W && ny in 0 until GRID_H && !visited[ny][nx]) {
                    val tile = getTile(grid, nx, ny)

                    if (tile !in listOf('#', 'B')) {
                        val isMovingUp = ny < curr.second

                        val canMove = when {
                            isMovingUp -> tile == 'H' // Вверх можно только по лестнице
                            else -> true // Вниз и вбок можно всегда, если клетка не кирпич/бетон
                        }

                        if (canMove) {
                            visited[ny][nx] = true
                            parent[ny][nx] = curr
                            queue.add(Pair(nx, ny))
                        }
                    }
                }
            }
        }

        if (!found) return null

        var curr = Pair(tx, ty)
        var prev: Pair<Int, Int>? = null
        while (curr != Pair(sx, sy)) {
            prev = curr
            val p = parent[curr.second][curr.first] ?: break
            curr = p
        }

        return prev
    }
}