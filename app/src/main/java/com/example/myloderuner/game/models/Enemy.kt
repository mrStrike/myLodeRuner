package com.example.myloderuner.game.models

import androidx.compose.ui.graphics.Color
enum class EnemyState {
    NORMAL,
    FALLING,
    IN_HOLE,
    CLIMBING_OUT,
    DEAD
}

// Функция автоматически назначает цвет на основе ID врага.
// Это гарантирует, что при загрузке сохранения цвет восстановится правильно без изменения JSON.
fun getEnemyColorById(id: Int): Color {
    val colors = listOf(
        Color(0xFFE53935), // 0: Красный
        Color(0xFF43A047), // 1: Зеленый
        Color(0xFF1E88E5), // 2: Синий
        Color(0xFFD81B60), // 3: Розовый
        Color(0xFF8E24AA), // 4: Малиновый (Фиолетовый)
        Color(0xFFFF8F00)  // 5: Оранжевый (если врагов больше 5)
    )
    return colors[id % colors.size]
}

data class Enemy(
    val id: Int,
    var gridX: Int,
    var gridY: Int,
    var targetX: Int = -1,
    var targetY: Int = -1,
    var moveProgress: Float = 0f,
    var state: EnemyState = EnemyState.NORMAL,
    var stunTimer: Float = 0f,
    var respawnTimer: Float = 0f,
    var facing: Int = 1,
    var animFrame: Int = 0,
    var hasGold: Boolean = false,
    var goldOriginX: Int = -1,
    var goldOriginY: Int = -1,
    var justClimbedOut: Boolean = false, // НОВЫЙ ФЛАГ
    val color: Color = getEnemyColorById(id) // Цвет вычисляется автоматически!
)
