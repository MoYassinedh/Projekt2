package gui.Components

import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.visual.ImageVisual

private const val BOARD = "Board.png"

class Board(posX:Int, posY:Int, width:Int, height:Int): Pane<ComponentView>(
    posX = posX,
    posY = posY,
    width = width,
    height = height,
    visual = ImageVisual(BOARD,width = width,height = height)) {

    val patternLine1 = LinearLayout<TokenView>(posX = 20+340,   posY = 20+0,    width = 80,     height = 80,spacing = 5)
    val patternLine2 = LinearLayout<TokenView>(posX = 20+255,   posY = 20+85,   width = 165,    height = 80,spacing = 5)
    val patternLine3 = LinearLayout<TokenView>(posX = 20+170,   posY = 20+170,  width = 250,    height = 80,spacing = 5)
    val patternLine4 = LinearLayout<TokenView>(posX = 20+85,    posY = 20+255,  width = 335,    height = 80,spacing = 5)
    val patternLine5 = LinearLayout<TokenView>(posX = 20+0,     posY = 20+340,  width = 420,    height = 80,spacing = 5)

    val floorLine = LinearLayout<TokenView>(posX = 25+0,posY = 60+340,width = 400,height = 80,spacing = 5)

    val wall = GridPane<TokenView>(posX = 20+340+30,posY = 340+20,columns = 5,rows = 5,spacing = 5)

    init{
        add(patternLine1)
        add(patternLine2)
        add(patternLine3)
        add(patternLine4)
        add(patternLine5)
        add(floorLine)
        add(wall)
    }

    /**
     * Adds a tile of all full patternLines to the wall and updates the player's score
     */
    fun fillWall(){

    }

    /**
     * Adds all tiles from the list to patternLine
     */
    fun addToPatternLine(index:Int, list :MutableList<TokenView>){

    }
}