package com.example.myloderuner.game.levels

import com.example.myloderuner.game.models.LevelData

object Level2 {
    val data = LevelData(
        id = 2,
        name = "Ловушка",
        grid = listOf(
            "############################",
            "#X   H----G----H--------G #",
            "#####H#########H############",
            "#    HG        H# G        #",
            "#   #####      H#####      #",
            "# G   H   G    HHHH    G   #",
            "######H########   H#########",
            "#     H       #   H        #",
            "# G   H   G   #   H    G   #",
            "######H########   H#########",
            "#     H       #   H        #",
            "# G   H   G   #   H    G   #",
            "######H########H  H#########",
            "#     H        H EH        #",
            "#P    H       #H  H        #",
            "############################"
        )
    )
}
