package com.example.myloderuner.game.models

data class Player(
    var gridX: Int,
    var gridY: Int,
    var targetX: Int = -1,
    var targetY: Int = -1,
    var moveProgress: Float = 0f,
    var isOnLadder: Boolean = false,
    var isOnRope: Boolean = false,
    var facing: Int = 1,
    var animFrame: Int = 0
)
