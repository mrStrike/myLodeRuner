package com.example.myloderuner.game.levels

import com.example.myloderuner.game.models.LevelData

object Level1 {
    val data = LevelData(
        id = 1,
        name = "Первый спуск",
        grid = listOf(
            "############################",
            "#X---H-------------------G #",
            "#####H############## #######",
            "#   GH    G        # #     #",
            "#####H######   ##### # G   #",
            "#   GH    G    #     ##### #",
            "#####H##############       #",
            "#    H             G       #",
            "#   GH    G    #############",
            "#####H##############       #",
            "#    H             G       #",
            "#   GH    G    #############",
            "#####H##############       #",
            "#    H            E        #",
            "#P   H                     #",
            "############################"
        )
    )
}
