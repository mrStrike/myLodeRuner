package com.example.myloderuner.game

import android.content.Context
import android.content.SharedPreferences
import com.example.myloderuner.game.models.*
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

class ProgressManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("lode_runner_progress", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_COMPLETED_LEVELS = "completed_levels"
        private const val KEY_HAS_SAVE = "has_save"
        private const val KEY_SAVE_LEVEL_ID = "save_level_id"
        private const val KEY_SAVE_IS_RANDOM = "save_is_random"
        private const val KEY_SAVE_LEVEL_NAME = "save_level_name"
        private const val KEY_SAVE_STATE_JSON = "save_state_json"
    }

    fun getUnlockedLevel(): Int {
        return prefs.getInt(KEY_UNLOCKED_LEVEL, 0)
    }

    fun isLevelUnlocked(levelId: Int): Boolean {
        return levelId <= getUnlockedLevel()
    }

    fun isLevelCompleted(levelId: Int): Boolean {
        val completedStr = prefs.getString(KEY_COMPLETED_LEVELS, "") ?: ""
        if (completedStr.isEmpty()) return false
        val list = completedStr.split(",").mapNotNull { it.toIntOrNull() }
        return list.contains(levelId)
    }

    fun markLevelCompleted(levelId: Int) {
        val completedStr = prefs.getString(KEY_COMPLETED_LEVELS, "") ?: ""
        val set = completedStr.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
        set.add(levelId)
        val newCompletedStr = set.joinToString(",")
        val currentUnlocked = getUnlockedLevel()
        val newUnlocked = max(currentUnlocked, levelId + 1)

        prefs.edit()
            .putString(KEY_COMPLETED_LEVELS, newCompletedStr)
            .putInt(KEY_UNLOCKED_LEVEL, newUnlocked)
            .apply()
    }

    fun getCompletedCount(): Int {
        val completedStr = prefs.getString(KEY_COMPLETED_LEVELS, "") ?: ""
        if (completedStr.isEmpty()) return 0
        return completedStr.split(",").mapNotNull { it.toIntOrNull() }.size
    }

    fun resetAllProgress() {
        prefs.edit()
            .putInt(KEY_UNLOCKED_LEVEL, 0)
            .putString(KEY_COMPLETED_LEVELS, "")
            .putBoolean(KEY_HAS_SAVE, false)
            .remove(KEY_SAVE_LEVEL_ID)
            .remove(KEY_SAVE_IS_RANDOM)
            .remove(KEY_SAVE_LEVEL_NAME)
            .remove(KEY_SAVE_STATE_JSON)
            .apply()
    }

    fun hasSavedGame(): Boolean {
        return prefs.getBoolean(KEY_HAS_SAVE, false)
    }

    fun clearSavedGame() {
        prefs.edit()
            .putBoolean(KEY_HAS_SAVE, false)
            .remove(KEY_SAVE_LEVEL_ID)
            .remove(KEY_SAVE_IS_RANDOM)
            .remove(KEY_SAVE_LEVEL_NAME)
            .remove(KEY_SAVE_STATE_JSON)
            .apply()
    }

    fun saveGame(state: GameState) {
        try {
            val json = JSONObject().apply {
                put("levelId", state.levelId)
                put("levelName", state.levelName)
                put("isRandom", state.isRandom)
                put("goldCollected", state.goldCollected)
                put("goldTotal", state.goldTotal)
                put("status", state.status.name)
                put("isPaused", state.isPaused)
                put("seed", state.seed)
                put("lives", state.lives)
                put("score", state.score)
                put("initialPlayerX", state.initialPlayerX)
                put("initialPlayerY", state.initialPlayerY)

                val initEnemiesJson = JSONArray()
                for (p in state.initialEnemies) {
                    val j = JSONObject().apply {
                        put("x", p.first)
                        put("y", p.second)
                    }
                    initEnemiesJson.put(j)
                }
                put("initialEnemies", initEnemiesJson)

                val appLaddersJson = JSONArray()
                for (p in state.appearingLadders) {
                    val j = JSONObject().apply {
                        put("x", p.first)
                        put("y", p.second)
                    }
                    appLaddersJson.put(j)
                }
                put("appearingLadders", appLaddersJson)

                // Grid
                val gridJson = JSONArray()
                for (row in state.grid) {
                    gridJson.put(row.joinToString(""))
                }
                put("grid", gridJson)

                // Player
                val playerJson = JSONObject().apply {
                    put("gridX", state.player.gridX)
                    put("gridY", state.player.gridY)
                    put("targetX", state.player.targetX)
                    put("targetY", state.player.targetY)
                    put("moveProgress", state.player.moveProgress.toDouble())
                    put("isOnLadder", state.player.isOnLadder)
                    put("isOnRope", state.player.isOnRope)
                    put("facing", state.player.facing)
                    put("animFrame", state.player.animFrame)
                }
                put("player", playerJson)

                // Enemies
                val enemiesJson = JSONArray()
                for (e in state.enemies) {
                    val ej = JSONObject().apply {
                        put("id", e.id)
                        put("gridX", e.gridX)
                        put("gridY", e.gridY)
                        put("targetX", e.targetX)
                        put("targetY", e.targetY)
                        put("moveProgress", e.moveProgress.toDouble())
                        put("state", e.state.name)
                        put("stunTimer", e.stunTimer.toDouble())
                        put("respawnTimer", e.respawnTimer.toDouble())
                        put("facing", e.facing)
                        put("animFrame", e.animFrame)
                        put("hasGold", e.hasGold)
                        put("justClimbedOut", e.justClimbedOut)
                    }
                    enemiesJson.put(ej)
                }
                put("enemies", enemiesJson)

                // Holes
                val holesJson = JSONArray()
                for (h in state.holes) {
                    val hj = JSONObject().apply {
                        put("x", h.x)
                        put("y", h.y)
                        put("timer", h.timer.toDouble())
                        put("maxTimer", h.maxTimer.toDouble())
                    }
                    holesJson.put(hj)
                }
                put("holes", holesJson)
            }

            prefs.edit()
                .putBoolean(KEY_HAS_SAVE, true)
                .putInt(KEY_SAVE_LEVEL_ID, state.levelId)
                .putBoolean(KEY_SAVE_IS_RANDOM, state.isRandom)
                .putString(KEY_SAVE_LEVEL_NAME, state.levelName)
                .putString(KEY_SAVE_STATE_JSON, json.toString())
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadGame(): GameState? {
        if (!hasSavedGame()) return null
        return try {
            val jsonStr = prefs.getString(KEY_SAVE_STATE_JSON, null) ?: return null
            val json = JSONObject(jsonStr)

            val levelId = json.getInt("levelId")
            val levelName = json.getString("levelName")
            val isRandom = json.getBoolean("isRandom")
            val goldCollected = json.getInt("goldCollected")
            val goldTotal = json.getInt("goldTotal")
            val status = GameStatus.valueOf(json.getString("status"))
            val isPaused = json.optBoolean("isPaused", false)
            val seed = json.optLong("seed", 0L)
            val lives = json.optInt("lives", 3)
            val score = json.optInt("score", 0)
            val initialPlayerX = json.optInt("initialPlayerX", 1)
            val initialPlayerY = json.optInt("initialPlayerY", 1)

            val initEnemiesJson = json.optJSONArray("initialEnemies")
            val initialEnemies = mutableListOf<Pair<Int, Int>>()
            if (initEnemiesJson != null) {
                for (i in 0 until initEnemiesJson.length()) {
                    val j = initEnemiesJson.getJSONObject(i)
                    initialEnemies.add(Pair(j.getInt("x"), j.getInt("y")))
                }
            }

            val appLaddersJson = json.optJSONArray("appearingLadders")
            val appearingLadders = mutableListOf<Pair<Int, Int>>()
            if (appLaddersJson != null) {
                for (i in 0 until appLaddersJson.length()) {
                    val j = appLaddersJson.getJSONObject(i)
                    appearingLadders.add(Pair(j.getInt("x"), j.getInt("y")))
                }
            }

            // Grid with safety row padding
            val gridJson = json.getJSONArray("grid")
            val grid = mutableListOf<MutableList<Char>>()
            for (i in 0 until gridJson.length()) {
                var rowStr = gridJson.getString(i)
                while (rowStr.length < GameEngine.GRID_W) {
                    rowStr += "#"
                }
                if (rowStr.length > GameEngine.GRID_W) {
                    rowStr = rowStr.substring(0, GameEngine.GRID_W)
                }
                grid.add(rowStr.toMutableList())
            }

            // Player
            val pj = json.getJSONObject("player")
            val player = Player(
                gridX = pj.getInt("gridX"),
                gridY = pj.getInt("gridY"),
                targetX = pj.optInt("targetX", -1),
                targetY = pj.optInt("targetY", -1),
                moveProgress = pj.optDouble("moveProgress", 0.0).toFloat(),
                isOnLadder = pj.optBoolean("isOnLadder", false),
                isOnRope = pj.optBoolean("isOnRope", false),
                facing = pj.optInt("facing", 1),
                animFrame = pj.optInt("animFrame", 0)
            )

            // Enemies
            val ejArray = json.getJSONArray("enemies")
            val enemies = mutableListOf<Enemy>()
            for (i in 0 until ejArray.length()) {
                val ej = ejArray.getJSONObject(i)
                enemies.add(
                    Enemy(
                        id = ej.getInt("id"),
                        gridX = ej.getInt("gridX"),
                        gridY = ej.getInt("gridY"),
                        targetX = ej.optInt("targetX", -1),
                        targetY = ej.optInt("targetY", -1),
                        moveProgress = ej.optDouble("moveProgress", 0.0).toFloat(),
                        state = EnemyState.valueOf(ej.getString("state")),
                        stunTimer = ej.optDouble("stunTimer", 0.0).toFloat(),
                        respawnTimer = ej.optDouble("respawnTimer", 0.0).toFloat(),
                        facing = ej.optInt("facing", 1),
                        animFrame = ej.optInt("animFrame", 0),
                        hasGold = ej.optBoolean("hasGold", false),
                        justClimbedOut = ej.optBoolean("justClimbedOut", false)
                    )
                )
            }

            // Holes
            val hjArray = json.getJSONArray("holes")
            val holes = mutableListOf<Hole>()
            for (i in 0 until hjArray.length()) {
                val hj = hjArray.getJSONObject(i)
                holes.add(
                    Hole(
                        x = hj.getInt("x"),
                        y = hj.getInt("y"),
                        timer = hj.getDouble("timer").toFloat(),
                        maxTimer = hj.getDouble("maxTimer").toFloat()
                    )
                )
            }

            GameState(
                levelId = levelId,
                levelName = levelName,
                isRandom = isRandom,
                grid = grid,
                player = player,
                enemies = enemies,
                holes = holes,
                goldCollected = goldCollected,
                goldTotal = goldTotal,
                status = status,
                isPaused = isPaused,
                seed = seed,
                lives = lives,
                score = score,
                initialPlayerX = initialPlayerX,
                initialPlayerY = initialPlayerY,
                initialEnemies = initialEnemies,
                appearingLadders = appearingLadders
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    data class CustomLevel(
        val id: Int,
        val name: String,
        val grid: List<String>
    )

    fun saveCustomLevel(levelName: String, grid: List<String>, existingId: Int? = null): Int {
        val list = getCustomLevelsMutable()
        val id = existingId ?: (list.maxOfOrNull { it.id }?.let { if (it >= 1000) it + 1 else 1000 } ?: 1000)

        val index = list.indexOfFirst { it.id == id }
        val customLevel = CustomLevel(id = id, name = levelName.ifBlank { "Уровень $id" }, grid = grid)
        if (index >= 0) {
            list[index] = customLevel
        } else {
            list.add(customLevel)
        }
        saveCustomLevelsList(list)
        return id
    }

    fun loadCustomLevelData(levelId: Int): LevelData? {
        val list = getCustomLevelsMutable()
        val custom = list.find { it.id == levelId } ?: return null
        return LevelData(
            id = custom.id,
            name = custom.name,
            grid = custom.grid,
            isRandom = false,
            seed = 0L
        )
    }

    fun getCustomLevels(): List<CustomLevel> {
        return getCustomLevelsMutable()
    }

    fun deleteCustomLevel(levelId: Int) {
        val list = getCustomLevelsMutable()
        list.removeAll { it.id == levelId }
        saveCustomLevelsList(list)
    }

    private fun getCustomLevelsMutable(): MutableList<CustomLevel> {
        val jsonStr = prefs.getString("custom_levels_json", null) ?: return mutableListOf()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val result = mutableListOf<CustomLevel>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.getInt("id")
                val name = obj.getString("name")
                val gridJson = obj.getJSONArray("grid")
                val grid = mutableListOf<String>()
                for (j in 0 until gridJson.length()) {
                    grid.add(gridJson.getString(j))
                }
                result.add(CustomLevel(id, name, grid))
            }
            result
        } catch (e: Exception) {
            e.printStackTrace()
            mutableListOf()
        }
    }

    private fun saveCustomLevelsList(list: List<CustomLevel>) {
        try {
            val jsonArray = JSONArray()
            for (cl in list) {
                val obj = JSONObject().apply {
                    put("id", cl.id)
                    put("name", cl.name)
                    val gridArray = JSONArray()
                    for (row in cl.grid) {
                        gridArray.put(row)
                    }
                    put("grid", gridArray)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString("custom_levels_json", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
