package com.example.myloderuner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myloderuner.ui.EditorScreen
import com.example.myloderuner.ui.GameScreen
import com.example.myloderuner.ui.LevelSelectScreen
import com.example.myloderuner.ui.MainMenuScreen
import com.example.myloderuner.game.ProgressManager
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val progressManager = remember { ProgressManager(context) }

    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") {
            MainMenuScreen(
                onNewGame = {
                    navController.navigate("game/0?new=true&random=false&custom=false") {
                        popUpTo("menu")
                    }
                },
                onResumeGame = {
                    val saved = progressManager.loadGame()
                    val levelId = saved?.levelId ?: 0
                    val isRandom = saved?.isRandom ?: false
                    val isCustom = levelId >= 1000
                    if (isRandom) {
                        navController.navigate("game/random") {
                            popUpTo("menu")
                        }
                    } else {
                        navController.navigate("game/$levelId?new=false&random=false&custom=$isCustom") {
                            popUpTo("menu")
                        }
                    }
                },
                onRandomGame = {
                    navController.navigate("game/random") {
                        popUpTo("menu")
                    }
                },
                onSelectLevel = {
                    navController.navigate("levels")
                },
                onOpenEditor = {
                    navController.navigate("editor")
                }
            )
        }
        composable("levels") {
            LevelSelectScreen(
                onBack = { navController.popBackStack() },
                onLevelSelected = { levelId ->
                    navController.navigate("game/$levelId?new=true&random=false&custom=false")
                },
                onOpenEditor = {
                    navController.navigate("editor")
                },
                onEditCustomLevel = { levelId ->
                    navController.navigate("editor/$levelId")
                },
                onPlayCustomLevel = { levelId ->
                    navController.navigate("game/$levelId?new=true&random=false&custom=true")
                }
            )
        }
        composable("editor") {
            EditorScreen(
                levelId = null,
                onBack = { navController.popBackStack() },
                onPlayCustom = { levelId ->
                    navController.navigate("game/$levelId?new=true&random=false&custom=true")
                }
            )
        }
        composable(
            route = "editor/{levelId}",
            arguments = listOf(navArgument("levelId") { type = NavType.IntType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId")
            EditorScreen(
                levelId = levelId,
                onBack = { navController.popBackStack() },
                onPlayCustom = { id ->
                    navController.navigate("game/$id?new=true&random=false&custom=true")
                }
            )
        }
        composable(
            route = "game/{levelId}?new={new}&random={random}&custom={custom}",
            arguments = listOf(
                navArgument("levelId") { type = NavType.IntType },
                navArgument("new") { type = NavType.BoolType; defaultValue = true },
                navArgument("random") { type = NavType.BoolType; defaultValue = false },
                navArgument("custom") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 0
            val isNew = backStackEntry.arguments?.getBoolean("new") ?: true
            val isRandom = backStackEntry.arguments?.getBoolean("random") ?: false
            val isCustom = backStackEntry.arguments?.getBoolean("custom") ?: false

            GameScreen(
                levelId = levelId,
                isRandom = isRandom,
                isNewGame = isNew,
                isCustom = isCustom,
                onBackToMenu = {
                    navController.navigate("menu") {
                        popUpTo("menu") { inclusive = true }
                    }
                },
                onNextLevel = {
                    val nextId = levelId + 1
                    navController.navigate("game/$nextId?new=true&random=false&custom=false") {
                        popUpTo("game/$levelId") { inclusive = true }
                    }
                }
            )
        }
        composable("game/random") {
            GameScreen(
                levelId = -1,
                isRandom = true,
                isNewGame = true,
                isCustom = false,
                onBackToMenu = {
                    navController.navigate("menu") {
                        popUpTo("menu") { inclusive = true }
                    }
                },
                onNextLevel = {}
            )
        }
    }
}
