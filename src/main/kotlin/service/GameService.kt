package service

import edu.udo.cs.sopra.ntf.ConnectionState
import entity.AzulGame
import entity.AzulHistory
import entity.GameState
import entity.Player
import entity.PlayerType
import entity.TileType
import entity.Tile
import getCurrentGame
import getCurrentPlayer
import getEndScore
import getRoundScore
import wallTemplate
import java.util.Timer
import java.util.TimerTask

/**
 * Service layer class that provides the logic for actions not directly
 * related to a single player.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */
class GameService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Starts a new game with the given player names and sets the first player.
     * After that, it fills the factories with tiles.
     *
     * @param players List of player names to initialize the game with.
     * @param randomOrder The player who will start the game.
     *                    If their name is empty, a random player will be chosen.
     * @param botSpeed The speed of the bot players (delay animation in milliseconds)
     *
     * Preconditions:
     * - Player names cannot be blank.
     * - Player names must be unique.
     * - Player size must be between 2 and 4.
     *
     * Postconditions:
     * - The game is initialized with the given player names.
     * - The game history is updated with the new game state.
     * - The first player is set to the first player in the list
     *   or a random player if `randomOrder` is true.
     * - The game state is set to STARTGAME.
     *
     * @throws IllegalArgumentException if the player names are blank
     * @throws IllegalArgumentException if the player names are not unique
     * @throws IllegalStateException if the player size is not between 2 and 4
     * @throws IllegalStateException if the game history is not initialized
     */
    fun startNewGame(players: List<Player>, randomOrder: Boolean = false, botSpeed : Int = 0) {
        require(players.all { it.name.isNotBlank() }) { "Player names cannot be blank" }
        require(players.map { it.name }.size == players.map { it.name }.distinct().size) {
            "Player names must be unique."
        }
        check(players.size in 2..4) {
            "Player size must be between 2 and 4! Found ${players.size}"
        }
        val playerList: List<Player> = if (randomOrder) {
            players.shuffled()
        }else{
            players
        }

        rootService.gameHistory = AzulHistory(playerList)
        val state = getCurrentGame(rootService)

        state.gameState = GameState.STARTGAME

        check(botSpeed >= 0) { "Bot speed must be non-negative." }
        check(botSpeed <= 5) { "Bot speed must be less than or equal to 5 seconds." }
        state.botSpeed = botSpeed
        val onlineGame = rootService.networkService.client != null &&
                rootService.networkService.connectionState != ConnectionState.DISCONNECTED

        if (!onlineGame) {
            fillFactory()
        }
        onAllRefreshables { refreshAfterGameStart() }
        val currentPlayer = getCurrentPlayer(rootService)
        if (currentPlayer.playerType == PlayerType.EASYBOT || currentPlayer.playerType == PlayerType.HARDBOT) {
            Timer().schedule(object : TimerTask() {
                override fun run() {
                    rootService.botService.botMove()
                }
            }, 20) // 20 ms delay to let UI render and table initialize
        }
    }

    /**
     * This method changes the currentPlayerIndex and the gameState
     *
     * Preconditions:
     * - The game state must be TILEPLACED.
     *
     * Postconditions:
     * - The currentPlayerIndex is updated to the next player in the list.
     * - The game state is set to STARTNEWTURN.
     *
     * @throws IllegalStateException if the game state is not TILEPLACED
     */
    fun endOfTurn() {
        val game = getCurrentGame(rootService)
        check(game.gameState == GameState.TILEPLACED)

        if (game.factories.any { it.isNotEmpty() } || game.table.isNotEmpty()) {
            game.currentPlayerIndex = ((game.currentPlayerIndex + 1) % game.players.size)
            game.gameState = GameState.STARTNEWTURN

        } else {
            handleEndOfRound()
        }
        onAllRefreshables { refreshAfterEndOfTurn() }
        val currentPlayer = getCurrentPlayer(rootService)
        if (currentPlayer.playerType == PlayerType.EASYBOT || currentPlayer.playerType == PlayerType.HARDBOT) {
            if (game.gameState != GameState.ENDGAME) {
                Timer().schedule(object : TimerTask() {
                    override fun run() {
                        rootService.botService.botMove()
                    }
                }, 20) // 20 ms delay to let UI render and table initialize
            }
        }

    }

    /**
     * Checks the pattern lines of the given player and fills their wall
     * according to the game rules.
     * Checks if game is over and calculates the player's new scores accordingly.
     * Triggers Refresh and sets gameState for endOfRound OR endOfGame accordingly.
     * @param [Player] player, whose wall should be filled
     *
     * Preconditions:
     * - The game state must be TILEPLACED.
     * - The game must be empty (table and factories).
     *
     * Postconditions:
     * - The wall of the player is filled according to the pattern lines.
     * - The remaining tiles in the pattern lines are moved to the discard bag.
     * - if the wall has a full horizontal line, the winner gets calculated.
     *   Otherwise, the Factories are filled with tiles.
     * - The game state is set to WALLFILLED.
     *
     * @throws IllegalStateException if the game state is not TILEPLACED or if the game is not empty
     */
    fun handleEndOfRound() {
        val game = getCurrentGame(rootService)

        check(game.gameState == GameState.TILEPLACED && game.isEmpty()) {
            "Wall can't be filled if gameState is ${game.gameState} or if table or factories aren't empty."
        }

        // Fill walls
        val playerToNewTileIndices = fillWalls()

        // Add round scores
        game.players.forEach { player ->
            val newTileIndices: List<Pair<Int, Int>>? = playerToNewTileIndices[player]

            player.score += getRoundScore(player.board, newTileIndices)

        }

        // Check if score negative
        game.players.forEach { player ->
            if(player.score < 0){
                player.score = 0
            }
        }

        // Check if game is over
        if (game.players.any { player -> player.board.wall.any { row -> !row.contains(null) } }) {
            // Add end scores
            game.players.forEach { player ->
                player.score += getEndScore(player.board.wall)
            }

            game.gameState = GameState.ENDGAME
            onAllRefreshables { refreshAfterEndOfGame() }
        } else {
            game.gameState = GameState.ENDOFROUND
            clearFloorLines()
            fillFactory()
            onAllRefreshables { refreshAfterEndOfRound() }
        }
    }


    /**
     * Method to refill the factories after every round
     *
     * Preconditions:
     * - The game state must be WALLFILLED or STARTGAME.
     * - The drawBag must not be empty.
     *
     * Postconditions:
     * - Each factory is filled with 4 tiles from the drawBag or discardBag.
     * - If the drawBag is empty, tiles are taken from the discardBag.
     * - If both bags are empty, the function exits without doing anything.
     *
     */
    private fun fillFactory() {
        val game = getCurrentGame(rootService)
        val onlineGame = rootService.networkService.client != null &&
                rootService.networkService.connectionState != ConnectionState.DISCONNECTED

        if (onlineGame) {
            if (game.drawBag.size < game.factories.size*4) {
                val addDiscardBag = game.discardBag.shuffled()
                game.discardBag.clear()
                game.drawBag.addAll(addDiscardBag)
                rootService.networkService.sendRefillBagMessage()
            }
        } else {
            for (factory in game.factories) {
                repeat(4) {
                    if (game.drawBag.isEmpty()) {
                        if (game.discardBag.isNotEmpty()) {
                            refillBag()
                        } else {
                            return
                        }
                    }
                    factory.add(game.drawBag.removeFirst())
                }
            }
        }
    }
    /**
     * Method to refill the drawBag with the tiles of the discardBag
     */
    fun refillBag() {
        val game = getCurrentGame(rootService)
        game.drawBag.addAll(game.discardBag)
        game.discardBag.clear()
        game.drawBag.shuffle()
    }

    /**
     * Fills all players walls according to the game rules
     * @param [AzulGame] (optional for Bots for determining wall change for a specific AzulGame)
     * @return [Map] map from each player to the wall indices of their newly placed tiles
     */
    fun fillWalls(
        game: AzulGame = getCurrentGame(rootService)): Map<Player, List<Pair<Int, Int>>> {
        val playerToNewTileIndices = mutableMapOf<Player, List<Pair<Int, Int>>>()
        val players: List<Player> = game.players

        // Fill player's walls
        players.forEach { player ->
            val board = player.board
            val newTileIndices = mutableListOf<Pair<Int, Int>>()

            board.patternLines.forEachIndexed { lineIndex, line ->
                if (line.remainingCapacity() == 0) {
                    val tileIndex = wallTemplate[lineIndex].indexOf(line.peek().tileType)

                    if (board.wall[lineIndex][tileIndex] == null) {
                        board.wall[lineIndex][tileIndex] = line.poll()
                        line.drainTo(game.discardBag)
                        newTileIndices.add(Pair(lineIndex, tileIndex))
                    }
                }
            }
            playerToNewTileIndices[player] = newTileIndices
        }

        return playerToNewTileIndices
    }

    /**
     * Clears all floor lines of all players.
     * Puts the starting player tile in the table and the rest in discard bag
     * Sets the currentPlayerIndex to the player that had the startingPlayerTile
     */
    private fun clearFloorLines() {
        val game = getCurrentGame(rootService)

        var firstPlayerTileFound = false

        game.players.forEach { player ->
            val floorLine = player.board.floorLine

            while (!firstPlayerTileFound && floorLine.isNotEmpty()) {
                if (floorLine.peek().tileType == TileType.STARTINGPLAYER) {
                    game.table.add(floorLine.poll())
                    game.currentPlayerIndex = game.players.indexOf(player)

                    firstPlayerTileFound = true
                } else {
                    game.discardBag.add(floorLine.poll())
                }
            }

            if (firstPlayerTileFound) {
                floorLine.drainTo(game.discardBag)
            }
        }
    }
}