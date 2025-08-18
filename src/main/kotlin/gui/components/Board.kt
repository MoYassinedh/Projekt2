package gui.components

import entity.Tile
import getCurrentGame
import service.RootService
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.util.BidirectionalMap
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual

private const val BOARD = "Board.png"

/**
 * This class represents the game board in Azul.
 */
class Board(posX:Int, posY:Int,val size: Double = 1.0, val rootService: RootService): Pane<ComponentView>(
    posX = posX,
    posY = posY,
    width = 750*size,
    height = 500*size,
    visual = ImageVisual(BOARD)) {
    private val tokenMap: BidirectionalMap<Tile, TokenView> = BidirectionalMap()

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

    val patternLines = listOf(patternLine1, patternLine2, patternLine3, patternLine4, patternLine5)

    val floorLine = LinearLayout<TokenView>(posX = (25+0)*size, posY = (60+340)*size,
                                            width = 595*size, height = 75*size, spacing = 20)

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

    /**
     * The constructor for the Board class.
     */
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

    /**
     * Fills table with Token, so the player can see where which Token will be placed.
     */
    private fun initializeWall() {
        var j: Int
        for (i in 0..wall.rows-1) {     //Blau
            j=i
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(0,60,110,0.5))
        }
        for (i in 0..wall.rows-1) {     //Gelb
            j=(i+1)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(235,171,4,0.5))
        }
        for (i in 0..wall.rows-1) {     //Rot
            j=(i+2)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(225,58,25, 0.5))
        }
        for (i in 0..wall.rows-1) {     //Schwarz
            j=(i+3)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(11,21,12, 0.5))
        }
        for (i in 0..wall.rows-1) {     //Hellblau
            j=(i+4)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(37,164,191,0.5))
        }
    }

    /**
     * Adds one tile of all full patternLines to the wall.
     */
    fun fillWall(){
        for(row in 0..patternLines.size-1) {
            if(patternLines[row].numberOfComponents() == (row+1)) {
                when(patternLines[row].components[0].visual) {
                    ImageVisual("FlieseBlau") ->
                                                    addToWall(row,0, ImageVisual("FlieseBlau"))
                    ImageVisual("FlieseGelb") ->
                                                    addToWall(row,1, ImageVisual("FlieseGelb"))
                    ImageVisual("FlieseRot") ->
                                                    addToWall(row,2, ImageVisual("FlieseRot"))
                    ImageVisual("FlieseSchwarz") ->
                                                    addToWall(row,3, ImageVisual("FlieseSchwarz"))
                    ImageVisual("FlieseHellblau") ->
                                                    addToWall(row,4, ImageVisual("FlieseHellblau"))
                }
            }
        }
    }

    private fun addToWall(row: Int, pos: Int, visual: Visual) {
        val pos = wall[row, (row + pos) % 5]
        checkNotNull(pos)
        pos.visual = visual
        patternLines[row].removeAll{token -> token.visual == visual}
    }

    /**
     * Adds all tiles from the list to patternLine.
     * @param index
     * @param list
     */
    fun addToPatternLine(index:Int, list :MutableList<TokenView>){
        when(index){
            1 -> addNotEmpty(list, 0)
            2 -> repeat(2) {addNotEmpty(list, 1)}
            3 -> repeat(3) {addNotEmpty(list, 2)}
            4 -> repeat(4) {addNotEmpty(list, 3)}
            5 -> repeat(5) {addNotEmpty(list, 4)}
            else -> return
        }
        if(list.isNotEmpty()){
            addToFloorLine(list)
        }
    }

    /**
     * Checks whether there are Token left in list. If so, it adds one Token to the pattern line and removes a
     * Token from the list.
     * @param list of TokenView, that will be added to patternLine
     * @param index of patternLine, starting at 0
     */
    private fun addNotEmpty(list: MutableList<TokenView>, index: Int){
        if(list.isNotEmpty() && patternLines[index].numberOfComponents() <= index){
            patternLines[index].add(TokenView(width = 65*size, height = 65*size, visual = list[0].visual))
            list.removeAt(0)
        }
    }

    /**
     * Adds all tiles from the list to patternLine.
     * @param list
     */
    fun addToFloorLine(list :MutableList<TokenView>) : MutableList<TokenView>{
        for(l in list) {
            if (floorLine.numberOfComponents() <= 7) {
                floorLine.add(TokenView(width = 75 * size, height = 75 * size, visual = list[0].visual))
            }
        }
        return list
    }
}