package service

import entity.AzulHistory
import entity.GameState
import entity.Player
import entity.TileType
import entity.Tile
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
    /**
     * Stores a template of the color pattern of the wall.
     * Utility for the fillWall method
     */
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

        val game = AzulHistory(playerNames)
        rootService.currentGame= game
        val state = getCurrentGame(rootService)

        if (firstPlayer.name.isEmpty()) {
            state.currentPlayerIndex = Random.nextInt(0, state.players.size)
        } else {
            state.currentPlayerIndex = playerNames.indexOf(firstPlayer.name)
        }

        state.gameState = GameState.STARTGAME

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

        check(game.gameState == GameState.TILEPLACED && game.isEmpty()){
            "Wall can't  be filled if gameState is ${game.gameState} or if table or factories aren't empty."
        }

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


    /**
     * Method to refill the factories after every round
     */
    fun fillFactory(){
        val game = getCurrentGame(rootService)
        val factories = game.factories
        var tile: Tile
        check((game.gameState == GameState.WALLFILLED) or (game.gameState == GameState.STARTGAME) ){
            "Round not over yet"
        }
        for (factory in factories){
            repeat(4){
                tile = when {
                    game.drawBag.isNotEmpty() -> game.drawBag.removeLast()
                    //TODO: if drawBag.isEmpty(){ put discardBag in drawBag and shuffle }
                    game.discardBag.isNotEmpty() -> game.discardBag.removeLast()
                    else -> return // exit function
                }
                factory.add(tile)
            }
        }
    }

    fun pushToFloorLine(tile: Tile) {
        //TODO push incoming tile to floorLine. If floorLine full, push to discardBag
    }
}