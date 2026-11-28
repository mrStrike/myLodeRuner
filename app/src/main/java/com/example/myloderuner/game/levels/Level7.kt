package com.example.myloderuner.game.levels

import com.example.myloderuner.game.models.LevelData

object Level7 {
    val data = LevelData(
        id = 7,
        name = "Спуск в шахту",
        grid = listOf(
            "############################",
            "#X---H----G---------G----G #",
            "#####H### ######### ########",
            "#    H  # #       # #      #",
            "#   GH  # #   G   # #  G   #",
            "#####H### #H####### ###### #",
            "#    H    #H               #",
            "# G  H  G #H  G      G     #",
            "#####H#####H###############",
            "#    H     H               #",
            "# G  H  G  H  G      G     #",
            "#####H#####H###############",
            "#    H     H    E          #",
            "#P   H     H               #",
            "############################",
            "############################"
        )
    )
}
