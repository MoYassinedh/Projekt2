package gui


import entity.Tile
import getCurrentGame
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

/**
 * This class represents the game scene of Azul.
 */
class GameScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {
    private val tokenMap: BidirectionalMap<Tile, TokenView> = BidirectionalMap()

    private val bigBoard = Board(posX = 80, posY = 500, size = 1.2, rootService)
    private val smallBoard3 = Board(posX = 1450, posY = 40, size = 0.6, rootService)
    private val smallBoard2 = Board(posX = 1450, posY = 390, size = 0.6, rootService)
    private val smallBoard1 = Board(posX = 1450, posY = 740, size = 0.6, rootService)

    private val factories = Factory(posX = 350, posY = 250, numberPlayers = getCurrentGame(rootService).players.size)

    private val table = GridPane<TokenView>(posX = 800, posY = 200, columns = 7, rows = 4, spacing = 10,
                                            visual = ColorVisual(45, 90, 80))

    //Buttons
    private val pause = Button(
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
            table,
            bigBoard,
            smallBoard1,
            smallBoard2,
            smallBoard3,
            factories,
            pause,
            undo,
            redo
        )
        initializeTable()
    }

    /**
     * fills table with transparent Token, so the table is shown.
     */
    private fun initializeTable() {
        for (i in 0..table.rows-1) {
            for (j in 0..table.columns-1) {
                table[j, i] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            }
        }
    }

    /**
     * This Refresh is called after the game has started.
     */
    override fun refreshAfterGameStart() {
        val game = getCurrentGame(rootService)
        checkNotNull(game) { "No started game found." }
        tokenMap.clear()
    }

    /**
     * This Refresh is called after the previous gamsState has been called.
     */
    override fun refreshAfterUndo(){
        //ToDo
    }

    /**
     * This Refresh is called after the next gameState in the AzulHistory has been called.
     */
    override fun refreshAfterRedo(){
        //ToDo
    }

    /**
     * This Refresh is called after a pattern line has been selected.
     *
     * @param selectedLine The index of the pattern line that was selected.
     */
    override fun refreshAfterSelectPatternLine(selectedLine : Int){
        //ToDo
    }


    /**
     * This Refresh is called after drawing tiles from the factory.
     */
    override fun refreshAfterDrawFromFactory(){
        //ToDo
    }

    /**
     * This Refresh is called after drawing tiles from the table.
     */
    override fun refreshAfterDrawFromTable(){
        //ToDo
    }

    /**
     * This Refresh is called after the factories have been filled with tiles.
     */
    override fun refreshAfterFactoryRefill(){
        //ToDo
    }

    /**
     * This Refresh is called after a turn has ended.
     */
    override fun refreshAfterEndOfTurn(){
        //ToDo
    }

    /**
     * This Refresh is called after the wall has been filled.
     */
    override fun refreshAfterFillWall(){
        //ToDo
    }

    /**
     * This Refresh is called after the game has ended.
     */
    override fun refreshAfterEndOfGame(){
        //ToDo
    }
}