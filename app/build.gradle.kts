import java.util.Random
import java.io.File
import java.util.LinkedList
import java.util.Queue

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.myloderuner"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.myloderuner"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set("MyLodeRuner.apk")
        }
    }
}

tasks.register("generateLevels") {
    doLast {
        val outputDir = file("src/main/java/com/example/myloderuner/game/levels")
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        val levelDataEntries = mutableListOf<String>()
        for (i in 0..19) {
            levelDataEntries.add("Level$i.data")
        }

        val w = 28
        val h = 16

        for (id in 20..99) {
            val seed = id * 1337L + 42L
            val random = Random(seed)

            val enemyCount = 1 + (id - 20) * 4 / 79 // 1 to 5
            val goldTargetCount = 10 + (id - 20) * 10 / 79 // 10 to 20

            val grid = Array(h) { y ->
                CharArray(w) { x ->
                    if (y == 0 || y == h - 1 || x == 0 || x == w - 1) {
                        if (y == h - 1 && (x in 1..4 || x in w - 5..w - 2)) 'B' else '#'
                    } else ' '
                }
            }

            val pX = 1
            val pY = h - 2
            grid[pY][pX] = 'P'

            val exitX = w - 2
            val exitY = 1
            grid[exitY][exitX] = 'X'

            val ladderCols = listOf(6, 11, 16, 21)
            for (lc in ladderCols) {
                for (y in 1 until h - 1) {
                    if (random.nextDouble() < 0.85) {
                        grid[y][lc] = 'H'
                    } else if (id % 3 == 0 && y in 2..5) {
                        grid[y][lc] = 'S'
                    }
                }
            }

            for (y in 3 until h - 2 step 2) {
                for (x in 1 until w - 1) {
                    if (grid[y][x] == ' ') {
                        val roll = random.nextDouble()
                        if (roll < 0.55) {
                            grid[y][x] = if (random.nextDouble() < 0.25) 'F' else '#'
                        } else if (roll < 0.85) {
                            grid[y][x] = '-'
                        }
                    }
                }
            }

            var goldPlaced = 0
            var tries = 0
            while (goldPlaced < goldTargetCount && tries < 300) {
                tries++
                val gx = 2 + random.nextInt(w - 4)
                val gy = 1 + random.nextInt(h - 3)
                if (grid[gy][gx] == ' ') {
                    val below = grid[gy + 1][gx]
                    if (below in listOf('#', 'B', 'H', 'F') || grid[gy][gx] == '-' || below == 'X') {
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

            var enemiesPlaced = 0
            var eTries = 0
            while (enemiesPlaced < enemyCount && eTries < 300) {
                eTries++
                val ex = 2 + random.nextInt(w - 4)
                val ey = 1 + random.nextInt(h / 2)
                if (grid[ey][ex] == ' ') {
                    val below = if (ey < h - 1) grid[ey + 1][ex] else '#'
                    if (below in listOf('#', 'B', 'H', 'F') || grid[ey][ex] == '-') {
                        grid[ey][ex] = 'E'
                        enemiesPlaced++
                    }
                }
            }
            while (enemiesPlaced < enemyCount) {
                grid[2][2 + enemiesPlaced * 3] = 'E'
                enemiesPlaced++
            }

            while (true) {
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

                if (unreached == null) break

                val targetX = unreached.first
                val targetY = unreached.second
                val stopY = if (grid[targetY][targetX] == 'X') targetY + 1 else 1
                for (y in targetY downTo stopY) {
                    if (grid[y][targetX] == '#' || grid[y][targetX] == 'B') {
                        grid[y][targetX] = ' '
                    }
                    if (visited[y][targetX]) break
                    grid[y][targetX] = 'H'
                }
            }

            val stringGrid = grid.map { it.joinToString("") }

            val fileContent = """
package com.example.myloderuner.game.levels

import com.example.myloderuner.game.models.LevelData

object Level$id {
    val data = LevelData(
        id = $id,
        name = "Уровень $id",
        grid = listOf(
${stringGrid.joinToString(",\n") { "            \"$it\"" }}
        )
    )
}
""".trimIndent()

            File(outputDir, "Level$id.kt").writeText(fileContent)
            levelDataEntries.add("Level$id.data")
        }

        val levelsKtContent = """
package com.example.myloderuner.game.levels

import com.example.myloderuner.game.models.LevelData

object Levels {
    private val levelsList = listOf(
        ${levelDataEntries.joinToString(",\n        ")}
    )

    fun byId(id: Int): LevelData {
        return levelsList.find { it.id == id } ?: throw IllegalArgumentException("Level ${'$'}id not found")
    }

    fun totalCount(): Int = levelsList.size
}
""".trimIndent()

        File(outputDir, "Levels.kt").writeText(levelsKtContent)
        println("Successfully generated Level20 to Level99 and updated Levels.kt!")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
