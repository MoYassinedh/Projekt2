package service.bot

import entity.AzulGame
import entity.GameState
import entity.Move
import entity.Tile
import entity.TileType
import getCurrentGame
import service.RootService

/**
 * This class implements a hard bot that uses a greedy algorithm to make moves in the game.
 */
class HardBot(private val rootService: RootService) {
    /**
     * driver function to execute greedy moves.
     * evaluates all possible moves and executes the move with the highest reward.
     */
    fun greedyMove() {
        val currentClient = rootService.gameHistory
        checkNotNull(currentClient)
        val possibleMoves = rootService.botService.getAllPossibleMoves(currentClient.currentGameState)
        for (move in possibleMoves) {
            possibleMoves.map { evaluateMove(getCurrentGame(rootService), move, 0, 0.85) }
        }
    }

    /**
     * Evaluates a move that the bot can take. To optimize performance, possible future rewards also taken into account
     * with a discount factor.
     *
     * @param state the game state that the move will be executed on
     * @param move the move to be executed
     * @param depth denotes how far into the future the bot will look
     * @param gamma the discount factor for future rewards
     *
     * @return the total reward of executing the move
     */
    fun evaluateMove(state: AzulGame, move: Move, depth: Int, gamma: Double): Double {
        val copyState = state.deepCopy()
        move.simulateMove(copyState)
        val immediateReward = calculateImmediateReward(copyState)
        if (depth == 0) {
            return immediateReward
        } else {
            val futureValue = rootService.botService.getAllPossibleMoves(copyState).maxOf {
                immediateReward + (gamma * evaluateMove(copyState,move,depth-1,gamma))
            }
            return immediateReward + (gamma * futureValue)
        }
    }

// will be removed later
    /**
     * Simulates a move on the given game state.
     */
    fun simulateMove(state: AzulGame, move: Triple<Triple<TileType, Int, MutableList<Tile>>, Int, Int>){
        val tile = Tile(move.first.first)
//        val count = move.first.second
        val drawPile = move.first.third
        val patternLineIndex = move.second
        val patternLine = state.players[state.currentPlayerIndex].board.patternLines[patternLineIndex]
        val currentPlayer = state.players[state.currentPlayerIndex]
        if (drawPile == state.table && state.table.contains(state.startingPlayerTile)){
            state.table.remove(state.startingPlayerTile)
            state.players[state.currentPlayerIndex].board.floorLine.add(state.startingPlayerTile)
        }

        for (t in drawPile) {
            if (t == tile){
                currentPlayer.drawnTiles.add(t)
            }
        }
        drawPile.removeAll{it == tile}


        if (drawPile != state.table){
            for (tile in drawPile){
                state.table.add(tile)
            }
            drawPile.clear()
        }
        state.gameState = GameState.TILEDRAWN

//        val currentPlayer = state.players[state.currentPlayerIndex]
        val drawnTiles = currentPlayer.drawnTiles

        check(!currentPlayer.drawnTiles.isEmpty()){
            "No tiles selected"
        }

        if (!patternLine.isEmpty()){
            check(patternLine.first().tileType == drawnTiles[0].tileType)
        }

        for (tile in drawnTiles) {
            if (patternLine.remainingCapacity() > 0){
                patternLine.add(tile)
            } else {
                for (tile in currentPlayer.drawnTiles) {
                    val currentFloorLine = currentPlayer.board.floorLine
                    if (!currentFloorLine.offer(tile)) {
                        // if all positions in floor line are occupied
                        state.discardBag.add(tile)
                    }

                }
                currentPlayer.drawnTiles.clear()

                break
            }
        }
        drawnTiles.clear()


    }

    /**
     * Calculate reward of the given game state
     *
     * @param state of AzulGame
     * @return Double - state reward
     */
    fun calculateImmediateReward(state: AzulGame): Double {
        val player = state.players[state.currentPlayerIndex]
        val wall = player.board.wall
        val patternLines = player.board.patternLines
        val floorLine = player.board.floorLine
        var reward = 0.0

        // wall

        // +20 for each tile
        wall.forEach { line -> line.forEach { tile ->
            if (tile != null){
                reward += 20
            }
        } }

        // +5 for each neighbor ( "/ 2" because neighbors are counted twice)
        reward += countNeighbors(wall) / 2

        // +2 for each tile in a middle-place
        wall.forEachIndexed { horizontally, line -> line.forEachIndexed { vertical, tile ->
            if (tile != null && horizontally in 1..3 && vertical in 1..3){
                reward += 2
            }
        }}


        // lines

        // -7 for each tile on the floorLine
        floorLine.forEach { tile -> if (tile != null){ reward -= 7 }}

        // +15 for each finished line and an additional +3 if this tile will be placed in the middle
        patternLines.forEach { line ->
            if (line.remainingCapacity() == 0) {
                if (line.size in 2..4){ //TODO: && tileType is horizontally in the middle
                    reward += 3
                }
                reward += 15
            }
        }

        // +5 if one of the longer lines got at least 2 tiles
        patternLines.forEach { line ->
            if (line.size == 3 && line.remainingCapacity() == 1) {
                reward += 5
            }
            if (line.size in 4..5 && line.remainingCapacity() in 1..2){
                reward += 5
            }
        }

        // +10 if the tileType of a placed tile will have a neighbor on the wall
        patternLines.forEach { line ->
            if (line.isNotEmpty() && tileTypeHasANeighborInTheWall(line.peek().tileType, line.size-1, wall)) {
                reward += 10
            }
        }


        //TODO: increase reward for each fulfilled condition with bonus points:
        // for each complete horizontal line;
        // for each complete vertical line;
        // for each color of which you have placed all 5 tiles on your wall


        return reward
    }

    /**
     * counts the number of tiles on the [wall], which have a neighbor
     *
     * @param wall is the [wall] you want to have checked
     * @return Double - number of tiles with a neighbor
     */
    private fun countNeighbors(wall: Array<Array<Tile?>>): Double {
        var count = 0.0
        try {
            wall.forEachIndexed { horizontally, line -> line.forEachIndexed { vertical, tile ->
                if (tile != null && (wall[horizontally+1][vertical] != null || wall[horizontally-1][vertical] != null
                            || wall[horizontally][vertical+1] != null || wall[horizontally][vertical-1] != null)){
                    count += 5
                }
            }}
        } catch (_: IndexOutOfBoundsException){}
        return count
    }

    /**
     * checks, if the tileType (of your placed tile in the patternLine) will have a neighbor on the wall
     *
     * @param tileType the [TileType] of the tile
     * @param wall the [wall] you want to check with
     * @return Boolean:
     *         true, if the tileType will have a neighbor
     *         false, if not
     */
    private fun tileTypeHasANeighborInTheWall(tileType: TileType, lineIndex: Int, wall: Array<Array<Tile?>>): Boolean {
        //TODO
        return false
    }

}

