package com.example.myloderuner.game

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloderuner.game.levels.Levels
import com.example.myloderuner.game.models.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val levelId: Int,
    private val isRandom: Boolean,
    private val isNewGame: Boolean,
    private val isCustom: Boolean = false,
    private val progressManager: ProgressManager
) : ViewModel() {

    private val _state = MutableStateFlow(
        initialLoadState(levelId, isRandom, isNewGame, isCustom, progressManager)
    )
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var gameLoopJob: Job? = null
    private var joystickInput: Offset = Offset.Zero
    private var isLevelCompletedFlag = false

    init {
        startGameLoop()
    }

    private fun initialLoadState(levelId: Int, isRandom: Boolean, isNewGame: Boolean, isCustom: Boolean, progressManager: ProgressManager): GameState {
        if (!isNewGame) {
            val saved = progressManager.loadGame()
            if (saved != null && saved.levelId == levelId && saved.isRandom == isRandom) {
                return saved.copy(isPaused = true)
            }
        }

        val levelData = if (isCustom) {
            progressManager.loadCustomLevelData(levelId) ?: Levels.byId(0)
        } else if (isRandom) {
            val randomId = 20 + java.util.Random().nextInt(80)
            Levels.byId(randomId).copy(isRandom = true, name = "Случайный уровень")
        } else {
            Levels.byId(levelId)
        }
        return GameEngine.createInitialState(levelData)
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (isActive) {
                delay(16)
                val current = _state.value
                if (current.status == GameStatus.PLAYING && !current.isPaused) {
                    val updated = GameEngine.update(
                        state = current,
                        joystick = joystickInput,
                        dt = 0.016f
                    )
                    _state.value = updated

                    if (updated.status == GameStatus.WON && !isLevelCompletedFlag) {
                        isLevelCompletedFlag = true
                        if (!updated.isRandom) {
                            progressManager.markLevelCompleted(updated.levelId)
                        }
                        progressManager.clearSavedGame()
                    }
                }
            }
        }
    }

    fun setJoystickInput(offset: Offset) {
        joystickInput = offset
    }

    fun digLeft() {
        val current = _state.value
        if (current.status == GameStatus.PLAYING && !current.isPaused) {
            _state.value = GameEngine.dig(current, -1)
        }
    }

    fun digRight() {
        val current = _state.value
        if (current.status == GameStatus.PLAYING && !current.isPaused) {
            _state.value = GameEngine.dig(current, 1)
        }
    }

    fun pause() {
        _state.update { it.copy(isPaused = true) }
        progressManager.saveGame(_state.value)
    }

    fun resume() {
        _state.update { it.copy(isPaused = false) }
    }

    fun restart() {
        val current = _state.value
        val levelData = if (current.isRandom) {
            val randomId = 20 + java.util.Random().nextInt(80)
            Levels.byId(randomId).copy(isRandom = true, name = "Случайный уровень")
        } else {
            Levels.byId(current.levelId)
        }
        isLevelCompletedFlag = false
        _state.value = GameEngine.createInitialState(levelData).copy(isPaused = false)
        progressManager.clearSavedGame()
    }

    fun nextLevel(): Boolean {
        val current = _state.value
        if (current.isRandom) return true
        return current.levelId < Levels.totalCount() - 1
    }

    fun onAppBackground() {
        pause()
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        if (_state.value.status == GameStatus.PLAYING) {
            progressManager.saveGame(_state.value)
        }
    }
}
