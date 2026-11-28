package com.example.myloderuner.ui.theme

import androidx.compose.ui.graphics.Color

data class LevelTheme(
    val name: String,
    val brickColor: Color,
    val mortarColor: Color,
    val bedrockColor: Color,
    val bedrockStroke: Color,
    val ladderColor: Color,
    val ropeColor: Color,
    val backgroundColor: Color = Color(0xFF121212)
)

fun getLevelTheme(levelId: Int, isRandom: Boolean = false): LevelTheme {
    val effectiveId = if (isRandom) {
        val positiveHash = levelId.hashCode() and 0x7FFFFFFF
        if (positiveHash == 0) 25 else positiveHash % 100
    } else {
        if (levelId < 0) 0 else levelId
    }

    return when {
        effectiveId < 20 -> LevelTheme(
            name = "Классический замок",
            brickColor = Color(0xFF8B4513),
            mortarColor = Color(0xFF3E1F0B),
            bedrockColor = Color(0xFF666666),
            bedrockStroke = Color(0xFF333333),
            ladderColor = Color(0xFFC0C0C0),
            ropeColor = Color(0xFFD2B48C),
            backgroundColor = Color(0xFF121212)
        )
        effectiveId < 40 -> LevelTheme(
            name = "Египетская гробница",
            brickColor = Color(0xFFC67D0A),
            mortarColor = Color(0xFF5C3300),
            bedrockColor = Color(0xFF7D5A29),
            bedrockStroke = Color(0xFF3E2B10),
            ladderColor = Color(0xFFE0A93B),
            ropeColor = Color(0xFFF4C430),
            backgroundColor = Color(0xFF121212)
        )
        effectiveId < 60 -> LevelTheme(
            name = "Ледяная пещера",
            brickColor = Color(0xFF0288D1),
            mortarColor = Color(0xFF014361),
            bedrockColor = Color(0xFF455A64),
            bedrockStroke = Color(0xFF1C313A),
            ladderColor = Color(0xFFB3E5FC),
            ropeColor = Color(0xFF81D4FA),
            backgroundColor = Color(0xFF121212)
        )
        effectiveId < 80 -> LevelTheme(
            name = "Неоновый киберпанк",
            brickColor = Color(0xFF4A148C),
            mortarColor = Color(0xFF1A0033),
            bedrockColor = Color(0xFF37474F),
            bedrockStroke = Color(0xFF00E676),
            ladderColor = Color(0xFF00E676),
            ropeColor = Color(0xFFFF4081),
            backgroundColor = Color(0xFF121212)
        )
        else -> LevelTheme(
            name = "Вулканический замок",
            brickColor = Color(0xFFB71C1C),
            mortarColor = Color(0xFF4A0000),
            bedrockColor = Color(0xFF424242),
            bedrockStroke = Color(0xFFFF3D00),
            ladderColor = Color(0xFFFFA000),
            ropeColor = Color(0xFFFF6E40),
            backgroundColor = Color(0xFF121212)
        )
    }
}
