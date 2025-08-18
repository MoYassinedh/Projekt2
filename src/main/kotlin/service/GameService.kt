package service

import entity.AzulGame
import entity.AzulHistory
import entity.Board
import entity.GameState
import entity.Player
import entity.TileType
import entity.Tile
import getCurrentGame
import java.util.Collections

/**
 * Service layer class that provides the logic for actions not directly
 * related to a single player.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */
class GameService(private val rootService: RootService): AbstractRefreshingService(){
    /**
     * Starts a new game with the given player names and sets the first player.
     * After that, it fills the factories with tiles.
     *
     * @param playerNames List of player names to initialize the game with.
     * @param randomOrder The player who will start the game.
     *                    If their name is empty, a random player will be chosen.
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
    fun startNewGame (playerNames: List<String>, randomOrder: Boolean = false) {
        for (playerName in playerNames) {
            require(playerName.isNotBlank()) { "Player names cannot be blank" }
            require(playerNames.count{it == playerName} == 1) { "Player names must be unique" }
        }


        rootService.gameHistory = AzulHistory(playerNames)
        val game = AzulGame(playerNames)
        checkNotNull(rootService.gameHistory).currentGameState = game
        val state = getCurrentGame(rootService)

        check(playerNames.size in 2..4){
            "Player size must be between 2 and 4! Found ${playerNames.size}"
        }

        if (randomOrder) {
            playerNames.shuffled()
        }

        state.gameState = GameState.STARTGAME

        onAllRefreshables { refreshAfterGameStart() }

        fillFactory()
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

        game.currentPlayerIndex = ((game.currentPlayerIndex + 1) % game.players.size)

        game.gameState = GameState.STARTNEWTURN

        onAllRefreshables { refreshAfterEndOfTurn() }
    }

    /**
     * Checks the pattern lines of the given player and fills their wall
     * according to the game rules.
     * Checks if game is over and calculates the player's new scores accordingly.
     * Triggers Refresh and sets gameState for fillWall OR endOfGame accordingly.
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
    fun fillWall() {
        val game = getCurrentGame(rootService)

        check(game.gameState == GameState.TILEPLACED && game.isEmpty()){
            "Wall can't be filled if gameState is ${game.gameState} or if table or factories aren't empty."
        }

        val playerToNewTileIndices = mutableMapOf<Player, List<Pair<Int, Int>>>()

        // Fill player's walls
        game.players.forEach { player ->
            val board = player.board
            val newTileIndices = mutableListOf<Pair<Int, Int>>()

            board.patternLines.forEachIndexed { lineIndex, line ->
                if(line.remainingCapacity() == 0){
                    val tileIndex = wallTemplate[lineIndex].indexOf(line.peek().tileType)

                    if(board.wall[lineIndex][tileIndex] == null){
                        board.wall[lineIndex][tileIndex] = line.poll()
                        line.drainTo(game.discardBag)
                        newTileIndices.add(Pair(lineIndex, tileIndex))
                    }
                }
            }

            playerToNewTileIndices[player] = newTileIndices
        }

        // Check if game is over
        if(game.players.any{ player -> player.board.wall.any{ row -> !row.contains(null)}}){
            game.players.forEach { player ->
                player.score += getEndScore(player.board.wall)
            }

            game.gameState = GameState.ENDGAME
            onAllRefreshables { refreshAfterEndOfGame() }
        } else {
            game.players.forEach { player ->
                val newTileIndices: List<Pair<Int, Int>>? = playerToNewTileIndices[player]

                if(!newTileIndices.isNullOrEmpty()){
                    player.score += getRoundScore(player.board, newTileIndices)
                }
            }

            game.gameState = GameState.WALLFILLED
            clearFloorLines()
            fillFactory()

            onAllRefreshables { refreshAfterFillWall() }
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
     * @throws IllegalStateException if the game state is not WALLFILLED or STARTGAME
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
     * Evaluates for a given line (row or column) and a new tile within that line
     * how many points the line gets the player
     * @param [Array] line to evaluate
     * @param [Int] index of the new tile within the line
     * @return [Int] the score the line should give
     */
    private fun scoreWallLine(line: Array<Tile?>, newTileIndex: Int) =
        line.foldIndexed(
            mutableListOf(mutableListOf<Int>())
        ){ i, acc, tile ->
            if(tile != null){
                acc.last().add(i)
            } else if(acc.last().isNotEmpty()){
                acc.add(mutableListOf())
            }
            acc
        }.find{
            it.contains(newTileIndex)
        }?.size ?: 0

    /**
     * Evaluates the score for a player after a round has ended (but not after a game over)
     * @param [Board] the player's board
     * @param [MutableList] list of the indices (as Pair) of the newly placed tiles from this round
     * @return [Int] the score for this board for this round
     */
    private fun getRoundScore(board: Board, newTileIndices: List<Pair<Int,Int>>): Int{
        val rowsScore = newTileIndices.sumOf {
            scoreWallLine(board.wall[it.first], it.first).let{ score ->
                if(score == 1) 0 else score // => new tile has no horizontal neighbours => Only evaluate its column
            }
        }

        val columnsScore = newTileIndices.sumOf {
            scoreWallLine(board.wall.map{ row -> row[it.second] }.toTypedArray(), it.second)
        }

        val floorLineScore = board.floorLine.takeWhile {
            it != null
        }.foldIndexed(0){ i, acc, _ ->
            acc + when(i){
                0, 1 -> 1
                2, 3, 4 -> 2
                else -> 3
            }
        }

        return rowsScore + columnsScore - floorLineScore
    }

    /**
     * Counts all complete rows, columns and colors to evaluate the additional end score for a given wall
     * @param [Array] wall to get score for
     */
    private fun getEndScore(wall: Array<Array<Tile?>>): Int {
        val rowPoints = wall.count {
            !it.contains(null)
        } * 2

        val columnPoints = List(wall.size){ i ->
            wall.map { row -> row[i] }
        }.count{
            !it.contains(null)
        } * 7

        val colorPoints = TileType.playableTiles().map{ color ->
            wall.flatten().count{ it?.tileType == color }
        }.filter{
            it == 5
        }.size * 10

        return rowPoints + columnPoints + colorPoints
    }

    /**
     * Clears all floor lines of all players.
     * Puts the starting player tile in the table and the rest in discard bag
     */
    private fun clearFloorLines(){
        val game = getCurrentGame(rootService)

        game.players.map{ it.board.floorLine }.forEach { floorLine ->
            while(floorLine.isNotEmpty()){
                if(floorLine.peek().tileType == TileType.STARTINGPLAYER){
                    game.table.add(floorLine.poll())
                } else {
                    game.discardBag.add(floorLine.poll())
                }
            }
        }
    }
}