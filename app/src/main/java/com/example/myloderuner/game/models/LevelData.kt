package com.example.myloderuner.game.models

data class LevelData(
    val id: Int,
    val name: String,
    val grid: List<String>,
    val isRandom: Boolean = false,
    val seed: Long = 0L
)
