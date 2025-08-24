package gui


import entity.GameState
import entity.Player
import entity.Tile
import getCurrentGame
import getCurrentPlayer
import gui.components.Board
import gui.components.Factory
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.BidirectionalMap
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import entity.TileType
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.visual.ImageVisual

/**
 * This class represents the game scene of Azul.
 */
class GameScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {
    private val tokenMapList: MutableList<BidirectionalMap<Tile, TokenView>> = mutableListOf()
    private val boardMap: BidirectionalMap<Player, Board> = BidirectionalMap()

    private val bigBoard = Board(posX = 80, posY = 500, size = 1.2, rootService)
    private val smallBoard3 = Board(posX = 1450, posY = 40, size = 0.6, rootService)
    private val smallBoard2 = Board(posX = 1450, posY = 390, size = 0.6, rootService)
    private val smallBoard1 = Board(posX = 1450, posY = 740, size = 0.6, rootService)
    private var boards: MutableList<Board> = mutableListOf()

    private var factories = Factory(posX = 350, posY = 250, numberPlayers = 3, rootService)

    private val tableView = GridPane<TokenView>(posX = 800, posY = 200, columns = 7, rows = 4, spacing = 10,
        visual = ColorVisual(45, 90, 80))

    private val drawnTilesView = LinearLayout<TokenView>(posX=375, posY=425, width=600, height=65, spacing = 10,
        visual = ColorVisual(45, 90, 80))

    //Buttons
    val pause = Button(
        posX = 20,
        posY = 20,
        width = 70,
        height = 70,
        text = "||",
        font = Font(40.0, Color(0x0f141f)),
        visual = ColorVisual(255, 255, 255)
    )
    private val undo = Button(
        posX = 20,
        posY = 20+80+20,
        width = 70,
        height = 70,
        text = "<<",
        font = Font(40.0, Color(0x0f141f)),
        visual = ColorVisual(255, 255, 255)
    )
    private val redo = Button(posX = 20,
        posY = 20+80+20+80+20,
        width = 70,
        height = 70,
        text = ">>",
        font = Font(40.0, Color(0x0f141f)),
        visual = ColorVisual(255, 255, 255)
    ).apply{isVisible = false}

    /**
     * Constructor for the GameScene.
     */
    init{
        background = ColorVisual(42, 83, 75)
        addComponents(
            tableView,
            bigBoard,
            smallBoard1,
            drawnTilesView,
            pause,
            undo,
            redo
        )
        initializeTable()
    }

    private val transparent = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))

    private fun updateDrawnTiles(){
        drawnTilesView.clear()
        for(token in getCurrentPlayer(rootService).drawnTiles){
            val tokenView = when(token.tileType){
                TileType.BLUE -> TokenView(
                    width = 65, height = 65, visual = (ImageVisual("FlieseBlau.png"))
                )
                TileType.YELLOW -> TokenView(
                    width = 65, height = 65, visual = (ImageVisual("FlieseGelb.png"))
                )
                TileType.RED -> TokenView(
                    width = 65, height = 65, visual = (ImageVisual("FlieseRot.png"))
                )
                TileType.BLACK -> TokenView(
                    width = 65, height = 65, visual = (ImageVisual("FlieseSchwarz.png"))
                )
                TileType.WHITE -> TokenView(
                    width = 65, height = 65, visual = (ImageVisual("FlieseHellblau.png"))
                )
                else ->continue
            }
            drawnTilesView.add(tokenView)
        }
    }

    /**
     * This method is called to update the player boards.
     */
    private fun updatePlayerBoards(){
        boardMap.clear()
        val game = getCurrentGame(rootService)
        var index = game.currentPlayerIndex
        val numPlayers = game.players.size
        for(j in 0..boards.size-1) {
            boardMap.add(game.players[index%numPlayers], boards[j])
            boards[j].playerLabel.text = game.players[index%numPlayers].name
            boards[j].scoreLabel.text = game.players[index%numPlayers].score.toString()
            index++
        }

    }

    /**
     * fills table with transparent Token, so the table is shown.
     */
    private fun initializeTable() {
        tokenMapList.clear()
        repeat(20){
            tokenMapList.add(BidirectionalMap())
        }

        for (i in 0..tableView.rows-1) {
            for (j in 0..tableView.columns-1) {
                tableView[j, i] = transparent
            }
        }
        tableView[0, 0] = TokenView(width = 45, height = 45, visual = ImageVisual("FlieseStartspieler.png"))
    }

    /**
     * determines the index of the first empty token in table
     */
    private fun availableTokenInTable ():  Pair<Int, Int>? {
        for (column in 0..6){
            for (row in 0..3) {
                if (checkNotNull(tableView[column, row]) == transparent) {
                    return Pair(column,row)
                }
            }
        }
        throw IllegalStateException("No available token found in the table.")
    }

    /**
     * This Refresh is called after the game has started.
     */
    override fun refreshAfterGameStart() {
        val game = getCurrentGame(rootService)
        when(game.players.size) {
            2 ->  boards = mutableListOf(bigBoard, smallBoard1)
            3 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2)
                addComponents(smallBoard2)}
            4 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2, smallBoard3)
                addComponents(smallBoard2, smallBoard3)}
        }
        updatePlayerBoards()
        factories = Factory(posX=350, posY=250, numberPlayers=getCurrentGame(rootService).players.size, rootService)
        addComponents(factories)
        factories.updateFactories()
        initializeTable()

        updateAll()
    }

    /**
     * This Refresh is called after the previous gamsState has been called.
     */
    override fun refreshAfterUndo(){
        updateAll()
        redo.isVisible = true
    }

    /**
     * This Refresh is called after the next gameState in the AzulHistory has been called.
     */
    override fun refreshAfterRedo() = updateAll()

    /**
     * Updates all views.
     */
    fun updateAll(){
        updatePlayerBoards()
        for(board in boards){
            board.updateView(boardMap.backward(board).board)
        }
        factories.updateFactories()
        updateTable()
    }

    private fun updateTable(){
        tokenMapList.clear()
        repeat(20){
            tokenMapList.add(BidirectionalMap())
        }

        for(i in 0..tableView.columns-1)
        {
            for(j in 0..tableView.rows-1){
                tableView[i,j] = transparent
            }
        }


        val table = getCurrentGame(rootService).table

        var row=0
        var column=0
        for(i in 0..table.size-1) {
            val token = table[i]
            val tokenView = when (token.tileType) {
                TileType.BLUE -> TokenView(
                    width = 45, height = 45, visual = (ImageVisual("FlieseBlau.png"))
                )

                TileType.YELLOW -> TokenView(
                    width = 45, height = 45, visual = (ImageVisual("FlieseGelb.png"))
                )

                TileType.RED -> TokenView(
                    width = 45, height = 45, visual = (ImageVisual("FlieseRot.png"))
                )

                TileType.BLACK -> TokenView(
                    width = 45, height = 45, visual = (ImageVisual("FlieseSchwarz.png"))
                )

                TileType.WHITE -> TokenView(
                    width = 45, height = 45, visual = (ImageVisual("FlieseHellblau.png"))
                )

                TileType.STARTINGPLAYER -> TokenView(
                    width = 45, height = 45, visual = (ImageVisual("FlieseStartspieler.png"))
                )
            }
            tableView[column, row] = tokenView
            var index=0
            while(index < tokenMapList.size-1) {
                if(tokenMapList[index].add(token, tokenView)){
                    index = tokenMapList.size
                }
                index++
            }

            tokenView.onMouseClicked= {
                getCurrentGame(rootService).let {
                    rootService.playerActionService.draw(token, getCurrentGame(rootService).table)
                }
            }

            row++
            if(row==tableView.rows)
            {
                row=0
                column++
            }
        }
    }

    /**
     * This Refresh is called after a pattern line has been selected.
     *
     * @param selectedLine The index of the pattern line that was selected.
     */
    override fun refreshAfterSelectPatternLine(selectedLine : Int){
        val list = mutableListOf<TokenView>()
        for(tileView in drawnTilesView.components)
        {
            tokenMapList.forEach { tokenMap ->
                if (tokenMap.containsBackward(tileView)) {
                    tokenMap.removeBackward(tileView)
                }
            }
            list.add(tileView)
        }
        boardMap[getCurrentPlayer(rootService)].addToPatternLine(selectedLine, list)
        drawnTilesView.clear()
        bigBoard.removeMouseHandler()
    }

    override fun refreshAfterPushAllToFloorLine(){
        val list = mutableListOf<TokenView>()
        for(tileView in drawnTilesView.components)
        {
            tokenMapList.forEach { tokenMap ->
                if (tokenMap.containsBackward(tileView)) {
                    tokenMap.removeBackward(tileView)
                }
            }
            list.add(tileView)
        }
        boardMap[getCurrentPlayer(rootService)].addToFloorLine(list)
        drawnTilesView.clear()
        bigBoard.removeMouseHandler()
    }

    /**
     * This Refresh is called after drawing tiles from the factory.
     */
    override fun refreshAfterDrawFromFactory(factoryIndex: Int) {
        val player = getCurrentPlayer(rootService)
        val selectedFactory = factories.list[factoryIndex]
        for (column in 0..1){
            for(row in 0..1){
                val tileView = selectedFactory[column, row]
                var tile : Tile? = null
                factories.tokenMapList.forEach { tokenMap ->
                    if (tokenMap.containsBackward(checkNotNull(tileView))) {
                        tile = tokenMap.backward(tileView)
                        //tokenMap.removeBackward(tileView)
                    }
                }
                selectedFactory[column, row] = null // all tiles will be removed from factory

                if(tile == player.drawnTiles[0]){
                    checkNotNull(tileView).apply { width= 65.0; height =65.0 }
                    drawnTilesView.add(tileView)
                }
                selectedFactory[column, row] = transparent // indicates empty place

                if(tile != player.drawnTiles[0]){ // tiles that were not drawn from factory move to table
                    val index = checkNotNull(availableTokenInTable())
                    tableView[index.first, index.second] = tileView
                }
            }
        }
        factories.updateFactories()
        updateTable()
        bigBoard.addMouseHandler()
    }

    /**
     * This Refresh is called after drawing tiles from the table.
     */
    override fun refreshAfterDrawFromTable(){
        val player = getCurrentPlayer(rootService)
        for(column in 0..6){
            for (row in 0..3){
                val tileView = checkNotNull(tableView[column, row])
                var tile : Tile? = null
                tokenMapList.forEach { tokenMap ->
                    if (tokenMap.containsBackward(tileView)) {
                        tile = tokenMap.backward(tileView)
                        // print("Table: ${tile} \n")
                        //tokenMap.removeBackward(tileView)
                    }
                }

                if (tileView!=transparent && tile == player.drawnTiles[0]){ // tiles that were drawn from table
                    tileView.apply { width= 65.0; height =65.0 }
                    tableView[column, row] = null // all tiles will be removed from table
                    tableView[column, row]= transparent// transparent token indicates empty place
                    drawnTilesView.add(tileView)
                }

                // starting player tile moves to floor line
                if (tileView!=transparent && checkNotNull(tile).tileType == TileType.STARTINGPLAYER){
                    tableView[column, row] = null // all tiles will be removed from table
                    tableView[column, row]= transparent
                    boardMap[getCurrentPlayer(rootService)].addToFloorLine(mutableListOf(tileView))
                }
            }
        }
        updateTable()
        bigBoard.addMouseHandler()
    }

    /**
     * This Refresh is called when one round has ended and
     * the walls and factories have been filled
     * and all player's scores have been updated
     */
    override fun refreshAfterEndOfRound(){
        for(board in boards){
            board.fillWall()
        }
        factories.updateFactories()
    }

    /**
     * This Refresh is called after a turn has ended.
     */
    override fun refreshAfterEndOfTurn() = updateAll()

    /**
     * This Refresh is called when the game is saved to a JSON file.
     */
    override fun refreshAfterLoadGame() {
        val game = getCurrentGame(rootService)
        when(game.players.size) {
            2 ->  boards = mutableListOf(bigBoard, smallBoard1)
            3 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2)
                addComponents(smallBoard2)}
            4 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2, smallBoard3)
                addComponents(smallBoard2, smallBoard3)}
        }
        updatePlayerBoards()
        if (getCurrentGame(rootService).gameState == GameState.TILEDRAWN){
            boardMap[getCurrentPlayer(rootService)].addMouseHandler()
        }
        removeComponents(factories)
        factories = Factory(posX=350, posY=250, numberPlayers=getCurrentGame(rootService).players.size, rootService)
        addComponents(factories)
        updateAll()
        updateDrawnTiles()
    }
}