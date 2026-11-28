package com.example.myloderuner.game.levels

import com.example.myloderuner.game.models.LevelData

object Level3 {
    val data = LevelData(
        id = 3,
        name = "Лабиринт",
        grid = listOf(
            "############################",
            "#X-H----G-----------S------#",
            "###H###H######### ####HH####",
            "#  H  #H#       # #   H    #",
            "# GH  #H#   G   # #   HG   #",
            "##### #H#    #### # #H######",
            "#   # #H#  H      # #H   # #",
            "#   # #H###H#   G # #H G # #",
            "#   # #H   H# ##### #H#### #",
            "# G # #####H# #   # #H   # #",
            "### #      H# #   # #H#### #",
            "#   H   G  H#     # #H   # #",
            "#   H######## #H-----H##   #",
            "#   H         #H  E #H     #",
            "#P--H---------#H### HH#### #",
            "############################"
        )
    )
}
