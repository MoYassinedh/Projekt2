package service

import entity.GameState
import entity.Player
import entity.TileType
import getCurrentGame
import java.util.Collections

/**
 * Service layer class that provides the logic for actions not directly
 * related to a single player.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */
class GameService(private val rootService: RootService): AbstractRefreshingService(){
    private val wallTemplate = Array(5){ index ->
        listOf(
            TileType.BLUE, TileType.YELLOW, TileType.RED, TileType.BLACK, TileType.WHITE
        ).also {
            Collections.rotate(it, index)
        }
    }

    /**
     * Checks the patternlines of the given player and fills their wall
     * according to the game rules
     * @param [Player] player, whose wall should be filled
     */
    fun fillWall(player: Player) {
        val game = getCurrentGame(rootService)

        check(game.gameState == GameState.TILEPLACED && game.isEmpty())
        val board = player.board

        board.patternLines.forEachIndexed { outerIndex, line ->
            if(line.remainingCapacity() == 0){
                val innerIndex = wallTemplate[outerIndex].indexOf(line.peek().TileType)

                if(board.wall[outerIndex][innerIndex] == null){
                    board.wall[outerIndex][innerIndex] = line.poll()
                    line.drainTo(game.discardBag)
                }
            }
        }
    }
}