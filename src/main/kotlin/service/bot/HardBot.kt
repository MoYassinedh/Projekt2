package service.bot

import entity.AzulGame
import entity.Move
import entity.TileType
import entity.Tile
import getCurrentGame
import getEndScore
import getRoundScore
import service.RootService
import wallTemplate

/**
 * This class implements a hard bot that uses a greedy algorithm to make moves in the game.
 */
class HardBot(private val rootService: RootService) {
    /**
     * driver function to execute greedy moves.
     * evaluates all possible moves and executes the move with the highest reward.
     */
    fun greedyMove(): Move {
        val currentClient = rootService.gameHistory
        val moveValues = mutableListOf<Double>()

        checkNotNull(currentClient)
        val possibleMoves = rootService.botService.getAllPossibleMoves(currentClient.currentGameState)

        for (move in possibleMoves) {
            moveValues.add(evaluateMove(getCurrentGame(rootService), move,
                3, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY))
        }
        println("score: ${moveValues.max()}, index: ${moveValues.indexOf(moveValues.max())}")
        return possibleMoves[moveValues.indexOf(moveValues.max())]
    }

    /**
     * Evaluates a move that the bot can take. To optimize performance, possible future rewards also taken into account
     * with a discount factor.
     *
     * @param state the game state that the move will be executed on
     * @param move the move to be executed
     * @param depth denotes how far into the future the bot will look
     *
     * @return the total reward of executing the move
     */
    fun evaluateMove(state: AzulGame, move: Move, depth: Int, alpha: Double, beta: Double,
                     enemy: Boolean = false): Double {
        val copyState = state.deepCopy()
        move.simulateMove(copyState,enemy)
        val immediateReward = calculateImmediateReward(copyState)
        val possibleMoves = rootService.botService.getAllPossibleMoves(copyState)
        if (depth == 0 || possibleMoves.isEmpty()) {
            return immediateReward
        }
        var a = alpha
        var b = beta
        var value : Double
        if (!enemy) {
            value = Double.NEGATIVE_INFINITY
            for (nextMove in possibleMoves) {
                val eval = evaluateMove(copyState, nextMove, depth - 1, a, b, true)
                value = maxOf(value, eval)
                a = maxOf(a, value)
                if (a >= b) break // prune
            }

        } else {
            value = Double.POSITIVE_INFINITY
            for (nextMove in possibleMoves) {
                val eval = evaluateMove(copyState, nextMove, depth - 1, a, b, false)
                value = minOf(value, eval)
                b = minOf(b, value)
                if (a >= b) break // prune
            }

        }
        return value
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
        var reward = 0.0

        // wall + floorLine:

        // +15 for each roundScore and endScore (handles wall and floorLine scores)
        val newTileIndices = rootService.gameService.fillWalls(state, true)[player]
        if (!newTileIndices.isNullOrEmpty()) {
            reward += 15 * getRoundScore(player.board, newTileIndices)
        }
        reward += 15 * getEndScore(wall)



// Temp: wenn getRoundScore umgehen werden soll
//        player.board.wall.forEach { line ->
//            line.forEach { tile ->
//                if (tile != null){
//                    reward += 15
//                }
//            }
//        }
//        player.board.floorLine.forEach { tile ->
//            if (tile != null){
//                reward -= 15
//            }
//        }
// Temp end



        // +3 extra for each neighbor ( "/ 2" because neighbors are counted twice)
        reward += countNeighbors(wall) / 2

        // +2 for each tile in a middle-place
        wall.forEachIndexed { horizontally, line -> line.forEachIndexed { vertical, tile ->
            if (tile != null && horizontally in 1..3 && vertical in 1..3) {
                reward += 2
            }
        }}

        // +7 for firstPlayerTile in the floorLine (so being the first to make a good move
        // from the table is less punishing)
        if (player.board.floorLine.contains(Tile(TileType.STARTINGPLAYER))){
            reward += 7
        }

        // patternLines:

        // +1 if the tile of a started line will be in a middle-place on the wall
        patternLines.forEach { line ->
            if (line.isNotEmpty()) {
                if (line.size in 2..4 && wallTemplate[line.size-1].indexOf(line.peek().tileType) in 1..3) {
                    reward += 1
                }
            }
        }

        // +2 for each longer line, which got at least 2 tiles
        patternLines.forEach { line ->
            if (line.size == 3 && line.remainingCapacity() == 1) {
                reward += 2
            }
            if (line.size in 4..5 && line.remainingCapacity() in 1..2){
                reward += 2
            }
        }

        // +6 for each neighbor the tileType in the line will have on the wall
        patternLines.forEach { line ->
            if (line.isNotEmpty()) {
                reward += 6 * countNeighborsInTheWall(line.peek().tileType, line.size-1, wall)
            }
        }

        // +8 for each completed patternLine
        patternLines.forEach { line ->
            if (!line.contains(null)){
                reward += 8
            }
        }


        return reward
    }

    /**
     * counts the number of neighbors the tileType (of your placed tile in the patternLine) will have on the wall
     *
     * @param tileType the [TileType] of the tile
     * @param wall the [wall] you want to check with
     * @return number of neighbors on the wall
     */
    private fun countNeighborsInTheWall(tileType: TileType, lineIndex: Int, wall: Array<Array<Tile?>>): Int {
        var count = 0
        val tileIndex = wallTemplate[lineIndex].indexOf(tileType)
        if (wall[lineIndex][tileIndex] != null) {
            return 0
        } else {
            try {
                if (wall[lineIndex + 1][tileIndex] != null) count++
                if (wall[lineIndex - 1][tileIndex] != null) count++
                if (wall[lineIndex][tileIndex + 1] != null) count++
                if (wall[lineIndex][tileIndex - 1] != null) count++
            } catch (_: IndexOutOfBoundsException) {
            }
            return count
        }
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
                    count += 3
                }
            }}
        } catch (_: IndexOutOfBoundsException){}
        return count
    }

}

