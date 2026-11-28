package com.example.myloderuner.game.levels

import com.example.myloderuner.game.GameEngine
import com.example.myloderuner.game.models.LevelData
import java.util.LinkedList
import java.util.Queue
import java.util.Random

object LevelGenerator {

    fun generate(seed: Long = System.nanoTime(), difficulty: Int): LevelData {
        val w = GameEngine.GRID_W
        val h = GameEngine.GRID_H

        val enemyCount = when {
            difficulty <= 3 -> 1
            difficulty <= 7 -> 2
            else -> 4
        }
        val goldTargetCount = when {
            difficulty <= 3 -> 8
            difficulty <= 7 -> 12
            else -> 15
        }

        val random = Random(seed)
        val grid = Array(h) { y ->
            CharArray(w) { x ->
                if (y == 0 || y == h - 1 || x == 0 || x == w - 1) '#' else ' '
            }
        }

        // 1. Place Player at bottom-left
        val pX = 1
        val pY = h - 2
        grid[pY][pX] = 'P'

        // 2. Build continuous ladder spines for vertical mobility
        val mainLadder1 = 8 + random.nextInt(4)
        val mainLadder2 = 18 + random.nextInt(4)
        for (y in 1 until h - 1) {
            grid[y][mainLadder1] = 'H'
            grid[y][mainLadder2] = 'H'
        }

        // 3. Create floor platforms with gaps & ropes
        for (y in 3 until h - 2 step 3) {
            for (x in 1 until w - 1) {
                if (x != mainLadder1 && x != mainLadder2) {
                    if (random.nextDouble() < 0.65) {
                        grid[y][x] = '#'
                    } else if (random.nextDouble() < 0.3) {
                        grid[y][x] = '-'
                    }
                }
            }
        }

        // 4. Place Gold 'G' on valid floor tiles
        var goldPlaced = 0
        var tries = 0
        while (goldPlaced < goldTargetCount && tries < 200) {
            tries++
            val gx = 2 + random.nextInt(w - 4)
            val gy = 1 + random.nextInt(h - 3)
            if (grid[gy][gx] == ' ') {
                val below = grid[gy + 1][gx]
                if (below in listOf('#', 'H') || grid[gy][gx] == '-' || grid[gy][gx] == 'H') {
                    grid[gy][gx] = 'G'
                    goldPlaced++
                }
            }
        }
        while (goldPlaced < goldTargetCount) {
            val gx = 2 + random.nextInt(w - 4)
            val gy = 2 + random.nextInt(h - 4)
            grid[gy][gx] = 'G'
            goldPlaced++
        }

        // 5. Place Enemies 'E' in upper half on valid tiles
        var enemiesPlaced = 0
        var eTries = 0
        while (enemiesPlaced < enemyCount && eTries < 200) {
            eTries++
            val ex = 2 + random.nextInt(w - 4)
            val ey = 1 + random.nextInt(h / 2)
            if (grid[ey][ex] == ' ') {
                val below = grid[ey + 1][ex]
                if (below in listOf('#', 'H') || grid[ey][ex] == '-') {
                    grid[ey][ex] = 'E'
                    enemiesPlaced++
                }
            }
        }
        while (enemiesPlaced < enemyCount) {
            grid[2][2 + enemiesPlaced * 3] = 'E'
            enemiesPlaced++
        }

        // 6. Place Exit 'X' in top right
        val exitX = w - 2
        val exitY = 1
        grid[exitY + 1][exitX] = 'H'
        grid[exitY][exitX] = 'X'

        // 7. Ensure 100% reachability of all coins and exit by auto-carving paths if needed
        ensureAllCoinsReachable(grid, pX, pY)

        val stringGrid = grid.map { it.joinToString("") }

        return LevelData(
            id = -1,
            name = "Случайная карта",
            grid = stringGrid,
            isRandom = true,
            seed = seed
        )
    }

    private fun ensureAllCoinsReachable(grid: Array<CharArray>, startX: Int, startY: Int) {
        val h = grid.size
        val w = grid[0].size

        while (true) {
            val visited = Array(h) { BooleanArray(w) }
            val queue: Queue<Pair<Int, Int>> = LinkedList()
            queue.add(Pair(startX, startY))
            visited[startY][startX] = true

            val dirs = listOf(Pair(0, 1), Pair(0, -1), Pair(1, 0), Pair(-1, 0))
            while (queue.isNotEmpty()) {
                val curr = queue.poll()!!
                val cx = curr.first
                val cy = curr.second
                val currTile = grid[cy][cx]

                for (d in dirs) {
                    val nx = cx + d.first
                    val ny = cy + d.second
                    if (nx in 0 until w && ny in 0 until h && !visited[ny][nx]) {
                        val tile = grid[ny][nx]
                        if (tile != '#') {
                            val belowTile = if (ny + 1 < h) grid[ny + 1][nx] else '#'
                            val hasFloor = belowTile in listOf('#', 'H', 'X') || tile in listOf('-', 'H') || currTile in listOf('-', 'H')
                            if (d.second != 0) {
                                if (tile == 'H' || currTile == 'H' || d.second > 0) {
                                    visited[ny][nx] = true
                                    queue.add(Pair(nx, ny))
                                }
                            } else {
                                if (hasFloor) {
                                    visited[ny][nx] = true
                                    queue.add(Pair(nx, ny))
                                }
                            }
                        }
                    }
                }
            }

            var unreached: Pair<Int, Int>? = null
            for (y in 0 until h) {
                for (x in 0 until w) {
                    if ((grid[y][x] == 'G' || grid[y][x] == 'X') && !visited[y][x]) {
                        unreached = Pair(x, y)
                        break
                    }
                }
                if (unreached != null) break
            }

            if (unreached == null) break // All coins and exit are reachable!

            val targetX = unreached.first
            val targetY = unreached.second

            // Carve a path upwards to make it reachable, preserving 'X' if target is 'X'
            val stopY = if (grid[targetY][targetX] == 'X') targetY + 1 else 1
            for (y in targetY downTo stopY) {
                if (grid[y][targetX] == '#') {
                    grid[y][targetX] = ' '
                }
                if (visited[y][targetX]) break
                grid[y][targetX] = 'H'
            }
        }
    }
}
