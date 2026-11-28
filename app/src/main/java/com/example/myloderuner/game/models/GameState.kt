package com.example.myloderuner.game.models

enum class GameStatus {
    PLAYING,
    WON,
    DEAD,
    PAUSED
}

data class GameState(
    val levelId: Int,
    val levelName: String,
    val isRandom: Boolean,
    val grid: List<MutableList<Char>>,
    val player: Player,
    val enemies: List<Enemy>,
    val holes: List<Hole>,
    val goldCollected: Int,
    val goldTotal: Int,
    val status: GameStatus,
    val isPaused: Boolean = false,
    val seed: Long = 0L,
    val lives: Int = 3,
    val score: Int = 0,
    val initialPlayerX: Int = 1,
    val initialPlayerY: Int = 1,
    val initialEnemies: List<Pair<Int, Int>> = emptyList(),
    val appearingLadders: List<Pair<Int, Int>> = emptyList(),
    val isDying: Boolean = false,
    val deathTimer: Float = 0f,
    val teleportCooldown: Float = 0f
)
