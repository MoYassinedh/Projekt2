package gui.components

import edu.udo.cs.sopra.ntf.ConnectionState
import entity.Board
import entity.PlayerType
import entity.Tile
import entity.TileType
import getCurrentGame
import getCurrentPlayer
import service.RootService
import tools.aqua.bgw.animation.DelayAnimation
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.util.BidirectionalMap
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual

/**
 * This class represents the game board in Azul.
 */
class Board(posX:Int, posY:Int,val size: Double = 1.0, val rootService: RootService): Pane<ComponentView>(
    posX = posX, posY = posY, width = 750*size, height = 500*size, visual = ImageVisual("Board.png")) {

    private val tokenMap: BidirectionalMap<Tile, TokenView> = BidirectionalMap()

    val patternLine1 = LinearLayout<TokenView>(posX=(24+260)*size, posY=(16)*size, width=65*size, height=65*size,
        alignment = Alignment.CENTER_RIGHT)
    val patternLine2 = LinearLayout<TokenView>(posX=(24+195)*size, posY=(20+65)*size, width=130*size, height=65*size,
        alignment = Alignment.CENTER_RIGHT)
    val patternLine3 = LinearLayout<TokenView>(posX=(24+130)*size, posY=(20+130+4)*size,width=195*size, height=65*size,
        alignment = Alignment.CENTER_RIGHT)
    val patternLine4 = LinearLayout<TokenView>(posX=(24+65)*size, posY=(20+195+6)*size, width=260*size, height=65*size,
        alignment = Alignment.CENTER_RIGHT)
    val patternLine5 = LinearLayout<TokenView>(posX=(24+0)*size, posY=(20+260+8)*size, width=325*size, height=65*size,
        alignment = Alignment.CENTER_RIGHT)

    val patternLinesView = listOf(patternLine1, patternLine2, patternLine3, patternLine4, patternLine5)

    val floorLine = LinearLayout<TokenView>(posX=(25+0)*size, posY=(60+340)*size, width=595*size,
        height=75*size, spacing=15*size, alignment = Alignment.CENTER_LEFT)

    val wall = GridPane<TokenView>(posX = 563*size,posY = 185*size,columns = 5,rows = 5,spacing = 5*size)

    val playerLabel = Label(
        posX = 20*size,
        posY = 20*size,
        width = 100*size,
        height = 40*size,
        font = Font(30.0*size)
    )
    val scoreLabel = Label(
        posX = 25*size,
        posY = 50*size,
        width = 80*size,
        height = 40*size,
        font = Font(30.0*size)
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
     * Adds Mouse-Events to all patternLines and floorLine
     */
    fun addMouseHandler(){
        for(i in 0..patternLinesView.size-1) {
            patternLinesView[i].apply {
                if (getCurrentPlayer(rootService).playerType in listOf(PlayerType.ONLINE, PlayerType.LOCAL)) {
                    onMouseClicked = {
                        val onlineGame = rootService.networkService.client != null
                                && rootService.networkService.connectionState != ConnectionState.DISCONNECTED

                        if (onlineGame) {
                            rootService.networkService.sendPlaceTilesMessage(i)
                        } else {
                            rootService.playerActionService.selectPatternLine(i)
                        }
                    }
                    onMouseEntered = { patternLinesView[i].visual = ColorVisual(255, 255, 255, 0.5) }
                    onMouseExited = { patternLinesView[i].visual = ColorVisual(255, 255, 0, 0.0) }
                }
            }
        }
        floorLine.apply {
            if (getCurrentPlayer(rootService).playerType in listOf(PlayerType.ONLINE, PlayerType.LOCAL)) {
                onMouseClicked = {
                    val onlineGame = rootService.networkService.client != null &&
                            rootService.networkService.connectionState != ConnectionState.DISCONNECTED

                    if (onlineGame) {
                        rootService.networkService.sendPlaceTilesMessage(-1)
                    } else {
                        rootService.playerActionService.pushAllToFloorLine()
                    }
                }
                onMouseEntered = { floorLine.visual = ColorVisual(255, 255, 255, 0.5) }
                onMouseExited = { floorLine.visual = ColorVisual(255, 255, 0, 0.0) }
            }
        }
    }

    /**
     * Removes Mouse-Events from all patternLines and floorLine
     */
    fun removeMouseHandler(){
        for(i in 0..patternLinesView.size-1) {
            patternLinesView[i].apply {
                onMouseClicked = {
                    if (getCurrentPlayer(rootService).playerType in listOf(PlayerType.ONLINE, PlayerType.LOCAL)) {
                        getCurrentGame(rootService).let {
                            rootService.playerActionService.selectPatternLine(i) }
                    }
                }
                patternLinesView[i].visual = ColorVisual(255, 255, 0, 0.0)
                onMouseEntered = {}
                onMouseExited = {}
            }
        }
        floorLine.apply {
            floorLine.visual = ColorVisual(255, 255, 0, 0.0)
            onMouseEntered = {}
            onMouseExited = {}
        }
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
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(37,164,191,0.5))
        }
        for (i in 0..wall.rows-1) {     //Rot
            j=(i+2)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(11,21,12, 0.5))
        }
        for (i in 0..wall.rows-1) {     //Schwarz
            j=(i+3)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(225,58,25, 0.5))
        }
        for (i in 0..wall.rows-1) {     //Hellblau
            j=(i+4)%5
            wall[i, j] = TokenView(width = 65*size, height = 65*size, visual = ColorVisual(235,171,4,0.5))
        }
    }

    /**
     * updates all views on the board from service layer
     */
    fun updateView(board: Board){
        tokenMap.clear()
        updatePatternLines(board)
        updateFloorLine(board)
        updateWall(board)
    }

    /**
     * Updates the tokenMap of all PatternLines
     */
    private fun updatePatternLines(board: Board){
        for(i in 0..board.patternLines.size-1){
            patternLinesView[i].clear()
            for(token in board.patternLines[i]){
                var tokenView: TokenView?
                when(token.tileType){
                    TileType.BLUE -> tokenView = addToken(65,65,ImageVisual("FlieseBlau.png"))
                    TileType.YELLOW -> tokenView = addToken(65,65,ImageVisual("FlieseGelb.png"))
                    TileType.RED -> tokenView = addToken(65,65,ImageVisual("FlieseRot.png"))
                    TileType.BLACK -> tokenView = addToken(65,65,ImageVisual("FlieseSchwarz.png"))
                    TileType.WHITE -> tokenView = addToken(65,65,ImageVisual("FlieseHellblau.png"))
                    else -> tokenView = addToken(65,65,ColorVisual(255, 255, 255, 0.0))
                }
                patternLinesView[i].add(tokenView)
                tokenMap.add(token, tokenView)
            }
        }
    }

    /**
     * Updates the tokenMap of the FloorLine
     */
    private fun updateFloorLine(board: Board){
        floorLine.clear()
        for(token in board.floorLine)
        {
            var tokenView: TokenView?
            when(token.tileType){
                TileType.BLUE -> tokenView = addToken(75,75,
                    ImageVisual("FlieseBlau.png"))
                TileType.YELLOW -> tokenView = addToken(75,75,
                    ImageVisual("FlieseGelb.png"))
                TileType.RED -> tokenView = addToken(75,75,
                    ImageVisual("FlieseRot.png"))
                TileType.BLACK -> tokenView = addToken(75,75,
                    ImageVisual("FlieseSchwarz.png"))
                TileType.WHITE -> tokenView = addToken(75,75,
                    ImageVisual("FlieseHellblau.png"))
                TileType.STARTINGPLAYER -> tokenView = addToken(75,75,
                    ImageVisual("FlieseStartspieler.png"))
            }
            floorLine.add(tokenView)
            tokenMap.add(token, tokenView)
        }
    }

    /**
     * Returns a TokenView with the given parameters
     * @param width of the TokenView
     * @param height of the TokenView
     * @param visual of the TokenView
     */
    private fun addToken(width: Int, height: Int, visual: Visual): TokenView {
        return TokenView(width = width*size, height = height*size, visual = visual)
    }

    /**
     * Updates the tokenMap of the Wall
     */
    private fun updateWall(board: Board){
        initializeWall()
        for ((i,j) in boardIndexes(board)) {
            var tokenView: TokenView?
            val token = board.wall[i][j]
            if (token != null) {
                when (token.tileType) {
                    TileType.BLUE -> tokenView = addToken(65, 65, ImageVisual("FlieseBlau.png"))
                    TileType.YELLOW -> tokenView = addToken(65, 65, ImageVisual("FlieseGelb.png"))
                    TileType.RED -> tokenView = addToken(65, 65, ImageVisual("FlieseRot.png"))
                    TileType.BLACK -> tokenView = addToken(65, 65, ImageVisual("FlieseSchwarz.png"))
                    TileType.WHITE -> tokenView = addToken(65, 65, ImageVisual("FlieseHellblau.png"))
                    else -> continue
                }
                wall[j, i] = tokenView
                tokenMap.add(token, tokenView)
            }
        }
    }

    /**
     * returns a list of all tokens indexes in board
     */
    fun boardIndexes(board:Board): MutableList<Pair<Int, Int>> {
        val indexes = mutableListOf<Pair<Int, Int>>()
        for(i in 0..board.wall.size-1){
            for(j in 0..board.wall[i].size-1){
                indexes.add(Pair(i, j))
            }
        }
        return indexes
    }

    /**
     * Adds one tile of all full patternLines to the wall.
     */
    fun fillWall(){
        for(index in 0..patternLinesView.size-1) {
            if(patternLinesView[index].numberOfComponents() == (index+1)) {
                when(patternLinesView[index].components[0].visual) {
                    ImageVisual("FlieseBlau.png") ->
                        addToWall(index,0, ImageVisual("FlieseBlau.png"))
                    ImageVisual("FlieseGelb.png") ->
                        addToWall(index,1, ImageVisual("FlieseGelb.png"))
                    ImageVisual("FlieseRot.png") ->
                        addToWall(index,2, ImageVisual("FlieseRot.png"))
                    ImageVisual("FlieseSchwarz.png") ->
                        addToWall(index,3, ImageVisual("FlieseSchwarz.png"))
                    ImageVisual("FlieseHellblau.png") ->
                        addToWall(index,4, ImageVisual("FlieseHellblau.png"))
                }
            }
        }
        DelayAnimation(2000)
    }

    private fun addToWall(row: Int, pos: Int, visual: Visual) {
        val pos = wall[(row + pos) % 5, row]
        checkNotNull(pos)
        pos.visual = visual
        patternLinesView[row].removeAll{token -> token.visual == visual}
        DelayAnimation(2000)
    }

    /**
     * Adds all tiles from the list to patternLine.
     * @param index
     * @param list
     */
    fun addToPatternLine(index:Int, list :MutableList<TokenView>){
        when(index){
            0 -> addNotEmpty(list, 0)
            1 -> repeat(2) {addNotEmpty(list, 1)}
            2 -> repeat(3) {addNotEmpty(list, 2)}
            3 -> repeat(4) {addNotEmpty(list, 3)}
            4 -> repeat(5) {addNotEmpty(list, 4)}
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
        if(list.isNotEmpty() && patternLinesView[index].numberOfComponents() < index+1){
            patternLinesView[index].add(addToken(65,65,list[0].visual))
            list.removeAt(0)
        }
    }

    /**
     * Adds all tiles from the list to patternLine.
     * @param list
     */
    fun addToFloorLine(list :MutableList<TokenView>) : MutableList<TokenView>{
        for(l in list) {
            if (floorLine.numberOfComponents() < 7) {
                floorLine.add(addToken(75,75, visual = l.visual))
            }
        }
        return list
    }
}
