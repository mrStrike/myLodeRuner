package com.example.myloderuner.ui

import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (Offset) -> Unit
) {
    val baseSize = 80.dp
    val stickSize = 36.dp
    val maxRadius = 30f // dp radius for stick movement

    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val animatedOffset by animateOffsetAsState(targetValue = dragOffset)

    val currentVector = remember(dragOffset) {
        val dist = hypot(dragOffset.x, dragOffset.y)
        if (dist < 5f) {
            Offset.Zero
        } else {
            val nx = (dragOffset.x / maxRadius).coerceIn(-1f, 1f)
            val ny = (dragOffset.y / maxRadius).coerceIn(-1f, 1f)
            Offset(nx, ny)
        }
    }

    LaunchedEffect(currentVector) {
        onMove(currentVector)
    }

    Box(
        modifier = modifier
            .size(baseSize)
            .background(Color.White.copy(alpha = 0.15f), CircleShape)
            .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { },
                    onDragEnd = {
                        dragOffset = Offset.Zero
                    },
                    onDragCancel = {
                        dragOffset = Offset.Zero
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val newOffset = dragOffset + dragAmount
                        val dist = hypot(newOffset.x, newOffset.y)
                        dragOffset = if (dist > maxRadius) {
                            val angle = kotlin.math.atan2(newOffset.y, newOffset.x)
                            Offset(kotlin.math.cos(angle) * maxRadius, kotlin.math.sin(angle) * maxRadius)
                        } else {
                            newOffset
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(stickSize)
                .offset {
                    IntOffset(animatedOffset.x.roundToInt(), animatedOffset.y.roundToInt())
                }
                .background(Color.White.copy(alpha = 0.6f), CircleShape)
        )
    }
}
