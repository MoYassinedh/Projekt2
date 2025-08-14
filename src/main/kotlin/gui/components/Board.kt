package gui.components

import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

private const val BOARD = "Board.png"

class Board(posX:Int, posY:Int,val size: Double = 1.0): Pane<ComponentView>(
    posX = posX,
    posY = posY,
    width = 750*size,
    height = 500*size,
    visual = ImageVisual(BOARD)) {

    val patternLine1 = LinearLayout<TokenView>(posX = (24+260)*size,    posY = (16)*size,
                                                width = 65*size,    height = 65*size)
    val patternLine2 = LinearLayout<TokenView>(posX = (24+195)*size,    posY = (20+65)*size,
                                                width = 130*size,   height = 65*size)
    val patternLine3 = LinearLayout<TokenView>(posX = (24+130)*size,    posY = (20+130+4)*size,
                                                width = 195*size,   height = 65*size)
    val patternLine4 = LinearLayout<TokenView>(posX = (24+65)*size,     posY = (20+195+6)*size,
                                                width = 260*size,   height = 65*size)
    val patternLine5 = LinearLayout<TokenView>(posX = (24+0)*size,      posY = (20+260+8)*size,
                                                width = 325*size,   height = 65*size)

    val floorLine = LinearLayout<TokenView>(posX = 25+0,posY = 60+340,width = 400,height = 80,spacing = 5)

    val wall = GridPane<TokenView>(posX = 563*size,posY = 185*size,columns = 5,rows = 5,spacing = 5*size)

    val playerLabel = Label(
        posX = 20*size,
        posY = 20*size,
        width = 100*size,
        height = 40*size,
        font = Font(30.0*size),
        text = "Player"
    )
    val scoreLabel = Label(
        posX = 25*size,
        posY = 50*size,
        width = 80*size,
        height = 40*size,
        font = Font(30.0*size),
        text = "Score"
    )

    init{
        add(playerLabel)
        add(scoreLabel)
        add(patternLine1)
        add(patternLine2)
        add(patternLine3)
        add(patternLine4)
        add(patternLine5)
        add(floorLine)
        add(wall)
        initializeWall()
    }

    //this is how Tokens has to be put in pattern line:
    //patternLine1.add(TokenView(width = 65*size, height = 65*size)

    /**
     * fills table with transparent Token, so the table is shown.
     */
    private fun initializeWall() {
        var j: Int
        for (i in 0..wall.rows-1) {
            j=i
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(0,60,110,0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+1)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(235,171,4,0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+2)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(37,164,191,0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+3)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(225,58,25, 0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+4)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(11,21,12, 0.5))
        }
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