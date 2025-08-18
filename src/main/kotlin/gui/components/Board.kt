package gui.components

import getCurrentGame
import service.RootService
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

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

    val patternLine1 = LinearLayout<TokenView>(posX = (24+260)*size,    posY = (16)*size,
                                                width = 65*size, height = 65*size, alignment = Alignment.CENTER_RIGHT)
    val patternLine2 = LinearLayout<TokenView>(posX = (24+195)*size,    posY = (20+65)*size,
                                                width = 130*size, height = 65*size, alignment = Alignment.CENTER_RIGHT)
    val patternLine3 = LinearLayout<TokenView>(posX = (24+130)*size,    posY = (20+130+4)*size,
                                                width = 195*size, height = 65*size, alignment = Alignment.CENTER_RIGHT)
    val patternLine4 = LinearLayout<TokenView>(posX = (24+65)*size,     posY = (20+195+6)*size,
                                                width = 260*size, height = 65*size, alignment = Alignment.CENTER_RIGHT)
    val patternLine5 = LinearLayout<TokenView>(posX = (24+0)*size,      posY = (20+260+8)*size,
                                                width = 325*size, height = 65*size, alignment = Alignment.CENTER_RIGHT)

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
        addMouseHandler()
    }



    /**
     * Fills table with Token, so the player can see where which Token will be placed.
     */
    private fun initializeWall() {
        var j: Int
        for (i in 0..wall.rows-1) {
            j=i
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(0,60,110,0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+1)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(11,21,12, 0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+2)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(37,164,191,0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+3)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(235,171,4,0.5))
        }
        for (i in 0..wall.rows-1) {
            j=(i+4)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(225,58,25, 0.5))
        }
    }

    /**
     * Applies onMouseClicked-Event to all patternLines and floorLine.
     */
    private fun addMouseHandler(){
        patternLine1.apply{onMouseClicked = {
            getCurrentGame(rootService).let { rootService.playerActionService.selectPatternLine(0) }}}
        patternLine2.apply{onMouseClicked = {
            getCurrentGame(rootService).let { rootService.playerActionService.selectPatternLine(1) }}}
        patternLine3.apply{onMouseClicked = {
            getCurrentGame(rootService).let { rootService.playerActionService.selectPatternLine(2) }}}
        patternLine4.apply{onMouseClicked = {
            getCurrentGame(rootService).let { rootService.playerActionService.selectPatternLine(3) }}}
        patternLine5.apply{onMouseClicked = {
            getCurrentGame(rootService).let { rootService.playerActionService.selectPatternLine(4) }}}
        floorLine.apply{onMouseClicked = {
            getCurrentGame(rootService).let { rootService.playerActionService.pushAllToFloorLine() }}}
    }

    /**
     * Adds a tile of all full patternLines to the wall and updates the player's score.
     */
    fun fillWall(){

    }

    /**
     * Adds all tiles from the list to patternLine.
     * @param index of the pattern line
     * @param list of TokenViews that will be added
     */
    fun addToPatternLine(index:Int, list :MutableList<TokenView>){
        when(index){
            1 -> {patternLine1.add(TokenView(width = 65*size, height = 65*size, visual = list[0].visual))}
            2 -> repeat(2) {addNotEmpty(list, patternLine2)}
            3 -> repeat(3) {addNotEmpty(list, patternLine3)}
            4 -> repeat(4) {addNotEmpty(list, patternLine4)}
            5 -> repeat(5) {addNotEmpty(list, patternLine5)}
            else -> return
        }
        if(list.isNotEmpty()){
            addToFloorLine(list)
        }
    }

    /**
     * Checks whether there are Token left in list. If so, it adds one Token to the pattern line and removes a
     * Token from the list.
     * @param list of TokenViews
     * @param patternLine
     */
    private fun addNotEmpty(list: MutableList<TokenView>, patternLine: LinearLayout<TokenView>){
        if (list.isNotEmpty()) {
            patternLine.add(TokenView(width = 65 * size, height = 65 * size, visual = list[0].visual))
            list.removeAt(0)
        }
        else{
            return
        }
    }

    /**
     * Adds all tiles from the list to floorLine.
     * @param list
     */
    fun addToFloorLine(list :MutableList<TokenView>){
        while(list.isNotEmpty()) {
            floorLine.add(TokenView(width = 75*size, height = 75*size, visual = list[0].visual))
            list.removeAt(0)
        }
    }
}