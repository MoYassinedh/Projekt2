package service.bot

import entity.GameState
import entity.PlayerType
import entity.Tile
import entity.TileType
import getCurrentGame
import getCurrentPlayer
import service.AbstractRefreshingService
import service.RootService

/**
 * This class provides the logic for the bot's actions in the game.
 */
class BotService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Controls bot move and checks for state
     */
    fun botMove() {
        val currentGame = getCurrentGame(rootService)
        val currentPlayer = getCurrentPlayer(rootService)
        val canDraw = listOf(GameState.STARTNEWTURN, GameState.STARTGAME)
        val playerTypes = listOf(PlayerType.EASYBOT, PlayerType.HARDBOT)

        check(currentPlayer.playerType in playerTypes) { "Player not a Bot." }
        check(currentGame.gameState in canDraw) { "Wrong gameState. Bot not allowed to make move" }

        val possibleMoves = getAllPossibleMoves()

        if (currentPlayer.playerType == PlayerType.EASYBOT) {
            val move = possibleMoves.random()
            val drawTile = Tile(move.first.first)
            val drawPile = move.first.third
            val patternLine = move.second

            rootService.playerActionService.draw(drawTile, drawPile)
            Thread.sleep(currentGame.botSpeed)
            when (patternLine) {
                0, 1, 2, 3, 4 -> rootService.playerActionService.selectPatternLine(patternLine)
                -1 -> rootService.playerActionService.pushAllToFloorLine()
                else -> throw IllegalArgumentException("Index neither pattern line nor floorLine")
            }
        } else {
            //TODO: call one of the HardBots with the list
        }
    }

    /**
     * Function gives a list of all possibilities, the bot can take in this turn
     *
     * @return list of all possibilities with: <<tileTypeToDraw, count, drawPile>, lineToPlace, score>
     */
    private fun getAllPossibleMoves(): MutableList<Triple<Triple<TileType, Int, MutableList<Tile>>, Int, Int>> {
        val allPossibleMoves = mutableListOf<Triple<Triple<TileType, Int, MutableList<Tile>>, Int, Int>>()

        val allDrawPileInfos = getAllDrawPileInfos()

        for (drawPileInfos in allDrawPileInfos) {
            val lineMoves = getAllPossibleLineIndexes(drawPileInfos.first)
            for (lineMove in lineMoves) {
                val moveInfosTriple = Triple(drawPileInfos, lineMove, 0)
                allPossibleMoves.add(moveInfosTriple)
            }
        }
        return allPossibleMoves
    }

    /**
     * Function gives a list of all draw possibilities, the bot can take in this turn
     *
     * @return list of all draw possibilities with: <tileTypeToDraw, count, drawPile>
     */
    private fun getAllDrawPileInfos(): MutableList<Triple<TileType, Int, MutableList<Tile>>> {
        val currentGame = getCurrentGame(rootService)
        val drawPileInfos = mutableListOf<Triple<TileType, Int, MutableList<Tile>>>()
        val drawPiles = mutableListOf<MutableList<Tile>>(currentGame.table)

        for (factory in currentGame.factories) {
            drawPiles.add(factory)
        }

        for (tileType in TileType.entries) {
            if (tileType != TileType.STARTINGPLAYER) {
                for (drawPile in drawPiles) {
                    val count = getCountOfType(tileType, drawPile)
                    if (count > 0) {
                        drawPileInfos.add(Triple(tileType, count, drawPile))
                    }
                }
            }
        }
        return drawPileInfos
    }

    /**
     * Function returns the number of tiles for the given tileType in the given drawPile
     */
    private fun getCountOfType(tileType: TileType, drawPile: MutableList<Tile>): Int {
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
    private fun getAllPossibleLineIndexes(tileType: TileType): List<Int> {
        val currentPlayer = getCurrentPlayer(rootService)

        val possibleLines: MutableList<Int> = mutableListOf()
        currentPlayer.board.patternLines.forEachIndexed { index, line ->
            if (line.isEmpty() || (line.first().tileType == tileType && line.remainingCapacity() > 0)) {
                val isInWallPlaced = currentPlayer.board.wall[index].any { it?.tileType == tileType }
                if (!isInWallPlaced) {
                    possibleLines.add(index)
                }
            }
        }
        possibleLines.add(-1)
        return possibleLines
    }
}