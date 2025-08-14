package gui

import entity.Board
import entity.Tile
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.BidirectionalMap


class GameScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {
    private val tokenMap: BidirectionalMap<Tile, TokenView> = BidirectionalMap()

    private val factories: Array<TokenView> = arrayOf()
    private val board : List<Board> = listOf()
    private val table = GridPane<TokenView>(posX = 0, posY = 0, columns = 4, rows = 7, spacing = 10)
}