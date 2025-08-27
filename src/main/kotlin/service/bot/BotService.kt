package service.bot

import edu.udo.cs.sopra.ntf.ConnectionState
import entity.AzulGame
import entity.GameState
import entity.Move
import entity.PlayerType
import entity.Tile
import entity.TileType
import getCurrentGame
import getCurrentPlayer
import isInWallLine
import service.AbstractRefreshingService
import service.RootService

/**
 * This class provides the logic for the bot's actions in the game.
 */
open class BotService(val rootService: RootService): AbstractRefreshingService() {
    private val canDraw = listOf(GameState.STARTNEWTURN, GameState.STARTGAME, GameState.ENDOFROUND)
    private val playerTypes = listOf(PlayerType.EASYBOT, PlayerType.HARDBOT)
    private val botBehavior = HardBot(rootService)
    private lateinit var move: Move

    /**
     * chooses the best bot move and does the draw action
     */
    fun botMove() {
        val currentGame = getCurrentGame(rootService)
        val currentPlayer = getCurrentPlayer(rootService)
        check(currentPlayer.playerType in playerTypes) { "Player not a Bot." }
        check(currentGame.gameState in canDraw) { "Wrong gameState. Bot not allowed to make move" }
        val possibleMoves = getAllPossibleMoves(currentGame)
        move = if (currentPlayer.playerType == PlayerType.EASYBOT) {
            possibleMoves.random()
        } else {
            possibleMoves.shuffle()
            botBehavior.greedyMove(possibleMoves)
        }
        println("${currentPlayer.name} $move")
        val drawTile = Tile(move.tileType)
        val onlineGame = rootService.networkService.client != null &&
                rootService.networkService.connectionState != ConnectionState.DISCONNECTED

        val drawPile: MutableList<Tile> = when (move.drawPileIndex) {
            0 -> currentGame.table
            else -> currentGame.factories[move.drawPileIndex - 1]
        }

        if (!onlineGame) {
            rootService.playerActionService.draw(drawTile, drawPile)
        }
        else{
            rootService.networkService.sendSelectTilesMessage(drawTile, drawPile)
        }
    }

    /**
     * does the selectPatternLine action of the bot
     */
    fun botSelect() {
        check(getCurrentGame(rootService).gameState == GameState.TILEDRAWN)
        val onlineGame = rootService.networkService.client != null &&
                rootService.networkService.connectionState != ConnectionState.DISCONNECTED
        when (val patternLine = move.patternLineIndex) {
            0, 1, 2, 3, 4 -> if (!onlineGame){
                rootService.playerActionService.selectPatternLine(patternLine)
            }
            else{
                rootService.networkService.sendPlaceTilesMessage(move.patternLineIndex)
            }
            -1 -> if (!onlineGame){
                rootService.playerActionService.pushAllToFloorLine()
            }
            else{
                rootService.networkService.sendPlaceTilesMessage(move.patternLineIndex)
            }
            else -> throw IllegalArgumentException("Index neither pattern line nor floorLine")
        }
    }

    /**
     * Function gives a list of all possibilities, the bot can take in this turn
     *
     * @return list of all possibilities as [Move] objects
     */
    fun getAllPossibleMoves(gameState: AzulGame, enemy: Boolean = false): MutableList<Move> {
        val allPossibleMoves = mutableListOf<Move>()

        val allDrawPileInfos = getAllDrawPileInfos(gameState)

        for (drawPileInfos in allDrawPileInfos) {
            val lineMoves = getAllPossibleLineIndexes(drawPileInfos.first, gameState, enemy)
            for (lineMove in lineMoves) {
                val moveInfos = Move(
                    drawPileInfos.first,
                    drawPileInfos.second,
                    lineMove
                )
                 allPossibleMoves.add(moveInfos)
            }
        }
            return allPossibleMoves
    }

    /**
     * Function gives a list of all draw possibilities, the bot can take in this turn
     *
     * @return list of all draw possibilities with: <tileTypeToDraw, drawPile>
     */
    fun getAllDrawPileInfos(state: AzulGame): MutableList<Pair<TileType,Int>> {
        val list = mutableListOf<Pair<TileType, Int>>()
        val drawPiles = mutableListOf(state.table)

        for (factory in state.factories) {
            drawPiles.add(factory)
        }

        for (tileType in TileType.entries) {
            if (tileType != TileType.STARTINGPLAYER) {
                for (drawPile in drawPiles) {
                    val count = getCountOfType(tileType, drawPile)
                    if (count > 0) {
                        list.add(Pair(tileType, drawPiles.indexOf(drawPile)))
                    }
                }
            }
        }
        return list
    }


    /**
     * Function returns the number of tiles for the given tileType in the given drawPile
     */
    fun getCountOfType(tileType: TileType, drawPile: MutableList<Tile>): Int {
        var count = 0
        for (tile in drawPile) {
            if (tileType == tile.tileType) {
                count++
            }
        }
        return count
    }

    /**
     * Returns all possible lines includes floor line, which can be selected with the given tileType.
     * The int -1 is the floorLine.
     */
    fun getAllPossibleLineIndexes(tileType: TileType, state: AzulGame,enemy: Boolean): List<Int> {
        val currentPlayer = if (!enemy) {
            state.players[state.currentPlayerIndex]
        }
        else{
            state.players[1-state.currentPlayerIndex]
        }

        val possibleLines: MutableList<Int> = mutableListOf()

        currentPlayer.board.patternLines.forEachIndexed { index, line ->
            if (line.isEmpty() || (line.first().tileType == tileType && line.remainingCapacity() > 0)) {
                if (!isInWallLine(tileType, currentPlayer.board.wall, index)) {
                    possibleLines.add(index)
                }
            }
        }
        possibleLines.add(-1)

        return possibleLines
    }
}
