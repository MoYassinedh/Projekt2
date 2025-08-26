package gui


import edu.udo.cs.sopra.ntf.ConnectionState
import entity.GameState
import entity.Player
import entity.PlayerType
import entity.Tile
import getCurrentGame
import getCurrentPlayer
import gui.components.Board
import gui.components.Factory
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.BidirectionalMap
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import entity.TileType
import gui.components.Table
import tools.aqua.bgw.animation.DelayAnimation
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.visual.ImageVisual

/**
 * This class represents the game scene of Azul.
 */
class GameScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {
    private val boardMap: BidirectionalMap<Player, Board> = BidirectionalMap()

    private var bigBoard = Board(posX = 80, posY = 500, size = 1.2, rootService)
    private var smallBoard3 = Board(posX = 1450, posY = 40, size = 0.6, rootService)
    private var smallBoard2 = Board(posX = 1450, posY = 390, size = 0.6, rootService)
    private var smallBoard1 = Board(posX = 1450, posY = 740, size = 0.6, rootService)
    private var boards: MutableList<Board> = mutableListOf()

    private var factories = Factory(posX = 350, posY = 250, numberPlayers = 3, rootService)

    private val tableView = Table(posX = 800, posY = 200, rootService)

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
    ).apply {
        onMouseClicked={
            rootService.timeMaschineService.undo()
        }
    }
    private val redo = Button(posX = 20,
        posY = 20+80+20+80+20,
        width = 70,
        height = 70,
        text = ">>",
        font = Font(40.0, Color(0x0f141f)),
        visual = ColorVisual(255, 255, 255)
    ).apply{
        onMouseClicked={
            rootService.timeMaschineService.redo()
        }
        isVisible = false}

    private val waiting = Label(
        posX = 510,
        posY = 290,
        width = 900,
        height = 100,
        visual = ColorVisual(42, 83, 75),
        text = "Waiting for other Players...",
        font = Font(70.0),

    )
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
            redo,
            waiting
        )
        tableView.initializeTable()
    }

    /**
     * updates the view of the drawn tiles
     */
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
     * This Refresh is called after the game has started.
     */
    override fun refreshAfterGameStart() {
        val game = getCurrentGame(rootService)
        removeComponents(bigBoard, smallBoard1, smallBoard2, smallBoard3, waiting)
        bigBoard = Board(posX = 80, posY = 500, size = 1.2, rootService)
        smallBoard3 = Board(posX = 1450, posY = 40, size = 0.6, rootService)
        smallBoard2 = Board(posX = 1450, posY = 390, size = 0.6, rootService)
        smallBoard1 = Board(posX = 1450, posY = 740, size = 0.6, rootService)
        when(game.players.size) {
            2 -> { boards = mutableListOf(bigBoard, smallBoard1)
                addComponents(bigBoard, smallBoard1)}
            3 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2)
                addComponents(bigBoard, smallBoard1, smallBoard2)}
            4 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2, smallBoard3)
                addComponents(bigBoard, smallBoard1, smallBoard2, smallBoard3)}
        }
        updatePlayerBoards()
        removeComponents(factories)
        factories = Factory(posX=350, posY=250, numberPlayers=getCurrentGame(rootService).players.size, rootService)
        addComponents(factories)
        factories.updateFactories()
        tableView.initializeTable()
        updateAll()

        val onlineGame = rootService.networkService.client != null &&
                rootService.networkService.connectionState != ConnectionState.DISCONNECTED

        if (onlineGame) {
            pause.isVisible = false
            undo.isVisible = false
            redo.isVisible = false
        }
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
        //Boards
        updatePlayerBoards()
        for(board in boards){
            board.updateView(boardMap.backward(board).board)
        }
        if (getCurrentGame(rootService).gameState == GameState.TILEDRAWN){
            boardMap[getCurrentPlayer(rootService)].addMouseHandler()
        }

        //factories
        removeComponents(factories)
        factories = Factory(posX=350, posY=250, numberPlayers=getCurrentGame(rootService).players.size, rootService)
        factories.updateFactories()
        addComponents(factories)

        //table
        tableView.updateTable()

        //drawn tiles
        updateDrawnTiles()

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
            tableView.tokenMapList.forEach { tokenMap ->
                if (tokenMap.containsBackward(tileView)) {
                    tokenMap.removeBackward(tileView)
                }
            }
            list.add(tileView)
        }
        boardMap[getCurrentPlayer(rootService)].addToPatternLine(selectedLine, list)
        drawnTilesView.clear()
        bigBoard.removeMouseHandler()

        var animation = DelayAnimation(900)
        val playerType = getCurrentPlayer(rootService).playerType
        if(playerType == PlayerType.EASYBOT || playerType == PlayerType.HARDBOT){
            when(getCurrentGame(rootService).botSpeed) {
                0 -> animation = DelayAnimation(900)
                1 -> animation = DelayAnimation(700)
                2 -> animation = DelayAnimation(500)
                3 -> animation = DelayAnimation(300)
                4 -> animation = DelayAnimation(150)
                5 -> animation = DelayAnimation(0)

            }
        }

        animation.onFinished = {rootService.gameService.endOfTurn()}
        this.playAnimation(animation)

    }

    override fun refreshAfterPushAllToFloorLine(){
        val list = mutableListOf<TokenView>()
        for(tileView in drawnTilesView.components)
        {
            tableView.tokenMapList.forEach { tokenMap ->
                if (tokenMap.containsBackward(tileView)) {
                    tokenMap.removeBackward(tileView)
                }
            }
            list.add(tileView)
        }
        boardMap[getCurrentPlayer(rootService)].addToFloorLine(list)
        drawnTilesView.clear()
        bigBoard.removeMouseHandler()

        var animation = DelayAnimation(900)
        val playerType = getCurrentPlayer(rootService).playerType
        if(playerType == PlayerType.EASYBOT || playerType == PlayerType.HARDBOT){
            when(getCurrentGame(rootService).botSpeed) {
                0 -> animation = DelayAnimation(900)
                1 -> animation = DelayAnimation(700)
                2 -> animation = DelayAnimation(500)
                3 -> animation = DelayAnimation(300)
                4 -> animation = DelayAnimation(150)
                5 -> animation = DelayAnimation(0)

            }
        }

        animation.onFinished = {rootService.gameService.endOfTurn()}
        this.playAnimation(animation)

    }

    /**
     * This Refresh is called after drawing tiles from the factory.
     */
    override fun refreshAfterDrawFromFactory(factoryIndex: Int) {
        val player = getCurrentPlayer(rootService)
        val selectedFactory = factories.list[factoryIndex]
        val indexes = listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1)
        for((column,row) in indexes) {
            val tileView = selectedFactory[column, row]
            var tile: Tile? = null
            factories.tokenMapList.forEach { tokenMap ->
                if (tokenMap.containsBackward(checkNotNull(tileView))) {
                    tile = tokenMap.backward(tileView)
                }
            }
            selectedFactory[column, row] = null // all tiles will be removed from factory

            if (tile == player.drawnTiles[0]) {
                checkNotNull(tileView).apply { width = 65.0; height = 65.0 }
                drawnTilesView.add(tileView)
            }
            selectedFactory[column, row] = tableView.transparent // indicates empty place

            if (tile != player.drawnTiles[0]) { // tiles that were not drawn from factory move to table
                val index = checkNotNull(tableView.availableTokenInTable())
                tableView[index.first, index.second] = tileView
            }
        }
        if(player.playerType == PlayerType.ONLINE || player.playerType == PlayerType.LOCAL) {
            bigBoard.addMouseHandler()
        }

        var animation = DelayAnimation(900)
        val playerType = getCurrentPlayer(rootService).playerType
        if(playerType == PlayerType.EASYBOT || playerType == PlayerType.HARDBOT){
            when(getCurrentGame(rootService).botSpeed) {
                0 -> animation = DelayAnimation(900)
                1 -> animation = DelayAnimation(700)
                2 -> animation = DelayAnimation(500)
                3 -> animation = DelayAnimation(300)
                4 -> animation = DelayAnimation(150)
                5 -> animation = DelayAnimation(0)
            }
            this.playAnimation(animation)
            if(playerType == PlayerType.EASYBOT){
                animation.onFinished = {
                    //TODO
                }
            }else{
                animation.onFinished = {
                    //TODO
                }

            }
        }
    }

    /**
     * This Refresh is called after drawing tiles from the table.
     */
    override fun refreshAfterDrawFromTable(){
        val player = getCurrentPlayer(rootService)
        for((column,row) in tableView.tableIndexes()) {
            val tileView = checkNotNull(tableView[column, row])
            var tile: Tile? = null
            tableView.tokenMapList.forEach { tokenMap ->
                if (tokenMap.containsBackward(tileView)) {
                    tile = tokenMap.backward(tileView)
                }
            }

            if (tileView != tableView.transparent && tile == player.drawnTiles[0]) { // tiles that were drawn from table
                tileView.apply { width = 65.0; height = 65.0 }
                tableView[column, row] = null // all tiles will be removed from table
                tableView[column, row] = tableView.transparent// transparent token indicates empty place
                drawnTilesView.add(tileView)
            }

            // starting player tile moves to floor line
            if (tileView != tableView.transparent && checkNotNull(tile).tileType == TileType.STARTINGPLAYER) {
                tableView[column, row] = null // all tiles will be removed from table
                tableView[column, row] = tableView.transparent
                boardMap[getCurrentPlayer(rootService)].addToFloorLine(mutableListOf(tileView))
            }
        }
        if(player.playerType == PlayerType.ONLINE || player.playerType == PlayerType.LOCAL) {
            bigBoard.addMouseHandler()
        }

        var animation = DelayAnimation(900)
        val playerType = getCurrentPlayer(rootService).playerType
        if(playerType == PlayerType.EASYBOT || playerType == PlayerType.HARDBOT) {
            when (getCurrentGame(rootService).botSpeed) {
                0 -> animation = DelayAnimation(900)
                1 -> animation = DelayAnimation(700)
                2 -> animation = DelayAnimation(500)
                3 -> animation = DelayAnimation(300)
                4 -> animation = DelayAnimation(150)
                5 -> animation = DelayAnimation(0)
            }
            this.playAnimation(animation)
            if(playerType == PlayerType.EASYBOT){
                animation.onFinished = {
                    //TODO
                }
            }else{
                animation.onFinished = {
                    //TODO
                }

            }
        }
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
        removeComponents(bigBoard, smallBoard1, smallBoard2, smallBoard3)
        when(game.players.size) {
            2 -> { boards = mutableListOf(bigBoard, smallBoard1)
                addComponents(bigBoard, smallBoard1)}
            3 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2)
                addComponents(bigBoard, smallBoard1, smallBoard2)}
            4 -> {boards = mutableListOf(bigBoard, smallBoard1, smallBoard2, smallBoard3)
                addComponents(bigBoard, smallBoard1, smallBoard2, smallBoard3)}
        }
        updateAll()
    }
}