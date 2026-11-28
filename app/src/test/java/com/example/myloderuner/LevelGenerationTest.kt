package com.example.myloderuner

import com.example.myloderuner.game.levels.Levels
import org.junit.Test
import org.junit.Assert.*
import java.util.LinkedList
import java.util.Queue

class LevelGenerationTest {
    @Test
    fun testAllLevelsReachabilityAndExit() {
        assertEquals(100, Levels.totalCount())
        for (i in 0 until 100) {
            val level = Levels.byId(i)
            assertNotNull(level)
            assertEquals(i, level.id)
            assertTrue(level.grid.isNotEmpty())
            
            val grid = level.grid
            assertEquals(28, grid[0].length)
            assertEquals(16, grid.size)

            var pCount = 0
            var xCount = 0
            var pX = 1
            var pY = 1
            for (y in grid.indices) {
                for (x in grid[y].indices) {
                    when (grid[y][x]) {
                        'P' -> {
                            pCount++
                            pX = x
                            pY = y
                        }
                        'X' -> xCount++
                    }
                }
            }
            assertEquals("Level $i should have exactly 1 player P", 1, pCount)
            assertEquals("Level $i should have exactly 1 exit X", 1, xCount)

            // BFS reachability check for gold and exit
            val h = grid.size
            val w = grid[0].length
            val visited = Array(h) { BooleanArray(w) }
            val queue: Queue<Pair<Int, Int>> = LinkedList()
            queue.add(Pair(pX, pY))
            visited[pY][pX] = true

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
                        if (tile != '#' && tile != 'B') {
                            val belowTile = if (ny < h - 1) grid[ny + 1][nx] else '#'
                            val hasFloor = belowTile in listOf('#', 'B', 'H', 'F', 'X') || tile in listOf('-', 'H', 'S') || currTile in listOf('-', 'H', 'S')
                            if (d.second != 0) {
                                if (tile in listOf('H', 'S') || currTile in listOf('H', 'S') || d.second > 0) {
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

            for (y in 0 until h) {
                for (x in 0 until w) {
                    val tile = grid[y][x]
                    assertTrue("Level $i: tile '$tile' at ($x, $y) is unreachable", 
                        !(tile == 'G' || tile == '$' || tile == 'X') || visited[y][x])
                }
            }
        }
    }
}
