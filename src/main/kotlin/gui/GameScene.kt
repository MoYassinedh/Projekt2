package gui


import entity.Tile
import gui.components.Board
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


class GameScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {
    private val tokenMap: BidirectionalMap<Tile, TokenView> = BidirectionalMap()

    private val factories: Array<TokenView> = arrayOf()
    private val board : List<Board> = listOf()
    private val table = GridPane<TokenView>(posX = 0, posY = 0, columns = 4, rows = 7, spacing = 10)

    private val bigBoard = Board(posX = 80, posY = 500, size = 1.2)
    private val smallBoard3 = Board(posX = 1450, posY = 40, size = 0.6)
    private val smallBoard2 = Board(posX = 1450, posY = 390, size = 0.6)
    private val smallBoard1 = Board(posX = 1450, posY = 740, size = 0.6)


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
    )

    init{
        background = ColorVisual(42, 83, 75)
        addComponents(
            table,
            bigBoard,
            smallBoard1,
            smallBoard2,
            smallBoard3,
            pause,
            undo,
            redo
        )
    }

    override fun refreshAfterGameStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No started game found." }
        tokenMap.clear()
    }

    override fun refreshAfterUndo(){

    }

    override fun refreshAfterRedo(){

    }

    override fun refreshAfterSelectPatternLine(selectedLine : Int){

    }

    override fun refreshAfterDrawFromFactory(){

    }

    override fun refreshAfterDrawFromTable(){

    }

    override fun refreshAfterFactoryRefill(){

    }

    override fun refreshAfterEndOfTurn(){

    }

    override fun refreshAfterFillWall(){

    }
}