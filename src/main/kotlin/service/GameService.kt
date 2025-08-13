package service

import entity.GameState
import entity.Player
import entity.TileType
import entity.AzulGameState
import getCurrentGame
import java.util.Collections
import kotlin.random.Random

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
     * Starts a new game with the given player names and sets the first player.
     *
     * @param playerNames List of player names to initialize the game with.
     * @param firstPlayer The player who will start the game.
     *                    If their name is empty, a random player will be chosen.
     */
    fun startNewGame (playerNames: List<String>, firstPlayer: Player) {
        for (playerName in playerNames) {
            check(playerName.isNotBlank()) { "Player names cannot be blank" }
            check(playerNames.count{it == playerName} == 1) { "Player names must be unique" }
        }


        val game = AzulGameState(playerNames)
        checkNotNull(rootService.currentGame).currentGameState= game

        if (firstPlayer.name.isEmpty()) {
            game.currentPlayerIndex = Random.nextInt(0, game.players.size)
        } else {
            game.currentPlayerIndex = playerNames.indexOf(firstPlayer.name)
        }

        game.gameState = GameState.STARTGAME

        onAllRefreshables { refreshAfterGameStart() }
    }

    /**
     * This method changes the currentPlayerIndex and the gameState
     */
    fun endOfTurn() {
        val game = getCurrentGame(rootService)

        check(game.gameState == GameState.TILEPLACED)

        game.currentPlayerIndex = ((game.currentPlayerIndex + 1) % game.players.size)

        game.gameState = GameState.STARTNEWTURN

        onAllRefreshables { refreshAfterEndOfTurn() }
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

        board.patternLines.forEachIndexed { lineIndex, line ->
            if(line.remainingCapacity() == 0){
                val tileIndex = wallTemplate[lineIndex].indexOf(line.peek().tileType)

                if(board.wall[lineIndex][tileIndex] == null){
                    board.wall[lineIndex][tileIndex] = line.poll()
                    line.drainTo(game.discardBag)
                }
            }
        }
    }
}